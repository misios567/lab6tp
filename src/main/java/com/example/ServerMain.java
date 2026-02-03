package com.example;

import com.example.db.GameEntity;
import com.example.db.MoveEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;

/**
 * Główna klasa serwera gry Go.
 * Odpowiada za uruchomienie gniazda serwerowego ({@link ServerSocket}),
 * oczekiwanie na połączenia od dwóch klientów i zainicjowanie sesji gry.
 */

@SpringBootApplication
public class ServerMain implements CommandLineRunner {

    /** Domyślny numer portu, na którym serwer nasłuchuje połączeń. */
    private static final int PORT = 12345;

    @Autowired
    private GameService gameService;

    /**
     * Punkt wejścia aplikacji serwerowej.
     * Metoda wykonuje następujące kroki:
     * Otwiera gniazdo serwerowe na porcie 12345.
     * Wstrzymuje wykonanie (blokuje wątek) do momentu połączenia się pierwszego gracza.
     * Ponownie blokuje wątek do momentu połączenia się drugiego gracza.
     * Tworzy obiekt {@link GameSession}, który przejmuje dalszą obsługę logiki gry.
     *
     * @param args Argumenty linii komend (nieużywane).
     */

    public static void main(String[] args) {
        SpringApplication.run(ServerMain.class, args);
    }

    /**
     * Główna metoda uruchomieniowa (implementacja {@link CommandLineRunner}).
     * Obsługuje interfejs konsolowy wyboru trybu gry (PvP, PvE, Replay)
     * oraz zarządza nawiązywaniem połączeń sieciowych w zależności od wybranego trybu.
     *
     * @param args Argumenty wiersza poleceń.
     * @throws Exception W przypadku błędów wejścia/wyjścia lub problemów z gniazdem sieciowym.
     */

    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Select Mode:");
        System.out.println("1. PvP Server (New Games)");
        System.out.println("2. PvE Server (New Games)");
        System.out.println("3. Replay Server (Watch a Game)");

        int mode = 0;
        try {
            mode = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Invalid input. Defaulting to PvP.");
            mode = 1;
        }

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);
            Long gameId;

            switch (mode) {
                case 1:
                    System.out.println("Waiting for PvP players...");
                    while (true) {
                        Socket p1 = serverSocket.accept();
                        System.out.println("Player 1 connected: " + p1.getInetAddress());

                        Socket p2 = serverSocket.accept();
                        System.out.println("Player 2 connected: " + p2.getInetAddress());

                        GameEntity newGame = gameService.createNewGame();
                        gameId = newGame.getId();
                        System.out.println("Created new game in DB with ID: " + gameId);

                        GameSession session = new GameSession(p1, p2, gameService, gameId);
                        session.start();
                        break;
                    }
                case 2:
                    Socket p1 = serverSocket.accept();
                    GameEntity newGame = gameService.createNewGame();
                    gameId = newGame.getId();
                    GameSession session = new GameSession(p1, gameService, gameId);
                    session.start();
                    break;
                case 3:
                    System.out.println("\n--- AVAILABLE GAMES ---");
                    List<GameEntity> allGames = gameService.getAllGames();

                    if (allGames.isEmpty()) {
                        System.out.println("No games found in database.");
                        return;
                    }

                    System.out.printf("%-5s | %-20s | %-15s%n", "ID", "Date", "Result");
                    System.out.println("------------------------------------------------");
                    for (GameEntity g : allGames) {
                        System.out.printf("%-5d | %-20s | %-15s%n",
                                g.getId(),
                                g.getDate().toString().substring(0, 16).replace("T", " "),
                                g.getResult());
                    }
                    System.out.println("------------------------------------------------");
                    System.out.print("Enter Game ID to replay: ");
                    gameId = scanner.nextLong();

                    List<MoveEntity> moves = gameService.getMovesForGame(gameId);


                    if (moves.isEmpty()) {
                        System.out.println("No moves found for Game ID: " + gameId);
                        return;
                    }

                    System.out.println("Loaded " + moves.size() + " moves. Waiting for viewer...");

                    Socket viewerSocket = serverSocket.accept();
                    System.out.println("Viewer connected!");

                    ReplaySession replay = new ReplaySession(viewerSocket, moves);
                    replay.start();
                    break;
                default:
                    System.out.println("Niepoprawna opcja");
            }
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}