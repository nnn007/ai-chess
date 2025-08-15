package com.aichess.repository;

import com.aichess.model.ChessMove;
import com.aichess.model.ChessGame;
import com.aichess.model.PieceColor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChessMoveRepository extends JpaRepository<ChessMove, Long> {
    
    List<ChessMove> findByGameOrderByMoveNumberAsc(ChessGame game);
    
    List<ChessMove> findByGameAndPieceColorOrderByMoveNumberAsc(ChessGame game, PieceColor pieceColor);
    
    @Query("SELECT m FROM ChessMove m WHERE m.game = :game ORDER BY m.moveNumber DESC")
    List<ChessMove> findByGameOrderByMoveNumberDesc(@Param("game") ChessGame game);
    
    @Query("SELECT m FROM ChessMove m WHERE m.game = :game AND m.moveNumber = " +
           "(SELECT MAX(m2.moveNumber) FROM ChessMove m2 WHERE m2.game = :game)")
    ChessMove findLastMoveByGame(@Param("game") ChessGame game);
    
    long countByGame(ChessGame game);
    
    long countByGameAndPieceColor(ChessGame game, PieceColor pieceColor);
    
    @Query("SELECT m FROM ChessMove m WHERE m.game = :game AND m.isAiMove = :isAiMove ORDER BY m.moveNumber ASC")
    List<ChessMove> findByGameAndIsAiMoveOrderByMoveNumberAsc(@Param("game") ChessGame game, 
                                                             @Param("isAiMove") boolean isAiMove);
}

