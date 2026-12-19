package com.koperasi.dao;

import com.koperasi.model.DetailPenjualan;
import com.koperasi.model.Penjualan;
import com.koperasi.model.Petugas;
import com.koperasi.util.Koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PenjualanDao implements Dao<Penjualan> {

    private static final String SELECT_HEADER =
            "SELECT pj.no_penjualan, pj.tanggal, pj.status, pj.id_petugas, pt.nama AS nama_petugas, "
          + "pl.id, pl.nama, pl.no_hp, pl.jenis, pl.nim "
          + "FROM penjualan pj JOIN pelanggan pl ON pl.id = pj.id_pelanggan "
          + "JOIN petugas pt ON pt.id = pj.id_petugas ";

    /** Menyimpan header + detail memakai koneksi milik pemanggil (transaksi diatur PenjualanService). */
    public void simpan(Connection c, Penjualan p) throws SQLException {
        String sqlH = "INSERT INTO penjualan (no_penjualan, tanggal, id_pelanggan, id_petugas, status, "
                + "total_kotor, diskon, total_bayar) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlH)) {
            ps.setString(1, p.getNo());
            ps.setDate(2, Date.valueOf(p.getTanggal()));
            ps.setInt(3, p.getPelanggan().getId());
            ps.setInt(4, p.getPetugas().getId());
            ps.setString(5, p.getStatus());
            ps.setDouble(6, p.getTotalKotor());
            ps.setDouble(7, p.getDiskon());
            ps.setDouble(8, p.getTotalBayar());
            ps.executeUpdate();
        }
        String sqlD = "INSERT INTO detail_penjualan (no_penjualan, kode_produk, jumlah, harga_satuan, subtotal) "
                + "VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlD)) {
            for (DetailPenjualan d : p.getDetails()) {
                ps.setString(1, p.getNo());
                ps.setString(2, d.getProduk().getKode());
                ps.setDouble(3, d.getJumlah());
                ps.setDouble(4, d.getHargaSatuan());
                ps.setDouble(5, d.getSubtotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public void ubahStatus(Connection c, String no, String status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE penjualan SET status=? WHERE no_penjualan=?")) {
            ps.setString(1, status);
            ps.setString(2, no);
            ps.executeUpdate();
        }
    }

    // ---- implementasi Dao<Penjualan> (non-transaksional) ----
    @Override
    public void simpan(Penjualan p) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            simpan(c, p);
        }
    }

    @Override
    public void ubah(Penjualan p) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            ubahStatus(c, p.getNo(), p.getStatus());
        }
    }

    @Override
    public void hapus(Penjualan p) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM penjualan WHERE no_penjualan=?")) {
            ps.setString(1, p.getNo());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Penjualan> cariSemua() throws SQLException {
        return cari(null, null, null);
    }

    /** Filter gabungan: status (null = semua) + rentang tanggal (null = tanpa batas). */
    public List<Penjualan> cari(String status, LocalDate dari, LocalDate sampai) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_HEADER).append("WHERE 1=1 ");
        if (status != null) sql.append("AND pj.status = ? ");
        if (dari != null) sql.append("AND pj.tanggal >= ? ");
        if (sampai != null) sql.append("AND pj.tanggal <= ? ");
        sql.append("ORDER BY pj.tanggal DESC, pj.no_penjualan DESC");
        List<Penjualan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int i = 1;
            if (status != null) ps.setString(i++, status);
            if (dari != null) ps.setDate(i++, Date.valueOf(dari));
            if (sampai != null) ps.setDate(i, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(mapHeader(rs));
            }
            for (Penjualan p : hasil) muatDetail(c, p);
        }
        return hasil;
    }

    public Penjualan cariByNo(String no) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_HEADER + "WHERE pj.no_penjualan = ?")) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Penjualan p = mapHeader(rs);
                muatDetail(c, p);
                return p;
            }
        }
    }

    private Penjualan mapHeader(ResultSet rs) throws SQLException {
        Petugas pt = new Petugas(rs.getInt("id_petugas"), null, null, rs.getString("nama_petugas"));
        Penjualan p = new Penjualan(rs.getString("no_penjualan"), rs.getDate("tanggal").toLocalDate(),
                PelangganDao.map(rs), pt);
        p.setStatus(rs.getString("status"));
        return p;
    }

    private void muatDetail(Connection c, Penjualan p) throws SQLException {
        String sql = "SELECT pr.kode, pr.nama, pr.jenis, pr.harga, pr.stok, d.jumlah, d.harga_satuan, d.subtotal "
                + "FROM detail_penjualan d JOIN produk pr ON pr.kode = d.kode_produk "
                + "WHERE d.no_penjualan = ? ORDER BY d.id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNo());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    p.tambahDetail(new DetailPenjualan(ProdukDao.map(rs), rs.getDouble("jumlah"),
                            rs.getDouble("harga_satuan"), rs.getDouble("subtotal")));
                }
            }
        }
    }
}
