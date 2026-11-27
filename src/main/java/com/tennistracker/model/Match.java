package com.tennistracker.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

public class Match {

    private final String id;
    private final String opponent;
    private final String score;
    private final LocalDate date;
    private final String notes;

    // @JsonCreator lets Jackson deserialize into an immutable object without exposing setters.
    // Normalizing null notes to "" keeps older JSON records compatible without extra null checks.
    @JsonCreator
    public Match(
            @JsonProperty("id") String id,
            @JsonProperty("opponent") String opponent,
            @JsonProperty("score") String score,
            @JsonProperty("date") LocalDate date,
            @JsonProperty("notes") String notes) {
        this.id = id;
        this.opponent = opponent;
        this.score = score;
        this.date = date;
        this.notes = notes == null ? "" : notes.trim();
    }

    public String getId() {
        return id;
    }

    public String getOpponent() {
        return opponent;
    }

    public String getScore() {
        return score;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getNotes() {
        return notes;
    }
}
