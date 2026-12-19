package com.koperasi.view;

import com.koperasi.dao.PelangganDao;
import com.koperasi.dao.PenjualanDao;
import com.koperasi.dao.ProdukDao;
import com.koperasi.model.DetailPenjualan;
import com.koperasi.model.Pelanggan;
import com.koperasi.model.Penjualan;
import com.koperasi.model.Produk;
import com.koperasi.service.PenjualanService;
import com.koperasi.util.Format;
import com.koperasi.util.Pesan;
import com.koperasi.util.ReportUtil;
import com.koperasi.util.Sesi;
import com.koperasi.util.UI;
import com.koperasi.util.Validasi;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Transaksi master-detail: penjualan baru + riwayat (filter status & tanggal, cetak L1, batal). */
public class PenjualanForm extends JFrame {
    private final PelangganDao pelangganDao = new PelangganDao();
    private final ProdukDao produkDao = new ProdukDao();
    private final PenjualanDao penjualanDao = new PenjualanDao();
    private final PenjualanService service = new PenjualanService();

    private Penjualan keranjang = new Penjualan();

    // tab transaksi baru
    private final JComboBox<Pelanggan> cbPelanggan = new JComboBox<>();
    private final JComboBox<Produk> cbProduk = new JComboBox<>();
    private final JTextField tfJumlah = new JTextField(6);
    private final DefaultTableModel modelKeranjang = UI.modelTabel("Kode", "Produk", "Jumlah", "Harga", "Subtotal");
    private final JTable tabelKeranjang = new JTable(modelKeranjang);
    private final JLabel lbTotal = new JLabel("Total: Rp0");
    private final JLabel lbDiskon = new JLabel("Diskon: Rp0");
    private final JLabel lbBayar = new JLabel("Total Bayar: Rp0");

    // tab riwayat
    private final JComboBox<String> cbStatus = new JComboBox<>(new String[]{"SEMUA", "SELESAI", "BATAL"});
    private final JTextField tfDari = new JTextField(9);
    private final JTextField tfSampai = new JTextField(9);
    private final DefaultTableModel modelRiwayat =
            UI.modelTabel("No", "Tanggal", "Pelanggan", "Kasir", "Status", "Total Bayar");
    private final JTable tabelRiwayat = new JTable(modelRiwayat);
    private List<Penjualan> riwayat = new ArrayList<>();

    public PenjualanForm() {
        super("Transaksi Penjualan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Penjualan Baru", buatTabBaru());
        tab.addTab("Riwayat", buatTabRiwayat());
        add(tab);
        setSize(900, 620);
        UI.pasang(this, "Transaksi Penjualan", "Catat penjualan baru dan lihat riwayat transaksi");
        setLocationRelativeTo(null);
        keranjang.setPetugas(Sesi.getPetugas());
        muatMaster();
        muatRiwayat();
    }

    private JPanel buatTabBaru() {
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bTambah = new JButton("Tambah");
        JButton bHapusItem = new JButton("Hapus Item");
        atas.add(new JLabel("Pelanggan:")); atas.add(cbPelanggan);
        atas.add(new JLabel("Produk:")); atas.add(cbProduk);
        atas.add(new JLabel("Jumlah:")); atas.add(tfJumlah);
        atas.add(bTambah); atas.add(bHapusItem);

        JButton bSimpan = new JButton("Simpan Transaksi");
        JButton bBaru = new JButton("Kosongkan");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 6));
        bawah.add(lbTotal); bawah.add(lbDiskon); bawah.add(lbBayar);
        bawah.add(bBaru); bawah.add(bSimpan);

        JPanel p = new JPanel(new BorderLayout());
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);

        cbPelanggan.addActionListener(e -> {
            keranjang.setPelanggan((Pelanggan) cbPelanggan.getSelectedItem());
            segarkanTotal();
        });
        bTambah.addActionListener(e -> tambahItem());
        bHapusItem.addActionListener(e -> hapusItem());
        bBaru.addActionListener(e -> kosongkan());
        bSimpan.addActionListener(e -> simpanTransaksi());
        return p;
    }

    private JPanel buatTabRiwayat() {
        JButton bCari = new JButton("Tampilkan");
        JButton bPreview = new JButton("Preview Bukti");
        JButton bPdf = new JButton("Ekspor Bukti (PDF)");
        JButton bBatal = new JButton("Batalkan Transaksi");
        tfDari.setToolTipText("yyyy-MM-dd (boleh kosong)");
        tfSampai.setToolTipText("yyyy-MM-dd (boleh kosong)");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Status:")); atas.add(cbStatus);
        atas.add(new JLabel("Dari (yyyy-MM-dd):")); atas.add(tfDari);
        atas.add(new JLabel("Sampai:")); atas.add(tfSampai);
        atas.add(bCari);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(bPreview); bawah.add(bPdf); bawah.add(bBatal);

        JPanel p = new JPanel(new BorderLayout());
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);

        bCari.addActionListener(e -> muatRiwayat());
        bPreview.addActionListener(e -> preview(terpilih()));
        bPdf.addActionListener(e -> eksporPdf(terpilih()));
        bBatal.addActionListener(e -> batalkan());
        return p;
    }

    // ---------- transaksi baru ----------
    private void muatMaster() {
        try {
            cbPelanggan.removeAllItems();
            for (Pelanggan p : pelangganDao.cariSemua()) cbPelanggan.addItem(p);
            cbProduk.removeAllItems();
            for (Produk p : produkDao.cariSemua()) cbProduk.addItem(p);
            keranjang.setPelanggan((Pelanggan) cbPelanggan.getSelectedItem());
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void tambahItem() {
        try {
            Produk p = (Produk) cbProduk.getSelectedItem();
            if (p == null) throw new IllegalArgumentException("Produk belum dipilih");
            double jumlah = Validasi.angka(tfJumlah.getText(), "Jumlah");
            keranjang.tambahDetail(p, jumlah);   // validasi jumlah + merge item sama
            tfJumlah.setText("");
            segarkanKeranjang();
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void hapusItem() {
        int r = tabelKeranjang.getSelectedRow();
        if (r < 0) {
            Pesan.peringatan(this, "Pilih item pada keranjang terlebih dahulu");
            return;
        }
        keranjang.hapusDetail(r);
        segarkanKeranjang();
    }

    private void segarkanKeranjang() {
        modelKeranjang.setRowCount(0);
        for (DetailPenjualan d : keranjang.getDetails()) {
            modelKeranjang.addRow(new Object[]{d.getProduk().getKode(), d.getProduk().getNama(),
                    Format.angka(d.getJumlah()) + " " + d.getProduk().getSatuan(),
                    Format.rupiah(d.getHargaSatuan()), Format.rupiah(d.getSubtotal())});
        }
        segarkanTotal();
    }

    private void segarkanTotal() {
        lbTotal.setText("Total: " + Format.rupiah(keranjang.getTotalKotor()));
        lbDiskon.setText("Diskon: " + Format.rupiah(keranjang.getDiskon()));
        lbBayar.setText("Total Bayar: " + Format.rupiah(keranjang.getTotalBayar()));
    }

    private void kosongkan() {
        keranjang.kosongkan();
        segarkanKeranjang();
    }

    private void simpanTransaksi() {
        try {
            keranjang.setPetugas(Sesi.getPetugas());
            keranjang.setPelanggan((Pelanggan) cbPelanggan.getSelectedItem());
            keranjang.setTanggal(LocalDate.now());
            String no = service.simpanTransaksi(keranjang);
            Pesan.info(this, "Transaksi tersimpan dengan nomor " + no);
            Penjualan tersimpan = penjualanDao.cariByNo(no);
            keranjang = new Penjualan();
            keranjang.setPetugas(Sesi.getPetugas());
            muatMaster();
            segarkanKeranjang();
            muatRiwayat();
            if (Pesan.konfirmasi(this, "Preview bukti penjualan sekarang?")) preview(tersimpan);
        } catch (Exception ex) {
            Pesan.error(this, ex);   // transaksi sudah di-rollback oleh service bila gagal
        }
    }

    // ---------- riwayat ----------
    private LocalDate parseTanggal(String teks, String label) {
        if (teks == null || teks.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format " + label + " harus yyyy-MM-dd");
        }
    }

    private void muatRiwayat() {
        try {
            String st = (String) cbStatus.getSelectedItem();
            riwayat = penjualanDao.cari("SEMUA".equals(st) ? null : st,
                    parseTanggal(tfDari.getText(), "tanggal awal"),
                    parseTanggal(tfSampai.getText(), "tanggal akhir"));
            modelRiwayat.setRowCount(0);
            for (Penjualan p : riwayat) {
                modelRiwayat.addRow(new Object[]{p.getNo(), p.getTanggal(), p.getPelanggan().getNama(),
                        p.getPetugas().getNama(), p.getStatus(), Format.rupiah(p.getTotalBayar())});
            }
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private Penjualan terpilih() {
        int r = tabelRiwayat.getSelectedRow();
        return (r >= 0 && r < riwayat.size()) ? riwayat.get(r) : null;
    }

    private void preview(Penjualan p) {
        try {
            if (p == null) throw new IllegalArgumentException("Pilih transaksi pada tabel riwayat");
            ReportUtil.previewBukti(p);
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void eksporPdf(Penjualan p) {
        try {
            if (p == null) throw new IllegalArgumentException("Pilih transaksi pada tabel riwayat");
            java.io.File pdf = ReportUtil.eksporBukti(p);
            Pesan.info(this, "PDF tersimpan di:\n" + pdf.getAbsolutePath());
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void batalkan() {
        try {
            Penjualan p = terpilih();
            if (p == null) throw new IllegalArgumentException("Pilih transaksi pada tabel riwayat");
            if (!Pesan.konfirmasi(this, "Batalkan transaksi " + p.getNo() + "? Stok akan dikembalikan.")) return;
            service.batalkan(p.getNo());
            Pesan.info(this, "Transaksi dibatalkan dan stok dikembalikan");
            muatMaster();
            muatRiwayat();
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }
}