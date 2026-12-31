package com.rentalps.api.infrastructure;

import com.rentalps.api.domain.TransaksiSewa;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class CsvExporter {
    public static void ekspor(String namaBerkas, List<TransaksiSewa> daftar) throws IOException {
        try (PrintWriter w = new PrintWriter(new FileWriter(namaBerkas))) {
            w.println("id,penyewa,konsol,kode,paket,durasi,total");
            for (TransaksiSewa t : daftar) {
                w.println(t.toCsvRow());
            }
        }
    }

    public static List<String> bacaSemua(String namaBerkas) throws IOException {
        List<String> hasil = new ArrayList<>();
        File berkas = new File(namaBerkas);
        if (!berkas.exists()) {
            return hasil;
        }
        try (BufferedReader r = new BufferedReader(new FileReader(berkas))) {
            String baris;
            while ((baris = r.readLine()) != null) {
                hasil.add(baris);
            }
        }
        return hasil;
    }
}
