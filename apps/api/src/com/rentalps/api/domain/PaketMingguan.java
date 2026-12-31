package com.rentalps.api.domain;

public class PaketMingguan implements PaketSewa {
    @Override
    public long hitungBiaya(Console console, int durasi) {
        long dasar = console.getTarifHarian() * 7L * durasi;
        return Math.round(dasar * 0.90) + console.getBiayaTambahan();
    }

    @Override
    public String getNamaPaket() {
        return "Mingguan";
    }

    @Override
    public String getSatuan() {
        return "minggu";
    }
}
