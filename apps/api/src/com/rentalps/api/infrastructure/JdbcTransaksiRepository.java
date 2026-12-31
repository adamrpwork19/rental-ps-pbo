package com.rentalps.api.infrastructure;

import com.rentalps.api.domain.TransaksiRepository;
import com.rentalps.api.domain.TransaksiSewa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcTransaksiRepository implements TransaksiRepository {
    @Override
    public int save(TransaksiSewa t) throws SQLException {
        String sql = "INSERT INTO transaksi_sewa "
                + "(nama_penyewa, jenis_konsol, kode_konsol, paket, durasi, total_biaya) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNamaPenyewa());
            ps.setString(2, t.getJenisKonsol());
            ps.setString(3, t.getKodeKonsol());
            ps.setString(4, t.getPaket());
            ps.setInt(5, t.getDurasi());
            ps.setLong(6, t.getTotalBiaya());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    @Override
    public List<TransaksiSewa> findAll() throws SQLException {
        String sql = "SELECT id, nama_penyewa, jenis_konsol, kode_konsol, paket, durasi, total_biaya "
                + "FROM transaksi_sewa ORDER BY id";
        List<TransaksiSewa> daftar = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new TransaksiSewa(
                        rs.getInt("id"),
                        rs.getString("nama_penyewa"),
                        rs.getString("jenis_konsol"),
                        rs.getString("kode_konsol"),
                        rs.getString("paket"),
                        rs.getInt("durasi"),
                        rs.getLong("total_biaya")
                ));
            }
        }
        return daftar;
    }

    @Override
    public boolean update(TransaksiSewa t) throws SQLException {
        String sql = "UPDATE transaksi_sewa "
                + "SET nama_penyewa = ?, jenis_konsol = ?, kode_konsol = ?, "
                + "paket = ?, durasi = ?, total_biaya = ? "
                + "WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getNamaPenyewa());
            ps.setString(2, t.getJenisKonsol());
            ps.setString(3, t.getKodeKonsol());
            ps.setString(4, t.getPaket());
            ps.setInt(5, t.getDurasi());
            ps.setLong(6, t.getTotalBiaya());
            ps.setInt(7, t.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM transaksi_sewa WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
