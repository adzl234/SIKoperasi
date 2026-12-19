package com.koperasi.view;

import com.koperasi.dao.PetugasDao;
import com.koperasi.model.Petugas;
import com.koperasi.util.Pesan;
import com.koperasi.util.Sesi;
import com.koperasi.util.UI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginForm extends JFrame {
    private final JTextField tfUser = new JTextField();
    private final JPasswordField pfPass = new JPasswordField();

    public LoginForm() {
        super("Login - SIKoperasi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ---- sisi kiri: branding ----
        UI.PanelGradasi kiri = new UI.PanelGradasi(true);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setBorder(BorderFactory.createEmptyBorder(110, 36, 30, 30));
        JLabel logo = new JLabel("SIKoperasi");
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 34f));
        logo.setForeground(Color.WHITE);
        JLabel tag = new JLabel("<html>Sistem kasir koperasi<br>mahasiswa yang simpel,<br>cepat, dan rapi.</html>");
        tag.setFont(tag.getFont().deriveFont(15f));
        tag.setForeground(new Color(255, 255, 255, 215));
        kiri.add(logo);
        kiri.add(javax.swing.Box.createVerticalStrut(12));
        kiri.add(tag);

        // ---- sisi kanan: form ----
        JPanel kanan = new JPanel();
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        kanan.setBackground(Color.WHITE);
        kanan.setBorder(BorderFactory.createEmptyBorder(60, 44, 40, 44));
        JLabel sel = new JLabel("Selamat datang");
        sel.setFont(sel.getFont().deriveFont(Font.BOLD, 24f));
        JLabel sub = new JLabel("Masuk untuk mulai melayani transaksi");
        sub.setForeground(Color.GRAY);
        tfUser.putClientProperty("JTextField.placeholderText", "Username");
        pfPass.putClientProperty("JTextField.placeholderText", "Password");
        pfPass.putClientProperty("JPasswordField.showRevealButton", true);
        tfUser.putClientProperty("FlatLaf.style", "margin:8,10,8,10");
        pfPass.putClientProperty("FlatLaf.style", "margin:8,10,8,10");
        JButton btnMasuk = new JButton("Masuk");
        JButton btnKeluar = new JButton("Keluar");
        UI.primer(btnMasuk);
        UI.sekunder(btnKeluar);
        JPanel aksi = new JPanel(new GridLayout(1, 2, 10, 0));
        aksi.setOpaque(false);
        aksi.add(btnMasuk);
        aksi.add(btnKeluar);

        for (javax.swing.JComponent c : new javax.swing.JComponent[]{sel, sub, tfUser, pfPass, aksi})
            c.setAlignmentX(LEFT_ALIGNMENT);
        tfUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        aksi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        kanan.add(sel);
        kanan.add(javax.swing.Box.createVerticalStrut(4));
        kanan.add(sub);
        kanan.add(javax.swing.Box.createVerticalStrut(28));
        kanan.add(tfUser);
        kanan.add(javax.swing.Box.createVerticalStrut(12));
        kanan.add(pfPass);
        kanan.add(javax.swing.Box.createVerticalStrut(24));
        kanan.add(aksi);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(kiri);
        root.add(kanan);
        setContentPane(root);
        getRootPane().setDefaultButton(btnMasuk);

        btnMasuk.addActionListener(e -> login());
        btnKeluar.addActionListener(e -> System.exit(0));
        setSize(780, 440);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void login() {
        try {
            String u = com.koperasi.util.Validasi.wajib(tfUser.getText(), "Username");
            String p = com.koperasi.util.Validasi.wajib(new String(pfPass.getPassword()), "Password");
            Petugas petugas = new PetugasDao().login(u, p);
            if (petugas == null) {
                Pesan.peringatan(this, "Username atau password salah");
                return;
            }
            Sesi.setPetugas(petugas);
            new MenuUtama().setVisible(true);
            dispose();
        } catch (Exception ex) {
            Pesan.error(this, ex);
        }
    }
}
