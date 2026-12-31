package com.rentalps.api.domain;

public class PS4Console extends Console {
    public PS4Console(String kode) {
        super(kode, 50000);
    }

    @Override
    public String getJenis() {
        return "PS4";
    }

    @Override
    public long getBiayaTambahan() {
        return 0;
    }

    @Override
    public String getInfo() {
        return super.getInfo() + " (2 Stick DS4)";
    }
}
