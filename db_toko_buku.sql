-- 1. Buat Database
CREATE DATABASE db_toko_buku;
USE db_toko_buku;

-- ==========================================
-- TABEL MASTER 1: KATEGORI
-- Mengelompokkan jenis buku (Novel, Komik, Pelajaran, dll)
-- ==========================================
CREATE TABLE kategori (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL
);

-- Isi data dummy Kategori
INSERT INTO kategori (nama_kategori) VALUES 
('Novel'),
('Buku Pelajaran'),
('Komik'),
('Teknologi');

-- ==========================================
-- TABEL MASTER 2: BUKU
-- Menyimpan data stok buku
-- ==========================================
CREATE TABLE buku (
    id_buku INT AUTO_INCREMENT PRIMARY KEY,
    id_kategori INT, -- Foreign Key
    judul_buku VARCHAR(100) NOT NULL,
    penulis VARCHAR(100),
    penerbit VARCHAR(100),
    harga INT NOT NULL,
    stok INT NOT NULL,
    FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
);

-- Isi data dummy Buku
INSERT INTO buku (id_kategori, judul_buku, penulis, penerbit, harga, stok) VALUES 
(1, 'Laskar Pelangi', 'Andrea Hirata', 'Bentang Pustaka', 85000, 10),
(4, 'Belajar Java GUI', 'Budi Raharjo', 'Informatika', 120000, 5),
(3, 'Naruto Vol 72', 'Masashi Kishimoto', 'Elex Media', 45000, 20);

-- ==========================================
-- TABEL TRANSAKSI: PENJUALAN
-- Menyimpan riwayat setiap buku yang terjual
-- ==========================================
CREATE TABLE penjualan (
    id_penjualan INT AUTO_INCREMENT PRIMARY KEY,
    id_buku INT, -- Foreign Key
    tanggal_transaksi DATE NOT NULL,
    jumlah_beli INT NOT NULL,
    total_bayar INT NOT NULL, -- (Harga Buku x Jumlah Beli)
    FOREIGN KEY (id_buku) REFERENCES buku(id_buku)
);

-- Isi data dummy Transaksi Penjualan
INSERT INTO penjualan (id_buku, tanggal_transaksi, jumlah_beli, total_bayar) VALUES 
(1, '2024-01-10', 1, 85000),
(3, '2024-01-11', 2, 90000), -- Beli 2 komik
(2, '2024-01-12', 1, 120000);