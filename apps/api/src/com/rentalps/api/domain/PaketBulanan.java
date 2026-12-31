package com.rentalps.api.domain;

public class PaketBulanan implements PaketSewa {
    @Override
    public long hitungBiaya(Console console, int durasi) {
        long dasar = console.getTarifHarian() * 30L * durasi;
        return Math.round(dasar * 0.80) + console.getBiayaTambahan();
    }

    @Override
    public String getNamaPaket() {
        return "Bulanan";
    }

    @Override
    public String getSatuan() {
        return "bulan";
    }
}
