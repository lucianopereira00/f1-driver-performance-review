package com.f1dpr.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.nio.file.FileStore;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiStandingsResponseDTO(@JsonProperty("MRData") MRData mrData) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MRData(@JsonProperty("StandingsTable") StandingsTable standingsTable) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StandingsTable(@JsonProperty("StandingsLists") List<StandingsList> standingsLists) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StandingsList(@JsonProperty("DriverStandings") List<DriverStanding> driverStandings) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DriverStanding(
            String position,
            String points,
            String wins,
            @JsonProperty("Driver") DriverInfo driver,
            @JsonProperty("Constructors") List<ConstructorInfo> constructors) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DriverInfo(String givenName, String familyName) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ConstructorInfo(String name) {}
}