package com.f1dpr.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiConstructorStandingsResponseDTO(@JsonProperty("MRData") MRData mrData) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MRData(@JsonProperty("StandingsTable") StandingsTable standingsTable) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StandingsTable(@JsonProperty("StandingsLists") List<StandingsList> standingsLists) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StandingsList(
            @JsonProperty("ConstructorStandings") List<ConstructorStanding> constructorStandings) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ConstructorStanding(
            @JsonProperty("position") String position,
            @JsonProperty("points") String points,
            @JsonProperty("wins") String wins,
            @JsonProperty("Constructor") Constructor constructor) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Constructor(
            @JsonProperty("constructorId") String constructorId,
            @JsonProperty("name") String name) {}
}