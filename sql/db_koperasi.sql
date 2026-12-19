-- SIKoperasi: Sistem Informasi Kasir Koperasi Mahasiswa (varian NIM akhir 5)
DROP DATABASE IF EXISTS db_koperasi;
CREATE DATABASE db_koperasi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_koperasi;

CREATE TABLE petugas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(30) NOT NULL UNIQUE,
  password CHAR(64) NOT NULL,            -- SHA-256 hex
  nama VARCHAR(60) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(60) NOT NULL,
  no_hp VARCHAR(15),
  jenis ENUM('UMUM','ANGGOTA') NOT NULL,
  nim VARCHAR(20) UNIQUE
) ENGINE=InnoDB;

CREATE TABLE produk (
  kode VARCHAR(10) PRIMARY KEY,
  nama VARCHAR(60) NOT NULL,
  jenis ENUM('SATUAN','TIMBANG') NOT NULL,
  harga DECIMAL(12,2) NOT NULL CHECK (harga > 0),   -- per pcs / per kg
  stok DECIMAL(10,2) NOT NULL CHECK (stok >= 0)
) ENGINE=InnoDB;

CREATE TABLE penjualan (
  no_penjualan VARCHAR(20) PRIMARY KEY,
  tanggal DATE NOT NULL,
  id_pelanggan INT NOT NULL,
  id_petugas INT NOT NULL,
  status ENUM('SELESAI','BATAL') NOT NULL DEFAULT 'SELESAI',
  total_kotor DECIMAL(14,2) NOT NULL,
  diskon DECIMAL(14,2) NOT NULL,
  total_bayar DECIMAL(14,2) NOT NULL,
  CONSTRAINT fk_pj_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id),
  CONSTRAINT fk_pj_petugas FOREIGN KEY (id_petugas) REFERENCES petugas(id)
) ENGINE=InnoDB;

CREATE TABLE detail_penjualan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  no_penjualan VARCHAR(20) NOT NULL,
  kode_produk VARCHAR(10) NOT NULL,
  jumlah DECIMAL(10,2) NOT NULL,
  harga_satuan DECIMAL(12,2) NOT NULL,
  subtotal DECIMAL(14,2) NOT NULL,
  CONSTRAINT fk_dt_penjualan FOREIGN KEY (no_penjualan) REFERENCES penjualan(no_penjualan) ON DELETE CASCADE,
  CONSTRAINT fk_dt_produk FOREIGN KEY (kode_produk) REFERENCES produk(kode)
) ENGINE=InnoDB;

-- DATA CONTOH
-- Login: admin / admin123  dan  kasir1 / kasir123
INSERT INTO petugas (username, password, nama) VALUES
 ('admin',  SHA2('admin123',256),  'Administrator Koperasi'),
 ('kasir1', SHA2('kasir123',256),  'Kasir Satu');

INSERT INTO pelanggan (nama, no_hp, jenis, nim) VALUES
 ('Pelanggan Umum',   NULL,           'UMUM',    NULL),
 ('Budi Santoso',     '081234567801', 'UMUM',    NULL),
 ('Siti Aminah',      '081234567802', 'ANGGOTA', '202553001'),
 ('Rizky Pratama',    '081234567803', 'ANGGOTA', '202553002'),
 ('Dewi Lestari',     '081234567804', 'ANGGOTA', '202553003'),
 ('Adizal Kholid P.', '081234567805', 'ANGGOTA', '202553095');

INSERT INTO produk (kode, nama, jenis, harga, stok) VALUES
 ('P001', 'Buku Tulis 38 Lembar', 'SATUAN',  4000, 100),
 ('P002', 'Pulpen Standard',      'SATUAN',  3500, 150),
 ('P003', 'Map Plastik',          'SATUAN',  2000,  80),
 ('P004', 'Air Mineral 600 ml',   'SATUAN',  3000, 200),
 ('P005', 'Beras Premium (kg)',   'TIMBANG', 14500, 50),
 ('P006', 'Gula Pasir (kg)',      'TIMBANG', 17000, 30),
 ('P007', 'Telur Ayam (kg)',      'TIMBANG', 28000, 25);

-- 3 transaksi contoh (diskon anggota 10%, umum 0%)
INSERT INTO penjualan VALUES
 ('PJ261201000001','2026-12-01',3,1,'SELESAI', 19000, 1900, 17100),
 ('PJ261202000002','2026-12-02',2,1,'SELESAI', 40500,    0, 40500),
 ('PJ261203000003','2026-12-03',6,2,'SELESAI', 22000, 2200, 19800);

INSERT INTO detail_penjualan (no_penjualan,kode_produk,jumlah,harga_satuan,subtotal) VALUES
 ('PJ261201000001','P001', 3,   4000, 12000),
 ('PJ261201000001','P002', 2,   3500,  7000),
 ('PJ261202000002','P005', 2,  14500, 29000),
 ('PJ261202000002','P006', 0.5,17000,  8500),
 ('PJ261202000002','P004', 1,   3000,  3000),
 ('PJ261203000003','P007', 0.5,28000, 14000),
 ('PJ261203000003','P004', 2,   3000,  6000),
 ('PJ261203000003','P003', 1,   2000,  2000);
