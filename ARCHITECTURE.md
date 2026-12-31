# Arsitektur RentalPS v2

Struktur **RentalPS v2** mengadaptasi pola dari repositori referensi [`tokorumahan`](https://github.com/SyariefHayat/tokorumahan) dalam versi ringan tanpa ketergantungan Docker atau framework berat:

- **Monorepo:** memisahkan backend (`apps/api`), frontend TypeScript (`apps/web`), dan kontrak API (`contracts/openapi.yaml`).
- **Clean Architecture di `apps/api`:**
  - `domain/` — aturan inti dan abstraksi (`Console`, `PS4Console`, `PS5Console`, `ConsoleFactory`, `PaketSewa`, `PaketHarian`, `PaketMingguan`, `PaketBulanan`, `DurasiTidakValidException`, `TransaksiSewa`, `TransaksiRepository`).
  - `application/` — orkestrasi kasus penggunaan (`KalkulatorSewa`, `RentalService`) yang hanya bergantung pada interface (`PaketSewa`, `TransaksiRepository`).
  - `infrastructure/` — detail teknis persistence dan I/O (`DatabaseConnection` Singleton, `JdbcTransaksiRepository` dengan `PreparedStatement`, `CsvExporter`).
  - `adapters/` — antarmuka HTTP REST (`RentalHttpServer`, `JsonUtil`).
- **Feature-Based Structure di `apps/web`:**
  - `src/features/rentals/types/` — tipe TypeScript ketat.
  - `src/features/rentals/services/` — layanan pemanggil REST API.
  - `src/features/rentals/components/` — komponen UI (`RentalForm`, `RentalTable`).
  - `src/shared/lib/format.ts` — utilitas format Rupiah dan estimasi biaya.

## Perbandingan v1 (`BAB15`) vs v2 (`BAB15-v2`)

| Aspek | v1 (`BAB15`) | v2 (`BAB15-v2`) |
| --- | --- | --- |
| Antarmuka | Java Swing (desktop) | React + TypeScript + Vite (web) |
| Arsitektur Java | Paket datar di `src/` | Layered Clean Architecture (`domain`, `application`, `infrastructure`, `adapters`) |
| Kontrak API | Tidak ada | OpenAPI 3.1 (`contracts/openapi.yaml`) |
| Operasi CRUD | Create, Read, Delete | **Lengkap: Create, Read, Update, Delete** |
| Persistence | MySQL JDBC + CSV | MySQL JDBC (`rental_ps.transaksi_sewa`) + ekspor CSV |

## Pemetaan Konsep PBO (Bab I&ndash;XIV)

- **Bab 1&ndash;4 (Kelas, Objek, Enkapsulasi):** `TransaksiSewa`, `Console` (atribut `private` + constructor + getter).
- **Bab 5&ndash;6 (Pewarisan & Polimorfisme):** `PS4Console` dan `PS5Console` mewarisi `Console` dan melakukan *override*.
- **Bab 7 (Abstraksi & Interface):** abstract class `Console`, interface `PaketSewa`, interface `TransaksiRepository`.
- **Bab 8 (Eksepsi):** `DurasiTidakValidException`, `IllegalArgumentException`, penanganan `SQLException` & `IOException`.
- **Bab 9 (Collection & Generics):** `HashMap<String, PaketSewa>` di `KalkulatorSewa`, `ArrayList<TransaksiSewa>` di `JdbcTransaksiRepository`.
- **Bab 10 (File I/O):** `CsvExporter` dengan `PrintWriter` dan `BufferedReader` (`try-with-resources`).
- **Bab 11 (JDBC CRUD):** `JdbcTransaksiRepository` dengan `PreparedStatement` untuk `INSERT`, `SELECT`, `UPDATE`, `DELETE`.
- **Bab 12 (UI & Event Handling):** Komponen React TypeScript (`RentalForm`, `RentalTable`) dengan event handler `onSubmit`, `onClick`, `onChange`.
- **Bab 13 (SOLID):** `KalkulatorSewa` (Open-Closed) dan `RentalService` (Dependency Inversion via `TransaksiRepository`).
- **Bab 14 (Design Pattern):** `ConsoleFactory` (Factory Method) dan `DatabaseConnection` (Singleton).
