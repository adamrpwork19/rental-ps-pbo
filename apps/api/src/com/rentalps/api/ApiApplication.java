package com.rentalps.api;

import com.rentalps.api.adapters.RentalHttpServer;
import com.rentalps.api.application.KalkulatorSewa;
import com.rentalps.api.application.RentalService;
import com.rentalps.api.domain.TransaksiRepository;
import com.rentalps.api.infrastructure.JdbcTransaksiRepository;

import java.io.IOException;

public class ApiApplication {
    public static void main(String[] args) throws IOException {
        int port = 8080;
        String envPort = System.getenv("API_PORT");
        if (envPort != null && !envPort.trim().isEmpty()) {
            port = Integer.parseInt(envPort.trim());
        }

        TransaksiRepository repository = new JdbcTransaksiRepository();
        KalkulatorSewa kalkulator = new KalkulatorSewa();
        RentalService service = new RentalService(repository, kalkulator);

        RentalHttpServer server = new RentalHttpServer(port, service);
        server.start();
        System.out.println("RentalPS API berjalan di http://localhost:" + port + "/api/v1");
    }
}
