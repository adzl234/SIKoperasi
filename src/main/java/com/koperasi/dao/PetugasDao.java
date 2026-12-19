package com.koperasi.dao;

import com.koperasi.model.Petugas;
import com.koperasi.util.Hash;
import com.koperasi.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetugasDao {
    /** @return Petugas bila username dan password cocok, null bila tidak. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password, nama FROM petugas WHERE username=? AND password=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, Hash.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Petugas(rs.getInt("id"), rs.getString("username"), null, rs.getString("nama"));
            }
        }
    }
}
