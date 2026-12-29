package com.f1dpr.client;


import com.f1dpr.dto.*;
import com.f1dpr.dto.ApiResultsResponseDTO.RaceDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;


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

    public ApiResultsResponseDTO buscarResultados(int ano) {
        int tamanhoPagina = 100;
        int offset = 0;
        ApiResultsResponseDTO primeira = buscarPaginaDeResultados(ano, tamanhoPagina, offset);
        if (primeira == null || primeira.mrData() == null || primeira.mrData().raceTable() == null
                || primeira.mrData().raceTable().races() == null) {
            return primeira;
        }

        List<RaceDTO> corridas = new ArrayList<>(primeira.mrData().raceTable().races());
        int total = numero(primeira.mrData().total());
        offset += contarResultados(primeira);
        while (offset < total) {
            ApiResultsResponseDTO pagina = buscarPaginaDeResultados(ano, tamanhoPagina, offset);
            int recebidos = contarResultados(pagina);
            if (recebidos == 0 || pagina.mrData().raceTable() == null || pagina.mrData().raceTable().races() == null) {
                break;
            }
            mesclarCorridas(corridas, pagina.mrData().raceTable().races());
            offset += recebidos;
        }

        return new ApiResultsResponseDTO(new ApiResultsResponseDTO.MRData(
                primeira.mrData().total(),
                new ApiResultsResponseDTO.RaceTable(primeira.mrData().raceTable().season(), corridas)
        ));
    }

    private ApiResultsResponseDTO buscarPaginaDeResultados(int ano, int limit, int offset) {
        return restClient.get()
                .uri(builder -> builder
                        .pathSegment(String.valueOf(ano), "results.json")
                        .queryParam("limit", limit)
                        .queryParam("offset", offset)
                        .build())
                .retrieve()
                .body(ApiResultsResponseDTO.class);
    }

    private static int contarResultados(ApiResultsResponseDTO pagina) {
        if (pagina == null || pagina.mrData() == null || pagina.mrData().raceTable() == null
                || pagina.mrData().raceTable().races() == null) {
            return 0;
        }
        int total = 0;
        for (var corrida : pagina.mrData().raceTable().races()) {
            if (corrida.results() != null) {
                total += corrida.results().size();
            }
        }
        return total;
    }

    private static void mesclarCorridas(List<RaceDTO> acumulado, List<RaceDTO> novas) {
        for (var corrida : novas) {
            int indice = -1;
            for (int i = 0; i < acumulado.size(); i++) {
                if (acumulado.get(i).round() != null && acumulado.get(i).round().equals(corrida.round())) {
                    indice = i;
                    break;
                }
            }
            if (indice < 0) {
                acumulado.add(corrida);
                continue;
            }
            var existente = acumulado.get(indice);
            var resultados = new ArrayList<>(existente.results() == null ? List.of() : existente.results());
            if (corrida.results() != null) {
                resultados.addAll(corrida.results());
            }
            acumulado.set(indice, new RaceDTO(existente.round(), existente.raceName(), resultados));
        }
    }

    private static int numero(String valor) {
        if (valor == null || valor.isBlank()) {
            return 0;
        }
        return Integer.parseInt(valor);
    }
}