package com.f1dpr.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiWinnersResponseDTO(
        @JsonProperty("MRData") MRData mrData
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MRData(
            @JsonProperty("RaceTable") RaceTable raceTable
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RaceTable(
            String season,
            @JsonProperty("Races") List<RaceDTO> races
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RaceDTO(
            String round,
            String raceName,
            String date,
            @JsonProperty("Results") List<ResultDTO> results
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ResultDTO(
            String position,
            @JsonProperty("Driver") DriverDTO driver,
            @JsonProperty("Constructor") ConstructorDTO constructor
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DriverDTO(
            String givenName,
            String familyName
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ConstructorDTO(
            String name
    ) {}

}