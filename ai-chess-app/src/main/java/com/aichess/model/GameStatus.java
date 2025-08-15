package com.aichess.model;

public enum GameStatus {
    WAITING_FOR_PLAYER("Waiting for player to join"),
    IN_PROGRESS("Game in progress"),
    WHITE_WINS("White wins"),
    BLACK_WINS("Black wins"),
    DRAW("Draw"),
    STALEMATE("Stalemate"),
    CHECKMATE("Checkmate"),
    ABANDONED("Game abandoned"),
    PAUSED("Game paused");

    private final String description;

    GameStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean isGameOver() {
        return this == WHITE_WINS || this == BLACK_WINS || 
               this == DRAW || this == STALEMATE || 
               this == CHECKMATE || this == ABANDONED;
    }
}

