package com.aichess.chess;

import com.aichess.model.*;
import java.util.*;

public class MoveValidator {
    
    public static boolean isValidMove(ChessBoard board, ChessMove move) {
        ChessPiece piece = board.getPiece(move.getFromRow(), move.getFromCol());
        
        if (piece == null) {
            return false;
        }
        
        // Check if piece color matches move color
        if (piece.getColor() != move.getPieceColor()) {
            return false;
        }
        
        // Check if destination is valid
        if (!board.isValidPosition(move.getToRow(), move.getToCol())) {
            return false;
        }
        
        // Check if destination is occupied by same color
        if (board.isOccupiedByColor(move.getToRow(), move.getToCol(), piece.getColor())) {
            return false;
        }
        
        // Check piece-specific movement rules
        if (!isValidPieceMove(board, piece, move)) {
            return false;
        }
        
        // Check if move would put own king in check
        if (wouldPutKingInCheck(board, move, piece.getColor())) {
            return false;
        }
        
        return true;
    }
    
    private static boolean isValidPieceMove(ChessBoard board, ChessPiece piece, ChessMove move) {
        switch (piece.getType()) {
            case PAWN:
                return isValidPawnMove(board, piece, move);
            case ROOK:
                return isValidRookMove(board, piece, move);
            case KNIGHT:
                return isValidKnightMove(board, piece, move);
            case BISHOP:
                return isValidBishopMove(board, piece, move);
            case QUEEN:
                return isValidQueenMove(board, piece, move);
            case KING:
                return isValidKingMove(board, piece, move);
            default:
                return false;
        }
    }
    
    private static boolean isValidPawnMove(ChessBoard board, ChessPiece pawn, ChessMove move) {
        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();
        
        int direction = (pawn.getColor() == PieceColor.WHITE) ? -1 : 1;
        int startRow = (pawn.getColor() == PieceColor.WHITE) ? 6 : 1;
        
        // Forward move
        if (fromCol == toCol) {
            // One square forward
            if (toRow == fromRow + direction && board.isEmpty(toRow, toCol)) {
                return true;
            }
            // Two squares forward from starting position
            if (fromRow == startRow && toRow == fromRow + 2 * direction && 
                board.isEmpty(toRow, toCol) && board.isEmpty(fromRow + direction, fromCol)) {
                return true;
            }
        }
        // Diagonal capture
        else if (Math.abs(fromCol - toCol) == 1 && toRow == fromRow + direction) {
            if (board.isOccupiedByOpponent(toRow, toCol, pawn.getColor())) {
                return true;
            }
        }
        
        return false;
    }
    
    private static boolean isValidRookMove(ChessBoard board, ChessPiece rook, ChessMove move) {
        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();
        
        // Must move in straight line (horizontal or vertical)
        if (fromRow != toRow && fromCol != toCol) {
            return false;
        }
        
        // Check path is clear
        return isPathClear(board, fromRow, fromCol, toRow, toCol);
    }
    
    private static boolean isValidKnightMove(ChessBoard board, ChessPiece knight, ChessMove move) {
        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();
        
        int rowDiff = Math.abs(fromRow - toRow);
        int colDiff = Math.abs(fromCol - toCol);
        
        // Knight moves in L-shape: 2 squares in one direction, 1 in perpendicular
        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
    }
    
    private static boolean isValidBishopMove(ChessBoard board, ChessPiece bishop, ChessMove move) {
        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();
        
        // Must move diagonally
        if (Math.abs(fromRow - toRow) != Math.abs(fromCol - toCol)) {
            return false;
        }
        
        // Check path is clear
        return isPathClear(board, fromRow, fromCol, toRow, toCol);
    }
    
    private static boolean isValidQueenMove(ChessBoard board, ChessPiece queen, ChessMove move) {
        // Queen moves like rook or bishop
        return isValidRookMove(board, queen, move) || isValidBishopMove(board, queen, move);
    }
    
    private static boolean isValidKingMove(ChessBoard board, ChessPiece king, ChessMove move) {
        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();
        
        int rowDiff = Math.abs(fromRow - toRow);
        int colDiff = Math.abs(fromCol - toCol);
        
        // King moves one square in any direction
        if (rowDiff <= 1 && colDiff <= 1 && (rowDiff + colDiff > 0)) {
            return true;
        }
        
        // TODO: Add castling logic
        
        return false;
    }
    
    private static boolean isPathClear(ChessBoard board, int fromRow, int fromCol, int toRow, int toCol) {
        int rowDirection = Integer.compare(toRow, fromRow);
        int colDirection = Integer.compare(toCol, fromCol);
        
        int currentRow = fromRow + rowDirection;
        int currentCol = fromCol + colDirection;
        
        while (currentRow != toRow || currentCol != toCol) {
            if (!board.isEmpty(currentRow, currentCol)) {
                return false;
            }
            currentRow += rowDirection;
            currentCol += colDirection;
        }
        
        return true;
    }
    
    public static boolean isInCheck(ChessBoard board, PieceColor kingColor) {
        ChessPiece king = board.getKing(kingColor);
        if (king == null) {
            return false;
        }
        
        // Check if any opponent piece can attack the king
        List<ChessPiece> opponentPieces = board.getPiecesByColor(kingColor.opposite());
        for (ChessPiece piece : opponentPieces) {
            ChessMove attackMove = new ChessMove(
                piece.getRow(), piece.getCol(),
                king.getRow(), king.getCol(),
                piece.getType(), piece.getColor(), 0
            );
            
            if (isValidPieceMove(board, piece, attackMove)) {
                return true;
            }
        }
        
        return false;
    }
    
    private static boolean wouldPutKingInCheck(ChessBoard board, ChessMove move, PieceColor kingColor) {
        // Make a copy of the board and try the move
        ChessBoard testBoard = board.copy();
        testBoard.makeMove(move);
        
        return isInCheck(testBoard, kingColor);
    }
    
    public static List<ChessMove> getAllValidMoves(ChessBoard board, PieceColor color) {
        List<ChessMove> validMoves = new ArrayList<>();
        List<ChessPiece> pieces = board.getPiecesByColor(color);
        
        for (ChessPiece piece : pieces) {
            List<ChessMove> pieceMoves = getPossibleMoves(board, piece);
            for (ChessMove move : pieceMoves) {
                if (isValidMove(board, move)) {
                    validMoves.add(move);
                }
            }
        }
        
        return validMoves;
    }
    
    private static List<ChessMove> getPossibleMoves(ChessBoard board, ChessPiece piece) {
        List<ChessMove> moves = new ArrayList<>();
        
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (row == piece.getRow() && col == piece.getCol()) {
                    continue;
                }
                
                ChessMove move = new ChessMove(
                    piece.getRow(), piece.getCol(),
                    row, col,
                    piece.getType(), piece.getColor(), 0
                );
                
                moves.add(move);
            }
        }
        
        return moves;
    }
    
    public static boolean isCheckmate(ChessBoard board, PieceColor color) {
        if (!isInCheck(board, color)) {
            return false;
        }
        
        return getAllValidMoves(board, color).isEmpty();
    }
    
    public static boolean isStalemate(ChessBoard board, PieceColor color) {
        if (isInCheck(board, color)) {
            return false;
        }
        
        return getAllValidMoves(board, color).isEmpty();
    }
}

