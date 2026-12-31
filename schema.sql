CREATE DATABASE IF NOT EXISTS rental_ps;
USE rental_ps;

CREATE TABLE IF NOT EXISTS transaksi_sewa (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_penyewa VARCHAR(100) NOT NULL,
    jenis_konsol VARCHAR(10) NOT NULL,
    kode_konsol VARCHAR(20) NOT NULL,
    paket VARCHAR(20) NOT NULL,
    durasi INT NOT NULL,
    total_biaya BIGINT NOT NULL
);
