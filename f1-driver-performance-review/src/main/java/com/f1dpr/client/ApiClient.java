package com.f1dpr.client;


import com.f1dpr.dto.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;


@Component
public class ApiClient {

    private final RestClient restClient;

    public ApiClient() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.jolpi.ca/ergast/f1")
                .defaultHeader("Accept", "application/json")
                .build();
    }

    public ApiDriverResponseDTO buscarPilotosPorTemporada(int ano) {
        return restClient.get()
                .uri("/{ano}/drivers/", ano)
                .retrieve()
                .body(ApiDriverResponseDTO.class);
    }

    public ApiStandingsResponseDTO buscarClassificacao(int ano) {
        return restClient.get()
                .uri("/{ano}/driverStandings.json", ano)
                .retrieve()
                .body(ApiStandingsResponseDTO.class);
    }
    public ApiConstructorStandingsResponseDTO buscarClassificacaoConstrutores(int ano) {
        return restClient.get()
                .uri("/{ano}/constructorStandings.json", ano)
                .retrieve()
                .body(ApiConstructorStandingsResponseDTO.class);
    }

    public ApiRaceResponseDTO buscarCorridas(int ano) {
        return restClient.get()
                .uri("/{ano}/races.json", ano)
                .retrieve()
                .body(ApiRaceResponseDTO.class);
    }

    public ApiWinnersResponseDTO buscarVencedores (int ano){
        return restClient.get()
                .uri("/{ano}/results/1.json", ano)
                .retrieve()
                .body(ApiWinnersResponseDTO.class);
    }
}