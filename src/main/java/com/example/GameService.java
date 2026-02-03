package com.example;

import com.example.db.GameEntity;
import com.example.db.GameRepository;
import com.example.db.MoveEntity;
import com.example.db.MoveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

import java.time.LocalDateTime;

@Service
public class GameService {

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private MoveRepository moveRepository;

    /**
     * Tworzy nowy wpis gry w tabeli 'games'.
     */
    public GameEntity createNewGame() {
        GameEntity game = new GameEntity();
        game.setDate(LocalDateTime.now());
        game.setResult("IN_PROGRESS");
        return gameRepository.save(game);
    }

    /**
     * Zapisuje pojedynczy ruch do tabeli 'moves'.
     */
    public void saveMove(Long gameId, int moveNo, int x, int y, String color, boolean pass, boolean resign) {
        GameEntity game = gameRepository.getReferenceById(gameId);

        MoveEntity move = new MoveEntity(moveNo, x, y, color, pass, resign, game);
        moveRepository.save(move);
    }

    /**
     * Aktualizuje wynik gry w tabeli 'games' po jej zakończeniu.
     */
    public void finishGame(Long gameId, String result) {
        gameRepository.findById(gameId).ifPresent(g -> {
            g.setResult(result);
            gameRepository.save(g);
        });
    }

    public List<MoveEntity> getMovesForGame(Long gameId) {
        return moveRepository.findAllByGame_IdOrderByMoveNumberAsc(gameId);
    }

    public List<GameEntity> getAllGames() {
        return gameRepository.findAll();
    }
}