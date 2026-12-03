package com.f1dpr.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiRaceResponseDTO(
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
            @JsonProperty("Circuit") CircuitDTO circuit
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CircuitDTO(
            String circuitName
    ) {}
}
