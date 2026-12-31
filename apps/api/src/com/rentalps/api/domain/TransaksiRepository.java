package com.rentalps.api.domain;

import java.sql.SQLException;
import java.util.List;

public interface TransaksiRepository {
    int save(TransaksiSewa transaksi) throws SQLException;

    List<TransaksiSewa> findAll() throws SQLException;

    boolean update(TransaksiSewa transaksi) throws SQLException;

    boolean deleteById(int id) throws SQLException;
}
