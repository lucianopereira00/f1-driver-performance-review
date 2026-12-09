package com.f1dpr.service;

import com.f1dpr.client.ApiClient;
import com.f1dpr.dto.*;
import com.f1dpr.dto.ApiDriverResponseDTO.DriverDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DriverSyncService {

    private ApiClient apiClient = new ApiClient();

    public DriverSyncService() {
        this.apiClient = apiClient;
    }

    public List<DriverDTO> importarPilotos(int ano) {
        ApiDriverResponseDTO resposta = apiClient.buscarPilotosPorTemporada(ano);
        return resposta.mrData()
                .driverTable()
                .drivers();
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public List<ApiStandingsResponseDTO.DriverStanding> buscarClassificacao(int ano) {
        ApiStandingsResponseDTO resposta = apiClient.buscarClassificacao(ano);
        return resposta.mrData()
                .standingsTable()
                .standingsLists()
                .get(0)
                .driverStandings();
    }
    public List<ApiConstructorStandingsResponseDTO.ConstructorStanding> buscarClassificacaoConstrutores(int ano) {
        var resposta = apiClient.buscarClassificacaoConstrutores(ano);
        return resposta.mrData().standingsTable().standingsLists().get(0).constructorStandings();
    }

    public List<ApiRaceResponseDTO.RaceDTO> buscarCorridas(int ano) {
        var resposta = apiClient.buscarCorridas(ano);
        return resposta.mrData().raceTable().races();
    }
    public List<ApiWinnersResponseDTO.RaceDTO> buscarVencedores(int ano) {
        var resposta = apiClient.buscarVencedores(ano);
        return resposta.mrData().raceTable().races();
    }
}