package com.css.challenge.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum Temperature {
    @JsonProperty("hot")
    HOT("hot"),
    @JsonProperty("cold")
    COLD("cold"),
    @JsonProperty("room")
    ROOM("room");

    private final String value;

    Temperature(String value) {
        this.value = value;
    }
}
