package com.aichess.ai;

import com.aichess.chess.ChessBoard;
import com.aichess.chess.MoveValidator;
import com.aichess.model.*;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Fallback chess AI implementation that doesn't require external API calls.
 * Uses basic chess heuristics to make reasonable moves.
 */
@Component
public class FallbackChessAI {
    
    private final Random random = new Random();
    
    // Piece values for evaluation
    private static final Map<PieceType, Integer> PIECE_VALUES = Map.of(
        PieceType.PAWN, 1,
        PieceType.KNIGHT, 3,
        PieceType.BISHOP, 3,
        PieceType.ROOK, 5,
        PieceType.QUEEN, 9,
        PieceType.KING, 1000
    );
    
    // Position values for pieces (center control)
    private static final int[][] CENTER_CONTROL = {
        {0, 0, 0, 0, 0, 0, 0, 0},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 1, 2, 2, 2, 2, 1, 0},
        {0, 1, 2, 3, 3, 2, 1, 0},
        {0, 1, 2, 3, 3, 2, 1, 0},
        {0, 1, 2, 2, 2, 2, 1, 0},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 0, 0, 0, 0, 0, 0, 0}
    };
    
    public ChessMove generateMove(ChessBoard board, PieceColor aiColor, List<ChessMove> moveHistory) {
        List<ChessMove> validMoves = MoveValidator.getAllValidMoves(board, aiColor);
        
        if (validMoves.isEmpty()) {
            return null; // No valid moves (checkmate or stalemate)
        }
        
        // Strategy priority:
        // 1. Capture the highest value piece if available
        // 2. Avoid being captured
        // 3. Control the center
        // 4. Develop pieces in opening
        // 5. Random move as fallback
        
        ChessMove bestMove = null;
        int bestScore = Integer.MIN_VALUE;
        
        for (ChessMove move : validMoves) {
            int score = evaluateMove(board, move, aiColor, moveHistory);
            
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            } else if (score == bestScore && random.nextBoolean()) {
                // Add some randomness when scores are equal
                bestMove = move;
            }
        }
        
        return bestMove != null ? bestMove : validMoves.get(random.nextInt(validMoves.size()));
    }
    
    private int evaluateMove(ChessBoard board, ChessMove move, PieceColor aiColor, List<ChessMove> moveHistory) {
        int score = 0;
        
        // Create a copy of the board to test the move
        ChessBoard testBoard = new ChessBoard(board.getAllPieces());
        ChessPiece capturedPiece = testBoard.getPiece(move.getToRow(), move.getToCol());
        
        // 1. Capture bonus
        if (capturedPiece != null && capturedPiece.getColor() != aiColor) {
            score += PIECE_VALUES.get(capturedPiece.getType()) * 10;
        }
        
        // 2. Center control bonus
        score += CENTER_CONTROL[move.getToRow()][move.getToCol()];
        
        // 3. Piece development bonus (for opening moves)
        if (moveHistory.size() < 10) {
            score += getOpeningBonus(move, aiColor);
        }
        
        // 4. Safety check - avoid moves that put pieces in danger
        testBoard.makeMove(move);
        if (isPieceUnderAttack(testBoard, move.getToRow(), move.getToCol(), aiColor.opposite())) {
            score -= PIECE_VALUES.get(move.getPieceType()) * 5;
        }
        
        // 5. Check bonus
        if (MoveValidator.isInCheck(testBoard, aiColor.opposite())) {
            score += 5;
        }
        
        // 6. Checkmate bonus
        if (MoveValidator.isCheckmate(testBoard, aiColor.opposite())) {
            score += 10000;
        }
        
        // 7. Castle bonus
        if (move.getPieceType() == PieceType.KING && Math.abs(move.getToCol() - move.getFromCol()) == 2) {
            score += 3;
        }
        
        return score;
    }
    
    private int getOpeningBonus(ChessMove move, PieceColor color) {
        int bonus = 0;
        
        // Encourage pawn moves in opening
        if (move.getPieceType() == PieceType.PAWN) {
            // Central pawn moves
            if (move.getToCol() >= 3 && move.getToCol() <= 4) {
                bonus += 3;
            }
            // Two-square pawn moves
            if (Math.abs(move.getToRow() - move.getFromRow()) == 2) {
                bonus += 2;
            }
        }
        
        // Encourage knight development
        if (move.getPieceType() == PieceType.KNIGHT) {
            // Knights to good squares
            if ((move.getToRow() == 5 || move.getToRow() == 2) && 
                (move.getToCol() >= 2 && move.getToCol() <= 5)) {
                bonus += 4;
            }
        }
        
        // Encourage bishop development
        if (move.getPieceType() == PieceType.BISHOP) {
            // Long diagonal bishops
            if (Math.abs(move.getToRow() - move.getToCol()) <= 1 || 
                Math.abs(move.getToRow() + move.getToCol() - 7) <= 1) {
                bonus += 3;
            }
        }
        
        return bonus;
    }
    
    private boolean isPieceUnderAttack(ChessBoard board, int row, int col, PieceColor attackerColor) {
        List<ChessMove> attackerMoves = MoveValidator.getAllValidMoves(board, attackerColor);
        
        for (ChessMove move : attackerMoves) {
            if (move.getToRow() == row && move.getToCol() == col) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Get a descriptive move description for logging/debugging
     */
    public String getMoveDescription(ChessMove move) {
        if (move == null) return "No move";
        
        String from = "" + (char)('a' + move.getFromCol()) + (8 - move.getFromRow());
        String to = "" + (char)('a' + move.getToCol()) + (8 - move.getToRow());
        String pieceType = move.getPieceType().name().toLowerCase();
        
        // Add more descriptive text based on piece type
        switch (move.getPieceType()) {
            case KING:
                if (Math.abs(move.getToCol() - move.getFromCol()) == 2) {
                    return move.getToCol() > move.getFromCol() ? "Castles kingside" : "Castles queenside";
                }
                return "King moves to " + to;
            case QUEEN:
                return "Queen attacks " + to;
            case ROOK:
                return "Rook moves to " + to;
            case BISHOP:
                return "Bishop develops to " + to;
            case KNIGHT:
                return "Knight jumps to " + to;
            case PAWN:
                if (Math.abs(move.getToCol() - move.getFromCol()) > 0) {
                    return "Pawn captures on " + to;
                } else if (Math.abs(move.getToRow() - move.getFromRow()) == 2) {
                    return "Pawn advances two squares to " + to;
                } else {
                    return "Pawn advances to " + to;
                }
            default:
                return pieceType + " from " + from + " to " + to;
        }
    }
}
