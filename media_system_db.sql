-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 19, 2025 at 09:28 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `media_system_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `activity_log`
--

CREATE TABLE `activity_log` (
  `LogID` int(11) NOT NULL,
  `UserID` int(11) DEFAULT NULL,
  `ActivityType` varchar(50) DEFAULT NULL,
  `Description` text DEFAULT NULL,
  `IPAddress` varchar(45) DEFAULT NULL,
  `CreatedAt` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `activity_log`
--

INSERT INTO `activity_log` (`LogID`, `UserID`, `ActivityType`, `Description`, `IPAddress`, `CreatedAt`) VALUES
(1, 1, 'USER_CREATED', 'Created user: editor', NULL, '2025-11-03 13:53:30'),
(2, 1, 'USER_CREATED', 'Created user: Author', NULL, '2025-11-04 06:53:51'),
(3, 1, 'USER_CREATED', 'Created user: Reader', NULL, '2025-11-04 06:55:20'),
(4, 1, 'PASSWORD_RESET', 'Reset password for user: admin', NULL, '2025-11-06 05:27:09'),
(5, 1, 'USER_UPDATED', 'Updated user: visitor', NULL, '2025-12-01 07:29:44'),
(6, 1, 'USER_DELETED', 'Deleted user: visitor', NULL, '2025-12-01 07:29:58'),
(7, 1, 'USER_CREATED', 'Created user: Reader', NULL, '2025-12-16 14:35:00'),
(8, 1, 'USER_UPDATED', 'Updated user: Reader', NULL, '2025-12-16 14:43:15');

-- --------------------------------------------------------

--
-- Table structure for table `advertisements`
--

CREATE TABLE `advertisements` (
  `ad_id` int(11) NOT NULL,
  `title` varchar(255) NOT NULL,
  `description` text DEFAULT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `target_url` varchar(255) NOT NULL,
  `position` enum('Header','Sidebar','Footer','In-Content') DEFAULT 'Sidebar',
  `status` enum('Active','Paused','Completed') DEFAULT 'Active',
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `budget` decimal(10,2) DEFAULT 0.00,
  `clicks` int(11) DEFAULT 0,
  `impressions` int(11) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `advertisements`
--

INSERT INTO `advertisements` (`ad_id`, `title`, `description`, `image_url`, `target_url`, `position`, `status`, `start_date`, `end_date`, `budget`, `clicks`, `impressions`, `created_at`) VALUES
(1, 'MTN NTUCIKWE', 'Mucuruzi,waruziko ubu ushobora kugurisha amayinite,pake na mega avuye ku mafaranga wishyuwe kuri MoMopay code ugahabwa komisiyo ya 3%. Kanda *182*8*2*4# ukurikize amabwiriza.', 'https://www.bing.com/images/search?q=mtn+momo.jpg&id=FFFAA1372D1787A83B7620E1D2F7949CF7E2C6A2&FORM=IQFRBA', 'https://www.bing.com/ck/a?!&&p=39358a9f1eba33928570b6f3586b0ffb642e7cc52fc209bac62f4702dbe2ee08JmltdHM9MTc2MjY0NjQwMA&ptn=3&ver=2&hsh=4&fclid=16106ebe-320d-6069-1165-7aba33316145&psq=MTN+MOMO.JPG&u=a1aHR0cHM6Ly9tb21vLm10bi5jb20vaG9tZS1wYWdlLw', 'Footer', 'Active', '2025-01-01', '2025-12-30', 15.00, 0, 0, '2025-11-10 06:02:52');

-- --------------------------------------------------------

--
-- Table structure for table `article`
--

CREATE TABLE `article` (
  `articleID` int(11) NOT NULL,
  `Title` varchar(255) NOT NULL,
  `content` text NOT NULL,
  `category` varchar(100) NOT NULL,
  `Price` decimal(10,2) NOT NULL,
  `status` enum('draft','published','archived','') NOT NULL,
  `createdAt` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `article`
--

INSERT INTO `article` (`articleID`, `Title`, `content`, `category`, `Price`, `status`, `createdAt`) VALUES
(2, 'Artificial Intelligence Transforms Health Industry', 'Content loaded for article: Artificial Intelligence Transforms Health Industry', 'NEWS', 45.00, 'draft', '2025-11-11 18:04:25');

-- --------------------------------------------------------

--
-- Table structure for table `category`
--

CREATE TABLE `category` (
  `ID` int(11) NOT NULL,
  `category` varchar(150) NOT NULL,
  `descriptions` text NOT NULL,
  `URL` varchar(255) NOT NULL,
  `createdAt` datetime NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `category`
--

INSERT INTO `category` (`ID`, `category`, `descriptions`, `URL`, `createdAt`) VALUES
(1, 'NEWS', 'updates', 'https://igihe.com/amakuru/', '2025-10-30 00:00:00');

-- --------------------------------------------------------

--
-- Table structure for table `comments`
--

CREATE TABLE `comments` (
  `comment_id` int(11) NOT NULL,
  `article_id` int(11) NOT NULL,
  `user_id` int(11) DEFAULT NULL,
  `user_name` varchar(100) NOT NULL,
  `user_email` varchar(100) NOT NULL,
  `comment_text` text NOT NULL,
  `status` enum('Pending','Approved','Rejected') DEFAULT 'Pending',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `comments`
--

INSERT INTO `comments` (`comment_id`, `article_id`, `user_id`, `user_name`, `user_email`, `comment_text`, `status`, `created_at`) VALUES
(1, 2, NULL, 'neza', 'neza@gmail.com', 'Thanks for sharing this information. Looking forward to more content!', 'Approved', '2025-11-10 05:18:35');

-- --------------------------------------------------------

--
-- Table structure for table `tags`
--

CREATE TABLE `tags` (
  `tag_id` int(11) NOT NULL,
  `tag_name` varchar(50) NOT NULL,
  `slug` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tags`
--

INSERT INTO `tags` (`tag_id`, `tag_name`, `slug`, `description`, `created_at`) VALUES
(1, 'Technology', 'implroving your coding skills', 'practice regulary like daily even if it\'s just for a short period', '2025-11-06 08:04:53'),
(4, 'SOFTWARE DEVELOPMENT', 'Information Technology', 'Coding skills as a success factor for a society', '2025-11-08 16:20:09');

-- --------------------------------------------------------

--
-- Table structure for table `user`
--

CREATE TABLE `user` (
  `userID` int(11) NOT NULL,
  `username` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `email` varchar(255) NOT NULL,
  `fullName` varchar(255) NOT NULL,
  `role` enum('admin','author','editor','reader','') NOT NULL,
  `date` timestamp NOT NULL DEFAULT current_timestamp(),
  `lastLogin` datetime NOT NULL DEFAULT current_timestamp(),
  `IsActive` tinyint(1) DEFAULT 1,
  `LastUpdated` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `user`
--

INSERT INTO `user` (`userID`, `username`, `password`, `email`, `fullName`, `role`, `date`, `lastLogin`, `IsActive`, `LastUpdated`) VALUES
(1, 'admin', 'admin123', 'admin300@yahoo.com', 'Yemima NIYONSHUTI', 'admin', '2025-10-24 21:00:00', '2025-10-25 20:11:58', 1, '2025-11-06 05:27:07'),
(2, 'Editor', 'editor123', 'edita@gmail.com', 'Honoline INEZA', 'editor', '2025-11-03 13:53:28', '2025-11-03 16:53:28', 1, '2025-11-25 13:28:16'),
(3, 'Author', 'author123', 'author@yahoo.com', 'author', 'author', '2025-11-04 06:53:49', '2025-11-04 09:53:49', 1, '2025-11-04 06:53:49'),
(4, 'Reader', 'reader123', 'reader@gmail.com', 'content viewer', 'reader', '2025-11-04 06:55:19', '2025-11-04 09:55:19', 1, '2025-11-04 06:55:19'),
(6, 'Reader', 'Reader123', 'reader@gmail.com', 'content viewer', 'reader', '2025-12-16 14:26:25', '2025-12-16 17:26:25', 1, '2025-12-16 14:35:37');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `activity_log`
--
ALTER TABLE `activity_log`
  ADD PRIMARY KEY (`LogID`),
  ADD KEY `fk_activity_log_user` (`UserID`);

--
-- Indexes for table `advertisements`
--
ALTER TABLE `advertisements`
  ADD PRIMARY KEY (`ad_id`);

--
-- Indexes for table `article`
--
ALTER TABLE `article`
  ADD PRIMARY KEY (`articleID`);

--
-- Indexes for table `category`
--
ALTER TABLE `category`
  ADD PRIMARY KEY (`ID`);

--
-- Indexes for table `comments`
--
ALTER TABLE `comments`
  ADD PRIMARY KEY (`comment_id`),
  ADD KEY `fk_comments_article` (`article_id`),
  ADD KEY `fk_comments_user` (`user_id`);

--
-- Indexes for table `tags`
--
ALTER TABLE `tags`
  ADD PRIMARY KEY (`tag_id`),
  ADD UNIQUE KEY `tag_name` (`tag_name`),
  ADD UNIQUE KEY `slug` (`slug`);

--
-- Indexes for table `user`
--
ALTER TABLE `user`
  ADD PRIMARY KEY (`userID`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `activity_log`
--
ALTER TABLE `activity_log`
  MODIFY `LogID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `advertisements`
--
ALTER TABLE `advertisements`
  MODIFY `ad_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `article`
--
ALTER TABLE `article`
  MODIFY `articleID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `category`
--
ALTER TABLE `category`
  MODIFY `ID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `comments`
--
ALTER TABLE `comments`
  MODIFY `comment_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `tags`
--
ALTER TABLE `tags`
  MODIFY `tag_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `user`
--
ALTER TABLE `user`
  MODIFY `userID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `activity_log`
--
ALTER TABLE `activity_log`
  ADD CONSTRAINT `activity_log_ibfk_1` FOREIGN KEY (`UserID`) REFERENCES `user` (`userID`),
  ADD CONSTRAINT `fk_activity_log_user` FOREIGN KEY (`UserID`) REFERENCES `user` (`userID`) ON DELETE CASCADE;

--
-- Constraints for table `comments`
--
ALTER TABLE `comments`
  ADD CONSTRAINT `fk_comments_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`articleID`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_comments_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`userID`) ON DELETE SET NULL;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
