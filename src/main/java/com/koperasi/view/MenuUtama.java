package com.koperasi.view;

import com.koperasi.util.Sesi;
import com.koperasi.util.UI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class MenuUtama extends JFrame {
    public MenuUtama() {
        super("Menu Utama - SIKoperasi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // header
        UI.PanelGradasi header = new UI.PanelGradasi(false);
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        JLabel sapa = new JLabel("Halo, " + Sesi.getPetugas().getNama());
        sapa.setFont(sapa.getFont().deriveFont(Font.BOLD, 22f));
        sapa.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Pilih menu untuk memulai");
        sub.setForeground(new Color(255, 255, 255, 205));
        JPanel teks = new JPanel(new BorderLayout());
        teks.setOpaque(false);
        teks.add(sapa, BorderLayout.NORTH);
        teks.add(sub, BorderLayout.SOUTH);
        JButton bKeluar = new JButton("Logout");
        bKeluar.putClientProperty("FlatLaf.style", "background:#FFFFFF;foreground:#7B1E3A;borderWidth:0;"
                + "arc:12;margin:6,16,6,16;font:bold;hoverBackground:#F6E8EC");
        header.add(teks, BorderLayout.CENTER);
        JPanel kiriBtn = new JPanel(new BorderLayout());
        kiriBtn.setOpaque(false);
        kiriBtn.add(bKeluar, BorderLayout.NORTH);
        header.add(kiriBtn, BorderLayout.EAST);

        // kartu menu
        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setBackground(UI.LATAR);
        grid.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));
        grid.add(kartu("P", "Data Pelanggan", "Kelola pelanggan umum & anggota", "#7B1E3A",
                () -> new PelangganForm().setVisible(true)));
        grid.add(kartu("B", "Data Produk", "Atur stok, harga, satuan & timbangan", "#0F9D75",
                () -> new ProdukForm().setVisible(true)));
        grid.add(kartu("T", "Transaksi Penjualan", "Catat penjualan & cetak bukti", "#E8710A",
                () -> new PenjualanForm().setVisible(true)));
        grid.add(kartu("L", "Laporan Rekap", "Rekap penjualan per periode", "#7C4DCC",
                () -> new LaporanForm().setVisible(true)));

        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(grid, BorderLayout.CENTER);
        setContentPane(root);

        bKeluar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bKeluar.addActionListener(e -> {
            Sesi.setPetugas(null);
            new LoginForm().setVisible(true);
            dispose();
        });
        setSize(720, 500);
        setLocationRelativeTo(null);
    }

    private JPanel kartu(String huruf, String judul, String ket, String warna, Runnable aksi) {
        final Color w = Color.decode(warna);
        final boolean[] hover = {false};
        JPanel k = new JPanel(new BorderLayout(0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, hover[0] ? 28 : 14));
                g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 5, 22, 22);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 4, 22, 22);
                g2.setColor(hover[0] ? w : new Color(0xDCE3EE));
                g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 5, 22, 22);
                g2.dispose();
            }
        };
        k.setOpaque(false);
        k.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        k.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel ikon = new JLabel(huruf, JLabel.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(w.getRed(), w.getGreen(), w.getBlue(), 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        ikon.setForeground(w);
        ikon.setFont(ikon.getFont().deriveFont(Font.BOLD, 22f));
        ikon.setPreferredSize(new java.awt.Dimension(52, 52));
        JPanel ikonWrap = new JPanel(new BorderLayout());
        ikonWrap.setOpaque(false);
        ikonWrap.add(ikon, BorderLayout.WEST);

        JLabel lj = new JLabel(judul);
        lj.setFont(lj.getFont().deriveFont(Font.BOLD, 16f));
        JLabel lk = new JLabel("<html>" + ket + "</html>");
        lk.setForeground(Color.GRAY);
        JPanel bawah = new JPanel(new BorderLayout(0, 4));
        bawah.setOpaque(false);
        bawah.add(lj, BorderLayout.NORTH);
        bawah.add(lk, BorderLayout.CENTER);

        k.add(ikonWrap, BorderLayout.NORTH);
        k.add(bawah, BorderLayout.CENTER);
        k.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover[0] = true; k.repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover[0] = false; k.repaint(); }
            @Override public void mouseClicked(MouseEvent e) { aksi.run(); }
        });
        return k;
    }
}
