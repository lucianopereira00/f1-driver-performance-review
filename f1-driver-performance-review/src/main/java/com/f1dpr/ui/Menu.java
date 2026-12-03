package com.f1dpr.ui;

import com.f1dpr.model.Driver;
import com.f1dpr.service.DriverSyncService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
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
            System.out.println("0 - Sair");
            option = sc.nextInt();

            switch (option) {
                case 1 -> listarGrid(sc);
                case 2 -> listarClassificacao(sc);
                case 3 -> listarClassificacaoConstrutores(sc);
                case 4 -> listarCorridasDaTemporada(sc);
                case 0 -> System.out.println("Sindo...");
                default -> System.out.println("Opção inválida");
            }
        }while (option != 0);
    }

    private void listarGrid(Scanner sc) {
        System.out.println("Digite o ano do grid que deseja consultar: "); //corrigir aqui
        int ano = sc.nextInt();

        List<Driver> drivers = driverSyncService.importarPilotos(ano);
        for (Driver driver : drivers){
            System.out.println(driver.getName().toUpperCase());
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
}
