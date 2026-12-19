package com.koperasi.dao;

import com.koperasi.model.Produk;
import com.koperasi.model.ProdukSatuan;
import com.koperasi.model.ProdukTimbang;
import com.koperasi.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class ProdukDao implements Dao<Produk> {

    /** Membaca kolom kode, nama, jenis, harga, stok (dipakai ulang oleh PenjualanDao). */
    public static Produk map(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        double harga = rs.getDouble("harga");
        double stok = rs.getDouble("stok");
        if ("TIMBANG".equals(rs.getString("jenis"))) return new ProdukTimbang(kode, nama, harga, stok);
        return new ProdukSatuan(kode, nama, harga, stok);
    }

    @Override
    public void simpan(Produk p) throws SQLException {
        if (cariByKode(p.getKode()) != null)
            throw new IllegalArgumentException("Kode produk " + p.getKode() + " sudah dipakai");
        String sql = "INSERT INTO produk (kode, nama, jenis, harga, stok) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenis());
            ps.setDouble(4, p.getHarga());
            ps.setDouble(5, p.getStok());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Produk p) throws SQLException {
        String sql = "UPDATE produk SET nama=?, jenis=?, harga=?, stok=? WHERE kode=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getJenis());
            ps.setDouble(3, p.getHarga());
            ps.setDouble(4, p.getStok());
            ps.setString(5, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Produk p) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produk WHERE kode=?")) {
            ps.setString(1, p.getKode());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Produk sudah dipakai pada transaksi, tidak dapat dihapus");
        }
    }

    @Override
    public List<Produk> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading 1: cari berdasarkan kode / nama. */
    public List<Produk> cari(String kata) throws SQLException {
        return cari(kata, null);
    }

    /** Overloading 2: cari berdasarkan kata kunci dan jenis (SATUAN/TIMBANG, null = semua). */
    public List<Produk> cari(String kata, String jenis) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT kode, nama, jenis, harga, stok FROM produk WHERE (kode LIKE ? OR nama LIKE ?)");
        if (jenis != null) sql.append(" AND jenis = ?");
        sql.append(" ORDER BY kode");
        List<Produk> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            String like = "%" + (kata == null ? "" : kata.trim()) + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            if (jenis != null) ps.setString(3, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public Produk cariByKode(String kode) throws SQLException {
        String sql = "SELECT kode, nama, jenis, harga, stok FROM produk WHERE kode=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Dipakai di dalam transaksi. Mengembalikan false bila stok tidak mencukupi. */
    public boolean kurangiStok(Connection c, String kode, double jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE produk SET stok = stok - ? WHERE kode = ? AND stok >= ?")) {
            ps.setDouble(1, jumlah);
            ps.setString(2, kode);
            ps.setDouble(3, jumlah);
            return ps.executeUpdate() == 1;
        }
    }

    public void tambahStok(Connection c, String kode, double jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE produk SET stok = stok + ? WHERE kode = ?")) {
            ps.setDouble(1, jumlah);
            ps.setString(2, kode);
            ps.executeUpdate();
        }
    }
}
