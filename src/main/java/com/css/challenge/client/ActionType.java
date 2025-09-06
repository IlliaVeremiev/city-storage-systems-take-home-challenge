package com.css.challenge.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ActionType {
    @JsonProperty("place")
    PLACE,
    @JsonProperty("move")
    MOVE,
    @JsonProperty("pickup")
    PICKUP,
    @JsonProperty("discard")
    DISCARD
}
