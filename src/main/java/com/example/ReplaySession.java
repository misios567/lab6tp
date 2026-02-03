package com.example;

import com.example.db.MoveEntity;
import java.net.Socket;
import java.util.*;

public class ReplaySession {

    private Board board = new Board(19);
    private final ClientHandler viewer;
    private final List<MoveEntity> moves;

    private int nextMoveIndex = 0;

    public ReplaySession(Socket socket, List<MoveEntity> moves) throws Exception {
        this.moves = moves;
        this.viewer = new ClientHandler(socket, Stone.BLACK, null);
        this.viewer.setReplaySession(this);
    }

    public void start() {
        viewer.start();
        sendCurrentBoard("REPLAY MODE. Use Left/Right arrows.");
    }

    /**
     * Obsługuje strzałki od klienta.
     */
    public synchronized void handleNavigation(Move move) {
        if (move.isNext) {
            stepForward();
        } else if (move.isPrev) {
            stepBackward();
        }
    }

    private void stepForward() {
        if (nextMoveIndex >= moves.size()) return;

        MoveEntity m = moves.get(nextMoveIndex);
        applySingleMove(m);
        nextMoveIndex++;

        sendCurrentBoard("Move " + nextMoveIndex + "/" + moves.size());
    }

    private void stepBackward() {
        if (nextMoveIndex <= 0) return;

        nextMoveIndex--;

        board = new Board(19);
        for (int i = 0; i < nextMoveIndex; i++) {
            applySingleMove(moves.get(i));
        }

        sendCurrentBoard("Move " + nextMoveIndex + "/" + moves.size());
    }

    private void applySingleMove(MoveEntity m) {
        if (m.isPass() || m.isResign()) return;

        Stone s = m.getColor().equals("BLACK") ? Stone.BLACK : Stone.WHITE;
        int x = m.getX();
        int y = m.getY();

        if (board.inBounds(x, y)) {
            board.set(x, y, s);

            for (int[] n : getNeighbors(x, y)) {
                int nx = n[0], ny = n[1];
                if (board.inBounds(nx, ny) && board.get(nx, ny) == s.opposite()) {
                    Set<Point> chain = collectChain(nx, ny, s.opposite());
                    if (!hasLiberty(chain)) {
                        removeChain(chain);
                    }
                }
            }
        }
    }

    private void sendCurrentBoard(String msg) {
        viewer.sendState(new GameState(board.toString(), msg, true));
    }

    private Set<Point> collectChain(int x, int y, Stone color) {
        Set<Point> chain = new HashSet<>();
        Queue<Point> q = new LinkedList<>();
        Point start = new Point(x, y);
        chain.add(start);
        q.add(start);
        while (!q.isEmpty()) {
            Point p = q.poll();
            for (int[] n : getNeighbors(p.x, p.y)) {
                int nx = n[0], ny = n[1];
                if (board.inBounds(nx, ny) && board.get(nx, ny) == color) {
                    Point np = new Point(nx, ny);
                    if (!chain.contains(np)) {
                        chain.add(np); q.add(np);
                    }
                }
            }
        }
        return chain;
    }
    private boolean hasLiberty(Set<Point> chain) {
        for (Point p : chain) {
            for (int[] n : getNeighbors(p.x, p.y)) {
                int nx = n[0], ny = n[1];
                if (board.inBounds(nx, ny) && board.get(nx, ny) == Stone.EMPTY) return true;
            }
        }
        return false;
    }
    private void removeChain(Set<Point> chain) {
        for (Point p : chain) board.set(p.x, p.y, Stone.EMPTY);
    }
    private List<int[]> getNeighbors(int x, int y) {
        List<int[]> list = new ArrayList<>();
        list.add(new int[]{x + 1, y});
        list.add(new int[]{x - 1, y});
        list.add(new int[]{x, y + 1});
        list.add(new int[]{x, y - 1});
        return list;
    }
}
