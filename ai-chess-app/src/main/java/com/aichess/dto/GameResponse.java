package com.aichess.dto;

import com.aichess.model.*;
import java.time.LocalDateTime;
import java.util.List;

public class GameResponse {
    
    private String gameId;
    private String playerName;
    private PieceColor playerColor;
    private String aiModel;
    private GameStatus status;
    private PieceColor currentTurn;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private int moveCount;
    private boolean isInCheck;
    private String boardState;
    private List<ChessPiece> pieces;
    private List<ChessMove> recentMoves;
    
    // Default constructor
    public GameResponse() {}
    
    // Constructor from ChessGame entity
    public GameResponse(ChessGame game) {
        this.gameId = game.getGameId();
        this.playerName = game.getPlayerName();
        this.playerColor = game.getPlayerColor();
        this.aiModel = game.getAiModel();
        this.status = game.getStatus();
        this.currentTurn = game.getCurrentTurn();
        this.createdAt = game.getCreatedAt();
        this.startedAt = game.getStartedAt();
        this.endedAt = game.getEndedAt();
        this.moveCount = game.getMoveCount();
        this.isInCheck = game.isInCheck();
        this.boardState = game.getBoardState();
        this.pieces = game.getPieces();
        
        // Get last 10 moves
        List<ChessMove> allMoves = game.getMoves();
        int startIndex = Math.max(0, allMoves.size() - 10);
        this.recentMoves = allMoves.subList(startIndex, allMoves.size());
    }
    
    // Getters and Setters
    public String getGameId() {
        return gameId;
    }
    
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
    
    public PieceColor getPlayerColor() {
        return playerColor;
    }
    
    public void setPlayerColor(PieceColor playerColor) {
        this.playerColor = playerColor;
    }
    
    public String getAiModel() {
        return aiModel;
    }
    
    public void setAiModel(String aiModel) {
        this.aiModel = aiModel;
    }
    
    public GameStatus getStatus() {
        return status;
    }
    
    public void setStatus(GameStatus status) {
        this.status = status;
    }
    
    public PieceColor getCurrentTurn() {
        return currentTurn;
    }
    
    public void setCurrentTurn(PieceColor currentTurn) {
        this.currentTurn = currentTurn;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getStartedAt() {
        return startedAt;
    }
    
    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }
    
    public LocalDateTime getEndedAt() {
        return endedAt;
    }
    
    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }
    
    public int getMoveCount() {
        return moveCount;
    }
    
    public void setMoveCount(int moveCount) {
        this.moveCount = moveCount;
    }
    
    public boolean isInCheck() {
        return isInCheck;
    }
    
    public void setInCheck(boolean inCheck) {
        isInCheck = inCheck;
    }
    
    public String getBoardState() {
        return boardState;
    }
    
    public void setBoardState(String boardState) {
        this.boardState = boardState;
    }
    
    public List<ChessPiece> getPieces() {
        return pieces;
    }
    
    public void setPieces(List<ChessPiece> pieces) {
        this.pieces = pieces;
    }
    
    public List<ChessMove> getRecentMoves() {
        return recentMoves;
    }
    
    public void setRecentMoves(List<ChessMove> recentMoves) {
        this.recentMoves = recentMoves;
    }
    
    // Utility methods
    public boolean isPlayerTurn() {
        return currentTurn == playerColor;
    }
    
    public boolean isGameOver() {
        return status != null && status.isGameOver();
    }
}

