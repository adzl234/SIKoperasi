package com.koperasi.view;

import com.koperasi.dao.ProdukDao;
import com.koperasi.model.Produk;
import com.koperasi.model.ProdukSatuan;
import com.koperasi.model.ProdukTimbang;
import com.koperasi.util.Format;
import com.koperasi.util.Pesan;
import com.koperasi.util.UI;
import com.koperasi.util.Validasi;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** CRUD master Produk. Form tidak berisi SQL: semua lewat ProdukDao. */
public class ProdukForm extends JFrame {
    private final ProdukDao dao = new ProdukDao();
    private List<Produk> data = new ArrayList<>();

    private final JTextField tfKode = new JTextField(20);
    private final JTextField tfNama = new JTextField(20);
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"SATUAN", "TIMBANG"});
    private final JTextField tfHarga = new JTextField(20);
    private final JTextField tfStok = new JTextField(20);
    private final JTextField tfCari = new JTextField(14);
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[]{"SEMUA", "SATUAN", "TIMBANG"});
    private final DefaultTableModel model = UI.modelTabel("Kode", "Nama", "Jenis", "Harga", "Stok");
    private final JTable tabel = new JTable(model);
    private boolean modeEdit = false;

    public ProdukForm() {
        super("Data Produk");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = UI.panelForm();
        UI.baris(form, 0, "Kode", tfKode);
        UI.baris(form, 1, "Nama", tfNama);
        UI.baris(form, 2, "Jenis", cbJenis);
        UI.baris(form, 3, "Harga (per pcs/kg)", tfHarga);
        UI.baris(form, 4, "Stok", tfStok);

        JButton bSimpan = new JButton("Simpan");
        JButton bUbah = new JButton("Ubah");
        JButton bHapus = new JButton("Hapus");
        JButton bReset = new JButton("Reset");
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(bSimpan); aksi.add(bUbah); aksi.add(bHapus); aksi.add(bReset);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(aksi, BorderLayout.SOUTH);

        JButton bCari = new JButton("Cari");
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari kode/nama:"));
        cari.add(tfCari); cari.add(cbFilter); cari.add(bCari);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);

        bSimpan.addActionListener(e -> simpan());
        bUbah.addActionListener(e -> ubah());
        bHapus.addActionListener(e -> hapus());
        bReset.addActionListener(e -> reset());
        bCari.addActionListener(e -> muat());
        tfCari.addActionListener(e -> muat());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiDariTabel();
        });

        setSize(760, 620);
        UI.pasang(this, "Data Produk", "Kelola produk satuan dan produk timbang");
        setLocationRelativeTo(null);
        muat();
    }

    private void muat() {
        try {
            String f = (String) cbFilter.getSelectedItem();
            data = "SEMUA".equals(f) ? dao.cari(tfCari.getText()) : dao.cari(tfCari.getText(), f);
            model.setRowCount(0);
            for (Produk p : data) {
                model.addRow(new Object[]{p.getKode(), p.getNama(), p.getJenis(),
                        Format.rupiah(p.getHarga()), Format.angka(p.getStok()) + " " + p.getSatuan()});
            }
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void isiDariTabel() {
        int r = tabel.getSelectedRow();
        if (r < 0 || r >= data.size()) return;
        Produk p = data.get(r);
        modeEdit = true;
        tfKode.setText(p.getKode());
        tfKode.setEnabled(false);
        tfNama.setText(p.getNama());
        cbJenis.setSelectedItem(p.getJenis());
        tfHarga.setText(Format.angka(p.getHarga()));
        tfStok.setText(Format.angka(p.getStok()));
    }

    private Produk buatObjek() {
        String kode = Validasi.wajib(tfKode.getText(), "Kode");
        String nama = Validasi.wajib(tfNama.getText(), "Nama");
        double harga = Validasi.angka(tfHarga.getText(), "Harga");
        double stok = Validasi.angka(tfStok.getText(), "Stok");
        if ("TIMBANG".equals(cbJenis.getSelectedItem())) return new ProdukTimbang(kode, nama, harga, stok);
        return new ProdukSatuan(kode, nama, harga, stok);
    }

    private void simpan() {
        try {
            if (modeEdit) throw new IllegalArgumentException("Tekan Reset dahulu untuk menambah produk baru");
            dao.simpan(buatObjek());
            Pesan.info(this, "Data produk tersimpan");
            reset();
            muat();
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void ubah() {
        try {
            if (!modeEdit) throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu");
            dao.ubah(buatObjek());
            Pesan.info(this, "Data produk diperbarui");
            reset();
            muat();
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void hapus() {
        try {
            if (!modeEdit) throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu");
            if (!Pesan.konfirmasi(this, "Hapus produk " + tfKode.getText() + "?")) return;
            dao.hapus(new ProdukSatuan(tfKode.getText(), "x", 1, 0));
            reset();
            muat();
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void reset() {
        modeEdit = false;
        tfKode.setEnabled(true);
        tfKode.setText(""); tfNama.setText(""); tfHarga.setText(""); tfStok.setText("");
        cbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
