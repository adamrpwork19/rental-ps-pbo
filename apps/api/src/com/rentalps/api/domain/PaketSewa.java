package com.rentalps.api.domain;

public interface PaketSewa {
    long hitungBiaya(Console console, int durasi);

    String getNamaPaket();

    String getSatuan();
}
