package com.tennistracker.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

public class Match {

private final String id;
private final String opponent;
private final String score;
private final LocalDate date;

// @JsonCreator lets Jackson deserialize into an immutable object without exposing setters.
@JsonCreator
public Match(
        @JsonProperty("id") String id,
        @JsonProperty("opponent") String opponent,
        @JsonProperty("score") String score,
        @JsonProperty("date") LocalDate date) {
    this.id = id;
    this.opponent = opponent;
    this.score = score;
    this.date = date;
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
}