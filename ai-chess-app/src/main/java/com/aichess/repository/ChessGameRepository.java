package com.aichess.repository;

import com.aichess.model.ChessGame;
import com.aichess.model.GameStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChessGameRepository extends JpaRepository<ChessGame, Long> {
    
    Optional<ChessGame> findByGameId(String gameId);
    
    List<ChessGame> findByPlayerNameOrderByCreatedAtDesc(String playerName);
    
    List<ChessGame> findByStatusOrderByCreatedAtDesc(GameStatus status);
    
    @Query("SELECT g FROM ChessGame g WHERE g.status = :status AND g.createdAt > :since")
    List<ChessGame> findActiveGamesSince(@Param("status") GameStatus status, 
                                       @Param("since") LocalDateTime since);
    
    @Query("SELECT g FROM ChessGame g WHERE g.playerName = :playerName AND g.status IN :statuses")
    List<ChessGame> findByPlayerNameAndStatusIn(@Param("playerName") String playerName, 
                                               @Param("statuses") List<GameStatus> statuses);
    
    long countByStatus(GameStatus status);
    
    @Query("SELECT COUNT(g) FROM ChessGame g WHERE g.createdAt > :since")
    long countGamesSince(@Param("since") LocalDateTime since);
}

