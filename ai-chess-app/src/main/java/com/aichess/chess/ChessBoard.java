package com.aichess.chess;

import com.aichess.model.*;
import java.util.*;

public class ChessBoard {
    private ChessPiece[][] board;
    private Map<PieceColor, ChessPiece> kings;
    private List<ChessMove> moveHistory;
    
    public ChessBoard() {
        this.board = new ChessPiece[8][8];
        this.kings = new HashMap<>();
        this.moveHistory = new ArrayList<>();
        initializeBoard();
    }
    
    public ChessBoard(List<ChessPiece> pieces) {
        this.board = new ChessPiece[8][8];
        this.kings = new HashMap<>();
        this.moveHistory = new ArrayList<>();
        
        // Place pieces on board
        for (ChessPiece piece : pieces) {
            board[piece.getRow()][piece.getCol()] = piece;
            if (piece.getType() == PieceType.KING) {
                kings.put(piece.getColor(), piece);
            }
        }
    }
    
    private void initializeBoard() {
        // Clear board
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                board[i][j] = null;
            }
        }
        
        // Place white pieces
        board[7][0] = new ChessPiece(PieceType.ROOK, PieceColor.WHITE, 7, 0);
        board[7][1] = new ChessPiece(PieceType.KNIGHT, PieceColor.WHITE, 7, 1);
        board[7][2] = new ChessPiece(PieceType.BISHOP, PieceColor.WHITE, 7, 2);
        board[7][3] = new ChessPiece(PieceType.QUEEN, PieceColor.WHITE, 7, 3);
        board[7][4] = new ChessPiece(PieceType.KING, PieceColor.WHITE, 7, 4);
        board[7][5] = new ChessPiece(PieceType.BISHOP, PieceColor.WHITE, 7, 5);
        board[7][6] = new ChessPiece(PieceType.KNIGHT, PieceColor.WHITE, 7, 6);
        board[7][7] = new ChessPiece(PieceType.ROOK, PieceColor.WHITE, 7, 7);
        
        for (int i = 0; i < 8; i++) {
            board[6][i] = new ChessPiece(PieceType.PAWN, PieceColor.WHITE, 6, i);
        }
        
        // Place black pieces
        board[0][0] = new ChessPiece(PieceType.ROOK, PieceColor.BLACK, 0, 0);
        board[0][1] = new ChessPiece(PieceType.KNIGHT, PieceColor.BLACK, 0, 1);
        board[0][2] = new ChessPiece(PieceType.BISHOP, PieceColor.BLACK, 0, 2);
        board[0][3] = new ChessPiece(PieceType.QUEEN, PieceColor.BLACK, 0, 3);
        board[0][4] = new ChessPiece(PieceType.KING, PieceColor.BLACK, 0, 4);
        board[0][5] = new ChessPiece(PieceType.BISHOP, PieceColor.BLACK, 0, 5);
        board[0][6] = new ChessPiece(PieceType.KNIGHT, PieceColor.BLACK, 0, 6);
        board[0][7] = new ChessPiece(PieceType.ROOK, PieceColor.BLACK, 0, 7);
        
        for (int i = 0; i < 8; i++) {
            board[1][i] = new ChessPiece(PieceType.PAWN, PieceColor.BLACK, 1, i);
        }
        
        // Store king references
        kings.put(PieceColor.WHITE, board[7][4]);
        kings.put(PieceColor.BLACK, board[0][4]);
    }
    
    public ChessPiece getPiece(int row, int col) {
        if (isValidPosition(row, col)) {
            return board[row][col];
        }
        return null;
    }
    
    public void setPiece(int row, int col, ChessPiece piece) {
        if (isValidPosition(row, col)) {
            board[row][col] = piece;
            if (piece != null) {
                piece.setPosition(row, col);
                if (piece.getType() == PieceType.KING) {
                    kings.put(piece.getColor(), piece);
                }
            }
        }
    }
    
    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }
    
    public boolean isEmpty(int row, int col) {
        return isValidPosition(row, col) && board[row][col] == null;
    }
    
    public boolean isOccupiedByColor(int row, int col, PieceColor color) {
        ChessPiece piece = getPiece(row, col);
        return piece != null && piece.getColor() == color;
    }
    
    public boolean isOccupiedByOpponent(int row, int col, PieceColor color) {
        ChessPiece piece = getPiece(row, col);
        return piece != null && piece.getColor() != color;
    }
    
    public List<ChessPiece> getAllPieces() {
        List<ChessPiece> pieces = new ArrayList<>();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (board[row][col] != null) {
                    pieces.add(board[row][col]);
                }
            }
        }
        return pieces;
    }
    
    public List<ChessPiece> getPiecesByColor(PieceColor color) {
        List<ChessPiece> pieces = new ArrayList<>();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (board[row][col] != null && board[row][col].getColor() == color) {
                    pieces.add(board[row][col]);
                }
            }
        }
        return pieces;
    }
    
    public ChessPiece getKing(PieceColor color) {
        return kings.get(color);
    }
    
    public boolean makeMove(ChessMove move) {
        ChessPiece piece = getPiece(move.getFromRow(), move.getFromCol());
        if (piece == null) {
            return false;
        }
        
        // Store captured piece if any
        ChessPiece capturedPiece = getPiece(move.getToRow(), move.getToCol());
        if (capturedPiece != null) {
            move.setCapturedPieceType(capturedPiece.getType());
        }
        
        // Make the move
        board[move.getFromRow()][move.getFromCol()] = null;
        board[move.getToRow()][move.getToCol()] = piece;
        piece.setPosition(move.getToRow(), move.getToCol());
        piece.setHasMoved(true);
        
        // Add to move history
        moveHistory.add(move);
        
        return true;
    }
    
    public void undoLastMove() {
        if (moveHistory.isEmpty()) {
            return;
        }
        
        ChessMove lastMove = moveHistory.remove(moveHistory.size() - 1);
        ChessPiece piece = getPiece(lastMove.getToRow(), lastMove.getToCol());
        
        if (piece != null) {
            // Move piece back
            board[lastMove.getToRow()][lastMove.getToCol()] = null;
            board[lastMove.getFromRow()][lastMove.getFromCol()] = piece;
            piece.setPosition(lastMove.getFromRow(), lastMove.getFromCol());
            
            // Restore captured piece if any
            if (lastMove.getCapturedPieceType() != null) {
                ChessPiece capturedPiece = new ChessPiece(
                    lastMove.getCapturedPieceType(),
                    lastMove.getPieceColor().opposite(),
                    lastMove.getToRow(),
                    lastMove.getToCol()
                );
                board[lastMove.getToRow()][lastMove.getToCol()] = capturedPiece;
            }
        }
    }
    
    public String getBoardAsString() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                ChessPiece piece = board[row][col];
                if (piece == null) {
                    sb.append(".");
                } else {
                    String symbol = piece.getType().getSymbol();
                    if (piece.getColor() == PieceColor.BLACK) {
                        symbol = symbol.toLowerCase();
                    }
                    sb.append(symbol);
                }
            }
            if (row < 7) sb.append("/");
        }
        return sb.toString();
    }
    
    public ChessBoard copy() {
        ChessBoard copy = new ChessBoard();
        copy.board = new ChessPiece[8][8];
        copy.kings = new HashMap<>();
        copy.moveHistory = new ArrayList<>(this.moveHistory);
        
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (this.board[row][col] != null) {
                    ChessPiece original = this.board[row][col];
                    ChessPiece copied = new ChessPiece(
                        original.getType(),
                        original.getColor(),
                        original.getRow(),
                        original.getCol()
                    );
                    copied.setHasMoved(original.isHasMoved());
                    copy.board[row][col] = copied;
                    
                    if (copied.getType() == PieceType.KING) {
                        copy.kings.put(copied.getColor(), copied);
                    }
                }
            }
        }
        
        return copy;
    }
}

