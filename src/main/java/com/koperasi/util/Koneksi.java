package com.koperasi.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class pembuat koneksi JDBC; konfigurasi dibaca dari db.properties. */
public final class Koneksi {
    private static Properties props;

    private Koneksi() { }

    private static synchronized Properties muat() throws SQLException {
        if (props == null) {
            Properties p = new Properties();
            try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
                if (in == null) throw new SQLException("File db.properties tidak ditemukan");
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("Gagal membaca db.properties: " + e.getMessage(), e);
            }
            props = p;
        }
        return props;
    }

    public static Connection getConnection() throws SQLException {
        Properties p = muat();
        return DriverManager.getConnection(
                p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password", ""));
    }
}
