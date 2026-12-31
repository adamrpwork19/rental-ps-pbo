package com.rentalps.api.domain;

public class PS5Console extends Console {
    public PS5Console(String kode) {
        super(kode, 80000);
    }

    @Override
    public String getJenis() {
        return "PS5";
    }

    @Override
    public long getBiayaTambahan() {
        return 10000;
    }

    @Override
    public String getInfo() {
        return super.getInfo() + " (2 DualSense, +Rp10.000 perawatan)";
    }
}
