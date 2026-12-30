-- phpMyAdmin SQL Dump
-- version 5.1.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jun 05, 2023 at 09:28 AM
-- Server version: 10.4.21-MariaDB
-- PHP Version: 8.0.10

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `inventory_management_system`
--

-- --------------------------------------------------------

--
-- Table structure for table `billing`
--

CREATE TABLE `billing` (
  `item_number` varchar(255) NOT NULL,
  `quantity` int(25) NOT NULL,
  `price` double(50,2) NOT NULL,
  `total_amount` double(50,2) NOT NULL,
  `id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------

--
-- Table structure for table `customers`
--

CREATE TABLE `customers` (
  `id` int(11) NOT NULL,
  `Name` varchar(255) NOT NULL,
  `PhoneNumber` varchar(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `customers`
--

INSERT INTO `customers` (`id`, `Name`, `PhoneNumber`) VALUES
(24, 'Shahzaib', '7070564601'),
(23, 'Rashid Makki', '7070564603'),
(25, 'Shadab', '9818977363'),
(26, 'Demo Customer 01', '0000000001'),
(27, 'Demo Customer 02', '0000000002'),
(28, 'Demo Customer 03', '0000000003'),
(29, 'Demo Customer 04', '0000000004'),
(30, 'Demo Customer 05', '0000000005'),
(31, 'Demo Customer 06', '0000000006'),
(32, 'Demo Customer 07', '0000000007'),
(33, 'Demo Customer 08', '0000000008');

-- --------------------------------------------------------

--
-- Table structure for table `inv_seq`
--

CREATE TABLE `inv_seq` (
  `next_not_cached_value` bigint(21) NOT NULL,
  `minimum_value` bigint(21) NOT NULL,
  `maximum_value` bigint(21) NOT NULL,
  `start_value` bigint(21) NOT NULL COMMENT 'start value when sequences is created or value if RESTART is used',
  `increment` bigint(21) NOT NULL COMMENT 'increment value',
  `cache_size` bigint(21) UNSIGNED NOT NULL,
  `cycle_option` tinyint(1) UNSIGNED NOT NULL COMMENT '0 if no cycles are allowed, 1 if the sequence should begin a new cycle when maximum_value is passed',
  `cycle_count` bigint(21) NOT NULL COMMENT 'How many cycles have been done'
) ENGINE=InnoDB;

--
-- Dumping data for table `inv_seq`
--

INSERT INTO `inv_seq` (`next_not_cached_value`, `minimum_value`, `maximum_value`, `start_value`, `increment`, `cache_size`, `cycle_option`, `cycle_count`) VALUES
(3001, 1, 99999999999999, 1, 1, 1000, 0, 0);

-- --------------------------------------------------------

--
-- Table structure for table `products`
--

CREATE TABLE `products` (
  `id` int(11) NOT NULL,
  `item_number` varchar(255) NOT NULL,
  `item_name` varchar(255) NOT NULL DEFAULT '',
  `item_group` varchar(255) NOT NULL,
  `quantity` int(11) NOT NULL,
  `price` double(50,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `products`
--

INSERT INTO `products` (`id`, `item_number`, `item_group`, `quantity`, `price`) VALUES
(1, 'AX123456', 'Shirts ', 60, 700.00),
(2, 'BX123456', 'Shirts', 100, 300.00),
(3, 'ZX123456', 'Shirts', 40, 800.00),
(4, 'DEMO-SH-001', 'Shirts', 40, 650.00),
(5, 'DEMO-SH-002', 'Shirts', 35, 820.00),
(6, 'DEMO-TR-001', 'Trousers', 28, 1200.00),
(7, 'DEMO-DR-001', 'Dresses', 22, 1800.00),
(8, 'DEMO-JK-001', 'Jackets', 14, 2500.00),
(9, 'DEMO-AC-001', 'Accessories', 60, 250.00),
(10, 'DEMO-SH-003', 'Shirts', 45, 950.00),
(11, 'DEMO-TR-002', 'Trousers', 30, 1450.00);

-- --------------------------------------------------------

--
-- Table structure for table `purchase`
--

CREATE TABLE `purchase` (
  `id` int(11) NOT NULL,
  `invoice` varchar(255) NOT NULL,
  `shop and address` varchar(1000) NOT NULL,
  `total_items` int(50) NOT NULL,
  `total_amount` double(50,2) NOT NULL,
  `date_of_purchase` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `purchase`
--

INSERT INTO `purchase` (`id`, `invoice`, `shop and address`, `total_items`, `total_amount`, `date_of_purchase`) VALUES
(1, '123XB123', 'AB, Yamuna Nagar,Delhi', 50, 200000.00, '30/05/2023'),
(2, 'babab', 'abbaban', 100, 100000.00, '29/05/2023'),
(3, 'DEMO-PO-001', 'Demo Textile Supply, Sample City', 50, 46000.00, '04/10/2026'),
(4, 'DEMO-PO-002', 'Demo Apparel Wholesale, Sample City', 80, 98500.00, '18/11/2026'),
(5, 'DEMO-PO-003', 'Demo Fashion Goods, Sample City', 45, 67000.00, '02/12/2026'),
(6, 'DEMO-PO-004', 'Demo Accessories Depot, Sample City', 120, 51500.00, '20/12/2026');

-- --------------------------------------------------------

--
-- Table structure for table `sales`
--

CREATE TABLE `sales` (
  `id` int(11) NOT NULL,
  `inv_num` varchar(255) NOT NULL,
  `cust_id` int(11) DEFAULT NULL,
  `price` double(50,2) NOT NULL,
  `quantity` int(11) NOT NULL,
  `total_amount` double(50,2) NOT NULL,
  `date` varchar(255) NOT NULL,
  `item_number` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `sales`
--

INSERT INTO `sales` (`id`, `inv_num`, `cust_id`, `price`, `quantity`, `total_amount`, `date`, `item_number`) VALUES
(28, 'INV-1', 23, 700.00, 4, 2800.00, '2023-06-03', 'AX123456'),
(29, 'INV-1', 23, 800.00, 2, 1600.00, '2023-06-03', 'ZX123456'),
(30, 'INV-2', 24, 700.00, 4, 2800.00, '2023-06-03', 'AX123456'),
(31, 'INV-3', 25, 900.00, 2, 1800.00, '2023-06-03', 'AX123456'),
(32, 'INV-3', 25, 800.00, 1, 800.00, '2023-06-03', 'ZX123456'),
(33, 'INV-4', 23, 700.00, 2, 1400.00, '2023-06-04', 'AX123456'),
(34, 'INV-5', 23, 300.00, 2, 600.00, '2023-06-04', 'BX123456'),
(35, 'INV-6', 26, 650.00, 2, 1300.00, '2026-10-04', 'DEMO-SH-001'),
(36, 'INV-6', 26, 1200.00, 1, 1200.00, '2026-10-04', 'DEMO-TR-001'),
(37, 'INV-6', 26, 250.00, 3, 750.00, '2026-10-04', 'DEMO-AC-001'),
(38, 'INV-7', 27, 820.00, 1, 820.00, '2026-11-18', 'DEMO-SH-002'),
(39, 'INV-7', 27, 2500.00, 1, 2500.00, '2026-11-18', 'DEMO-JK-001'),
(40, 'INV-7', 27, 950.00, 2, 1900.00, '2026-11-18', 'DEMO-SH-003'),
(41, 'INV-7', 27, 250.00, 2, 500.00, '2026-11-18', 'DEMO-AC-001'),
(42, 'INV-8', 28, 1200.00, 2, 2400.00, '2026-12-03', 'DEMO-TR-001'),
(43, 'INV-8', 28, 1800.00, 1, 1800.00, '2026-12-03', 'DEMO-DR-001'),
(44, 'INV-8', 28, 650.00, 3, 1950.00, '2026-12-03', 'DEMO-SH-001'),
(45, 'INV-8', 28, 250.00, 4, 1000.00, '2026-12-03', 'DEMO-AC-001'),
(46, 'INV-9', 29, 2500.00, 1, 2500.00, '2026-12-20', 'DEMO-JK-001'),
(47, 'INV-9', 29, 1450.00, 2, 2900.00, '2026-12-20', 'DEMO-TR-002'),
(48, 'INV-9', 29, 950.00, 1, 950.00, '2026-12-20', 'DEMO-SH-003'),
(49, 'INV-9', 29, 1800.00, 2, 3600.00, '2026-12-20', 'DEMO-DR-001');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`) VALUES
(1, 'admin', 'admin');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `billing`
--
ALTER TABLE `billing`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `customers`
--
ALTER TABLE `customers`
  ADD PRIMARY KEY (`PhoneNumber`),
  ADD UNIQUE KEY `id` (`id`);

--
-- Indexes for table `products`
--
ALTER TABLE `products`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `item_number` (`item_number`);

--
-- Indexes for table `purchase`
--
ALTER TABLE `purchase`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `sales`
--
ALTER TABLE `sales`
  ADD PRIMARY KEY (`id`),
  ADD KEY `cust_id` (`cust_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `billing`
--
ALTER TABLE `billing`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=63;

--
-- AUTO_INCREMENT for table `customers`
--
ALTER TABLE `customers`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=34;

--
-- AUTO_INCREMENT for table `products`
--
ALTER TABLE `products`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT for table `purchase`
--
ALTER TABLE `purchase`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `sales`
--
ALTER TABLE `sales`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=50;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

-- A pending order does not change stock or appear in the sales ledger.
CREATE TABLE `store_orders` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `order_number` varchar(40) NOT NULL,
  `cust_id` int(11) DEFAULT NULL,
  `status` varchar(16) NOT NULL DEFAULT 'PENDING',
  `total_amount` decimal(14,2) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `paid_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_number` (`order_number`),
  KEY `status_created_at` (`status`,`created_at`),
  CONSTRAINT `store_orders_customer_fk` FOREIGN KEY (`cust_id`) REFERENCES `customers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `store_order_items` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `order_id` int(11) NOT NULL,
  `product_id` int(11) NOT NULL,
  `item_number` varchar(255) NOT NULL,
  `quantity` int(11) NOT NULL,
  `unit_price` decimal(14,2) NOT NULL,
  `total_amount` decimal(14,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_product` (`order_id`,`product_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `store_order_items_order_fk` FOREIGN KEY (`order_id`) REFERENCES `store_orders` (`id`) ON DELETE CASCADE,
  CONSTRAINT `store_order_items_product_fk` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `store_order_items_quantity_positive` CHECK (`quantity` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `stock_movements` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `product_id` int(11) NOT NULL,
  `movement_type` varchar(8) NOT NULL,
  `quantity` int(11) NOT NULL,
  `reference_type` varchar(16) NOT NULL,
  `reference_id` int(11) DEFAULT NULL,
  `note` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `product_created_at` (`product_id`,`created_at`),
  KEY `reference` (`reference_type`,`reference_id`),
  CONSTRAINT `stock_movements_product_fk` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `stock_movements_quantity_positive` CHECK (`quantity` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `sales`
--
ALTER TABLE `sales`
  ADD CONSTRAINT `sales_ibfk_1` FOREIGN KEY (`cust_id`) REFERENCES `customers` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
