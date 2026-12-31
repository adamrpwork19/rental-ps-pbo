# RentalPS v2 (Java REST API + React TypeScript)

Versi 2 dari proyek akhir **Aplikasi Rental PS Bawa Pulang**, mengikuti struktur monorepo dan pemisahan arsitektur dari repositori referensi [`tokorumahan`](https://github.com/SyariefHayat/tokorumahan).

## Fitur
- **CRUD lengkap** transaksi sewa: Tambah (Create), Tampilkan (Read), Ubah inline (Update), dan Hapus (Delete).
- Pilihan unit **PS4** (Rp50.000/hari) dan **PS5** (Rp80.000/hari + Rp10.000 biaya perawatan DualSense).
- Perhitungan paket **Harian**, **Mingguan** (diskon 10%), dan **Bulanan** (diskon 20%) dengan pratinjau estimasi langsung di form.
- Validasi input kosong dan durasi `<= 0` (`DurasiTidakValidException`).
- Persistence ke **MySQL/MariaDB** (`rental_ps.transaksi_sewa`) dan **ekspor CSV** (`transaksi_ps.csv`).
- Kontrak API terdokumentasi di [`contracts/openapi.yaml`](contracts/openapi.yaml).

## Struktur Folder
- `contracts/openapi.yaml` &mdash; spesifikasi endpoint REST API (OpenAPI 3.1)
- `apps/api/` &mdash; Backend Java 25 (`domain`, `application`, `infrastructure`, `adapters`) pada port `8080`
- `apps/web/` &mdash; Frontend React + TypeScript + Vite (`src/features/rentals`, `src/shared/lib`) pada port `5174`
- `schema.sql` &mdash; skema basis data `rental_ps`

## Cara Menjalankan

### Cara Cepat (1 Klik)
1. Nyalakan **MySQL** di XAMPP Control Panel.
2. Klik dua kali [`start.bat`](start.bat) — otomatis menjalankan backend Java (`:8080`), frontend web (`:5174`), dan membuka browser.
3. Untuk berhenti, tutup kedua jendela terminal server yang terbuka.

### Cara Manual (2 Terminal)

### 1. Siapkan MySQL (XAMPP)
1. Nyalakan **MySQL** di XAMPP Control Panel.
2. Impor `schema.sql` (lewati jika tabel `rental_ps.transaksi_sewa` sudah ada dari v1):
   ```powershell
   Get-Content schema.sql -Raw | C:\xampp\mysql\bin\mysql.exe -u root
   ```

### 2. Jalankan Backend (`apps/api`)
```powershell
cd "C:\Users\Ridle\Documents\PBO\BAB15-v2"
$files = Get-ChildItem -Path "apps\api\src" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName
javac -cp "apps\api\lib\mysql-connector-j-9.1.0.jar" -d "apps\api\out" $files
java -cp "apps\api\out;apps\api\lib\mysql-connector-j-9.1.0.jar" com.rentalps.api.ApiApplication
```
API aktif di `http://localhost:8080/api/v1/health`.

### 3. Jalankan Frontend TypeScript (`apps/web`)
Pastikan Node.js / `fnm` aktif di terminal (di mesin ini terpasang di `C:\Users\Ridle\AppData\Roaming\fnm\node-versions\v26.14.0\installation`):
```powershell
cd "C:\Users\Ridle\Documents\PBO\BAB15-v2\apps\web"
npm install
npm run dev
```
Buka `http://localhost:5174` di browser.

### Perintah Pemeriksaan Frontend
```powershell
npm run typecheck
npm run build
```
