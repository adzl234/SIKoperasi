package com.koperasi.service;

import com.koperasi.dao.PenjualanDao;
import com.koperasi.dao.ProdukDao;
import com.koperasi.model.DetailPenjualan;
import com.koperasi.model.Penjualan;
import com.koperasi.model.Produk;
import com.koperasi.util.Format;
import com.koperasi.util.Koneksi;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/** Aturan bisnis dan pengelolaan transaksi JDBC (D4). */
public class PenjualanService {
    private final PenjualanDao penjualanDao = new PenjualanDao();
    private final ProdukDao produkDao = new ProdukDao();

    /** Validasi aturan bisnis sebelum transaksi dibuka. */
    private void validasi(Penjualan p) throws SQLException {
        if (p.getPelanggan() == null) throw new IllegalArgumentException("Pelanggan belum dipilih");
        if (p.getPetugas() == null) throw new IllegalArgumentException("Petugas belum login");
        if (p.getDetails().isEmpty()) throw new IllegalArgumentException("Keranjang masih kosong");
        for (DetailPenjualan d : p.getDetails()) {
            Produk terbaru = produkDao.cariByKode(d.getProduk().getKode());
            if (terbaru == null)
                throw new IllegalArgumentException("Produk " + d.getProduk().getKode() + " tidak ditemukan");
            if (d.getJumlah() > terbaru.getStok())
                throw new IllegalArgumentException("Stok " + terbaru.getNama() + " tidak cukup (tersedia "
                        + Format.angka(terbaru.getStok()) + " " + terbaru.getSatuan() + ")");
        }
    }

    /** Simpan penjualan: header + detail + pengurangan stok dalam satu transaksi. */
    public String simpanTransaksi(Penjualan p) throws SQLException {
        validasi(p);
        p.setNo("PJ" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"))
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100)));
        p.setStatus(Penjualan.SELESAI);
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                for (DetailPenjualan d : p.getDetails()) {
                    if (!produkDao.kurangiStok(c, d.getProduk().getKode(), d.getJumlah()))
                        throw new IllegalArgumentException("Stok " + d.getProduk().getNama() + " tidak mencukupi");
                }
                penjualanDao.simpan(c, p);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
        return p.getNo();
    }

    /** Batalkan penjualan: stok dikembalikan dan status menjadi BATAL (satu transaksi). */
    public void batalkan(String no) throws SQLException {
        Penjualan p = penjualanDao.cariByNo(no);
        if (p == null) throw new IllegalArgumentException("Transaksi " + no + " tidak ditemukan");
        if (Penjualan.BATAL.equals(p.getStatus()))
            throw new IllegalArgumentException("Transaksi sudah dibatalkan sebelumnya");
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                for (DetailPenjualan d : p.getDetails())
                    produkDao.tambahStok(c, d.getProduk().getKode(), d.getJumlah());
                penjualanDao.ubahStatus(c, no, Penjualan.BATAL);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}
