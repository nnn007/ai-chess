package com.aichess.ai;

import com.aichess.chess.ChessBoard;
import com.aichess.chess.MoveValidator;
import com.aichess.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ChessAIService {
    
    @Autowired
    private OpenAIClient openAIClient;
    
    @Autowired
    private FallbackChessAI fallbackAI;
    
    public ChessMove generateMove(ChessBoard board, PieceColor aiColor, String aiModel, 
                                List<ChessMove> moveHistory) throws IOException {
        
        // If system AI is explicitly requested, use local AI directly
        if ("system".equals(aiModel)) {
            System.out.println("Using System AI (local) as requested");
            return generateFallbackMove(board, aiColor, moveHistory);
        }
        
        // Try OpenAI first if available, fallback to local AI
        try {
            return generateOpenAIMove(board, aiColor, aiModel, moveHistory);
        } catch (Exception e) {
            System.out.println("OpenAI unavailable, using fallback AI: " + e.getMessage());
            return generateFallbackMove(board, aiColor, moveHistory);
        }
    }
    
    private ChessMove generateOpenAIMove(ChessBoard board, PieceColor aiColor, String aiModel, 
                                       List<ChessMove> moveHistory) throws IOException {
        String boardDescription = generateBoardDescription(board, aiColor);
        String moveHistoryDescription = generateMoveHistoryDescription(moveHistory);
        
        String prompt = String.format(
            "Current chess position:\n%s\n\n" +
            "Move history:\n%s\n\n" +
            "You are playing as %s. What is your next move? " +
            "Respond with only the move in standard algebraic notation.",
            boardDescription,
            moveHistoryDescription,
            aiColor.getDisplayName()
        );
        
        String aiResponse = openAIClient.generateChessMove(prompt, aiModel);
        
        // Parse the AI response and convert to ChessMove
        return parseAIMove(board, aiResponse.trim(), aiColor);
    }
    
    private ChessMove generateFallbackMove(ChessBoard board, PieceColor aiColor, 
                                         List<ChessMove> moveHistory) throws IOException {
        ChessMove move = fallbackAI.generateMove(board, aiColor, moveHistory);
        if (move == null) {
            throw new IOException("No valid moves available");
        }
        
        System.out.println("Fallback AI move: " + fallbackAI.getMoveDescription(move));
        return move;
    }
    
    private String generateBoardDescription(ChessBoard board, PieceColor perspective) {
        StringBuilder sb = new StringBuilder();
        sb.append("Board position (from ").append(perspective.getDisplayName()).append("'s perspective):\n");
        sb.append("  a b c d e f g h\n");
        
        for (int row = 0; row < 8; row++) {
            int displayRow = (perspective == PieceColor.WHITE) ? 8 - row : row + 1;
            sb.append(displayRow).append(" ");
            
            for (int col = 0; col < 8; col++) {
                ChessPiece piece = board.getPiece(row, col);
                if (piece == null) {
                    sb.append(". ");
                } else {
                    String symbol = piece.getType().getSymbol();
                    if (piece.getColor() == PieceColor.BLACK) {
                        symbol = symbol.toLowerCase();
                    }
                    sb.append(symbol).append(" ");
                }
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
    
    private String generateMoveHistoryDescription(List<ChessMove> moveHistory) {
        if (moveHistory.isEmpty()) {
            return "No moves played yet.";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < moveHistory.size(); i++) {
            ChessMove move = moveHistory.get(i);
            if (i % 2 == 0) {
                sb.append((i / 2 + 1)).append(". ");
            }
            sb.append(move.getAlgebraicNotation() != null ? 
                     move.getAlgebraicNotation() : move.getMoveNotation());
            if (i % 2 == 0) {
                sb.append(" ");
            } else {
                sb.append("\n");
            }
        }
        
        return sb.toString();
    }
    
    private ChessMove parseAIMove(ChessBoard board, String moveString, PieceColor aiColor) 
            throws IOException {
        
        // Remove any extra characters and clean the move string
        moveString = moveString.replaceAll("[^a-zA-Z0-9\\-=+#]", "");
        
        // Try to parse different move formats
        ChessMove move = null;
        
        // Try standard algebraic notation first
        move = parseAlgebraicNotation(board, moveString, aiColor);
        if (move != null) {
            return move;
        }
        
        // Try coordinate notation (e.g., "e2e4")
        move = parseCoordinateNotation(board, moveString, aiColor);
        if (move != null) {
            return move;
        }
        
        // If parsing fails, try to find any valid move as fallback
        List<ChessMove> validMoves = MoveValidator.getAllValidMoves(board, aiColor);
        if (!validMoves.isEmpty()) {
            // Return a random valid move as fallback
            return validMoves.get(0);
        }
        
        throw new IOException("Could not parse AI move: " + moveString);
    }
    
    private ChessMove parseAlgebraicNotation(ChessBoard board, String moveString, PieceColor color) {
        // This is a simplified parser for basic algebraic notation
        // In a full implementation, you'd want a more comprehensive parser
        
        // Handle castling
        if ("O-O".equals(moveString) || "0-0".equals(moveString)) {
            return createCastlingMove(board, color, true); // Kingside
        }
        if ("O-O-O".equals(moveString) || "0-0-0".equals(moveString)) {
            return createCastlingMove(board, color, false); // Queenside
        }
        
        // Basic move pattern: [Piece][from][captures][to][promotion][check/mate]
        Pattern pattern = Pattern.compile("([KQRBN]?)([a-h]?[1-8]?)x?([a-h][1-8])([=QRBN]?)[+#]?");
        Matcher matcher = pattern.matcher(moveString);
        
        if (matcher.matches()) {
            String pieceStr = matcher.group(1);
            String fromStr = matcher.group(2);
            String toStr = matcher.group(3);
            
            PieceType pieceType = pieceStr.isEmpty() ? PieceType.PAWN : 
                                 PieceType.valueOf(getPieceTypeName(pieceStr));
            
            int[] toPos = parsePosition(toStr);
            if (toPos == null) return null;
            
            // Find the piece that can make this move
            List<ChessPiece> candidates = board.getPiecesByColor(color);
            for (ChessPiece piece : candidates) {
                if (piece.getType() == pieceType) {
                    ChessMove testMove = new ChessMove(
                        piece.getRow(), piece.getCol(),
                        toPos[0], toPos[1],
                        pieceType, color, 0
                    );
                    
                    if (MoveValidator.isValidMove(board, testMove)) {
                        // Additional filtering based on fromStr if provided
                        if (fromStr.isEmpty() || matchesFromString(piece, fromStr)) {
                            return testMove;
                        }
                    }
                }
            }
        }
        
        return null;
    }
    
    private ChessMove parseCoordinateNotation(ChessBoard board, String moveString, PieceColor color) {
        // Parse moves like "e2e4" or "e2-e4"
        Pattern pattern = Pattern.compile("([a-h][1-8])[-]?([a-h][1-8])");
        Matcher matcher = pattern.matcher(moveString);
        
        if (matcher.matches()) {
            String fromStr = matcher.group(1);
            String toStr = matcher.group(2);
            
            int[] fromPos = parsePosition(fromStr);
            int[] toPos = parsePosition(toStr);
            
            if (fromPos != null && toPos != null) {
                ChessPiece piece = board.getPiece(fromPos[0], fromPos[1]);
                if (piece != null && piece.getColor() == color) {
                    ChessMove move = new ChessMove(
                        fromPos[0], fromPos[1],
                        toPos[0], toPos[1],
                        piece.getType(), color, 0
                    );
                    
                    if (MoveValidator.isValidMove(board, move)) {
                        return move;
                    }
                }
            }
        }
        
        return null;
    }
    
    private int[] parsePosition(String position) {
        if (position.length() != 2) return null;
        
        char file = position.charAt(0);
        char rank = position.charAt(1);
        
        if (file < 'a' || file > 'h' || rank < '1' || rank > '8') {
            return null;
        }
        
        int col = file - 'a';
        int row = 8 - (rank - '0');
        
        return new int[]{row, col};
    }
    
    private String getPieceTypeName(String pieceStr) {
        switch (pieceStr) {
            case "K": return "KING";
            case "Q": return "QUEEN";
            case "R": return "ROOK";
            case "B": return "BISHOP";
            case "N": return "KNIGHT";
            default: return "PAWN";
        }
    }
    
    private boolean matchesFromString(ChessPiece piece, String fromStr) {
        if (fromStr.length() == 1) {
            // File or rank specification
            char c = fromStr.charAt(0);
            if (c >= 'a' && c <= 'h') {
                return piece.getCol() == (c - 'a');
            } else if (c >= '1' && c <= '8') {
                return piece.getRow() == (8 - (c - '0'));
            }
        } else if (fromStr.length() == 2) {
            // Full position specification
            int[] pos = parsePosition(fromStr);
            return pos != null && piece.getRow() == pos[0] && piece.getCol() == pos[1];
        }
        return true;
    }
    
    private ChessMove createCastlingMove(ChessBoard board, PieceColor color, boolean kingside) {
        // Simplified castling - in a full implementation, you'd check all castling rules
        int row = (color == PieceColor.WHITE) ? 7 : 0;
        int kingCol = 4;
        int newKingCol = kingside ? 6 : 2;
        
        ChessPiece king = board.getPiece(row, kingCol);
        if (king != null && king.getType() == PieceType.KING && king.getColor() == color) {
            return new ChessMove(row, kingCol, row, newKingCol, PieceType.KING, color, 0);
        }
        
        return null;
    }
}

