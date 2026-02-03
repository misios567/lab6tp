package com.example.db;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Reprezentuje encję pojedynczej gry w bazie danych.
 * Klasa jest mapowana na tabelę "games" i przechowuje podstawowe informacje
 * o rozgrywce, takie jak czas rozpoczęcia oraz wynik końcowy.
 */
@Entity
@Table(name = "games")
public class GameEntity {

    /** Unikalny identyfikator gry (klucz główny generowany automatycznie). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Data i czas rozpoczęcia gry. */
    private LocalDateTime date;

    /**
     * Wynik gry.
     * Przechowuje informację o zwycięzcy (np. "BLACK_WINS") lub metodzie zakończenia.
     * Może być nullem, jeśli gra jest w toku.
     */
    private String result;

    /** Bezargumentowy konstruktor wymagany przez specyfikację JPA. */
    public GameEntity() { }

    /** Zwraca identyfikator gry. */
    public Long getId() {
        return id;
    }

    /** Ustawia datę gry. */
    public LocalDateTime getDate() {
        return date;
    }

    /** Ustawia datę gry. */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    /** Zwraca wynik gry. */
    public String getResult() {
        return result;
    }

    /** Ustawia wynik gry. */
    public void setResult(String result) {
        this.result = result;
    }
}