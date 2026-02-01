-- MySQL dump 10.13  Distrib 9.2.0, for macos15.2 (arm64)
--
-- Host: localhost    Database: fintrack
-- ------------------------------------------------------
-- Server version	9.2.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `audit_logs`
--

DROP TABLE IF EXISTS `audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `action` varchar(100) NOT NULL,
  `entity_type` varchar(100) NOT NULL,
  `entity_id` bigint DEFAULT NULL,
  `details` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_audit_user` (`user_id`),
  KEY `idx_audit_entity` (`entity_type`,`entity_id`),
  CONSTRAINT `fk_audit_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_logs`
--

LOCK TABLES `audit_logs` WRITE;
/*!40000 ALTER TABLE `audit_logs` DISABLE KEYS */;
INSERT INTO `audit_logs` VALUES (14,6,'TRANSACTION_CREATED','TRANSACTION',6,'Transaction created','2026-01-30 17:50:47'),(15,6,'TRANSACTION_CREATED','TRANSACTION',7,'Transaction created','2026-01-30 17:50:56'),(16,6,'TRANSACTION_CREATED','TRANSACTION',8,'Transaction created','2026-01-30 17:51:03'),(17,6,'TRANSACTION_CREATED','TRANSACTION',9,'Transaction created','2026-01-30 17:55:44'),(18,6,'TRANSACTION_CREATED','TRANSACTION',10,'Transaction created','2026-01-30 17:55:51'),(19,6,'TRANSACTION_CREATED','TRANSACTION',11,'Transaction created','2026-01-30 17:55:57'),(20,5,'LOGIN_SUCCESS','AUTH',NULL,'Login success','2026-01-30 17:56:34'),(21,5,'TRANSACTION_VALIDATED','TRANSACTION',6,'Transaction validated by manager','2026-01-30 17:57:13'),(22,5,'TRANSACTION_VALIDATED','TRANSACTION',7,'Transaction validated by manager','2026-01-30 17:57:22'),(23,5,'TRANSACTION_VALIDATED','TRANSACTION',8,'Transaction validated by manager','2026-01-30 17:57:27'),(24,5,'TRANSACTION_VALIDATED','TRANSACTION',9,'Transaction validated by manager','2026-01-30 17:57:31'),(25,4,'LOGIN_SUCCESS','AUTH',NULL,'Login success','2026-01-30 17:57:46'),(26,4,'LOGIN_SUCCESS','AUTH',NULL,'Login success','2026-01-30 17:58:24'),(27,4,'TRANSACTION_FINALIZED','TRANSACTION',6,'Transaction finalized by admin','2026-01-30 17:58:50'),(28,4,'TRANSACTION_FINALIZED','TRANSACTION',7,'Transaction finalized by admin','2026-01-30 17:58:58');
/*!40000 ALTER TABLE `audit_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transaction_validations`
--

DROP TABLE IF EXISTS `transaction_validations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transaction_validations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `transaction_id` bigint NOT NULL,
  `validator_id` bigint NOT NULL,
  `role` enum('ADMIN','MANAGER','COMPTABLE') NOT NULL,
  `status_before` enum('EN_ATTENTE','VALIDEE','FINALISEE') NOT NULL,
  `status_after` enum('EN_ATTENTE','VALIDEE','FINALISEE') NOT NULL,
  `validated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_validation_transaction` (`transaction_id`),
  KEY `fk_validation_user` (`validator_id`),
  CONSTRAINT `fk_validation_transaction` FOREIGN KEY (`transaction_id`) REFERENCES `transactions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_validation_user` FOREIGN KEY (`validator_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transaction_validations`
--

LOCK TABLES `transaction_validations` WRITE;
/*!40000 ALTER TABLE `transaction_validations` DISABLE KEYS */;
INSERT INTO `transaction_validations` VALUES (6,6,5,'MANAGER','EN_ATTENTE','VALIDEE','2026-01-30 17:57:13'),(7,7,5,'MANAGER','EN_ATTENTE','VALIDEE','2026-01-30 17:57:22'),(8,8,5,'MANAGER','EN_ATTENTE','VALIDEE','2026-01-30 17:57:27'),(9,9,5,'MANAGER','EN_ATTENTE','VALIDEE','2026-01-30 17:57:31'),(10,6,4,'ADMIN','VALIDEE','FINALISEE','2026-01-30 17:58:50'),(11,7,4,'ADMIN','VALIDEE','FINALISEE','2026-01-30 17:58:58');
/*!40000 ALTER TABLE `transaction_validations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transactions`
--

DROP TABLE IF EXISTS `transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transactions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `montant` decimal(15,2) NOT NULL,
  `type` enum('CREDIT','DEBIT') NOT NULL,
  `date_operation` date NOT NULL,
  `categorie` enum('SALAIRE','ACHAT','VENTE') NOT NULL,
  `statut` enum('EN_ATTENTE','VALIDEE','FINALISEE') NOT NULL DEFAULT 'EN_ATTENTE',
  `created_by` bigint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_transactions_user` (`created_by`),
  KEY `idx_transactions_date` (`date_operation`),
  KEY `idx_transactions_type` (`type`),
  KEY `idx_transactions_categorie` (`categorie`),
  KEY `idx_transactions_statut` (`statut`),
  CONSTRAINT `fk_transactions_user` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transactions`
--

LOCK TABLES `transactions` WRITE;
/*!40000 ALTER TABLE `transactions` DISABLE KEYS */;
INSERT INTO `transactions` VALUES (6,1200.50,'DEBIT','2026-01-08','SALAIRE','FINALISEE',6,'2026-01-30 17:50:46'),(7,2500.00,'CREDIT','2026-01-05','VENTE','FINALISEE',6,'2026-01-30 17:50:56'),(8,320.75,'DEBIT','2026-01-10','ACHAT','VALIDEE',6,'2026-01-30 17:51:03'),(9,1800.00,'CREDIT','2026-01-02','VENTE','VALIDEE',6,'2026-01-30 17:55:44'),(10,95.40,'DEBIT','2025-12-28','ACHAT','EN_ATTENTE',6,'2026-01-30 17:55:51'),(11,4100.00,'CREDIT','2025-12-20','SALAIRE','EN_ATTENTE',6,'2026-01-30 17:55:57');
/*!40000 ALTER TABLE `transactions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nom` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('ADMIN','MANAGER','COMPTABLE') NOT NULL,
  `actif` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  KEY `idx_users_role` (`role`),
  KEY `idx_users_actif` (`actif`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (4,'admin','admin@admin.com','$2a$10$WRsjFbO38g/28QfBAo6vfegdzvT8bs/OwtBqyQAly3Et0hKIgCrHK','ADMIN',1,'2026-01-09 10:17:17'),(5,'manager','manager@manager.com','$2a$10$j1jY6cnRT3I.d2NIlk2t4.bcrZohhLUXWTsdKNyCAeCELuGLRttga','MANAGER',1,'2026-01-09 10:17:39'),(6,'comptable','comptable@comptable.com','$2a$10$dAwBBfiYwJM3OLQ0SqcRx.sOHNckCKPM9Vfj9VnIQio/3DLNvxlkC','COMPTABLE',1,'2026-01-09 10:18:37');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-01-30 19:04:19
