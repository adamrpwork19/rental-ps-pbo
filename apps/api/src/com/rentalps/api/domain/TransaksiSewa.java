package com.rentalps.api.domain;

public class TransaksiSewa {
    private final int id;
    private final String namaPenyewa;
    private final String jenisKonsol;
    private final String kodeKonsol;
    private final String paket;
    private final int durasi;
    private final long totalBiaya;

    public TransaksiSewa(int id, String namaPenyewa, String jenisKonsol,
                         String kodeKonsol, String paket, int durasi, long totalBiaya) {
        this.id = id;
        this.namaPenyewa = namaPenyewa;
        this.jenisKonsol = jenisKonsol;
        this.kodeKonsol = kodeKonsol;
        this.paket = paket;
        this.durasi = durasi;
        this.totalBiaya = totalBiaya;
    }

    public int getId() {
        return id;
    }

    public String getNamaPenyewa() {
        return namaPenyewa;
    }

    public String getJenisKonsol() {
        return jenisKonsol;
    }

    public String getKodeKonsol() {
        return kodeKonsol;
    }

    public String getPaket() {
        return paket;
    }

    public int getDurasi() {
        return durasi;
    }

    public long getTotalBiaya() {
        return totalBiaya;
    }

    public String toCsvRow() {
        return id + "," + namaPenyewa + "," + jenisKonsol + ","
                + kodeKonsol + "," + paket + "," + durasi + "," + totalBiaya;
    }
}
