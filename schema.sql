CREATE DATABASE IF NOT EXISTS gridwise_db;
USE gridwise_db;

CREATE TABLE microgrid (
    id INT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE sumber_energi (
    id INT PRIMARY KEY AUTO_INCREMENT,
    microgrid_id INT NOT NULL,
    jenis VARCHAR(30) NOT NULL,
    nama VARCHAR(100) NOT NULL UNIQUE,
    kapasitas_maks DOUBLE NOT NULL,
    status VARCHAR(20) NOT NULL,
    urutan_prioritas INT NULL,
    FOREIGN KEY (microgrid_id) REFERENCES microgrid(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE baterai (
    id INT PRIMARY KEY AUTO_INCREMENT,
    microgrid_id INT NOT NULL UNIQUE,
    kapasitas DOUBLE NOT NULL,
    level_awal DOUBLE NOT NULL,
    FOREIGN KEY (microgrid_id) REFERENCES microgrid(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE beban (
    id INT PRIMARY KEY AUTO_INCREMENT,
    microgrid_id INT NOT NULL,
    nama VARCHAR(100) NOT NULL UNIQUE,
    daya DOUBLE NOT NULL,
    jam_mulai INT NOT NULL,
    jam_selesai INT NOT NULL,
    prioritas INT NOT NULL,
    FOREIGN KEY (microgrid_id) REFERENCES microgrid(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE simulasi (
    id INT PRIMARY KEY AUTO_INCREMENT,
    waktu_mulai VARCHAR(50) NOT NULL,
    durasi_jam INT NOT NULL,
    skenario VARCHAR(30) NOT NULL,
    level_awal_baterai DOUBLE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE catatan_simulasi (
    id INT PRIMARY KEY AUTO_INCREMENT,
    simulasi_id INT NOT NULL,
    jam_ke INT NOT NULL,
    total_produksi DOUBLE NOT NULL,
    total_konsumsi DOUBLE NOT NULL,
    level_baterai DOUBLE NOT NULL,
    energi_cadangan DOUBLE NOT NULL,
    energi_terbuang DOUBLE NOT NULL,
    baterai_minimum TINYINT(1) NOT NULL,
    beban_diputus TEXT,
    FOREIGN KEY (simulasi_id) REFERENCES simulasi(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Data awal bawaan agar aplikasi langsung siap disimulasikan
INSERT INTO microgrid (id, nama) VALUES (1, 'Microgrid Kampus');

INSERT INTO baterai (id, microgrid_id, kapasitas, level_awal) VALUES (1, 1, 40.0, 24.0);

INSERT INTO sumber_energi (microgrid_id, jenis, nama, kapasitas_maks, status, urutan_prioritas) VALUES
(1, 'PANEL_SURYA', 'Panel Atap', 10.0, 'AKTIF', NULL),
(1, 'TURBIN_ANGIN', 'Turbin 5 kW', 5.0, 'AKTIF', NULL),
(1, 'PLN', 'Jaringan PLN', 15.0, 'AKTIF', 1),
(1, 'GENSET', 'Genset Diesel', 8.0, 'AKTIF', 2);

INSERT INTO beban (microgrid_id, nama, daya, jam_mulai, jam_selesai, prioritas) VALUES
(1, 'Ruang Server', 4.0, 0, 24, 1),
(1, 'Laboratorium', 3.5, 8, 17, 2),
(1, 'Ruang Kelas', 2.5, 7, 21, 3);