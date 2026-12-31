package com.rentalps.api.domain;

public abstract class Console {
    private final String kode;
    private final long tarifHarian;

    protected Console(String kode, long tarifHarian) {
        this.kode = kode;
        this.tarifHarian = tarifHarian;
    }

    public String getKode() {
        return kode;
    }

    public long getTarifHarian() {
        return tarifHarian;
    }

    public abstract String getJenis();

    public abstract long getBiayaTambahan();

    public String getInfo() {
        return getJenis() + " [" + kode + "] - Rp" + tarifHarian + "/hari";
    }
}
