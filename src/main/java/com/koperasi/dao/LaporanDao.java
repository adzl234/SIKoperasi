package com.koperasi.dao;

import com.koperasi.util.Koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaporanDao {
    public static final String[] KOLOM_REKAP =
            {"Pelanggan", "Jenis", "Jml Transaksi", "Jml Item", "Total Belanja (Rp)"};

    /** L2: JOIN 3 tabel (penjualan, pelanggan, detail_penjualan) + COUNT/SUM/GROUP BY. */
    public List<Object[]> rekapPerPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT pl.nama, pl.jenis, COUNT(DISTINCT pj.no_penjualan) AS jml_transaksi, "
                + "COUNT(d.id) AS jml_item, SUM(d.subtotal) AS total_belanja "
                + "FROM penjualan pj "
                + "JOIN pelanggan pl ON pl.id = pj.id_pelanggan "
                + "JOIN detail_penjualan d ON d.no_penjualan = pj.no_penjualan "
                + "WHERE pj.status = 'SELESAI' AND pj.tanggal BETWEEN ? AND ? "
                + "GROUP BY pl.id, pl.nama, pl.jenis ORDER BY total_belanja DESC";
        List<Object[]> baris = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    baris.add(new Object[]{rs.getString("nama"), rs.getString("jenis"),
                            rs.getLong("jml_transaksi"), rs.getLong("jml_item"), rs.getDouble("total_belanja")});
                }
            }
        }
        return baris;
    }
}
