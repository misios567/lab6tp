package com.example.db;

import jakarta.persistence.*;

/**
 * Reprezentuje encję pojedynczego ruchu w bazie danych.
 * Klasa mapowana jest na tabelę "moves" i przechowuje szczegóły każdego posunięcia,
 * w tym współrzędne, numer ruchu oraz flagi specjalne (PASS/RESIGN).
 */
@Entity
@Table(name = "moves")
public class MoveEntity {

    /** Unikalny identyfikator ruchu. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Numer kolejnego ruchu w ramach danej gry. */
    private int moveNumber;

    /** Współrzędna pozioma (kolumna) na planszy. */
    private int x;

    /** Współrzędna pionowa (wiersz) na planszy. */
    private int y;

    /** Kolor kamienia/gracza wykonującego ruch ("BLACK" lub "WHITE"). */
    private String color;

    /** Flaga oznaczająca, czy gracz spasował w tym ruchu. */
    @Column(columnDefinition = "TINYINT(1)")
    private boolean isPass;

    /** Flaga oznaczająca, czy gracz poddał grę w tym ruchu. */
    @Column(columnDefinition = "TINYINT(1)")
    private boolean isResign;

    /** Gra, do której należy ten ruch (klucz obcy). */
    @ManyToOne
    @JoinColumn(name = "game_id")
    private GameEntity game;

    /**
     * Tworzy nowy obiekt ruchu z pełnym zestawem informacji.
     *
     * @param moveNumber Numer sekwencyjny ruchu.
     * @param x          Współrzędna X.
     * @param y          Współrzędna Y.
     * @param color      Kolor gracza.
     * @param isPass     Czy to był PASS.
     * @param isResign   Czy to było poddanie (RESIGN).
     * @param game       Encja gry, do której ruch jest przypisany.
     */
    public MoveEntity(int moveNumber, int x, int y, String color, boolean isPass, boolean isResign, GameEntity game) {
        this.moveNumber = moveNumber;
        this.x = x;
        this.y = y;
        this.color = color;
        this.isPass = isPass;
        this.isResign = isResign;
        this.game = game;
    }

    public MoveEntity() {}

    /** Zwraca informację, czy ruch był poddaniem partii. */
    public boolean isResign() { return isResign; }

    /** Zwraca informację, czy ruch był pasem. */
    public boolean isPass() { return isPass; }

    /** Zwraca współrzędną X ruchu. */
    public int getX() { return x; }

    /** Zwraca współrzędną Y ruchu. */
    public int getY() { return y; }

    /** Zwraca kolor gracza wykonującego ruch. */
    public String getColor() { return color; }
}