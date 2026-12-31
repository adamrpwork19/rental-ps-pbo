package com.rentalps.api.adapters;

import com.rentalps.api.application.RentalService;
import com.rentalps.api.domain.DurasiTidakValidException;
import com.rentalps.api.domain.TransaksiSewa;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class RentalHttpServer {
    private static final String CSV_FILE = "transaksi_ps.csv";
    private final HttpServer server;
    private final RentalService service;

    public RentalHttpServer(int port, RentalService service) throws IOException {
        this.service = service;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.server.createContext("/api/v1/health", this::handleHealth);
        this.server.createContext("/api/v1/rentals", this::handleRentals);
    }

    public void start() {
        server.start();
    }

    private void handleHealth(HttpExchange exchange) throws IOException {
        addCors(exchange.getResponseHeaders());
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        sendJson(exchange, 200, "{\"status\":\"ok\",\"service\":\"rental-ps-api\"}");
    }

    private void handleRentals(HttpExchange exchange) throws IOException {
        addCors(exchange.getResponseHeaders());
        String method = exchange.getRequestMethod().toUpperCase();
        String path = exchange.getRequestURI().getPath();

        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        try {
            if ("/api/v1/rentals".equals(path) || "/api/v1/rentals/".equals(path)) {
                if ("GET".equals(method)) {
                    List<TransaksiSewa> data = service.listAll();
                    sendJson(exchange, 200, JsonUtil.toListResponse(data));
                    return;
                }
                if ("POST".equals(method)) {
                    Map<String, String> body = JsonUtil.parseFlatObject(readBody(exchange));
                    int durasi = parseDurasi(body.get("durasi"));
                    TransaksiSewa created = service.create(
                            body.get("namaPenyewa"),
                            body.get("jenisKonsol"),
                            body.get("kodeKonsol"),
                            body.get("paket"),
                            durasi
                    );
                    sendJson(exchange, 201, "{\"data\":" + JsonUtil.toJson(created) + "}");
                    return;
                }
                sendJson(exchange, 405, "{\"error\":\"Method tidak didukung\"}");
                return;
            }

            if ("/api/v1/rentals/export-csv".equals(path) && "POST".equals(method)) {
                int count = service.exportCsv(CSV_FILE);
                sendJson(exchange, 200, "{\"file\":\"" + CSV_FILE + "\",\"count\":" + count + "}");
                return;
            }

            if (path.startsWith("/api/v1/rentals/")) {
                String idPart = path.substring("/api/v1/rentals/".length()).trim();
                int id;
                try {
                    id = Integer.parseInt(idPart);
                } catch (NumberFormatException e) {
                    sendJson(exchange, 400, "{\"error\":\"ID transaksi harus berupa angka\"}");
                    return;
                }

                if ("PUT".equals(method)) {
                    Map<String, String> body = JsonUtil.parseFlatObject(readBody(exchange));
                    int durasi = parseDurasi(body.get("durasi"));
                    TransaksiSewa updated = service.update(
                            id,
                            body.get("namaPenyewa"),
                            body.get("jenisKonsol"),
                            body.get("kodeKonsol"),
                            body.get("paket"),
                            durasi
                    );
                    sendJson(exchange, 200, "{\"data\":" + JsonUtil.toJson(updated) + "}");
                    return;
                }

                if ("DELETE".equals(method)) {
                    boolean deleted = service.delete(id);
                    if (!deleted) {
                        sendJson(exchange, 404, "{\"error\":\"Transaksi tidak ditemukan\"}");
                        return;
                    }
                    sendJson(exchange, 200, "{\"deleted\":true,\"id\":" + id + "}");
                    return;
                }

                sendJson(exchange, 405, "{\"error\":\"Method tidak didukung\"}");
                return;
            }

            sendJson(exchange, 404, "{\"error\":\"Endpoint tidak ditemukan\"}");
        } catch (DurasiTidakValidException e) {
            sendJson(exchange, 400, "{\"error\":\"" + JsonUtil.escape(e.getMessage()) + "\"}");
        } catch (IllegalArgumentException e) {
            int code = e.getMessage() != null && e.getMessage().startsWith("Transaksi tidak ditemukan")
                    ? 404 : 400;
            sendJson(exchange, code, "{\"error\":\"" + JsonUtil.escape(e.getMessage()) + "\"}");
        } catch (SQLException e) {
            sendJson(exchange, 500, "{\"error\":\"Galat basis data: " + JsonUtil.escape(e.getMessage()) + "\"}");
        } catch (IOException e) {
            sendJson(exchange, 500, "{\"error\":\"Galat berkas: " + JsonUtil.escape(e.getMessage()) + "\"}");
        }
    }

    private int parseDurasi(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Durasi harus berupa angka bulat");
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Durasi harus berupa angka bulat");
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void addCors(Headers headers) {
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type");
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
