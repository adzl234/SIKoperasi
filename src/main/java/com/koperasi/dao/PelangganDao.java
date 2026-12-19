package com.koperasi.dao;

import com.koperasi.model.AnggotaKoperasi;
import com.koperasi.model.Pelanggan;
import com.koperasi.model.PelangganUmum;
import com.koperasi.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PelangganDao implements Dao<Pelanggan> {

    /** Membaca kolom id, nama, no_hp, jenis, nim dari ResultSet (dipakai ulang oleh PenjualanDao). */
    public static Pelanggan map(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String hp = rs.getString("no_hp");
        if ("ANGGOTA".equals(rs.getString("jenis")))
            return new AnggotaKoperasi(id, nama, hp, rs.getString("nim"));
        return new PelangganUmum(id, nama, hp);
    }

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        cekNimDuplikat(p);
        String sql = "INSERT INTO pelanggan (nama, no_hp, jenis, nim) VALUES (?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getJenis());
            ps.setString(4, p.getNim());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) p.setId(k.getInt(1));
            }
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        cekNimDuplikat(p);
        String sql = "UPDATE pelanggan SET nama=?, no_hp=?, jenis=?, nim=? WHERE id=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getJenis());
            ps.setString(4, p.getNim());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Pelanggan p) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id=?")) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Pelanggan sudah dipakai pada transaksi, tidak dapat dihapus");
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading 1: cari berdasarkan nama / NIM. */
    public List<Pelanggan> cari(String kata) throws SQLException {
        return cari(kata, null);
    }

    /** Overloading 2: cari berdasarkan kata kunci dan jenis (UMUM/ANGGOTA, null = semua). */
    public List<Pelanggan> cari(String kata, String jenis) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, nama, no_hp, jenis, nim FROM pelanggan WHERE (nama LIKE ? OR nim LIKE ?)");
        if (jenis != null) sql.append(" AND jenis = ?");
        sql.append(" ORDER BY nama");
        List<Pelanggan> hasil = new ArrayList<>();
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

    private void cekNimDuplikat(Pelanggan p) throws SQLException {
        if (p.getNim() == null) return;
        String sql = "SELECT COUNT(*) FROM pelanggan WHERE nim=? AND id<>?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNim());
            ps.setInt(2, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0)
                    throw new IllegalArgumentException("NIM " + p.getNim() + " sudah terdaftar");
            }
        }
    }
}
