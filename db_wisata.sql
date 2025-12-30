-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 30, 2025 at 04:38 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.1.25

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_wisata`
--

-- --------------------------------------------------------

--
-- Table structure for table `kategori_wisata`
--

CREATE TABLE `kategori_wisata` (
  `id_kategori` int(11) NOT NULL,
  `nama_kategori` varchar(100) DEFAULT NULL,
  `keterangan` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `kategori_wisata`
--

INSERT INTO `kategori_wisata` (`id_kategori`, `nama_kategori`, `keterangan`) VALUES
(1, 'Pantai', 'Bagi yang suka berjemur, dengerin deburan ombak, snorkling, diving'),
(2, 'Gunung', 'Bagi yang suka Hiking, nonton Sunrise, suasana alam, udara dingin'),
(3, 'Taman Edukasi', 'Bagi yang suka quality time, bermain bersama anak'),
(6, 'Air Terjun', 'Bagi yang suka mandi langsung di air terjun');

-- --------------------------------------------------------

--
-- Table structure for table `objek_wisata`
--

CREATE TABLE `objek_wisata` (
  `id_wisata` int(11) NOT NULL,
  `nama_wisata` varchar(150) DEFAULT NULL,
  `lokasi` varchar(150) DEFAULT NULL,
  `harga_tiket` double DEFAULT NULL,
  `id_kategori` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `objek_wisata`
--

INSERT INTO `objek_wisata` (`id_wisata`, `nama_wisata`, `lokasi`, `harga_tiket`, `id_kategori`) VALUES
(1, 'Pantai Takisung', 'Pelaihari', 200000, 1),
(2, 'Gunung Mawar', 'Banjarbaru', 150000, 2),
(3, 'Amanah Borneo Park', 'Banjarbaru', 250000, 3),
(6, 'Air Terjun Bajuin', 'Pelaihari', 100000, 6);

-- --------------------------------------------------------

--
-- Table structure for table `transaksi_kunjungan`
--

CREATE TABLE `transaksi_kunjungan` (
  `id_transaksi` int(11) NOT NULL,
  `tanggal` date DEFAULT NULL,
  `nama_pengunjung` varchar(150) DEFAULT NULL,
  `id_wisata` int(11) DEFAULT NULL,
  `jumlah_tiket` int(11) DEFAULT NULL,
  `total_bayar` double DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaksi_kunjungan`
--

INSERT INTO `transaksi_kunjungan` (`id_transaksi`, `tanggal`, `nama_pengunjung`, `id_wisata`, `jumlah_tiket`, `total_bayar`) VALUES
(1, '2025-12-22', 'Dedy', 2, 5, 1000000),
(2, '2025-12-23', 'Yeyen', 1, 3, 600000),
(3, '2025-12-24', 'Ica', 3, 7, 1750000),
(4, '2025-12-31', 'Erika', 6, 15, 1500000);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `kategori_wisata`
--
ALTER TABLE `kategori_wisata`
  ADD PRIMARY KEY (`id_kategori`);

--
-- Indexes for table `objek_wisata`
--
ALTER TABLE `objek_wisata`
  ADD PRIMARY KEY (`id_wisata`),
  ADD KEY `id_kategori` (`id_kategori`);

--
-- Indexes for table `transaksi_kunjungan`
--
ALTER TABLE `transaksi_kunjungan`
  ADD PRIMARY KEY (`id_transaksi`),
  ADD KEY `id_wisata` (`id_wisata`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `kategori_wisata`
--
ALTER TABLE `kategori_wisata`
  MODIFY `id_kategori` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `objek_wisata`
--
ALTER TABLE `objek_wisata`
  MODIFY `id_wisata` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `transaksi_kunjungan`
--
ALTER TABLE `transaksi_kunjungan`
  MODIFY `id_transaksi` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `objek_wisata`
--
ALTER TABLE `objek_wisata`
  ADD CONSTRAINT `objek_wisata_ibfk_1` FOREIGN KEY (`id_kategori`) REFERENCES `kategori_wisata` (`id_kategori`);

--
-- Constraints for table `transaksi_kunjungan`
--
ALTER TABLE `transaksi_kunjungan`
  ADD CONSTRAINT `transaksi_kunjungan_ibfk_1` FOREIGN KEY (`id_wisata`) REFERENCES `objek_wisata` (`id_wisata`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
