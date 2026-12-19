package com.koperasi.model;

/** Superclass abstract aktor (F2 encapsulation, F3 inheritance). */
public abstract class Pelanggan {
    private int id;
    private String nama;
    private String noHp;

    public Pelanggan() { }                                   // F1: constructor kosong

    public Pelanggan(int id, String nama, String noHp) {     // F1: constructor berparameter
        setId(id);
        setNama(nama);
        setNoHp(noHp);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty())
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong");
        this.nama = nama.trim();
    }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) {
        if (noHp != null && !noHp.trim().isEmpty() && !noHp.trim().matches("\\d{8,15}"))
            throw new IllegalArgumentException("No HP harus 8-15 digit angka");
        this.noHp = (noHp == null || noHp.trim().isEmpty()) ? null : noHp.trim();
    }

    /** Aturan diskon (persen) - di-override subclass (F4). */
    public abstract double getPersenDiskon();
    public abstract String getJenis();
    public String getNim() { return null; }

    @Override
    public String toString() { return nama + " [" + getJenis() + "]"; }
}
