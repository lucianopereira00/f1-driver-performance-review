package com.f1dpr.service;

import com.f1dpr.client.ApiClient;
import com.f1dpr.dto.*;
import com.f1dpr.dto.ApiDriverResponseDTO.DriverDTO;
import com.f1dpr.dto.ApiResultsResponseDTO.ResultDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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

    public List<ApiRaceResponseDTO.RaceDTO> buscarCorridas(int ano){   //o método recebe o ano, consulta a API e extrai da resposta apenas a lista de corridas
        var resposta = apiClient.buscarCorridas(ano);
        return resposta.mrData()// entra no bloco principal
                .raceTable() // entra na tabela de corridas
                .races(); // pega a lista de corridas
    }
    public List<ApiWinnersResponseDTO.RaceDTO> buscarVencedores(int ano) {
        var resposta = apiClient.buscarVencedores(ano);
        return resposta.mrData().raceTable().races();
    }

    public List<ComparacaoDupla> compararCompanheiros(int ano) {
        var resposta = apiClient.buscarResultados(ano);
        if (resposta == null || resposta.mrData() == null || resposta.mrData().raceTable() == null
                || resposta.mrData().raceTable().races() == null) {
            return List.of();
        }

        Map<String, Acumulo> porPiloto = new LinkedHashMap<>();
        Map<String, Integer> juntos = new HashMap<>();
        Map<String, Integer> naFrente = new HashMap<>();

        for (var corrida : resposta.mrData().raceTable().races()) {
            if (corrida.results() == null) {
                continue;
            }
            Map<String, List<ResultDTO>> porEquipe = new LinkedHashMap<>();
            for (var resultado : corrida.results()) {
                if (resultado.constructor() == null || resultado.constructor().name() == null
                        || resultado.driver() == null) {
                    continue;
                }
                String construtor = resultado.constructor().name();
                porEquipe.computeIfAbsent(construtor, chave -> new ArrayList<>()).add(resultado);

                String driverId = idDoPiloto(resultado);
                var acumulo = porPiloto.computeIfAbsent(chavePiloto(construtor, driverId), chave -> new Acumulo(
                        construtor,
                        driverId,
                        resultado.driver().givenName() + " " + resultado.driver().familyName()
                ));
                acumulo.pontos += pontosDe(resultado.points());
                Integer posicao = posicaoDeChegada(resultado.positionText());
                if (posicao != null) {
                    acumulo.chegadas++;
                    acumulo.somaPosicoes += posicao;
                    if (posicao == 1) {
                        acumulo.vitorias++;
                    }
                    if (posicao <= 3) {
                        acumulo.podios++;
                    }
                }
            }

            for (var entrada : porEquipe.entrySet()) {
                var pilotos = entrada.getValue();
                for (int i = 0; i < pilotos.size(); i++) {
                    for (int j = i + 1; j < pilotos.size(); j++) {
                        registrarConfronto(entrada.getKey(), pilotos.get(i), pilotos.get(j), juntos, naFrente);
                    }
                }
            }
        }

        Map<String, List<Acumulo>> porEquipe = new LinkedHashMap<>();
        for (var acumulo : porPiloto.values()) {
            porEquipe.computeIfAbsent(acumulo.construtor, chave -> new ArrayList<>()).add(acumulo);
        }

        List<ComparacaoDupla> duplas = new ArrayList<>();
        for (var pilotos : porEquipe.values()) {
            pilotos.sort(Comparator.comparingDouble((Acumulo piloto) -> piloto.pontos).reversed()
                    .thenComparing(piloto -> piloto.nome));
            for (int i = 0; i < pilotos.size(); i++) {
                for (int j = i + 1; j < pilotos.size(); j++) {
                    var primeiro = pilotos.get(i);
                    var segundo = pilotos.get(j);
                    int corridasJuntos = juntos.getOrDefault(
                            chaveDupla(primeiro.construtor, primeiro.driverId, segundo.driverId), 0);
                    if (corridasJuntos == 0) {
                        continue;
                    }
                    duplas.add(new ComparacaoDupla(
                            primeiro.construtor,
                            primeiro.paraResumo(),
                            segundo.paraResumo(),
                            corridasJuntos,
                            naFrente.getOrDefault(chaveOrdem(primeiro.construtor, primeiro.driverId, segundo.driverId), 0),
                            naFrente.getOrDefault(chaveOrdem(primeiro.construtor, segundo.driverId, primeiro.driverId), 0)
                    ));
                }
            }
        }

        duplas.sort(Comparator.comparingDouble((ComparacaoDupla dupla) ->
                        dupla.primeiro().pontos() + dupla.segundo().pontos()).reversed()
                .thenComparing(ComparacaoDupla::construtor));
        return duplas;
    }

    private static void registrarConfronto(String construtor, ResultDTO a, ResultDTO b,
                                            Map<String, Integer> juntos, Map<String, Integer> naFrente) {
        String idA = idDoPiloto(a);
        String idB = idDoPiloto(b);
        if (idA.equals(idB)) {
            return;
        }
        String chaveJuntos = chaveDupla(construtor, idA, idB);
        juntos.merge(chaveJuntos, 1, Integer::sum);

        Integer posicaoA = posicaoDeChegada(a.positionText());
        Integer posicaoB = posicaoDeChegada(b.positionText());
        if (posicaoA != null && (posicaoB == null || posicaoA < posicaoB)) {
            naFrente.merge(chaveOrdem(construtor, idA, idB), 1, Integer::sum);
        } else if (posicaoB != null && (posicaoA == null || posicaoB < posicaoA)) {
            naFrente.merge(chaveOrdem(construtor, idB, idA), 1, Integer::sum);
        }
    }

    private static String idDoPiloto(ResultDTO resultado) {
        if (resultado.driver().driverId() != null && !resultado.driver().driverId().isBlank()) {
            return resultado.driver().driverId();
        }
        return resultado.driver().givenName() + " " + resultado.driver().familyName();
    }

    private static String chavePiloto(String construtor, String driverId) {
        return construtor + "|" + driverId;
    }

    private static String chaveDupla(String construtor, String idA, String idB) {
        if (idA.compareTo(idB) <= 0) {
            return construtor + "|" + idA + "|" + idB;
        }
        return construtor + "|" + idB + "|" + idA;
    }

    private static String chaveOrdem(String construtor, String naFrente, String atras) {
        return construtor + "|" + naFrente + ">" + atras;
    }

    private static Integer posicaoDeChegada(String positionText) {
        if (positionText == null || !positionText.chars().allMatch(Character::isDigit)) {
            return null;
        }
        return Integer.parseInt(positionText);
    }

    private static double pontosDe(String points) {
        if (points == null || points.isBlank()) {
            return 0;
        }
        return Double.parseDouble(points);
    }

    private static final class Acumulo {
        private final String construtor;
        private final String driverId;
        private final String nome;
        private double pontos;
        private int vitorias;
        private int podios;
        private int chegadas;
        private int somaPosicoes;

        private Acumulo(String construtor, String driverId, String nome) {
            this.construtor = construtor;
            this.driverId = driverId;
            this.nome = nome;
        }

        private PilotoDupla paraResumo() {
            return new PilotoDupla(nome, pontos, vitorias, podios, chegadas, somaPosicoes);
        }
    }

    public record ComparacaoDupla(
            String construtor,
            PilotoDupla primeiro,
            PilotoDupla segundo,
            int corridasJuntos,
            int primeiroNaFrente,
            int segundoNaFrente
    ) {}

    public record PilotoDupla(
            String nome,
            double pontos,
            int vitorias,
            int podios,
            int chegadas,
            int somaPosicoes
    ) {
        public String mediaChegada() {
            if (chegadas == 0) {
                return "-";
            }
            return String.format(Locale.forLanguageTag("pt-BR"), "%.1f", somaPosicoes / (double) chegadas);
        }
    }
}