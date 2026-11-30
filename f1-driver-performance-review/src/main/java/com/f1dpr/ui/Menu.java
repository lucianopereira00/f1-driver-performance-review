package com.f1dpr.ui;

import com.f1dpr.model.Driver;
import com.f1dpr.service.DriverSyncService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Component
public class Menu implements CommandLineRunner {
    private final DriverSyncService driverSyncService;

    public Menu(DriverSyncService driverSyncService) {
        this.driverSyncService = driverSyncService;
    }

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Digite o do grid que deseja consultar: ");
        int ano = sc.nextInt();

        List<Driver> drivers = driverSyncService.importarPilotos(ano);
        for (Driver driver : drivers){
            System.out.println(driver.getName().toUpperCase());
        }

    }


}
