package com.aichess.dto;

import com.aichess.model.PieceColor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class CreateGameRequest {
    
    @NotBlank(message = "Player name is required")
    private String playerName;
    
    @NotNull(message = "Player color is required")
    private PieceColor playerColor;
    
    private String aiModel = "system";
    
    // Default constructor
    public CreateGameRequest() {}
    
    // Constructor
    public CreateGameRequest(String playerName, PieceColor playerColor, String aiModel) {
        this.playerName = playerName;
        this.playerColor = playerColor;
        this.aiModel = aiModel;
    }
    
    // Getters and Setters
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
}

