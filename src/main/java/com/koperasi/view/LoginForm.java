package com.koperasi.view;

import com.koperasi.dao.PetugasDao;
import com.koperasi.model.Petugas;
import com.koperasi.util.Pesan;
import com.koperasi.util.Sesi;
import com.koperasi.util.UI;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginForm extends JFrame {
    private final JTextField tfUser = new JTextField(15);
    private final JPasswordField pfPass = new JPasswordField(15);

    public LoginForm() {
        super("Login - SIKoperasi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JLabel judul = new JLabel("Sistem Kasir Koperasi Mahasiswa", SwingConstants.CENTER);
        judul.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));
        judul.setFont(judul.getFont().deriveFont(java.awt.Font.BOLD, 15f));

        JPanel form = UI.panelForm();
        UI.baris(form, 0, "Username", tfUser);
        UI.baris(form, 1, "Password", pfPass);

        JButton btnMasuk = new JButton("Masuk");
        JButton btnKeluar = new JButton("Keluar");
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.CENTER));
        aksi.add(btnMasuk);
        aksi.add(btnKeluar);

        add(judul, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(aksi, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnMasuk);

        btnMasuk.addActionListener(e -> login());
        btnKeluar.addActionListener(e -> System.exit(0));
        pack();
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
