package com.koperasi.dao;

import java.sql.SQLException;
import java.util.List;

/** Interface generik CRUD (F5), diimplementasikan 3 DAO. */
public interface Dao<T> {
    void simpan(T t) throws SQLException;
    void ubah(T t) throws SQLException;
    void hapus(T t) throws SQLException;
    List<T> cariSemua() throws SQLException;
}
