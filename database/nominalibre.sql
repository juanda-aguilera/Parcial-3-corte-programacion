-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 26-11-2026 a las 14:00:45
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `nominalibre`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `liquidacion`
--

CREATE TABLE `liquidacion` (
  `id` int(11) NOT NULL,
  `documento` varchar(10) NOT NULL,
  `periodo` char(7) NOT NULL,
  `fecha_liquidacion` date NOT NULL,
  `valor_base` decimal(14,2) NOT NULL,
  `horas_mes` int(11) NOT NULL DEFAULT 0,
  `pago` decimal(14,2) NOT NULL,
  `bono` decimal(14,2) NOT NULL,
  `total` decimal(14,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `liquidacion`
--

INSERT INTO `liquidacion` (`id`, `documento`, `periodo`, `fecha_liquidacion`, `valor_base`, `horas_mes`, `pago`, `bono`, `total`) VALUES
(1, '1012345678', '2026-11', '2026-11-30', 2700000.00, 0, 2900000.00, 203000.00, 3103000.00),
(2, '52123456', '2026-11', '2026-11-30', 2900000.00, 0, 2900000.00, 29000.00, 2929000.00),
(3, '1033221100', '2026-11', '2026-11-30', 22000.00, 182, 4125000.00, 412500.00, 4537500.00),
(5, '80765432', '2026-11', '2026-11-30', 9500000.00, 0, 8455000.00, 0.00, 8455000.00),
(10, '80765432', '2026-12', '2026-12-31', 9500000.00, 0, 8455000.00, 0.00, 8455000.00);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `trabajador`
--

CREATE TABLE `trabajador` (
  `documento` varchar(10) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `fecha_ingreso` date NOT NULL,
  `tipo` enum('PLANTA','CONTRATISTA','POR_HORAS') NOT NULL,
  `valor_base` decimal(14,2) NOT NULL,
  `horas_mes` int(11) NOT NULL DEFAULT 0
) ;

--
-- Volcado de datos para la tabla `trabajador`
--

INSERT INTO `trabajador` (`documento`, `nombre`, `fecha_ingreso`, `tipo`, `valor_base`, `horas_mes`) VALUES
('1012345678', 'Andrea Martínez', '2019-03-15', 'PLANTA', 2700000.00, 0),
('1033221100', 'Jorge Ramírez', '2014-06-30', 'POR_HORAS', 22000.00, 182),
('52123456', 'Carlos Rodríguez', '2024-12-01', 'PLANTA', 2900000.00, 0),
('80765432', 'Laura Gómez', '2025-01-10', 'CONTRATISTA', 9500000.00, 0);

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `liquidacion`
--
ALTER TABLE `liquidacion`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_trabajador_periodo` (`documento`,`periodo`);

--
-- Indices de la tabla `trabajador`
--
ALTER TABLE `trabajador`
  ADD PRIMARY KEY (`documento`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `liquidacion`
--
ALTER TABLE `liquidacion`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `liquidacion`
--
ALTER TABLE `liquidacion`
  ADD CONSTRAINT `fk_liquidacion_trabajador` FOREIGN KEY (`documento`) REFERENCES `trabajador` (`documento`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
