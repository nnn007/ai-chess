package com.aichess.service;

import com.aichess.ai.ChessAIService;
import com.aichess.chess.ChessBoard;
import com.aichess.chess.MoveValidator;
import com.aichess.dto.CreateGameRequest;
import com.aichess.dto.GameResponse;
import com.aichess.dto.MakeMoveRequest;
import com.aichess.model.*;
import com.aichess.repository.ChessGameRepository;
import com.aichess.repository.ChessMoveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChessGameService {
    
    @Autowired
    private ChessGameRepository gameRepository;
    
    @Autowired
    private ChessMoveRepository moveRepository;
    
    @Autowired
    private ChessAIService aiService;
    
    public GameResponse createGame(CreateGameRequest request) {
        String gameId = UUID.randomUUID().toString();
        
        ChessGame game = new ChessGame(
            gameId,
            request.getPlayerName(),
            request.getPlayerColor(),
            request.getAiModel()
        );
        
        // Initialize the chess board
        ChessBoard board = new ChessBoard();
        
        // Save all pieces to the game
        for (ChessPiece piece : board.getAllPieces()) {
            game.addPiece(piece);
        }
        
        // Set board state
        game.setBoardState(board.getBoardAsString());
        
        // Start the game
        game.startGame();
        
        // Save the game
        game = gameRepository.save(game);
        
        // If AI plays white, make the first move
        if (request.getPlayerColor() == PieceColor.BLACK) {
            try {
                makeAIMove(game);
            } catch (IOException e) {
                // Log error but don't fail game creation
                System.err.println("Failed to make AI opening move: " + e.getMessage());
            }
        }
        
        return new GameResponse(game);
    }
    
    public Optional<GameResponse> getGame(String gameId) {
        return gameRepository.findByGameId(gameId)
                .map(GameResponse::new);
    }
    
    public List<GameResponse> getPlayerGames(String playerName) {
        return gameRepository.findByPlayerNameOrderByCreatedAtDesc(playerName)
                .stream()
                .map(GameResponse::new)
                .collect(Collectors.toList());
    }
    
    public GameResponse makeMove(String gameId, MakeMoveRequest request) throws Exception {
        ChessGame game = gameRepository.findByGameId(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        
        if (game.getStatus().isGameOver()) {
            throw new IllegalStateException("Game is already over");
        }
        
        if (!game.isPlayerTurn()) {
            throw new IllegalStateException("It's not your turn");
        }
        
        // Create chess board from current game state
        ChessBoard board = new ChessBoard(game.getPieces());
        
        // Get the piece being moved
        ChessPiece piece = board.getPiece(request.getFromRow(), request.getFromCol());
        if (piece == null) {
            throw new IllegalArgumentException("No piece at the specified position");
        }
        
        if (piece.getColor() != game.getPlayerColor()) {
            throw new IllegalArgumentException("You can only move your own pieces");
        }
        
        // Create the move
        ChessMove move = new ChessMove(
            request.getFromRow(), request.getFromCol(),
            request.getToRow(), request.getToCol(),
            piece.getType(), piece.getColor(),
            game.getMoveCount() + 1
        );
        
        // Validate the move
        if (!MoveValidator.isValidMove(board, move)) {
            throw new IllegalArgumentException("Invalid move");
        }
        
        // Make the move
        board.makeMove(move);
        
        // Update game state
        updateGameFromBoard(game, board);
        game.addMove(move);
        game.switchTurn();
        
        // Check for game end conditions
        checkGameEndConditions(game, board);
        
        // Save the game
        game = gameRepository.save(game);
        
        // If game is still in progress and it's AI's turn, make AI move
        if (game.getStatus() == GameStatus.IN_PROGRESS && game.isAiTurn()) {
            try {
                makeAIMove(game);
            } catch (IOException e) {
                // Log error but don't fail the player's move
                System.err.println("Failed to make AI move: " + e.getMessage());
            }
        }
        
        return new GameResponse(game);
    }
    
    private void makeAIMove(ChessGame game) throws IOException {
        ChessBoard board = new ChessBoard(game.getPieces());
        List<ChessMove> moveHistory = moveRepository.findByGameOrderByMoveNumberAsc(game);
        
        ChessMove aiMove = aiService.generateMove(
            board, 
            game.getPlayerColor().opposite(), 
            game.getAiModel(), 
            moveHistory
        );
        
        if (aiMove != null && MoveValidator.isValidMove(board, aiMove)) {
            // Make the AI move
            aiMove.setMoveNumber(game.getMoveCount() + 1);
            aiMove.setAiMove(true);
            
            board.makeMove(aiMove);
            
            // Update game state
            updateGameFromBoard(game, board);
            game.addMove(aiMove);
            game.switchTurn();
            
            // Check for game end conditions
            checkGameEndConditions(game, board);
            
            // Save the game
            gameRepository.save(game);
        }
    }
    
    private void updateGameFromBoard(ChessGame game, ChessBoard board) {
        // Update piece positions
        for (ChessPiece gamePiece : game.getPieces()) {
            ChessPiece boardPiece = board.getPiece(gamePiece.getRow(), gamePiece.getCol());
            if (boardPiece == null) {
                // Piece was captured, remove from game
                game.getPieces().remove(gamePiece);
            }
        }
        
        // Update board state
        game.setBoardState(board.getBoardAsString());
        
        // Check if current player is in check
        game.setInCheck(MoveValidator.isInCheck(board, game.getCurrentTurn()));
    }
    
    private void checkGameEndConditions(ChessGame game, ChessBoard board) {
        PieceColor currentPlayer = game.getCurrentTurn();
        
        if (MoveValidator.isCheckmate(board, currentPlayer)) {
            if (currentPlayer == PieceColor.WHITE) {
                game.endGame(GameStatus.BLACK_WINS);
            } else {
                game.endGame(GameStatus.WHITE_WINS);
            }
        } else if (MoveValidator.isStalemate(board, currentPlayer)) {
            game.endGame(GameStatus.STALEMATE);
        }
        // TODO: Add other end conditions like insufficient material, 50-move rule, etc.
    }
    
    public GameResponse resignGame(String gameId) {
        ChessGame game = gameRepository.findByGameId(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        
        if (game.getStatus().isGameOver()) {
            throw new IllegalStateException("Game is already over");
        }
        
        // Player resigns, AI wins
        if (game.getPlayerColor() == PieceColor.WHITE) {
            game.endGame(GameStatus.BLACK_WINS);
        } else {
            game.endGame(GameStatus.WHITE_WINS);
        }
        
        game = gameRepository.save(game);
        return new GameResponse(game);
    }
    
    public List<GameResponse> getActiveGames() {
        return gameRepository.findByStatusOrderByCreatedAtDesc(GameStatus.IN_PROGRESS)
                .stream()
                .map(GameResponse::new)
                .collect(Collectors.toList());
    }
}

