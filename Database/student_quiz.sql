-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Máy chủ: 127.0.0.1
-- Thời gian đã tạo: Th12 02, 2026 lúc 03:10 PM
-- Phiên bản máy phục vụ: 10.4.32-MariaDB
-- Phiên bản PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Cơ sở dữ liệu: `student_quiz`
--
CREATE DATABASE IF NOT EXISTS `student_quiz` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `student_quiz`;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `answer_options`
--

DROP TABLE IF EXISTS `answer_options`;
CREATE TABLE IF NOT EXISTS `answer_options` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `question_version_id` bigint(20) UNSIGNED NOT NULL,
  `content` text NOT NULL,
  `display_order` smallint(5) UNSIGNED NOT NULL,
  `is_correct` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_options_position` (`question_version_id`,`display_order`),
  UNIQUE KEY `uq_options_version_id` (`question_version_id`,`id`)
) ;

--
-- Đang đổ dữ liệu cho bảng `answer_options`
--

INSERT INTO `answer_options` (`id`, `question_version_id`, `content`, `display_order`, `is_correct`) VALUES
(1, 1, 'Demo 1', 1, 0),
(2, 1, 'Demo 2', 2, 1),
(3, 1, 'Demo 3', 3, 1),
(4, 1, 'Demo 4', 4, 0),
(5, 2, 'Hải Phòng', 1, 0),
(6, 2, 'Đà Nẵng', 2, 0),
(7, 2, 'Hà Nội', 3, 1),
(8, 2, 'Huế', 4, 0),
(9, 3, 'Tây Á', 1, 0),
(10, 3, 'Đông Nam Á', 2, 1),
(11, 3, 'Đông Á', 3, 0),
(12, 3, 'Nam Á', 4, 0),
(13, 4, '3 quốc gia', 1, 1),
(14, 4, '4 quốc gia', 2, 0),
(15, 4, '2 quốc gia', 3, 0),
(16, 4, '5 quốc gia', 4, 0),
(17, 5, 'Thái Lan', 1, 1),
(18, 5, 'Trung Quốc', 2, 0),
(19, 5, 'Lào', 3, 0),
(20, 5, 'Campuchia', 4, 0),
(21, 6, 'Ngọc Linh', 1, 0),
(22, 6, 'Ba Vì', 2, 0),
(23, 6, 'Bạch Mã', 3, 0),
(24, 6, 'Fansipan', 4, 1),
(25, 7, 'Trường Sơn Bắc', 1, 0),
(26, 7, 'Hoàng Liên Sơn', 2, 1),
(27, 7, 'Đông Triều', 3, 0),
(28, 7, 'Tam Đảo', 4, 0),
(29, 8, 'Đồng bằng sông Hồng', 1, 0),
(30, 8, 'Đồng bằng sông Cửu Long', 2, 1),
(31, 8, 'Đồng bằng sông Mã', 3, 0),
(32, 8, 'Đồng bằng sông Cả', 4, 0),
(33, 9, 'Sông Đà và sông Lô', 1, 0),
(34, 9, 'Sông Tiền và sông Hậu', 2, 1),
(35, 9, 'Sông Lam và sông La', 3, 0),
(36, 9, 'Sông Mã và sông Chu', 4, 0),
(37, 10, 'Sông Hồng và sông Thái Bình', 1, 1),
(38, 10, 'Sông Đồng Nai và sông Bé', 2, 0),
(39, 10, 'Sông Mã và sông Cả', 3, 0),
(40, 10, 'Sông Tiền và sông Hậu', 4, 0),
(41, 11, 'Nhiệt đới ẩm gió mùa', 1, 1),
(42, 11, 'Hoang mạc khô nóng', 2, 0),
(43, 11, 'Ôn đới hải dương', 3, 0),
(44, 11, 'Hàn đới', 4, 0),
(45, 12, 'Mùa thu khô quanh năm', 1, 0),
(46, 12, 'Mùa đông lạnh', 2, 1),
(47, 12, 'Mùa hè khô nóng', 3, 0),
(48, 12, 'Mùa hè lạnh', 4, 0),
(49, 13, 'Đất phèn', 1, 0),
(50, 13, 'Đất cát ven biển', 2, 0),
(51, 13, 'Đất đỏ bazan', 3, 1),
(52, 13, 'Đất mặn', 4, 0),
(53, 14, 'Cà phê', 1, 1),
(54, 14, 'Cói', 2, 0),
(55, 14, 'Đay', 3, 0),
(56, 14, 'Mía', 4, 0),
(57, 15, 'Nghệ An', 1, 0),
(58, 15, 'Thanh Hóa', 2, 0),
(59, 15, 'Quảng Ninh', 3, 1),
(60, 15, 'Khánh Hòa', 4, 0),
(61, 16, 'Phong Nha – Kẻ Bàng', 1, 1),
(62, 16, 'Ba Bể', 2, 0),
(63, 16, 'Cát Tiên', 3, 0),
(64, 16, 'Cúc Phương', 4, 0),
(65, 17, 'Huế và Vinh', 1, 0),
(66, 17, 'Đà Nẵng và Quy Nhơn', 2, 0),
(67, 17, 'Huế và Đà Nẵng', 3, 1),
(68, 17, 'Hà Nội và Hải Phòng', 4, 0),
(69, 18, 'Sông Hàn', 1, 0),
(70, 18, 'Sông Thu Bồn', 2, 0),
(71, 18, 'Sông Sài Gòn', 3, 0),
(72, 18, 'Sông Hương', 4, 1),
(73, 19, 'Sông Lam', 1, 0),
(74, 19, 'Sông Lô', 2, 0),
(75, 19, 'Sông Hàn', 3, 1),
(76, 19, 'Sông Hương', 4, 0),
(77, 20, 'Cô Tô', 1, 0),
(78, 20, 'Cát Bà', 2, 0),
(79, 20, 'Phú Quốc', 3, 1),
(80, 20, 'Lý Sơn', 4, 0),
(81, 21, 'Vịnh Thái Lan', 1, 0),
(82, 21, 'Vịnh Ba Tư', 2, 0),
(83, 21, 'Vịnh Bắc Bộ', 3, 1),
(84, 21, 'Vịnh Bengal', 4, 0),
(85, 22, 'Hoàng Liên Sơn', 1, 0),
(86, 22, 'Trường Sơn', 2, 1),
(87, 22, 'Ngân Sơn', 3, 0),
(88, 22, 'Tam Đảo', 4, 0),
(89, 23, 'Hồ nước ngọt tự nhiên', 1, 1),
(90, 23, 'Hồ miệng núi lửa đang hoạt động', 2, 0),
(91, 23, 'Hồ chứa nhân tạo', 3, 0),
(92, 23, 'Hồ nước mặn ven biển', 4, 0),
(93, 24, 'Sông Cả', 1, 0),
(94, 24, 'Sông Lô', 2, 0),
(95, 24, 'Sông Mã', 3, 0),
(96, 24, 'Sông Đà', 4, 1),
(97, 25, 'Mùa đông có tuyết', 1, 0),
(98, 25, 'Mùa mưa', 2, 0),
(99, 25, 'Mùa bão ở miền Bắc', 3, 0),
(100, 25, 'Mùa khô', 4, 1),
(101, 26, 'Ấn Độ Dương', 1, 0),
(102, 26, 'Đại Tây Dương', 2, 0),
(103, 26, 'Bắc Băng Dương', 3, 0),
(104, 26, 'Thái Bình Dương', 4, 1),
(105, 27, 'Các vua Lý', 1, 0),
(106, 27, 'Các vua Trần', 2, 0),
(107, 27, 'Các vua Nguyễn', 3, 0),
(108, 27, 'Các vua Hùng', 4, 1),
(109, 28, 'An Dương Vương', 1, 1),
(110, 28, 'Đinh Bộ Lĩnh', 2, 0),
(111, 28, 'Lê Đại Hành', 3, 0),
(112, 28, 'Ngô Quyền', 4, 0),
(113, 29, '542', 1, 0),
(114, 29, '938', 2, 0),
(115, 29, '248', 3, 0),
(116, 29, '40', 4, 1),
(117, 30, '544', 1, 0),
(118, 30, '40', 2, 0),
(119, 30, '722', 3, 0),
(120, 30, '248', 4, 1),
(121, 31, 'Mai Thúc Loan', 1, 0),
(122, 31, 'Lý Bí', 2, 1),
(123, 31, 'Phùng Hưng', 3, 0),
(124, 31, 'Khúc Thừa Dụ', 4, 0),
(125, 32, 'Lê Lợi', 1, 0),
(126, 32, 'Quang Trung', 2, 0),
(127, 32, 'Trần Hưng Đạo', 3, 0),
(128, 32, 'Ngô Quyền', 4, 1),
(129, 33, 'Lê Hoàn', 1, 0),
(130, 33, 'Lý Công Uẩn', 2, 0),
(131, 33, 'Đinh Bộ Lĩnh', 3, 1),
(132, 33, 'Ngô Xương Văn', 4, 0),
(133, 34, 'Đại Việt', 1, 0),
(134, 34, 'Vạn Xuân', 2, 0),
(135, 34, 'Đại Cồ Việt', 3, 1),
(136, 34, 'Đại Nam', 4, 0),
(137, 35, 'Lê Thánh Tông', 1, 0),
(138, 35, 'Lý Thái Tổ', 2, 1),
(139, 35, 'Lý Thánh Tông', 3, 0),
(140, 35, 'Trần Thái Tông', 4, 0),
(141, 36, 'Thăng Long', 1, 1),
(142, 36, 'Phú Xuân', 2, 0),
(143, 36, 'Cổ Loa', 3, 0),
(144, 36, 'Tây Đô', 4, 0),
(145, 37, '1070', 1, 1),
(146, 37, '1225', 2, 0),
(147, 37, '1010', 3, 0),
(148, 37, '1076', 4, 0),
(149, 38, 'Nguyễn Huệ', 1, 0),
(150, 38, 'Trần Quốc Tuấn', 2, 0),
(151, 38, 'Lý Thường Kiệt', 3, 1),
(152, 38, 'Nguyễn Trãi', 4, 0),
(153, 39, '4 cuộc', 1, 0),
(154, 39, '1 cuộc', 2, 0),
(155, 39, '2 cuộc', 3, 0),
(156, 39, '3 cuộc', 4, 1),
(157, 40, 'Lê Quý Đôn', 1, 0),
(158, 40, 'Trần Quốc Tuấn', 2, 1),
(159, 40, 'Lý Thường Kiệt', 3, 0),
(160, 40, 'Nguyễn Trãi', 4, 0),
(161, 41, 'Hồ Quý Ly', 1, 1),
(162, 41, 'Hồ Hán Thương', 2, 0),
(163, 41, 'Lê Thái Tổ', 3, 0),
(164, 41, 'Trần Nghệ Tông', 4, 0),
(165, 42, 'Nguyễn Huệ', 1, 0),
(166, 42, 'Lê Lợi', 2, 1),
(167, 42, 'Trương Định', 3, 0),
(168, 42, 'Phan Đình Phùng', 4, 0),
(169, 43, 'Nguyễn Bỉnh Khiêm', 1, 0),
(170, 43, 'Lê Quý Đôn', 2, 0),
(171, 43, 'Nguyễn Du', 3, 0),
(172, 43, 'Nguyễn Trãi', 4, 1),
(173, 44, 'Nhà Nguyễn', 1, 0),
(174, 44, 'Nhà Lê sơ', 2, 1),
(175, 44, 'Nhà Trần', 3, 0),
(176, 44, 'Nhà Lý', 4, 0),
(177, 45, '1858', 1, 0),
(178, 45, '1789', 2, 1),
(179, 45, '1771', 3, 0),
(180, 45, '1802', 4, 0),
(181, 46, 'Tự Đức', 1, 0),
(182, 46, 'Nguyễn Ánh', 2, 1),
(183, 46, 'Nguyễn Huệ', 3, 0),
(184, 46, 'Minh Mạng', 4, 0),
(185, 47, 'Phan Bội Châu', 1, 1),
(186, 47, 'Nguyễn Thái Học', 2, 0),
(187, 47, 'Hoàng Hoa Thám', 3, 0),
(188, 47, 'Phan Châu Trinh', 4, 0),
(189, 48, '1945', 1, 0),
(190, 48, '1925', 2, 0),
(191, 48, '1930', 3, 1),
(192, 48, '1941', 4, 0),
(193, 49, 'Quảng trường Lam Sơn', 1, 0),
(194, 49, 'Quảng trường Đông Kinh Nghĩa Thục', 2, 0),
(195, 49, 'Quảng trường Ba Đình', 3, 1),
(196, 49, 'Quảng trường Ngọ Môn', 4, 0),
(197, 50, '7/5/1954', 1, 1),
(198, 50, '30/4/1975', 2, 0),
(199, 50, '2/9/1945', 3, 0),
(200, 50, '19/8/1945', 4, 0),
(201, 51, 'Đại hội VII', 1, 0),
(202, 51, 'Đại hội V', 2, 0),
(203, 51, 'Đại hội IV', 3, 0),
(204, 51, 'Đại hội VI', 4, 1),
(205, 52, 'Demo', 1, 0),
(206, 52, 'Demo', 2, 1),
(207, 52, 'Demo', 3, 0),
(208, 52, 'Demo', 4, 0),
(209, 53, 'Demo', 1, 1),
(210, 53, 'Demo 1', 2, 0),
(211, 53, 'Demo 2', 3, 0),
(212, 53, 'Demo 3', 4, 0),
(213, 54, 'Đồng bằng sông Hồng', 1, 0),
(214, 54, 'Đồng bằng sông Cửu Long', 2, 1),
(215, 54, 'Đồng bằng sông Mã', 3, 0),
(216, 54, 'Đồng bằng sông Cả', 4, 0);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `attempts`
--

DROP TABLE IF EXISTS `attempts`;
CREATE TABLE IF NOT EXISTS `attempts` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `exam_id` bigint(20) UNSIGNED NOT NULL,
  `test_version_id` bigint(20) UNSIGNED NOT NULL,
  `student_id` bigint(20) UNSIGNED DEFAULT NULL,
  `guest_session_id` bigint(20) UNSIGNED DEFAULT NULL,
  `attempt_no` smallint(5) UNSIGNED NOT NULL,
  `started_at` datetime(6) NOT NULL,
  `deadline_at` datetime(6) NOT NULL,
  `finished_at` datetime(6) DEFAULT NULL,
  `status` varchar(12) NOT NULL DEFAULT 'IN_PROGRESS',
  `correct_count` smallint(5) UNSIGNED DEFAULT NULL,
  `score` decimal(5,2) DEFAULT NULL,
  `active_slot` tinyint(4) GENERATED ALWAYS AS (case when `status` = 'IN_PROGRESS' then 1 else NULL end) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_attempts_student_no` (`exam_id`,`student_id`,`attempt_no`),
  UNIQUE KEY `uq_attempts_guest_no` (`exam_id`,`guest_session_id`,`attempt_no`),
  UNIQUE KEY `uq_attempts_student_active` (`exam_id`,`student_id`,`active_slot`),
  UNIQUE KEY `uq_attempts_guest_active` (`exam_id`,`guest_session_id`,`active_slot`),
  KEY `ix_attempts_expiration` (`status`,`deadline_at`),
  KEY `ix_attempts_student_history` (`student_id`,`started_at`),
  KEY `fk_attempts_exam_version` (`exam_id`,`test_version_id`),
  KEY `fk_attempts_guest` (`guest_session_id`)
) ;

--
-- Đang đổ dữ liệu cho bảng `attempts`
--

INSERT INTO `attempts` (`id`, `exam_id`, `test_version_id`, `student_id`, `guest_session_id`, `attempt_no`, `started_at`, `deadline_at`, `finished_at`, `status`, `correct_count`, `score`) VALUES
(1, 1, 18, 2, NULL, 1, '2026-11-30 07:01:31.632181', '2026-11-30 07:31:31.632181', '2026-11-30 07:02:55.779767', 'SUBMITTED', 6, 2.00),
(2, 1, 18, 3, NULL, 1, '2026-11-30 07:05:06.854752', '2026-11-30 07:35:06.854752', '2026-11-30 07:05:10.482274', 'SUBMITTED', 0, 0.00),
(3, 2, 18, 2, NULL, 1, '2026-11-30 07:24:08.213296', '2026-11-30 07:54:08.213296', '2026-11-30 07:26:02.392584', 'SUBMITTED', 3, 1.00);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `attempt_answers`
--

DROP TABLE IF EXISTS `attempt_answers`;
CREATE TABLE IF NOT EXISTS `attempt_answers` (
  `attempt_id` bigint(20) UNSIGNED NOT NULL,
  `question_id` bigint(20) UNSIGNED NOT NULL,
  `question_version_id` bigint(20) UNSIGNED NOT NULL,
  `option_id` bigint(20) UNSIGNED NOT NULL,
  `saved_at` datetime(6) NOT NULL,
  PRIMARY KEY (`attempt_id`,`question_id`,`option_id`),
  KEY `fk_answers_assigned_question` (`attempt_id`,`question_id`,`question_version_id`),
  KEY `fk_answers_option` (`question_version_id`,`option_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `attempt_answers`
--

INSERT INTO `attempt_answers` (`attempt_id`, `question_id`, `question_version_id`, `option_id`, `saved_at`) VALUES
(1, 2, 2, 8, '2026-11-30 07:02:02.957346'),
(1, 4, 4, 16, '2026-11-30 07:01:55.691866'),
(1, 7, 7, 27, '2026-11-30 07:02:12.879906'),
(1, 10, 10, 40, '2026-11-30 07:01:43.357137'),
(1, 11, 11, 43, '2026-11-30 07:02:39.365443'),
(1, 12, 12, 47, '2026-11-30 07:02:20.380201'),
(1, 13, 13, 52, '2026-11-30 07:02:43.074567'),
(1, 14, 14, 56, '2026-11-30 07:02:05.599926'),
(1, 17, 17, 68, '2026-11-30 07:01:49.212328'),
(1, 21, 21, 81, '2026-11-30 07:01:40.710194'),
(1, 23, 23, 90, '2026-11-30 07:02:45.070962'),
(1, 24, 24, 95, '2026-11-30 07:02:01.114964'),
(1, 26, 26, 102, '2026-11-30 07:01:44.924691'),
(1, 27, 27, 107, '2026-11-30 07:01:51.892027'),
(1, 28, 28, 111, '2026-11-30 07:01:46.453754'),
(1, 29, 29, 115, '2026-11-30 07:02:17.637092'),
(1, 30, 30, 117, '2026-11-30 07:01:57.700682'),
(1, 31, 31, 122, '2026-11-30 07:01:39.028507'),
(1, 32, 32, 127, '2026-11-30 07:01:37.324879'),
(1, 35, 35, 140, '2026-11-30 07:02:31.998239'),
(1, 36, 36, 142, '2026-11-30 07:02:37.480930'),
(1, 38, 38, 151, '2026-11-30 07:02:29.836702'),
(1, 42, 42, 166, '2026-11-30 07:01:53.778064'),
(1, 43, 43, 171, '2026-11-30 07:02:41.122205'),
(1, 45, 45, 180, '2026-11-30 07:02:07.673925'),
(1, 46, 46, 182, '2026-11-30 07:02:34.070730'),
(1, 47, 47, 185, '2026-11-30 07:02:26.380152'),
(1, 49, 49, 195, '2026-11-30 07:02:14.844968'),
(1, 51, 51, 202, '2026-11-30 07:01:33.358194'),
(1, 54, 54, 215, '2026-11-30 07:02:23.208394'),
(3, 20, 20, 79, '2026-11-30 07:24:41.906290'),
(3, 22, 22, 86, '2026-11-30 07:24:38.930018'),
(3, 39, 39, 156, '2026-11-30 07:24:37.731868'),
(3, 54, 54, 213, '2026-11-30 07:24:40.916094');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `attempt_questions`
--

DROP TABLE IF EXISTS `attempt_questions`;
CREATE TABLE IF NOT EXISTS `attempt_questions` (
  `attempt_id` bigint(20) UNSIGNED NOT NULL,
  `question_id` bigint(20) UNSIGNED NOT NULL,
  `question_version_id` bigint(20) UNSIGNED NOT NULL,
  `display_order` smallint(5) UNSIGNED NOT NULL,
  PRIMARY KEY (`attempt_id`,`question_id`),
  UNIQUE KEY `uq_aq_position` (`attempt_id`,`display_order`),
  UNIQUE KEY `uq_aq_version` (`attempt_id`,`question_id`,`question_version_id`),
  KEY `fk_aq_question_version` (`question_id`,`question_version_id`)
) ;

--
-- Đang đổ dữ liệu cho bảng `attempt_questions`
--

INSERT INTO `attempt_questions` (`attempt_id`, `question_id`, `question_version_id`, `display_order`) VALUES
(1, 2, 2, 14),
(1, 4, 4, 11),
(1, 7, 7, 17),
(1, 10, 10, 5),
(1, 11, 11, 27),
(1, 12, 12, 20),
(1, 13, 13, 29),
(1, 14, 14, 15),
(1, 17, 17, 8),
(1, 21, 21, 4),
(1, 23, 23, 30),
(1, 24, 24, 13),
(1, 26, 26, 6),
(1, 27, 27, 9),
(1, 28, 28, 7),
(1, 29, 29, 19),
(1, 30, 30, 12),
(1, 31, 31, 3),
(1, 32, 32, 2),
(1, 35, 35, 24),
(1, 36, 36, 26),
(1, 38, 38, 23),
(1, 42, 42, 10),
(1, 43, 43, 28),
(1, 45, 45, 16),
(1, 46, 46, 25),
(1, 47, 47, 22),
(1, 49, 49, 18),
(1, 51, 51, 1),
(1, 54, 54, 21),
(2, 4, 4, 20),
(2, 5, 5, 23),
(2, 6, 6, 5),
(2, 7, 7, 13),
(2, 11, 11, 19),
(2, 12, 12, 15),
(2, 14, 14, 6),
(2, 15, 15, 18),
(2, 16, 16, 30),
(2, 17, 17, 9),
(2, 21, 21, 3),
(2, 22, 22, 8),
(2, 25, 25, 24),
(2, 26, 26, 26),
(2, 27, 27, 2),
(2, 29, 29, 28),
(2, 30, 30, 29),
(2, 31, 31, 7),
(2, 32, 32, 25),
(2, 34, 34, 11),
(2, 38, 38, 4),
(2, 40, 40, 17),
(2, 43, 43, 16),
(2, 44, 44, 14),
(2, 45, 45, 27),
(2, 47, 47, 21),
(2, 48, 48, 1),
(2, 49, 49, 10),
(2, 50, 50, 12),
(2, 54, 54, 22),
(3, 2, 2, 26),
(3, 3, 3, 18),
(3, 4, 4, 21),
(3, 5, 5, 22),
(3, 9, 9, 9),
(3, 10, 10, 3),
(3, 12, 12, 28),
(3, 13, 13, 23),
(3, 14, 14, 29),
(3, 15, 15, 25),
(3, 16, 16, 20),
(3, 17, 17, 14),
(3, 18, 18, 4),
(3, 20, 20, 13),
(3, 22, 22, 19),
(3, 24, 24, 7),
(3, 26, 26, 27),
(3, 27, 27, 12),
(3, 28, 28, 30),
(3, 30, 30, 6),
(3, 31, 31, 17),
(3, 32, 32, 8),
(3, 33, 33, 24),
(3, 34, 34, 15),
(3, 37, 37, 2),
(3, 39, 39, 1),
(3, 41, 41, 10),
(3, 45, 45, 16),
(3, 47, 47, 5),
(3, 54, 54, 11);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `exams`
--

DROP TABLE IF EXISTS `exams`;
CREATE TABLE IF NOT EXISTS `exams` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(30) NOT NULL,
  `title` varchar(200) NOT NULL,
  `description` text DEFAULT NULL,
  `test_version_id` bigint(20) UNSIGNED DEFAULT NULL,
  `access_mode` varchar(12) NOT NULL DEFAULT 'RESTRICTED',
  `allow_guests` tinyint(1) NOT NULL DEFAULT 0,
  `status` varchar(12) NOT NULL DEFAULT 'DRAFT',
  `opens_at` datetime(6) DEFAULT NULL,
  `closes_at` datetime(6) DEFAULT NULL,
  `duration_minutes` smallint(5) UNSIGNED NOT NULL,
  `max_attempts` smallint(5) UNSIGNED NOT NULL DEFAULT 1,
  `draw_scope` varchar(12) DEFAULT NULL,
  `answer_review_policy` varchar(12) NOT NULL DEFAULT 'SCORE_ONLY',
  `created_by` bigint(20) UNSIGNED NOT NULL,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_exams_code` (`code`),
  UNIQUE KEY `uq_exams_id_version` (`id`,`test_version_id`),
  KEY `ix_exams_access_schedule` (`status`,`access_mode`,`opens_at`),
  KEY `fk_exams_test_version` (`test_version_id`),
  KEY `fk_exams_creator` (`created_by`)
) ;

--
-- Đang đổ dữ liệu cho bảng `exams`
--

INSERT INTO `exams` (`id`, `code`, `title`, `description`, `test_version_id`, `access_mode`, `allow_guests`, `status`, `opens_at`, `closes_at`, `duration_minutes`, `max_attempts`, `draw_scope`, `answer_review_policy`, `created_by`, `created_at`) VALUES
(1, 'BT-AC32FA16E7CE4297BB01', 'Bài kiểm tra demo hệ thống', 'Demo 1', 18, 'PUBLIC', 0, 'CLOSED', '2026-11-30 06:59:00.000000', '2026-11-30 07:49:00.000000', 30, 1, 'PER_ATTEMPT', 'SCORE_ONLY', 1, '2026-11-30 07:01:06.000000'),
(2, 'BT-151BBFD194B04B5B8299', 'Bài thi Demo 2', '', 18, 'RESTRICTED', 0, 'PUBLISHED', '2026-11-30 07:23:00.000000', '2026-11-30 07:53:00.000000', 30, 1, 'PER_ATTEMPT', 'SCORE_ONLY', 1, '2026-11-30 07:23:36.000000');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `exam_guest_totals`
--

DROP TABLE IF EXISTS `exam_guest_totals`;
CREATE TABLE IF NOT EXISTS `exam_guest_totals` (
  `exam_id` bigint(20) UNSIGNED NOT NULL,
  `finished_count` bigint(20) UNSIGNED NOT NULL,
  `expired_count` bigint(20) UNSIGNED NOT NULL,
  `score_sum` decimal(20,2) NOT NULL,
  PRIMARY KEY (`exam_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `exam_passwords`
--

DROP TABLE IF EXISTS `exam_passwords`;
CREATE TABLE IF NOT EXISTS `exam_passwords` (
  `exam_id` bigint(20) UNSIGNED NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  PRIMARY KEY (`exam_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `exam_passwords`
--

INSERT INTO `exam_passwords` (`exam_id`, `password_hash`) VALUES
(2, 'pbkdf2-sha256$600000$y11hAIfCGym2jfxErmT9iw$AMrmA0Z8GkmvN7l4wVpzOSATZPXHHsTP2QmUub3qmpQ');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `exam_permissions`
--

DROP TABLE IF EXISTS `exam_permissions`;
CREATE TABLE IF NOT EXISTS `exam_permissions` (
  `exam_id` bigint(20) UNSIGNED NOT NULL,
  `student_id` bigint(20) UNSIGNED NOT NULL,
  `granted_by` bigint(20) UNSIGNED NOT NULL,
  `granted_at` datetime(6) NOT NULL,
  `revoked_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`exam_id`,`student_id`),
  KEY `ix_permissions_student` (`student_id`,`revoked_at`),
  KEY `fk_permissions_grantor` (`granted_by`)
) ;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `exam_question_pool`
--

DROP TABLE IF EXISTS `exam_question_pool`;
CREATE TABLE IF NOT EXISTS `exam_question_pool` (
  `exam_id` bigint(20) UNSIGNED NOT NULL,
  `question_id` bigint(20) UNSIGNED NOT NULL,
  `question_version_id` bigint(20) UNSIGNED NOT NULL,
  `display_order` smallint(5) UNSIGNED DEFAULT NULL,
  PRIMARY KEY (`exam_id`,`question_id`),
  UNIQUE KEY `uq_pool_position` (`exam_id`,`display_order`),
  KEY `fk_pool_question_version` (`question_id`,`question_version_id`)
) ;

--
-- Đang đổ dữ liệu cho bảng `exam_question_pool`
--

INSERT INTO `exam_question_pool` (`exam_id`, `question_id`, `question_version_id`, `display_order`) VALUES
(1, 2, 2, NULL),
(1, 3, 3, NULL),
(1, 4, 4, NULL),
(1, 5, 5, NULL),
(1, 6, 6, NULL),
(1, 7, 7, NULL),
(1, 9, 9, NULL),
(1, 10, 10, NULL),
(1, 11, 11, NULL),
(1, 12, 12, NULL),
(1, 13, 13, NULL),
(1, 14, 14, NULL),
(1, 15, 15, NULL),
(1, 16, 16, NULL),
(1, 17, 17, NULL),
(1, 18, 18, NULL),
(1, 19, 19, NULL),
(1, 20, 20, NULL),
(1, 21, 21, NULL),
(1, 22, 22, NULL),
(1, 23, 23, NULL),
(1, 24, 24, NULL),
(1, 25, 25, NULL),
(1, 26, 26, NULL),
(1, 27, 27, NULL),
(1, 28, 28, NULL),
(1, 29, 29, NULL),
(1, 30, 30, NULL),
(1, 31, 31, NULL),
(1, 32, 32, NULL),
(1, 33, 33, NULL),
(1, 34, 34, NULL),
(1, 35, 35, NULL),
(1, 36, 36, NULL),
(1, 37, 37, NULL),
(1, 38, 38, NULL),
(1, 39, 39, NULL),
(1, 40, 40, NULL),
(1, 41, 41, NULL),
(1, 42, 42, NULL),
(1, 43, 43, NULL),
(1, 44, 44, NULL),
(1, 45, 45, NULL),
(1, 46, 46, NULL),
(1, 47, 47, NULL),
(1, 48, 48, NULL),
(1, 49, 49, NULL),
(1, 50, 50, NULL),
(1, 51, 51, NULL),
(1, 54, 54, 1),
(2, 2, 2, NULL),
(2, 3, 3, NULL),
(2, 4, 4, NULL),
(2, 5, 5, NULL),
(2, 6, 6, NULL),
(2, 7, 7, NULL),
(2, 9, 9, NULL),
(2, 10, 10, NULL),
(2, 11, 11, NULL),
(2, 12, 12, NULL),
(2, 13, 13, NULL),
(2, 14, 14, NULL),
(2, 15, 15, NULL),
(2, 16, 16, NULL),
(2, 17, 17, NULL),
(2, 18, 18, NULL),
(2, 19, 19, NULL),
(2, 20, 20, NULL),
(2, 21, 21, NULL),
(2, 22, 22, NULL),
(2, 23, 23, NULL),
(2, 24, 24, NULL),
(2, 25, 25, NULL),
(2, 26, 26, NULL),
(2, 27, 27, NULL),
(2, 28, 28, NULL),
(2, 29, 29, NULL),
(2, 30, 30, NULL),
(2, 31, 31, NULL),
(2, 32, 32, NULL),
(2, 33, 33, NULL),
(2, 34, 34, NULL),
(2, 35, 35, NULL),
(2, 36, 36, NULL),
(2, 37, 37, NULL),
(2, 38, 38, NULL),
(2, 39, 39, NULL),
(2, 40, 40, NULL),
(2, 41, 41, NULL),
(2, 42, 42, NULL),
(2, 43, 43, NULL),
(2, 44, 44, NULL),
(2, 45, 45, NULL),
(2, 46, 46, NULL),
(2, 47, 47, NULL),
(2, 48, 48, NULL),
(2, 49, 49, NULL),
(2, 50, 50, NULL),
(2, 51, 51, NULL),
(2, 54, 54, 1);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `guest_sessions`
--

DROP TABLE IF EXISTS `guest_sessions`;
CREATE TABLE IF NOT EXISTS `guest_sessions` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `token_hash` binary(32) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_guest_token_hash` (`token_hash`)
) ;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `questions`
--

DROP TABLE IF EXISTS `questions`;
CREATE TABLE IF NOT EXISTS `questions` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `subject_id` bigint(20) UNSIGNED NOT NULL,
  `created_by` bigint(20) UNSIGNED NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `archived_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_questions_subject_archive` (`subject_id`,`archived_at`),
  KEY `fk_questions_creator` (`created_by`)
) ;

--
-- Đang đổ dữ liệu cho bảng `questions`
--

INSERT INTO `questions` (`id`, `subject_id`, `created_by`, `created_at`, `archived_at`) VALUES
(1, 1, 1, '2026-11-28 05:33:47.000000', NULL),
(2, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(3, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(4, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(5, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(6, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(7, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(8, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(9, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(10, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(11, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(12, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(13, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(14, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(15, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(16, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(17, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(18, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(19, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(20, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(21, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(22, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(23, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(24, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(25, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(26, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(27, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(28, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(29, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(30, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(31, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(32, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(33, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(34, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(35, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(36, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(37, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(38, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(39, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(40, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(41, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(42, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(43, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(44, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(45, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(46, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(47, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(48, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(49, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(50, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(51, 2, 1, '2026-11-28 06:50:04.000000', NULL),
(52, 2, 1, '2026-11-28 07:38:40.000000', NULL),
(53, 2, 1, '2026-11-28 07:42:22.000000', NULL),
(54, 2, 1, '2026-11-28 08:00:00.000000', NULL);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `question_versions`
--

DROP TABLE IF EXISTS `question_versions`;
CREATE TABLE IF NOT EXISTS `question_versions` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `question_id` bigint(20) UNSIGNED NOT NULL,
  `version_no` int(10) UNSIGNED NOT NULL,
  `topic_id` bigint(20) UNSIGNED DEFAULT NULL,
  `difficulty` varchar(10) DEFAULT NULL,
  `content` text NOT NULL,
  `question_type` varchar(16) NOT NULL DEFAULT 'SINGLE_CHOICE',
  `status` varchar(10) NOT NULL DEFAULT 'DRAFT',
  `created_by` bigint(20) UNSIGNED NOT NULL,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_qv_question_version` (`question_id`,`version_no`),
  UNIQUE KEY `uq_qv_question_id` (`question_id`,`id`),
  KEY `fk_qv_topic` (`topic_id`),
  KEY `fk_qv_creator` (`created_by`)
) ;

--
-- Đang đổ dữ liệu cho bảng `question_versions`
--

INSERT INTO `question_versions` (`id`, `question_id`, `version_no`, `topic_id`, `difficulty`, `content`, `question_type`, `status`, `created_by`, `created_at`) VALUES
(1, 1, 1, 1, 'MEDIUM', 'Demo', 'MULTIPLE_CHOICE', 'READY', 1, '2026-11-28 05:33:47.000000'),
(2, 2, 1, 2, 'MEDIUM', 'Thủ đô của Việt Nam là thành phố nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(3, 3, 1, 2, 'HARD', 'Việt Nam nằm ở khu vực nào của châu Á?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(4, 4, 1, 2, 'HARD', 'Việt Nam có đường biên giới trên đất liền với bao nhiêu quốc gia?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(5, 5, 1, 2, 'MEDIUM', 'Quốc gia nào sau đây không có biên giới trên đất liền với Việt Nam?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(6, 6, 1, 2, 'MEDIUM', 'Đỉnh núi cao nhất Việt Nam là đỉnh nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(7, 7, 1, 2, 'MEDIUM', 'Đỉnh Fansipan thuộc dãy núi nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(8, 8, 1, 2, 'MEDIUM', 'Đồng bằng nào có diện tích lớn nhất Việt Nam?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(9, 9, 1, 2, 'MEDIUM', 'Hai nhánh chính của sông Mekong khi vào Việt Nam được gọi là gì?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(10, 10, 1, 2, 'MEDIUM', 'Hệ thống sông nào bồi đắp chủ yếu nên đồng bằng Bắc Bộ?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(11, 11, 1, 2, 'MEDIUM', 'Kiểu khí hậu chủ yếu của Việt Nam là gì?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(12, 12, 1, 2, 'MEDIUM', 'Gió mùa Đông Bắc làm cho miền Bắc Việt Nam có mùa nào rõ rệt?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(13, 13, 1, 2, 'MEDIUM', 'Loại đất đặc trưng, thuận lợi cho trồng cà phê ở Tây Nguyên là gì?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(14, 14, 1, 2, 'MEDIUM', 'Cây công nghiệp lâu năm nổi bật của Tây Nguyên là cây nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(15, 15, 1, 2, 'MEDIUM', 'Vịnh Hạ Long nằm ven biển tỉnh nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(16, 16, 1, 2, 'MEDIUM', 'Hang Sơn Đoòng thuộc hệ thống hang động trong vườn quốc gia nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(17, 17, 1, 2, 'MEDIUM', 'Đèo Hải Vân nằm giữa hai thành phố nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(18, 18, 1, 2, 'MEDIUM', 'Con sông nào chảy qua trung tâm thành phố Huế?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(19, 19, 1, 2, 'MEDIUM', 'Con sông nào chảy qua trung tâm thành phố Đà Nẵng, có cầu Rồng bắc qua?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(20, 20, 1, 2, 'MEDIUM', 'Đảo nào có diện tích lớn nhất Việt Nam?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(21, 21, 1, 2, 'MEDIUM', 'Vịnh nào nằm giữa miền Bắc Việt Nam và miền Nam Trung Quốc?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(22, 22, 1, 2, 'MEDIUM', 'Dãy núi nào kéo dài dọc phía tây của nhiều địa phương miền Trung Việt Nam?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(23, 23, 1, 2, 'MEDIUM', 'Hồ Ba Bể nổi tiếng thuộc loại hồ nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(24, 24, 1, 2, 'MEDIUM', 'Nhà máy thủy điện Hòa Bình được xây dựng trên sông nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(25, 25, 1, 2, 'MEDIUM', 'Hiện tượng xâm nhập mặn ở đồng bằng sông Cửu Long thường nghiêm trọng hơn vào mùa nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(26, 26, 1, 2, 'MEDIUM', 'Biển Đông thuộc đại dương nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(27, 27, 1, 2, 'MEDIUM', 'Theo truyền thống lịch sử Việt Nam, nhà nước Văn Lang do ai đứng đầu?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(28, 28, 1, 2, 'MEDIUM', 'Ai là người đứng đầu nhà nước Âu Lạc?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(29, 29, 1, 2, 'MEDIUM', 'Khởi nghĩa Hai Bà Trưng bùng nổ vào năm nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(30, 30, 1, 2, 'MEDIUM', 'Bà Triệu lãnh đạo cuộc khởi nghĩa chống chính quyền Đông Ngô vào năm nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(31, 31, 1, 2, 'MEDIUM', 'Ai đặt tên nước là Vạn Xuân vào thế kỷ VI?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(32, 32, 1, 2, 'MEDIUM', 'Ai lãnh đạo chiến thắng Bạch Đằng năm 938?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(33, 33, 1, 2, 'MEDIUM', 'Ai dẹp loạn 12 sứ quân và lập ra nhà Đinh?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(34, 34, 1, 2, 'MEDIUM', 'Quốc hiệu nước ta dưới thời Đinh Tiên Hoàng là gì?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(35, 35, 1, 2, 'MEDIUM', 'Vị vua nào ban Chiếu dời đô năm 1010?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(36, 36, 1, 2, 'MEDIUM', 'Năm 1010, kinh đô được dời từ Hoa Lư đến đâu?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(37, 37, 1, 2, 'MEDIUM', 'Văn Miếu ở Thăng Long được xây dựng lần đầu vào năm nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(38, 38, 1, 2, 'MEDIUM', 'Ai gắn liền với cuộc kháng chiến chống Tống thời Lý năm 1075–1077?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(39, 39, 1, 2, 'MEDIUM', 'Nhà Trần đã tổ chức bao nhiêu cuộc kháng chiến chống quân Mông – Nguyên trong thế kỷ XIII?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(40, 40, 1, 2, 'MEDIUM', 'Tác phẩm Hịch tướng sĩ gắn liền với nhân vật lịch sử nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(41, 41, 1, 2, 'MEDIUM', 'Ai là người sáng lập nhà Hồ năm 1400?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(42, 42, 1, 2, 'MEDIUM', 'Ai là người lãnh đạo cuộc khởi nghĩa Lam Sơn?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(43, 43, 1, 2, 'MEDIUM', 'Ai là tác giả Bình Ngô đại cáo?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(44, 44, 1, 2, 'MEDIUM', 'Bộ luật Hồng Đức gắn liền với triều đại nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(45, 45, 1, 2, 'MEDIUM', 'Chiến thắng Ngọc Hồi – Đống Đa diễn ra vào năm nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(46, 46, 1, 2, 'MEDIUM', 'Vị vua nào lấy niên hiệu Gia Long khi thành lập triều Nguyễn năm 1802?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(47, 47, 1, 2, 'MEDIUM', 'Phong trào Đông Du gắn liền với nhà yêu nước nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(48, 48, 1, 2, 'MEDIUM', 'Đảng Cộng sản Việt Nam được thành lập vào năm nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(49, 49, 1, 2, 'MEDIUM', 'Chủ tịch Hồ Chí Minh đọc Tuyên ngôn Độc lập ngày 2/9/1945 tại đâu?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(50, 50, 1, 2, 'MEDIUM', 'Chiến thắng Điện Biên Phủ kết thúc vào ngày nào?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(51, 51, 1, 2, 'MEDIUM', 'Đại hội nào của Đảng Cộng sản Việt Nam khởi xướng công cuộc Đổi mới năm 1986?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 06:50:04.000000'),
(52, 52, 1, 2, 'MEDIUM', 'Demo', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 07:38:40.000000'),
(53, 53, 1, 2, 'MEDIUM', 'Demo', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 07:42:23.000000'),
(54, 54, 1, 2, 'MEDIUM', 'Đồng bằng nào có diện tích lớn nhất Việt Nam?', 'SINGLE_CHOICE', 'READY', 1, '2026-11-28 08:00:00.000000');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `subjects`
--

DROP TABLE IF EXISTS `subjects`;
CREATE TABLE IF NOT EXISTS `subjects` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(30) NOT NULL,
  `name` varchar(150) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_subjects_code` (`code`),
  UNIQUE KEY `uq_subjects_name` (`name`)
) ;

--
-- Đang đổ dữ liệu cho bảng `subjects`
--

INSERT INTO `subjects` (`id`, `code`, `name`, `is_active`, `created_at`) VALUES
(1, 'VN09', 'Lập trình web', 1, '2026-11-28 05:08:21.000000'),
(2, 'MH-B05786DE', 'Lịch sử và địa lý', 1, '2026-11-28 06:37:53.000000');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `subject_topics`
--

DROP TABLE IF EXISTS `subject_topics`;
CREATE TABLE IF NOT EXISTS `subject_topics` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `subject_id` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(150) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_topics_subject_name` (`subject_id`,`name`)
) ;

--
-- Đang đổ dữ liệu cho bảng `subject_topics`
--

INSERT INTO `subject_topics` (`id`, `subject_id`, `name`, `is_active`) VALUES
(1, 1, 'Thi giữa học kì 1', 1),
(2, 2, 'Lịch Sử và địa lý Việt Nam', 1);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `test_private_questions`
--

DROP TABLE IF EXISTS `test_private_questions`;
CREATE TABLE IF NOT EXISTS `test_private_questions` (
  `question_id` bigint(20) UNSIGNED NOT NULL,
  `template_id` bigint(20) UNSIGNED NOT NULL,
  PRIMARY KEY (`question_id`),
  KEY `fk_tpq_template` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `test_private_questions`
--

INSERT INTO `test_private_questions` (`question_id`, `template_id`) VALUES
(52, 1),
(53, 1),
(54, 1);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `test_question_overrides`
--

DROP TABLE IF EXISTS `test_question_overrides`;
CREATE TABLE IF NOT EXISTS `test_question_overrides` (
  `test_version_id` bigint(20) UNSIGNED NOT NULL,
  `source_question_id` bigint(20) UNSIGNED NOT NULL,
  `question_version_id` bigint(20) UNSIGNED DEFAULT NULL,
  PRIMARY KEY (`test_version_id`,`source_question_id`),
  UNIQUE KEY `uq_tqo_selected_version` (`test_version_id`,`question_version_id`),
  KEY `fk_tqo_source` (`source_question_id`),
  KEY `fk_tqo_question_version` (`question_version_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `test_question_overrides`
--

INSERT INTO `test_question_overrides` (`test_version_id`, `source_question_id`, `question_version_id`) VALUES
(5, 23, NULL),
(8, 52, NULL),
(9, 52, NULL),
(10, 52, NULL),
(10, 53, NULL),
(11, 2, NULL),
(11, 52, NULL),
(11, 53, NULL),
(12, 2, NULL),
(12, 3, NULL),
(12, 52, NULL),
(12, 53, NULL),
(13, 3, NULL),
(13, 52, NULL),
(13, 53, NULL),
(14, 52, NULL),
(14, 53, NULL),
(15, 52, NULL),
(15, 53, NULL),
(16, 52, NULL),
(16, 53, NULL),
(17, 52, NULL),
(17, 53, NULL),
(18, 52, NULL),
(18, 53, NULL),
(7, 52, 52),
(9, 53, 53),
(18, 8, 54);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `test_selection_rules`
--

DROP TABLE IF EXISTS `test_selection_rules`;
CREATE TABLE IF NOT EXISTS `test_selection_rules` (
  `test_version_id` bigint(20) UNSIGNED NOT NULL,
  `question_count` smallint(5) UNSIGNED NOT NULL,
  `topic_id` bigint(20) UNSIGNED DEFAULT NULL,
  `difficulty` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`test_version_id`),
  KEY `fk_rules_topic` (`topic_id`)
) ;

--
-- Đang đổ dữ liệu cho bảng `test_selection_rules`
--

INSERT INTO `test_selection_rules` (`test_version_id`, `question_count`, `topic_id`, `difficulty`) VALUES
(1, 50, 2, NULL),
(2, 50, 2, NULL),
(3, 40, 2, NULL),
(4, 30, 2, NULL),
(5, 30, 2, NULL),
(6, 30, 2, NULL),
(7, 30, 2, NULL),
(8, 30, 2, NULL),
(9, 30, 2, NULL),
(10, 30, 2, NULL),
(11, 30, 2, NULL),
(12, 30, 2, NULL),
(13, 30, 2, NULL),
(14, 30, 2, NULL),
(15, 30, 2, NULL),
(16, 30, 2, NULL),
(17, 30, 2, NULL),
(18, 30, 2, NULL);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `test_templates`
--

DROP TABLE IF EXISTS `test_templates`;
CREATE TABLE IF NOT EXISTS `test_templates` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `subject_id` bigint(20) UNSIGNED NOT NULL,
  `title` varchar(200) NOT NULL,
  `description` text DEFAULT NULL,
  `created_by` bigint(20) UNSIGNED NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `archived_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_templates_subject_archive` (`subject_id`,`archived_at`),
  KEY `fk_templates_creator` (`created_by`)
) ;

--
-- Đang đổ dữ liệu cho bảng `test_templates`
--

INSERT INTO `test_templates` (`id`, `subject_id`, `title`, `description`, `created_by`, `created_at`, `archived_at`) VALUES
(1, 2, 'Đề kiểm tra phần Lịch sử và Địa Lý Việt Nam', NULL, 1, '2026-11-28 06:51:50.000000', NULL);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `test_versions`
--

DROP TABLE IF EXISTS `test_versions`;
CREATE TABLE IF NOT EXISTS `test_versions` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `template_id` bigint(20) UNSIGNED NOT NULL,
  `version_no` int(10) UNSIGNED NOT NULL,
  `selection_mode` varchar(10) NOT NULL DEFAULT 'FIXED',
  `status` varchar(10) NOT NULL DEFAULT 'DRAFT',
  `created_by` bigint(20) UNSIGNED NOT NULL,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_tv_template_version` (`template_id`,`version_no`),
  KEY `fk_tv_creator` (`created_by`)
) ;

--
-- Đang đổ dữ liệu cho bảng `test_versions`
--

INSERT INTO `test_versions` (`id`, `template_id`, `version_no`, `selection_mode`, `status`, `created_by`, `created_at`) VALUES
(1, 1, 1, 'RANDOM', 'READY', 1, '2026-11-28 06:51:50.000000'),
(2, 1, 2, 'RANDOM', 'READY', 1, '2026-11-28 07:25:34.000000'),
(3, 1, 3, 'RANDOM', 'READY', 1, '2026-11-28 07:25:53.000000'),
(4, 1, 4, 'RANDOM', 'READY', 1, '2026-11-28 07:26:11.000000'),
(5, 1, 5, 'RANDOM', 'READY', 1, '2026-11-28 07:37:09.000000'),
(6, 1, 6, 'RANDOM', 'READY', 1, '2026-11-28 07:37:14.000000'),
(7, 1, 7, 'RANDOM', 'READY', 1, '2026-11-28 07:38:40.000000'),
(8, 1, 8, 'RANDOM', 'READY', 1, '2026-11-28 07:41:52.000000'),
(9, 1, 9, 'RANDOM', 'READY', 1, '2026-11-28 07:42:22.000000'),
(10, 1, 10, 'RANDOM', 'READY', 1, '2026-11-28 07:42:34.000000'),
(11, 1, 11, 'RANDOM', 'READY', 1, '2026-11-28 07:42:44.000000'),
(12, 1, 12, 'RANDOM', 'READY', 1, '2026-11-28 07:42:49.000000'),
(13, 1, 13, 'RANDOM', 'READY', 1, '2026-11-28 07:42:52.000000'),
(14, 1, 14, 'RANDOM', 'READY', 1, '2026-11-28 07:42:55.000000'),
(15, 1, 15, 'RANDOM', 'READY', 1, '2026-11-28 07:48:21.000000'),
(16, 1, 16, 'RANDOM', 'READY', 1, '2026-11-28 07:58:13.000000'),
(17, 1, 17, 'RANDOM', 'READY', 1, '2026-11-28 07:59:32.000000'),
(18, 1, 18, 'RANDOM', 'READY', 1, '2026-11-28 08:00:00.000000');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `test_version_questions`
--

DROP TABLE IF EXISTS `test_version_questions`;
CREATE TABLE IF NOT EXISTS `test_version_questions` (
  `test_version_id` bigint(20) UNSIGNED NOT NULL,
  `question_id` bigint(20) UNSIGNED NOT NULL,
  `question_version_id` bigint(20) UNSIGNED NOT NULL,
  `display_order` smallint(5) UNSIGNED NOT NULL,
  PRIMARY KEY (`test_version_id`,`question_id`),
  UNIQUE KEY `uq_tvq_position` (`test_version_id`,`display_order`),
  KEY `fk_tvq_question_version` (`question_id`,`question_version_id`)
) ;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE IF NOT EXISTS `users` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `full_name` varchar(150) NOT NULL,
  `role` varchar(10) NOT NULL DEFAULT 'STUDENT',
  `status` varchar(10) NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_users_username` (`username`)
) ;

--
-- Đang đổ dữ liệu cho bảng `users`
--

INSERT INTO `users` (`id`, `username`, `password_hash`, `full_name`, `role`, `status`, `created_at`) VALUES
(1, 'dung1510', 'pbkdf2-sha256$600000$Oi/3Vu+QRcGsexwGL64ChA$I/HKeo2WKUWOUdxXklVevUZho0xYoyk8HN5Jrvsy+8E', 'Dung Nguyen', 'ADMIN', 'ACTIVE', '2026-11-28 00:25:56.000000'),
(2, 'huong123', 'pbkdf2-sha256$600000$3D8pD0zM95gq2BgzZj/+ew$LhDXZvKYvWaxnPPxrMm5sXkr1vt+M8ePNIxXKhM0m88', 'Nguyễn Thị Hương', 'STUDENT', 'ACTIVE', '2026-11-28 08:02:07.000000'),
(3, 'duy1510', 'pbkdf2-sha256$600000$TRnwOrcbnazF5+ZE27PxUw$+qitZ+HJ0nEFOwQUfC3xWh6P1UjDHwAvmn2Ez5fLp1Q', 'Hoàng Duy', 'STUDENT', 'ACTIVE', '2026-11-30 07:05:01.000000');

--
-- Các ràng buộc cho các bảng đã đổ
--

--
-- Các ràng buộc cho bảng `answer_options`
--
ALTER TABLE `answer_options`
  ADD CONSTRAINT `fk_options_version` FOREIGN KEY (`question_version_id`) REFERENCES `question_versions` (`id`);

--
-- Các ràng buộc cho bảng `attempts`
--
ALTER TABLE `attempts`
  ADD CONSTRAINT `fk_attempts_exam_version` FOREIGN KEY (`exam_id`,`test_version_id`) REFERENCES `exams` (`id`, `test_version_id`),
  ADD CONSTRAINT `fk_attempts_guest` FOREIGN KEY (`guest_session_id`) REFERENCES `guest_sessions` (`id`),
  ADD CONSTRAINT `fk_attempts_student` FOREIGN KEY (`student_id`) REFERENCES `users` (`id`);

--
-- Các ràng buộc cho bảng `attempt_answers`
--
ALTER TABLE `attempt_answers`
  ADD CONSTRAINT `fk_answers_assigned_question` FOREIGN KEY (`attempt_id`,`question_id`,`question_version_id`) REFERENCES `attempt_questions` (`attempt_id`, `question_id`, `question_version_id`),
  ADD CONSTRAINT `fk_answers_option` FOREIGN KEY (`question_version_id`,`option_id`) REFERENCES `answer_options` (`question_version_id`, `id`);

--
-- Các ràng buộc cho bảng `attempt_questions`
--
ALTER TABLE `attempt_questions`
  ADD CONSTRAINT `fk_aq_attempt` FOREIGN KEY (`attempt_id`) REFERENCES `attempts` (`id`),
  ADD CONSTRAINT `fk_aq_question_version` FOREIGN KEY (`question_id`,`question_version_id`) REFERENCES `question_versions` (`question_id`, `id`);

--
-- Các ràng buộc cho bảng `exams`
--
ALTER TABLE `exams`
  ADD CONSTRAINT `fk_exams_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_exams_test_version` FOREIGN KEY (`test_version_id`) REFERENCES `test_versions` (`id`);

--
-- Các ràng buộc cho bảng `exam_guest_totals`
--
ALTER TABLE `exam_guest_totals`
  ADD CONSTRAINT `fk_guest_totals_exam` FOREIGN KEY (`exam_id`) REFERENCES `exams` (`id`);

--
-- Các ràng buộc cho bảng `exam_passwords`
--
ALTER TABLE `exam_passwords`
  ADD CONSTRAINT `fk_exam_password_exam` FOREIGN KEY (`exam_id`) REFERENCES `exams` (`id`);

--
-- Các ràng buộc cho bảng `exam_permissions`
--
ALTER TABLE `exam_permissions`
  ADD CONSTRAINT `fk_permissions_exam` FOREIGN KEY (`exam_id`) REFERENCES `exams` (`id`),
  ADD CONSTRAINT `fk_permissions_grantor` FOREIGN KEY (`granted_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_permissions_student` FOREIGN KEY (`student_id`) REFERENCES `users` (`id`);

--
-- Các ràng buộc cho bảng `exam_question_pool`
--
ALTER TABLE `exam_question_pool`
  ADD CONSTRAINT `fk_pool_exam` FOREIGN KEY (`exam_id`) REFERENCES `exams` (`id`),
  ADD CONSTRAINT `fk_pool_question_version` FOREIGN KEY (`question_id`,`question_version_id`) REFERENCES `question_versions` (`question_id`, `id`);

--
-- Các ràng buộc cho bảng `questions`
--
ALTER TABLE `questions`
  ADD CONSTRAINT `fk_questions_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_questions_subject` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`id`);

--
-- Các ràng buộc cho bảng `question_versions`
--
ALTER TABLE `question_versions`
  ADD CONSTRAINT `fk_qv_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_qv_question` FOREIGN KEY (`question_id`) REFERENCES `questions` (`id`),
  ADD CONSTRAINT `fk_qv_topic` FOREIGN KEY (`topic_id`) REFERENCES `subject_topics` (`id`);

--
-- Các ràng buộc cho bảng `subject_topics`
--
ALTER TABLE `subject_topics`
  ADD CONSTRAINT `fk_topics_subject` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`id`);

--
-- Các ràng buộc cho bảng `test_private_questions`
--
ALTER TABLE `test_private_questions`
  ADD CONSTRAINT `fk_tpq_question` FOREIGN KEY (`question_id`) REFERENCES `questions` (`id`),
  ADD CONSTRAINT `fk_tpq_template` FOREIGN KEY (`template_id`) REFERENCES `test_templates` (`id`);

--
-- Các ràng buộc cho bảng `test_question_overrides`
--
ALTER TABLE `test_question_overrides`
  ADD CONSTRAINT `fk_tqo_question_version` FOREIGN KEY (`question_version_id`) REFERENCES `question_versions` (`id`),
  ADD CONSTRAINT `fk_tqo_source` FOREIGN KEY (`source_question_id`) REFERENCES `questions` (`id`),
  ADD CONSTRAINT `fk_tqo_test_version` FOREIGN KEY (`test_version_id`) REFERENCES `test_versions` (`id`);

--
-- Các ràng buộc cho bảng `test_selection_rules`
--
ALTER TABLE `test_selection_rules`
  ADD CONSTRAINT `fk_rules_test_version` FOREIGN KEY (`test_version_id`) REFERENCES `test_versions` (`id`),
  ADD CONSTRAINT `fk_rules_topic` FOREIGN KEY (`topic_id`) REFERENCES `subject_topics` (`id`);

--
-- Các ràng buộc cho bảng `test_templates`
--
ALTER TABLE `test_templates`
  ADD CONSTRAINT `fk_templates_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_templates_subject` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`id`);

--
-- Các ràng buộc cho bảng `test_versions`
--
ALTER TABLE `test_versions`
  ADD CONSTRAINT `fk_tv_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_tv_template` FOREIGN KEY (`template_id`) REFERENCES `test_templates` (`id`);

--
-- Các ràng buộc cho bảng `test_version_questions`
--
ALTER TABLE `test_version_questions`
  ADD CONSTRAINT `fk_tvq_question_version` FOREIGN KEY (`question_id`,`question_version_id`) REFERENCES `question_versions` (`question_id`, `id`),
  ADD CONSTRAINT `fk_tvq_test_version` FOREIGN KEY (`test_version_id`) REFERENCES `test_versions` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
