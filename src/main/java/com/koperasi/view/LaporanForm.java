package com.koperasi.view;

import com.koperasi.dao.LaporanDao;
import com.koperasi.util.Format;
import com.koperasi.util.Pesan;
import com.koperasi.util.ReportUtil;
import com.koperasi.util.UI;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** L2: rekap penjualan (per pelanggan atau per produk) pada rentang tanggal. */
public class LaporanForm extends JFrame {
    private final LaporanDao dao = new LaporanDao();
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"Per Pelanggan", "Per Produk"});
    private final JTextField tfAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 9);
    private final JTextField tfAkhir = new JTextField(LocalDate.now().toString(), 9);
    private final DefaultTableModel model = UI.modelTabel(LaporanDao.KOLOM_REKAP);
    private final JTable tabel = new JTable(model);
    private List<Object[]> hasil;

    public LaporanForm() {
        super("Laporan Rekap Penjualan per Periode");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JButton bTampil = new JButton("Tampilkan");
        JButton bPreview = new JButton("Preview");
        JButton bPdf = new JButton("Ekspor PDF");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Jenis:")); atas.add(cbJenis);
        atas.add(new JLabel("Tanggal awal (yyyy-MM-dd):")); atas.add(tfAwal);
        atas.add(new JLabel("Tanggal akhir:")); atas.add(tfAkhir);
        atas.add(bTampil); atas.add(bPreview); atas.add(bPdf);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        cbJenis.addActionListener(e -> gantiJenis());
        bTampil.addActionListener(e -> tampilkan());
        bPreview.addActionListener(e -> preview());
        bPdf.addActionListener(e -> ekspor());
        setSize(860, 520);
        UI.pasang(this, "Laporan Rekap", "Rekap penjualan per pelanggan atau per produk pada periode tertentu");
        setLocationRelativeTo(null);
    }

    private LocalDate[] periode() {
        try {
            LocalDate a = LocalDate.parse(tfAwal.getText().trim());
            LocalDate b = LocalDate.parse(tfAkhir.getText().trim());
            if (b.isBefore(a)) throw new IllegalArgumentException("Tanggal akhir tidak boleh sebelum tanggal awal");
            return new LocalDate[]{a, b};
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd");
        }
    }

    private boolean perProduk() {
        return cbJenis.getSelectedIndex() == 1;
    }

    private void gantiJenis() {
        model.setRowCount(0);
        model.setColumnIdentifiers(perProduk() ? LaporanDao.KOLOM_REKAP_PRODUK : LaporanDao.KOLOM_REKAP);
        hasil = null;
    }

    private List<Object[]> muatData(LocalDate[] p) throws Exception {
        hasil = perProduk() ? dao.rekapProduk(p[0], p[1]) : dao.rekapPerPeriode(p[0], p[1]);
        return hasil;
    }

    private void tampilkan() {
        try {
            LocalDate[] p = periode();
            muatData(p);
            model.setRowCount(0);
            for (Object[] r : hasil) {
                if (perProduk())
                    model.addRow(new Object[]{r[0], r[1], r[2], Format.angka((Double) r[3]) + " " + r[4],
                            r[5], Format.rupiah((Double) r[6])});
                else
                    model.addRow(new Object[]{r[0], r[1], r[2], r[3], Format.rupiah((Double) r[4])});
            }
            if (hasil.isEmpty()) Pesan.info(this, "Tidak ada transaksi pada periode tersebut");
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private List<Object[]> ambilData(LocalDate[] p) throws Exception {
        muatData(p);
        if (hasil.isEmpty()) throw new IllegalArgumentException("Tidak ada data pada periode tersebut");
        return hasil;
    }

    private void preview() {
        try {
            LocalDate[] p = periode();
            List<Object[]> data = ambilData(p);
            if (perProduk()) ReportUtil.previewRekapProduk(data, p[0], p[1]);
            else ReportUtil.previewRekap(data, p[0], p[1]);
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }

    private void ekspor() {
        try {
            LocalDate[] p = periode();
            List<Object[]> data = ambilData(p);
            File pdf = perProduk() ? ReportUtil.eksporRekapProduk(data, p[0], p[1])
                                   : ReportUtil.eksporRekap(data, p[0], p[1]);
            Pesan.info(this, "PDF tersimpan di:\n" + pdf.getAbsolutePath());
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }
}