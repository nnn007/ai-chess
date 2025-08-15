package com.aichess.controller;

import com.aichess.dto.CreateGameRequest;
import com.aichess.dto.GameResponse;
import com.aichess.dto.MakeMoveRequest;
import com.aichess.service.ChessGameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chess")
@CrossOrigin(origins = "*")
public class ChessGameController {
    
    @Autowired
    private ChessGameService gameService;
    
    @PostMapping("/games")
    public ResponseEntity<GameResponse> createGame(@Valid @RequestBody CreateGameRequest request) {
        try {
            GameResponse game = gameService.createGame(request);
            return ResponseEntity.ok(game);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @GetMapping("/games/{gameId}")
    public ResponseEntity<GameResponse> getGame(@PathVariable String gameId) {
        return gameService.getGame(gameId)
                .map(game -> ResponseEntity.ok(game))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/games")
    public ResponseEntity<List<GameResponse>> getPlayerGames(@RequestParam String playerName) {
        List<GameResponse> games = gameService.getPlayerGames(playerName);
        return ResponseEntity.ok(games);
    }
    
    @GetMapping("/games/active")
    public ResponseEntity<List<GameResponse>> getActiveGames() {
        List<GameResponse> games = gameService.getActiveGames();
        return ResponseEntity.ok(games);
    }
    
    @PostMapping("/games/{gameId}/moves")
    public ResponseEntity<?> makeMove(@PathVariable String gameId, 
                                     @Valid @RequestBody MakeMoveRequest request) {
        try {
            GameResponse game = gameService.makeMove(gameId, request);
            return ResponseEntity.ok(game);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An unexpected error occurred"));
        }
    }
    
    @PostMapping("/games/{gameId}/resign")
    public ResponseEntity<?> resignGame(@PathVariable String gameId) {
        try {
            GameResponse game = gameService.resignGame(gameId);
            return ResponseEntity.ok(game);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An unexpected error occurred"));
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "AI Chess Application"
        ));
    }
}

