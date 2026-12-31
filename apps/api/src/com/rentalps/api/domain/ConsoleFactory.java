package com.rentalps.api.domain;

public class ConsoleFactory {
    public static Console create(String jenis, String kode) {
        if ("PS4".equals(jenis)) {
            return new PS4Console(kode);
        }
        if ("PS5".equals(jenis)) {
            return new PS5Console(kode);
        }
        throw new IllegalArgumentException("Jenis konsol tidak dikenal: " + jenis);
    }
}
