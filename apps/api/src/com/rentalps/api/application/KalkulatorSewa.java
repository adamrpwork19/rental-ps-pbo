package com.rentalps.api.application;

import com.rentalps.api.domain.Console;
import com.rentalps.api.domain.DurasiTidakValidException;
import com.rentalps.api.domain.PaketBulanan;
import com.rentalps.api.domain.PaketHarian;
import com.rentalps.api.domain.PaketMingguan;
import com.rentalps.api.domain.PaketSewa;

import java.util.HashMap;
import java.util.Map;

public class KalkulatorSewa {
    private final Map<String, PaketSewa> daftarPaket = new HashMap<>();

    public KalkulatorSewa() {
        daftarPaket(new PaketHarian());
        daftarPaket(new PaketMingguan());
        daftarPaket(new PaketBulanan());
    }

    public void daftarPaket(PaketSewa paket) {
        daftarPaket.put(paket.getNamaPaket(), paket);
    }

    public PaketSewa getPaket(String namaPaket) {
        return daftarPaket.get(namaPaket);
    }

    public long hitungTotal(String namaPaket, Console console, int durasi)
            throws DurasiTidakValidException {
        if (durasi <= 0) {
            throw new DurasiTidakValidException(durasi);
        }
        PaketSewa paket = daftarPaket.get(namaPaket);
        if (paket == null) {
            throw new IllegalArgumentException("Paket tidak dikenal: " + namaPaket);
        }
        return paket.hitungBiaya(console, durasi);
    }
}
