package com.aichess.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chess_moves")
public class ChessMove {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    @JsonBackReference("game-moves")
    private ChessGame game;
    
    @Column(nullable = false)
    private int fromRow;
    
    @Column(nullable = false)
    private int fromCol;
    
    @Column(nullable = false)
    private int toRow;
    
    @Column(nullable = false)
    private int toCol;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PieceType pieceType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PieceColor pieceColor;
    
    @Enumerated(EnumType.STRING)
    private PieceType capturedPieceType;
    
    @Column(nullable = false)
    private int moveNumber;
    
    @Column(nullable = false)
    private LocalDateTime timestamp;
    
    @Column(length = 10)
    private String algebraicNotation;
    
    @Column(nullable = false)
    private boolean isAiMove = false;

    // Default constructor
    public ChessMove() {
        this.timestamp = LocalDateTime.now();
    }

    // Constructor
    public ChessMove(int fromRow, int fromCol, int toRow, int toCol, 
                     PieceType pieceType, PieceColor pieceColor, int moveNumber) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.pieceType = pieceType;
        this.pieceColor = pieceColor;
        this.moveNumber = moveNumber;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ChessGame getGame() {
        return game;
    }

    public void setGame(ChessGame game) {
        this.game = game;
    }

    public int getFromRow() {
        return fromRow;
    }

    public void setFromRow(int fromRow) {
        this.fromRow = fromRow;
    }

    public int getFromCol() {
        return fromCol;
    }

    public void setFromCol(int fromCol) {
        this.fromCol = fromCol;
    }

    public int getToRow() {
        return toRow;
    }

    public void setToRow(int toRow) {
        this.toRow = toRow;
    }

    public int getToCol() {
        return toCol;
    }

    public void setToCol(int toCol) {
        this.toCol = toCol;
    }

    public PieceType getPieceType() {
        return pieceType;
    }

    public void setPieceType(PieceType pieceType) {
        this.pieceType = pieceType;
    }

    public PieceColor getPieceColor() {
        return pieceColor;
    }

    public void setPieceColor(PieceColor pieceColor) {
        this.pieceColor = pieceColor;
    }

    public PieceType getCapturedPieceType() {
        return capturedPieceType;
    }

    public void setCapturedPieceType(PieceType capturedPieceType) {
        this.capturedPieceType = capturedPieceType;
    }

    public int getMoveNumber() {
        return moveNumber;
    }

    public void setMoveNumber(int moveNumber) {
        this.moveNumber = moveNumber;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getAlgebraicNotation() {
        return algebraicNotation;
    }

    public void setAlgebraicNotation(String algebraicNotation) {
        this.algebraicNotation = algebraicNotation;
    }

    public boolean isAiMove() {
        return isAiMove;
    }

    public void setAiMove(boolean aiMove) {
        isAiMove = aiMove;
    }

    // Utility methods
    public String getFromPosition() {
        return String.valueOf((char)('a' + fromCol)) + (8 - fromRow);
    }

    public String getToPosition() {
        return String.valueOf((char)('a' + toCol)) + (8 - toRow);
    }

    public String getMoveNotation() {
        return getFromPosition() + "-" + getToPosition();
    }

    @Override
    public String toString() {
        return pieceColor.getDisplayName() + " " + pieceType.name() + 
               " from " + getFromPosition() + " to " + getToPosition();
    }
}

