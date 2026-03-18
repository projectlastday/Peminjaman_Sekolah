CREATE DATABASE IF NOT EXISTS peminjaman_sekolah
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE peminjaman_sekolah;

CREATE TABLE IF NOT EXISTS murid (
    id_murid INT AUTO_INCREMENT PRIMARY KEY,
    nama_murid VARCHAR(100) NOT NULL,
    kelas VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS barang (
    id_barang INT AUTO_INCREMENT PRIMARY KEY,
    nama_barang VARCHAR(100) NOT NULL UNIQUE,
    status_pinjam TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sesi_pelajaran (
    id_sesi INT AUTO_INCREMENT PRIMARY KEY,
    nama_sesi VARCHAR(50) NOT NULL UNIQUE,
    jam_mulai TIME NOT NULL,
    jam_selesai TIME NOT NULL
);

CREATE TABLE IF NOT EXISTS peminjaman (
    id_peminjaman INT AUTO_INCREMENT PRIMARY KEY,
    id_murid INT NOT NULL,
    id_barang INT NOT NULL,
    tanggal_pinjam DATE NOT NULL,
    status_pengembalian TINYINT(1) NOT NULL DEFAULT 0,
    tanggal_kembali DATETIME NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_peminjaman_murid FOREIGN KEY (id_murid) REFERENCES murid(id_murid),
    CONSTRAINT fk_peminjaman_barang FOREIGN KEY (id_barang) REFERENCES barang(id_barang)
);

CREATE TABLE IF NOT EXISTS peminjaman_sesi (
    id_peminjaman INT NOT NULL,
    id_sesi INT NOT NULL,
    PRIMARY KEY (id_peminjaman, id_sesi),
    CONSTRAINT fk_peminjaman_sesi_peminjaman FOREIGN KEY (id_peminjaman) REFERENCES peminjaman(id_peminjaman) ON DELETE CASCADE,
    CONSTRAINT fk_peminjaman_sesi_sesi FOREIGN KEY (id_sesi) REFERENCES sesi_pelajaran(id_sesi)
);

INSERT INTO sesi_pelajaran (nama_sesi, jam_mulai, jam_selesai)
VALUES
    ('Sesi 1', '07:00:00', '07:45:00'),
    ('Sesi 2', '07:45:00', '08:30:00'),
    ('Sesi 3', '08:30:00', '09:15:00'),
    ('Sesi 4', '09:30:00', '10:15:00'),
    ('Sesi 5', '10:15:00', '11:00:00'),
    ('Sesi 6', '11:00:00', '11:45:00'),
    ('Sesi 7', '12:30:00', '13:15:00'),
    ('Sesi 8', '13:15:00', '14:00:00')
ON DUPLICATE KEY UPDATE
    jam_mulai = VALUES(jam_mulai),
    jam_selesai = VALUES(jam_selesai);

INSERT INTO murid (nama_murid, kelas)
VALUES
    ('Alya Putri', '7A'),
    ('Bima Pratama', '8B'),
    ('Citra Lestari', '9C');
