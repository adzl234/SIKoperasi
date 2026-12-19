package com.koperasi.view;

import com.koperasi.dao.PelangganDao;
import com.koperasi.model.AnggotaKoperasi;
import com.koperasi.model.Pelanggan;
import com.koperasi.model.PelangganUmum;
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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** CRUD master Pelanggan. Form tidak berisi SQL: semua lewat PelangganDao. */
public class PelangganForm extends JFrame {
    private final PelangganDao dao = new PelangganDao();
    private List<Pelanggan> data = new ArrayList<>();

    private final JTextField tfNama = new JTextField(20);
    private final JTextField tfHp = new JTextField(20);
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"UMUM", "ANGGOTA"});
    private final JTextField tfNim = new JTextField(20);
    private final JTextField tfCari = new JTextField(14);
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[]{"SEMUA", "UMUM", "ANGGOTA"});
    private final DefaultTableModel model = UI.modelTabel("ID", "Nama", "No HP", "Jenis", "NIM", "Diskon");
    private final JTable tabel = new JTable(model);
    private int idTerpilih = 0;

    public PelangganForm() {
        super("Data Pelanggan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = UI.panelForm();
        UI.baris(form, 0, "Nama", tfNama);
        UI.baris(form, 1, "No HP", tfHp);
        UI.baris(form, 2, "Jenis", cbJenis);
        UI.baris(form, 3, "NIM (anggota)", tfNim);
        tfNim.setEnabled(false);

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
        cari.add(new javax.swing.JLabel("Cari nama/NIM:"));
        cari.add(tfCari); cari.add(cbFilter); cari.add(bCari);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);

        cbJenis.addActionListener(e -> tfNim.setEnabled("ANGGOTA".equals(cbJenis.getSelectedItem())));
        bSimpan.addActionListener(e -> simpan());
        bUbah.addActionListener(e -> ubah());
        bHapus.addActionListener(e -> hapus());
        bReset.addActionListener(e -> reset());
        bCari.addActionListener(e -> muat());
        tfCari.addActionListener(e -> muat());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiDariTabel();
        });

        setSize(760, 600);
        UI.pasang(this, "Data Pelanggan", "Kelola data pelanggan umum dan anggota koperasi");
        setLocationRelativeTo(null);
        muat();
    }

    private void muat() {
        try {
            String f = (String) cbFilter.getSelectedItem();
            data = "SEMUA".equals(f) ? dao.cari(tfCari.getText()) : dao.cari(tfCari.getText(), f);
            model.setRowCount(0);
            for (Pelanggan p : data) {
                model.addRow(new Object[]{p.getId(), p.getNama(), p.getNoHp(), p.getJenis(),
                        p.getNim(), Format.angka(p.getPersenDiskon()) + "%"});
            }
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void isiDariTabel() {
        int r = tabel.getSelectedRow();
        if (r < 0 || r >= data.size()) return;
        Pelanggan p = data.get(r);
        idTerpilih = p.getId();
        tfNama.setText(p.getNama());
        tfHp.setText(p.getNoHp() == null ? "" : p.getNoHp());
        cbJenis.setSelectedItem(p.getJenis());
        tfNim.setText(p.getNim() == null ? "" : p.getNim());
    }

    private Pelanggan buatObjek(int id) {
        String nama = Validasi.wajib(tfNama.getText(), "Nama");
        String hp = tfHp.getText();
        if ("ANGGOTA".equals(cbJenis.getSelectedItem()))
            return new AnggotaKoperasi(id, nama, hp, tfNim.getText());
        return new PelangganUmum(id, nama, hp);
    }

    private void simpan() {
        try {
            dao.simpan(buatObjek(0));
            Pesan.info(this, "Data pelanggan tersimpan");
            reset();
            muat();
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void ubah() {
        try {
            if (idTerpilih == 0) throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu");
            dao.ubah(buatObjek(idTerpilih));
            Pesan.info(this, "Data pelanggan diperbarui");
            reset();
            muat();
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void hapus() {
        try {
            if (idTerpilih == 0) throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu");
            if (!Pesan.konfirmasi(this, "Hapus pelanggan terpilih?")) return;
            dao.hapus(new PelangganUmum(idTerpilih, tfNama.getText().isEmpty() ? "x" : tfNama.getText(), null));
            reset();
            muat();
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void reset() {
        idTerpilih = 0;
        tfNama.setText(""); tfHp.setText(""); tfNim.setText("");
        cbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
