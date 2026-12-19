# Rancangan SIKoperasi (bahan Template Bagian 3)

## Class Diagram (PlantUML — tempel ke https://www.plantuml.com/plantuml atau draw.io)
```plantuml
@startuml
abstract class Pelanggan { -id:int; -nama:String; -noHp:String; +{abstract} getPersenDiskon():double; +{abstract} getJenis():String; +getNim():String }
class PelangganUmum { +getPersenDiskon():double }
class AnggotaKoperasi { -nim:String; +getPersenDiskon():double }
abstract class Produk { -kode:String; -nama:String; -harga:double; -stok:double; +{abstract} hitungSubtotal(jumlah:double):double; +jumlahValid(jumlah:double):boolean }
class ProdukSatuan { +hitungSubtotal(double); +jumlahValid(double) }
class ProdukTimbang { +hitungSubtotal(double) }
class Petugas { -id; -username; -password; -nama }
class Penjualan { -no; -tanggal; -status; +getTotalKotor(); +getDiskon(); +getTotalBayar() }
class DetailPenjualan { -jumlah; -hargaSatuan; -subtotal }
Pelanggan <|-- PelangganUmum
Pelanggan <|-- AnggotaKoperasi
Produk <|-- ProdukSatuan
Produk <|-- ProdukTimbang
Penjualan o-- Pelanggan : aggregation
Penjualan --> Petugas : association
Penjualan *-- "1..*" DetailPenjualan : composition
DetailPenjualan --> Produk
interface "Dao<T>" as Dao
Dao <|.. PelangganDao
Dao <|.. ProdukDao
Dao <|.. PenjualanDao
PenjualanService --> PenjualanDao
PenjualanService --> ProdukDao
@enduml
```

## ERD (5 tabel)
petugas(**id**, username UNIQUE, password, nama)
pelanggan(**id**, nama, no_hp, jenis, nim UNIQUE)
produk(**kode**, nama, jenis, harga, stok)
penjualan(**no_penjualan**, tanggal, *id_pelanggan*→pelanggan.id, *id_petugas*→petugas.id, status, total_kotor, diskon, total_bayar)
detail_penjualan(**id**, *no_penjualan*→penjualan (ON DELETE CASCADE), *kode_produk*→produk.kode, jumlah, harga_satuan, subtotal)

## Pemetaan class ↔ tabel
| Class | Tabel | Atribut ↔ kolom | Catatan |
|---|---|---|---|
| Pelanggan / PelangganUmum / AnggotaKoperasi | pelanggan | id, nama, noHp→no_hp, getJenis()→jenis, nim | satu tabel, kolom `jenis` membedakan subclass |
| Produk / ProdukSatuan / ProdukTimbang | produk | kode, nama, harga, stok, getJenis()→jenis | kolom `jenis` membedakan subclass |
| Petugas | petugas | id, username, password (SHA-256), nama | association ke Penjualan |
| Penjualan | penjualan | no→no_penjualan, tanggal, status, total* | FK ke pelanggan & petugas |
| DetailPenjualan | detail_penjualan | produk→kode_produk, jumlah, hargaSatuan, subtotal | composition di Penjualan |

## 10 kasus uji black-box (isi kolom "Hasil aktual" setelah Anda menjalankannya)
| No | Fitur | Skenario | Input | Hasil diharapkan |
|---|---|---|---|---|
| 1 | Pelanggan | Simpan data valid | Nama "Andi", jenis UMUM | Tersimpan, muncul di tabel |
| 2 | Pelanggan | Nama kosong | Nama "" | Ditolak, pesan "Nama pelanggan tidak boleh kosong" |
| 3 | Pelanggan | Anggota tanpa NIM | jenis ANGGOTA, NIM "" | Ditolak, pesan NIM wajib diisi |
| 4 | Pelanggan | NIM duplikat | NIM 202553001 | Ditolak, "NIM ... sudah terdaftar" |
| 5 | Produk | Kode duplikat | Kode P001 | Ditolak, "Kode produk P001 sudah dipakai" |
| 6 | Produk | Harga bukan angka | Harga "abc" | Ditolak, "Harga harus berupa angka" |
| 7 | Produk | Stok negatif | Stok -5 | Ditolak, "Stok tidak boleh negatif" |
| 8 | Transaksi | Jual 3 pcs Buku (P001) ke anggota | jumlah 3 | Tersimpan 2 tabel, stok P001 turun 3, diskon 10% |
| 9 | Transaksi | Jumlah melebihi stok | P005 jumlah 999 | Ditolak, rollback, stok tidak berubah |
| 10 | Transaksi | Barang satuan pecahan | P001 jumlah 1.5 | Ditolak, "harus bilangan bulat > 0" |
| 11 (cadangan) | Batalkan | Batalkan transaksi SELESAI | pilih di Riwayat | Status BATAL, stok kembali |
| 12 (cadangan) | Laporan L2 | Periode 2026-12-01 s.d. 2026-12-31 | — | Rekap per pelanggan sesuai data contoh |
