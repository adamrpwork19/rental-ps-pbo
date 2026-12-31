package com.rentalps.api.domain;

public class PaketHarian implements PaketSewa {
    @Override
    public long hitungBiaya(Console console, int durasi) {
        return console.getTarifHarian() * durasi + console.getBiayaTambahan();
    }

    @Override
    public String getNamaPaket() {
        return "Harian";
    }

    @Override
    public String getSatuan() {
        return "hari";
    }
}
