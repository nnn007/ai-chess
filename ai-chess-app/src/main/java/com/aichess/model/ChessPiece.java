package com.aichess.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import javax.persistence.*;

@Entity
@Table(name = "chess_pieces")
public class ChessPiece {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PieceType type;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PieceColor color;
    
    @Column(name = "piece_row", nullable = false)
    private int row;
    
    @Column(name = "piece_col", nullable = false)
    private int col;
    
    @Column(nullable = false)
    private boolean hasMoved = false;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id")
    @JsonBackReference("game-pieces")
    private ChessGame game;

    // Default constructor
    public ChessPiece() {}

    // Constructor
    public ChessPiece(PieceType type, PieceColor color, int row, int col) {
        this.type = type;
        this.color = color;
        this.row = row;
        this.col = col;
        this.hasMoved = false;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PieceType getType() {
        return type;
    }

    public void setType(PieceType type) {
        this.type = type;
    }

    public PieceColor getColor() {
        return color;
    }

    public void setColor(PieceColor color) {
        this.color = color;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public boolean isHasMoved() {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    public ChessGame getGame() {
        return game;
    }

    public void setGame(ChessGame game) {
        this.game = game;
    }

    // Utility methods
    public String getPosition() {
        return String.valueOf((char)('a' + col)) + (8 - row);
    }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    @Override
    public String toString() {
        return color.getDisplayName() + " " + type.name() + " at " + getPosition();
    }
}

