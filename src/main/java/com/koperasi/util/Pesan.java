package com.koperasi.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/** Menampilkan exception secara ramah (Q1). */
public final class Pesan {
    private Pesan() { }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, Exception e) {
        if (e instanceof IllegalArgumentException) {
            peringatan(parent, e.getMessage());
        } else if (e instanceof SQLException) {
            JOptionPane.showMessageDialog(parent,
                    "Gagal mengakses database.\nPastikan MySQL aktif dan db.properties benar.\n\nDetail: "
                            + e.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(parent, "Terjadi kesalahan: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
