package com.koperasi.view;

import com.koperasi.util.Sesi;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MenuUtama extends JFrame {
    public MenuUtama() {
        super("Menu Utama - SIKoperasi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JLabel sapa = new JLabel("Selamat datang, " + Sesi.getPetugas().getNama(), SwingConstants.CENTER);
        sapa.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));

        JButton bPelanggan = new JButton("Data Pelanggan");
        JButton bProduk = new JButton("Data Produk");
        JButton bPenjualan = new JButton("Transaksi Penjualan");
        JButton bLaporan = new JButton("Laporan Rekap");
        JButton bKeluar = new JButton("Logout");

        JPanel grid = new JPanel(new GridLayout(5, 1, 6, 6));
        grid.setBorder(BorderFactory.createEmptyBorder(8, 30, 20, 30));
        grid.add(bPelanggan);
        grid.add(bProduk);
        grid.add(bPenjualan);
        grid.add(bLaporan);
        grid.add(bKeluar);

        add(sapa, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);

        bPelanggan.addActionListener(e -> new PelangganForm().setVisible(true));
        bProduk.addActionListener(e -> new ProdukForm().setVisible(true));
        bPenjualan.addActionListener(e -> new PenjualanForm().setVisible(true));
        bLaporan.addActionListener(e -> new LaporanForm().setVisible(true));
        bKeluar.addActionListener(e -> {
            Sesi.setPetugas(null);
            new LoginForm().setVisible(true);
            dispose();
        });
        pack();
        setSize(320, getHeight());
        setLocationRelativeTo(null);
    }
}
