package com.koperasi.model;

public class AnggotaKoperasi extends Pelanggan {
    private String nim;

    public AnggotaKoperasi() { super(); }

    public AnggotaKoperasi(int id, String nama, String noHp, String nim) {
        super(id, nama, noHp);
        setNim(nim);
    }

    @Override public String getNim() { return nim; }
    public void setNim(String nim) {
        if (nim == null || nim.trim().isEmpty())
            throw new IllegalArgumentException("NIM anggota koperasi wajib diisi");
        this.nim = nim.trim();
    }

    @Override public double getPersenDiskon() { return 10; }
    @Override public String getJenis() { return "ANGGOTA"; }
}
