package com.aichess.model;

public enum PieceColor {
    WHITE("white"),
    BLACK("black");

    private final String displayName;

    PieceColor(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public PieceColor opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}

