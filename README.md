# SIKoperasi — Sistem Kasir Koperasi Mahasiswa
UAS Praktek PBO (SOB213) — varian NIM akhir 5 (Kasir koperasi mahasiswa).
Java 17+, Swing, MySQL 8 (JDBC, tanpa ORM), laporan JasperReports (.jrxml).

## Cara menjalankan
1. Pasang JDK 17+, Maven, MySQL 8; di VS Code pasang *Extension Pack for Java*.
2. Impor database: `mysql -u root -p < sql/db_koperasi.sql`
3. Sesuaikan `src/main/resources/db.properties` (url, user, password).
4. Jalankan dari VS Code (buka class `Main` > Run) atau terminal:
   ```
   mvn package
   java -jar target/si-koperasi-1.0.jar          # aplikasi GUI
   java -jar target/si-koperasi-1.0.jar --demo   # demo polymorphism di konsol (tanpa database)
   ```
5. Login: `admin` / `admin123` (atau `kasir1` / `kasir123`).

Laporan memakai JasperReports (template `src/main/resources/reports/*.jrxml`): tampil di JasperViewer lewat tombol Preview (bisa cetak), dan PDF disimpan di folder `laporan/` lewat tombol Ekspor PDF.

## Struktur package
| Package | Isi |
|---|---|
| `model` | Pelanggan (abstract) → PelangganUmum, AnggotaKoperasi; Produk (abstract) → ProdukSatuan, ProdukTimbang; Petugas; Penjualan; DetailPenjualan |
| `dao` | `Dao<T>`; PelangganDao, ProdukDao, PenjualanDao (implements Dao); PetugasDao; LaporanDao |
| `service` | PenjualanService (aturan bisnis + commit/rollback) |
| `view` | LoginForm, MenuUtama, PelangganForm, ProdukForm, PenjualanForm, LaporanForm |
| `util` | Koneksi, ReportUtil, Hash, Format, Validasi, Pesan, Sesi, UI |

## Aturan bisnis (di-override)
| Class | Method | Aturan |
|---|---|---|
| PelangganUmum | getPersenDiskon() | 0% |
| AnggotaKoperasi | getPersenDiskon() | 10% (wajib NIM) |
| ProdukSatuan | hitungSubtotal() / jumlahValid() | harga × jumlah; jumlah bilangan bulat |
| ProdukTimbang | hitungSubtotal() | harga/kg × berat, dibulatkan ke atas kelipatan Rp100 |

## Pemetaan kebutuhan → lokasi kode
| Kode | Lokasi |
|---|---|
| T1 | `Main`, `pom.xml`, README ini |
| F1 | Constructor kosong & berparameter di semua model; overloading `PelangganDao.cari(String)` / `cari(String,String)`, `ProdukDao.cari(...)`, `DetailPenjualan` (2 constructor), `Penjualan.tambahDetail(...)` |
| F2 | Semua atribut `private`; setter melempar `IllegalArgumentException` (nama kosong, stok negatif, harga ≤ 0, NIM kosong, no HP salah) |
| F3 | `Pelanggan` → 2 subclass; `Produk` → 2 subclass (`extends`, `super(...)`) |
| F4 | `@Override` diskon & subtotal; `Penjualan.getTotalKotor()` loop detail tanpa `instanceof`/`if jenis` |
| F5 | Package model/dao/service/view/util; `Dao<T>` diimplementasi 3 DAO; form tanpa SQL |
| D2 | `Koneksi` membaca `db.properties`; pesan ramah bila MySQL mati (`Pesan.error`) |
| D3 | CRUD Pelanggan & Produk, `PreparedStatement`, validasi, cek duplikat, pencarian |
| D4 | `PenjualanService.simpanTransaksi()` / `batalkan()`: `setAutoCommit(false)`, `commit`, `rollback` |
| L1 | Bukti penjualan PDF (`ReportUtil.previewBukti` / `eksporBukti` + `bukti_penjualan.jrxml`) — tab Riwayat > Cetak Bukti |
| L2 | `LaporanDao.rekapPerPeriode` (JOIN 3 tabel + COUNT/SUM/GROUP BY) + `ReportUtil.previewRekap` / `eksporRekap` + `rekap_periode.jrxml` |
| Q1 | try-with-resources di semua DAO; `Pesan.error` menerjemahkan SQLException & kesalahan input |
