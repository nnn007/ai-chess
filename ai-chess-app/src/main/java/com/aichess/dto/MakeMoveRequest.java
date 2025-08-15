package com.aichess.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class MakeMoveRequest {
    
    @NotNull(message = "From row is required")
    @Min(value = 0, message = "From row must be between 0 and 7")
    @Max(value = 7, message = "From row must be between 0 and 7")
    private Integer fromRow;
    
    @NotNull(message = "From column is required")
    @Min(value = 0, message = "From column must be between 0 and 7")
    @Max(value = 7, message = "From column must be between 0 and 7")
    private Integer fromCol;
    
    @NotNull(message = "To row is required")
    @Min(value = 0, message = "To row must be between 0 and 7")
    @Max(value = 7, message = "To row must be between 0 and 7")
    private Integer toRow;
    
    @NotNull(message = "To column is required")
    @Min(value = 0, message = "To column must be between 0 and 7")
    @Max(value = 7, message = "To column must be between 0 and 7")
    private Integer toCol;
    
    // Default constructor
    public MakeMoveRequest() {}
    
    // Constructor
    public MakeMoveRequest(Integer fromRow, Integer fromCol, Integer toRow, Integer toCol) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
    }
    
    // Getters and Setters
    public Integer getFromRow() {
        return fromRow;
    }
    
    public void setFromRow(Integer fromRow) {
        this.fromRow = fromRow;
    }
    
    public Integer getFromCol() {
        return fromCol;
    }
    
    public void setFromCol(Integer fromCol) {
        this.fromCol = fromCol;
    }
    
    public Integer getToRow() {
        return toRow;
    }
    
    public void setToRow(Integer toRow) {
        this.toRow = toRow;
    }
    
    public Integer getToCol() {
        return toCol;
    }
    
    public void setToCol(Integer toCol) {
        this.toCol = toCol;
    }
}

