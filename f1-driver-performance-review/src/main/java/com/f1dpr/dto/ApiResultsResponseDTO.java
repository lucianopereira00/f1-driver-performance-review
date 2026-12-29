package com.f1dpr.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiResultsResponseDTO(
        @JsonProperty("MRData") MRData mrData
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MRData(
            String total,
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
            @JsonProperty("Results") List<ResultDTO> results
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ResultDTO(
            String position,
            String positionText,
            String points,
            @JsonProperty("Driver") DriverDTO driver,
            @JsonProperty("Constructor") ConstructorDTO constructor
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DriverDTO(
            String driverId,
            String givenName,
            String familyName
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ConstructorDTO(
            String name
    ) {}
}