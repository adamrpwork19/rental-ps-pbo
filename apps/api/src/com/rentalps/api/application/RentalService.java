package com.rentalps.api.application;

import com.rentalps.api.domain.Console;
import com.rentalps.api.domain.ConsoleFactory;
import com.rentalps.api.domain.DurasiTidakValidException;
import com.rentalps.api.domain.TransaksiRepository;
import com.rentalps.api.domain.TransaksiSewa;
import com.rentalps.api.infrastructure.CsvExporter;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class RentalService {
    private final TransaksiRepository repository;
    private final KalkulatorSewa kalkulator;

    public RentalService(TransaksiRepository repository, KalkulatorSewa kalkulator) {
        this.repository = repository;
        this.kalkulator = kalkulator;
    }

    public List<TransaksiSewa> listAll() throws SQLException {
        return repository.findAll();
    }

    public TransaksiSewa create(String namaPenyewa, String jenisKonsol,
                                String kodeKonsol, String paket, int durasi)
            throws SQLException, DurasiTidakValidException {
        validasiTeks(namaPenyewa, kodeKonsol);
        Console console = ConsoleFactory.create(jenisKonsol, kodeKonsol.trim());
        long total = kalkulator.hitungTotal(paket, console, durasi);
        TransaksiSewa draft = new TransaksiSewa(
                0, namaPenyewa.trim(), console.getJenis(), console.getKode(), paket, durasi, total
        );
        int id = repository.save(draft);
        return new TransaksiSewa(
                id, draft.getNamaPenyewa(), draft.getJenisKonsol(),
                draft.getKodeKonsol(), draft.getPaket(), draft.getDurasi(), draft.getTotalBiaya()
        );
    }

    public TransaksiSewa update(int id, String namaPenyewa, String jenisKonsol,
                                String kodeKonsol, String paket, int durasi)
            throws SQLException, DurasiTidakValidException {
        validasiTeks(namaPenyewa, kodeKonsol);
        Console console = ConsoleFactory.create(jenisKonsol, kodeKonsol.trim());
        long total = kalkulator.hitungTotal(paket, console, durasi);
        TransaksiSewa updated = new TransaksiSewa(
                id, namaPenyewa.trim(), console.getJenis(), console.getKode(), paket, durasi, total
        );
        if (!repository.update(updated)) {
            throw new IllegalArgumentException("Transaksi tidak ditemukan: " + id);
        }
        return updated;
    }

    public boolean delete(int id) throws SQLException {
        return repository.deleteById(id);
    }

    public int exportCsv(String filePath) throws SQLException, IOException {
        List<TransaksiSewa> data = repository.findAll();
        CsvExporter.ekspor(filePath, data);
        List<String> lines = CsvExporter.bacaSemua(filePath);
        return Math.max(0, lines.size() - 1);
    }

    private void validasiTeks(String namaPenyewa, String kodeKonsol) {
        if (namaPenyewa == null || namaPenyewa.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama penyewa wajib diisi");
        }
        if (kodeKonsol == null || kodeKonsol.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode unit konsol wajib diisi");
        }
    }
}
