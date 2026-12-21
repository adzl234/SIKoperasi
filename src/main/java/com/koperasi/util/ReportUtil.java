package com.koperasi.util;

import com.koperasi.model.DetailPenjualan;
import com.koperasi.model.Penjualan;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Laporan dengan JasperReports. Template ada di src/main/resources/reports/*.jrxml.
 * L1 = bukti_penjualan.jrxml, L2 = rekap_periode.jrxml.
 * preview*() hanya menampilkan JasperViewer (bisa cetak/simpan dari jendela itu);
 * ekspor*() menyimpan PDF ke folder laporan/.
 */
public final class ReportUtil {
    private ReportUtil() { }

    private static JasperReport kompilasi(String namaTemplate) throws JRException, IOException {
        try (InputStream in = ReportUtil.class.getResourceAsStream("/reports/" + namaTemplate)) {
            if (in == null) throw new IOException("Template " + namaTemplate + " tidak ditemukan");
            return JasperCompileManager.compileReport(in);
        }
    }

    private static String pathPdf(String namaFile) throws IOException {
        File dir = new File("laporan");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("Folder laporan tidak dapat dibuat");
        return new File(dir, namaFile).getPath();
    }

    /** L1: preview bukti penjualan (tidak membuat file). */
    public static void previewBukti(Penjualan p) throws IOException {
        try {
            JasperViewer.viewReport(isiBukti(p), false);
        } catch (JRException e) {
            throw new IOException("Gagal membuat laporan: " + e.getMessage(), e);
        }
    }

    /** L1: simpan bukti penjualan sebagai PDF di folder laporan/. */
    public static File eksporBukti(Penjualan p) throws IOException {
        try {
            String path = pathPdf("bukti_" + p.getNo() + ".pdf");
            JasperExportManager.exportReportToPdfFile(isiBukti(p), path);
            return new File(path);
        } catch (JRException e) {
            throw new IOException("Gagal membuat laporan: " + e.getMessage(), e);
        }
    }

    /** Header sebagai parameter, detail sebagai baris. */
    private static JasperPrint isiBukti(Penjualan p) throws JRException, IOException {
        {
            JasperReport laporan = kompilasi("bukti_penjualan.jrxml");

            Map<String, Object> param = new HashMap<>();
            param.put("NO", p.getNo());
            param.put("TANGGAL", String.valueOf(p.getTanggal()));
            param.put("PELANGGAN", p.getPelanggan().getNama() + " (" + p.getPelanggan().getJenis() + ")");
            param.put("KASIR", p.getPetugas().getNama());
            param.put("STATUS", p.getStatus());
            param.put("TOTAL", Format.rupiah(p.getTotalKotor()));
            param.put("LABEL_DISKON", "Diskon (" + Format.angka(p.getPelanggan().getPersenDiskon()) + "%)");
            param.put("DISKON", Format.rupiah(p.getDiskon()));
            param.put("BAYAR", Format.rupiah(p.getTotalBayar()));

            List<Map<String, ?>> baris = new ArrayList<>();
            for (DetailPenjualan d : p.getDetails()) {
                Map<String, Object> m = new HashMap<>();
                m.put("kode", d.getProduk().getKode());
                m.put("produk", d.getProduk().getNama());
                m.put("jumlah", Format.angka(d.getJumlah()) + " " + d.getProduk().getSatuan());
                m.put("harga", Format.rupiah(d.getHargaSatuan()));
                m.put("subtotal", Format.rupiah(d.getSubtotal()));
                baris.add(m);
            }

            return JasperFillManager.fillReport(laporan, param, new JRMapCollectionDataSource(baris));
        }
    }

    /** L2: preview rekap penjualan (tidak membuat file). */
    public static void previewRekap(List<Object[]> data, LocalDate awal, LocalDate akhir) throws IOException {
        try {
            JasperViewer.viewReport(isiRekap(data, awal, akhir), false);
        } catch (JRException e) {
            throw new IOException("Gagal membuat laporan: " + e.getMessage(), e);
        }
    }

    /** L2: simpan rekap penjualan sebagai PDF di folder laporan/. */
    public static File eksporRekap(List<Object[]> data, LocalDate awal, LocalDate akhir) throws IOException {
        try {
            String path = pathPdf("rekap_" + awal + "_" + akhir + ".pdf");
            JasperExportManager.exportReportToPdfFile(isiRekap(data, awal, akhir), path);
            return new File(path);
        } catch (JRException e) {
            throw new IOException("Gagal membuat laporan: " + e.getMessage(), e);
        }
    }

    private static JasperPrint isiRekap(List<Object[]> data, LocalDate awal, LocalDate akhir)
            throws JRException, IOException {
        {
            JasperReport laporan = kompilasi("rekap_periode.jrxml");

            double totalSemua = 0;
            List<Map<String, ?>> baris = new ArrayList<>();
            for (Object[] r : data) {
                Map<String, Object> m = new HashMap<>();
                m.put("pelanggan", String.valueOf(r[0]));
                m.put("jenis", String.valueOf(r[1]));
                m.put("transaksi", String.valueOf(r[2]));
                m.put("item", String.valueOf(r[3]));
                m.put("total", Format.rupiah((Double) r[4]));
                totalSemua += (Double) r[4];
                baris.add(m);
            }

            Map<String, Object> param = new HashMap<>();
            param.put("PERIODE", awal + " s.d. " + akhir);
            param.put("TOTAL_SEMUA", Format.rupiah(totalSemua));

            return JasperFillManager.fillReport(laporan, param, new JRMapCollectionDataSource(baris));
        }
    }

    /** L2 (per produk): preview rekap barang terjual (tidak membuat file). */
    public static void previewRekapProduk(List<Object[]> data, LocalDate awal, LocalDate akhir) throws IOException {
        try {
            JasperViewer.viewReport(isiRekapProduk(data, awal, akhir), false);
        } catch (JRException e) {
            throw new IOException("Gagal membuat laporan: " + e.getMessage(), e);
        }
    }

    /** L2 (per produk): simpan rekap barang terjual sebagai PDF di folder laporan/. */
    public static File eksporRekapProduk(List<Object[]> data, LocalDate awal, LocalDate akhir) throws IOException {
        try {
            String path = pathPdf("rekap_produk_" + awal + "_" + akhir + ".pdf");
            JasperExportManager.exportReportToPdfFile(isiRekapProduk(data, awal, akhir), path);
            return new File(path);
        } catch (JRException e) {
            throw new IOException("Gagal membuat laporan: " + e.getMessage(), e);
        }
    }

    private static JasperPrint isiRekapProduk(List<Object[]> data, LocalDate awal, LocalDate akhir)
            throws JRException, IOException {
        JasperReport laporan = kompilasi("rekap_produk.jrxml");

        double totalSemua = 0;
        List<Map<String, ?>> baris = new ArrayList<>();
        for (Object[] r : data) {
            Map<String, Object> m = new HashMap<>();
            m.put("kode", String.valueOf(r[0]));
            m.put("produk", String.valueOf(r[1]));
            m.put("jenis", String.valueOf(r[2]));
            m.put("jumlah", Format.angka((Double) r[3]) + " " + r[4]);
            m.put("transaksi", String.valueOf(r[5]));
            m.put("pendapatan", Format.rupiah((Double) r[6]));
            totalSemua += (Double) r[6];
            baris.add(m);
        }

        Map<String, Object> param = new HashMap<>();
        param.put("PERIODE", awal + " s.d. " + akhir);
        param.put("TOTAL_PENDAPATAN", Format.rupiah(totalSemua));

        return JasperFillManager.fillReport(laporan, param, new JRMapCollectionDataSource(baris));
    }
}