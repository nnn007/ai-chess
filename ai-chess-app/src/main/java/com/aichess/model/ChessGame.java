package com.aichess.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "chess_games")
public class ChessGame {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String gameId;
    
    @Column(nullable = false)
    private String playerName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PieceColor playerColor;
    
    @Column(nullable = false)
    private String aiModel = "gpt-3.5-turbo";
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameStatus status = GameStatus.WAITING_FOR_PLAYER;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PieceColor currentTurn = PieceColor.WHITE;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column
    private LocalDateTime startedAt;
    
    @Column
    private LocalDateTime endedAt;
    
    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonManagedReference("game-pieces")
    private List<ChessPiece> pieces = new ArrayList<>();
    
    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("moveNumber ASC")
    @JsonManagedReference("game-moves")
    private List<ChessMove> moves = new ArrayList<>();
    
    @Column(nullable = false)
    private int moveCount = 0;
    
    @Column(nullable = false)
    private boolean isInCheck = false;
    
    @Column(length = 1000)
    private String boardState;

    // Default constructor
    public ChessGame() {
        this.createdAt = LocalDateTime.now();
    }

    // Constructor
    public ChessGame(String gameId, String playerName, PieceColor playerColor, String aiModel) {
        this.gameId = gameId;
        this.playerName = playerName;
        this.playerColor = playerColor;
        this.aiModel = aiModel;
        this.createdAt = LocalDateTime.now();
        this.status = GameStatus.WAITING_FOR_PLAYER;
        this.currentTurn = PieceColor.WHITE;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public List<ChessPiece> getPieces() {
        return pieces;
    }

    public void setPieces(List<ChessPiece> pieces) {
        this.pieces = pieces;
    }

    public List<ChessMove> getMoves() {
        return moves;
    }

    public void setMoves(List<ChessMove> moves) {
        this.moves = moves;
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

    // Utility methods
    public void addMove(ChessMove move) {
        move.setGame(this);
        this.moves.add(move);
        this.moveCount++;
    }

    public void addPiece(ChessPiece piece) {
        piece.setGame(this);
        this.pieces.add(piece);
    }

    public void switchTurn() {
        this.currentTurn = this.currentTurn.opposite();
    }

    public boolean isPlayerTurn() {
        return this.currentTurn == this.playerColor;
    }

    public boolean isAiTurn() {
        return this.currentTurn != this.playerColor;
    }

    public void startGame() {
        this.status = GameStatus.IN_PROGRESS;
        this.startedAt = LocalDateTime.now();
    }

    public void endGame(GameStatus endStatus) {
        this.status = endStatus;
        this.endedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "ChessGame{" +
                "gameId='" + gameId + '\'' +
                ", playerName='" + playerName + '\'' +
                ", playerColor=" + playerColor +
                ", status=" + status +
                ", currentTurn=" + currentTurn +
                '}';
    }
}

