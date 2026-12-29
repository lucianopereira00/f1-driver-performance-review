package com.f1dpr.ui;

import com.f1dpr.service.DriverSyncService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Scanner;

@Component
public class Menu implements CommandLineRunner {
    private final DriverSyncService driverSyncService;

    public Menu(DriverSyncService driverSyncService) {
        this.driverSyncService = driverSyncService;
    }

    @Override
    public void run(String... args)  {
        Scanner sc = new Scanner(System.in);
        int option;
        do {
            System.out.println("\n1 - Consultar o grid");
            System.out.println("2 - Ver classificação do campeonato");
            System.out.println("3 - Consultar campeonato de construtores");
            System.out.println("4 - Consultar corridas da temporada");
            System.out.println("5 - Consultar vencedores das corridas");
            System.out.println("6 - Consultar campeões");
            System.out.println("7 - Comparar companheiros de equipe");
            System.out.println("0 - Sair");
            option = sc.nextInt();

            switch (option) {
                case 1 -> listarGrid(sc);
                case 2 -> listarClassificacao(sc);
                case 3 -> listarClassificacaoConstrutores(sc);
                case 4 -> listarCorridasDaTemporada(sc);
                case 5 -> listarVencedores(sc);
                case 6 -> mostrarCampeao(sc);
                case 7 -> compararCompanheiros(sc);
                case 0 -> System.out.println("Saindo...");
                default -> System.out.println("Opção inválida");
            }
        }while (option != 0);
    }

    private void listarGrid(Scanner sc) {
        System.out.println("Digite o ano do grid que deseja consultar: "); //corrigir aqui
        int ano = sc.nextInt();

        var drivers = driverSyncService.importarPilotos(ano);
        for (var item : drivers){
            String dateOfBirth = item.dateOfBirth() == null ? "-/-" : item.dateOfBirth();
            String nationality = item.nationality() == null ? " -/-" : item.nationality();
            System.out.println(item.givenName()+ " "+ item.familyName() +" -  "+ dateOfBirth + " - " + nationality);
        }
    }
    private void listarClassificacao(Scanner sc) {
        System.out.println("Digite o ano do campeonato de pilotos: ");
        int ano = sc.nextInt();
        System.out.println("Classificação do campeonato:\n" + ano);

        var classificacao = driverSyncService.buscarClassificacao(ano);
        for (var item : classificacao) {
            System.out.println(item.position() + " - "
                    + item.driver().givenName() + " "
                    + item.driver().familyName() + " - "
                    + item.points() + " pts");
        }
    }
    private void listarClassificacaoConstrutores(Scanner sc) {
        System.out.println("Digite o ano do campeonato de construtores: ");
        int ano = sc.nextInt();
        System.out.println("Classificação do campeonato:\n" + ano);

        var classificacaoEquipes = driverSyncService.buscarClassificacaoConstrutores(ano);
        for (var item : classificacaoEquipes) {
            System.out.println(item.position() + " - " + item.constructor().name() + " (" + item.points() + " pts)");
        }
    }
    private void listarCorridasDaTemporada(Scanner sc) {
        System.out.println("Digite o ano da temporada: ");
        int ano = sc.nextInt();
        System.out.println("Corridas da temporada " + ano + ":");

        var corridas = driverSyncService.buscarCorridas(ano);
        for (var corrida : corridas) {
            String circuito = corrida.circuit() == null ? "" : corrida.circuit().circuitName();
            System.out.println(corrida.round() + " - " + corrida.raceName()
                    + " (" + circuito + ") - " + corrida.date());
        }
    }
    private void listarVencedores(Scanner sc) {
        System.out.println("Digite o ano da temporada: ");
        int ano = sc.nextInt();
        System.out.println("Vencedores dos GPs da temporada: " + ano + ":");

        var winners = driverSyncService.buscarVencedores(ano);
        for (var winner : winners) {
            var vencedor = winner.results().get(0);
            System.out.println(vencedor.position() + " - " + vencedor.driver().givenName() +" " + vencedor.driver().familyName().toUpperCase() + " - " + winner.raceName());
        }
    }
    private void mostrarCampeao(Scanner sc) {
        System.out.print("Digite o ano da temporada: ");
        int ano = sc.nextInt();

        var classificacao = driverSyncService.buscarClassificacao(ano);
        var campeao = classificacao.get(0);

        System.out.println("Campeão: "+
                ano +" -  "+ campeao.driver().givenName() + " "+campeao.driver().familyName().toUpperCase() +" - Vitórias na temporada: "+ campeao.wins() +" - Pontos: "+ campeao.points());
    }

    private void compararCompanheiros(Scanner sc) {
        System.out.println("Digite o ano da temporada: ");
        int ano = sc.nextInt();
        System.out.println("Companheiros de equipe em " + ano + ":");

        var duplas = driverSyncService.compararCompanheiros(ano);
        if (duplas.isEmpty()) {
            System.out.println("Nenhuma dupla encontrada.");
            return;
        }

        for (var dupla : duplas) {
            var primeiro = dupla.primeiro();
            var segundo = dupla.segundo();
            String confronto;
            if (dupla.primeiroNaFrente() == dupla.segundoNaFrente()) {
                confronto = "confronto direto empatado em " + dupla.primeiroNaFrente() + " corridas";
            } else if (dupla.primeiroNaFrente() > dupla.segundoNaFrente()) {
                confronto = primeiro.nome() + " na frente em " + dupla.primeiroNaFrente()
                        + " de " + dupla.corridasJuntos() + " corridas";
            } else {
                confronto = segundo.nome() + " na frente em " + dupla.segundoNaFrente()
                        + " de " + dupla.corridasJuntos() + " corridas";
            }
            System.out.printf(Locale.forLanguageTag("pt-BR"),
                    "%s — %s %s pts, %d vitórias, %d pódios, média %s x %s %s pts, %d vitórias, %d pódios, média %s (%s)%n",
                    dupla.construtor(),
                    primeiro.nome(), formatarPontos(primeiro.pontos()), primeiro.vitorias(), primeiro.podios(), primeiro.mediaChegada(),
                    segundo.nome(), formatarPontos(segundo.pontos()), segundo.vitorias(), segundo.podios(), segundo.mediaChegada(),
                    confronto);
        }
    }

    private static String formatarPontos(double pontos) {
        if (pontos == Math.rint(pontos)) {
            return String.format(Locale.forLanguageTag("pt-BR"), "%.0f", pontos);
        }
        return String.format(Locale.forLanguageTag("pt-BR"), "%.1f", pontos);
    }
}
