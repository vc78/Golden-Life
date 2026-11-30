-- MySQL dump 10.13  Distrib 8.0.40, for Win64 (x86_64)
--
-- Host: localhost    Database: golden_life_db
-- ------------------------------------------------------
-- Server version	8.0.40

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
-- Table structure for table `analytics_event_properties`
--

DROP TABLE IF EXISTS `analytics_event_properties`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `analytics_event_properties` (
  `event_property_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `analytics_event_id` bigint unsigned NOT NULL,
  `property_name` varchar(150) NOT NULL,
  `property_value` json DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`event_property_id`),
  UNIQUE KEY `uq_event_property` (`analytics_event_id`,`property_name`),
  KEY `idx_event_property_name` (`property_name`),
  CONSTRAINT `fk_event_property_event` FOREIGN KEY (`analytics_event_id`) REFERENCES `analytics_events` (`analytics_event_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `analytics_events`
--

DROP TABLE IF EXISTS `analytics_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `analytics_events` (
  `analytics_event_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `event_id` varchar(100) NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `session_identifier` varchar(150) DEFAULT NULL,
  `event_name` varchar(150) NOT NULL,
  `event_category` varchar(100) DEFAULT NULL,
  `event_source` enum('WEBSITE','MOBILE_APP','ADMIN_PANEL','API','SYSTEM') NOT NULL,
  `reference_type` varchar(50) DEFAULT NULL,
  `reference_id` bigint unsigned DEFAULT NULL,
  `event_timestamp` datetime(3) NOT NULL,
  `ip_address_hash` varchar(128) DEFAULT NULL,
  `device_type` varchar(50) DEFAULT NULL,
  `browser_name` varchar(100) DEFAULT NULL,
  `operating_system` varchar(100) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`analytics_event_id`),
  UNIQUE KEY `uq_analytics_event_id` (`event_id`),
  KEY `idx_analytics_user` (`user_id`),
  KEY `idx_analytics_event_name` (`event_name`),
  KEY `idx_analytics_event_timestamp` (`event_timestamp`),
  KEY `idx_analytics_session` (`session_identifier`),
  KEY `idx_analytics_reference` (`reference_type`,`reference_id`),
  CONSTRAINT `fk_analytics_event_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `analytics_page_views`
--

DROP TABLE IF EXISTS `analytics_page_views`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `analytics_page_views` (
  `page_view_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `analytics_session_id` bigint unsigned NOT NULL,
  `analytics_event_id` bigint unsigned DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `page_url` varchar(1000) NOT NULL,
  `page_title` varchar(255) DEFAULT NULL,
  `page_path` varchar(500) NOT NULL,
  `referrer_url` varchar(1000) DEFAULT NULL,
  `page_category` enum('HOME','PRODUCT','CATEGORY','CART','CHECKOUT','MEMBERSHIP','ACCOUNT','SUPPORT','OTHER') NOT NULL DEFAULT 'OTHER',
  `viewed_at` datetime(3) NOT NULL,
  `time_on_page_seconds` int unsigned NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`page_view_id`),
  KEY `idx_page_view_session` (`analytics_session_id`),
  KEY `idx_page_view_event` (`analytics_event_id`),
  KEY `idx_page_view_user` (`user_id`),
  KEY `idx_page_view_path` (`page_path`(191)),
  KEY `idx_page_view_category` (`page_category`),
  KEY `idx_page_view_timestamp` (`viewed_at`),
  CONSTRAINT `fk_page_view_event` FOREIGN KEY (`analytics_event_id`) REFERENCES `analytics_events` (`analytics_event_id`),
  CONSTRAINT `fk_page_view_session` FOREIGN KEY (`analytics_session_id`) REFERENCES `analytics_sessions` (`analytics_session_id`),
  CONSTRAINT `fk_page_view_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `analytics_sessions`
--

DROP TABLE IF EXISTS `analytics_sessions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `analytics_sessions` (
  `analytics_session_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `session_identifier` varchar(150) NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `session_source` enum('WEBSITE','MOBILE_APP','ADMIN_PANEL') NOT NULL,
  `device_type` varchar(50) DEFAULT NULL,
  `browser_name` varchar(100) DEFAULT NULL,
  `operating_system` varchar(100) DEFAULT NULL,
  `landing_page` varchar(1000) DEFAULT NULL,
  `exit_page` varchar(1000) DEFAULT NULL,
  `session_started_at` datetime(3) NOT NULL,
  `session_ended_at` datetime(3) DEFAULT NULL,
  `duration_seconds` int unsigned NOT NULL DEFAULT '0',
  `page_view_count` int unsigned NOT NULL DEFAULT '0',
  `session_status` enum('ACTIVE','COMPLETED','EXPIRED') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`analytics_session_id`),
  UNIQUE KEY `uq_analytics_session_identifier` (`session_identifier`),
  KEY `idx_analytics_session_user` (`user_id`),
  KEY `idx_analytics_session_started` (`session_started_at`),
  KEY `idx_analytics_session_status` (`session_status`),
  CONSTRAINT `fk_analytics_session_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_analytics_session_dates` CHECK (((`session_ended_at` is null) or (`session_ended_at` >= `session_started_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `bank_accounts`
--

DROP TABLE IF EXISTS `bank_accounts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bank_accounts` (
  `bank_account_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `account_name` varchar(150) NOT NULL,
  `bank_name` varchar(150) NOT NULL,
  `branch_name` varchar(150) DEFAULT NULL,
  `account_number_encrypted` varchar(500) NOT NULL,
  `account_number_last_four` char(4) DEFAULT NULL,
  `ifsc_code` varchar(11) NOT NULL,
  `account_type` enum('CURRENT','SAVINGS','OVERDRAFT','CASH_CREDIT','OTHER') NOT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `opening_balance` decimal(15,2) NOT NULL DEFAULT '0.00',
  `current_balance` decimal(15,2) NOT NULL DEFAULT '0.00',
  `is_primary_account` tinyint(1) NOT NULL DEFAULT '0',
  `account_status` enum('ACTIVE','INACTIVE','CLOSED') NOT NULL DEFAULT 'ACTIVE',
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`bank_account_id`),
  UNIQUE KEY `uq_bank_ifsc_account` (`ifsc_code`,`account_number_encrypted`),
  KEY `idx_bank_account_status` (`account_status`),
  KEY `idx_bank_account_primary` (`is_primary_account`),
  KEY `fk_bank_account_created_by` (`created_by`),
  CONSTRAINT `fk_bank_account_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_bank_account_number_last_four` CHECK (((`account_number_last_four` is null) or regexp_like(`account_number_last_four`,_utf8mb4'^[0-9]{4}$'))),
  CONSTRAINT `chk_bank_opening_balance` CHECK ((`opening_balance` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `bank_reconciliations`
--

DROP TABLE IF EXISTS `bank_reconciliations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bank_reconciliations` (
  `bank_reconciliation_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `reconciliation_reference` varchar(50) NOT NULL,
  `bank_account_id` bigint unsigned NOT NULL,
  `financial_period_id` bigint unsigned NOT NULL,
  `reconciliation_start_date` date NOT NULL,
  `reconciliation_end_date` date NOT NULL,
  `statement_closing_balance` decimal(15,2) NOT NULL,
  `book_closing_balance` decimal(15,2) NOT NULL,
  `difference_amount` decimal(15,2) GENERATED ALWAYS AS ((`statement_closing_balance` - `book_closing_balance`)) STORED,
  `matched_transactions` int unsigned NOT NULL DEFAULT '0',
  `unmatched_transactions` int unsigned NOT NULL DEFAULT '0',
  `reconciliation_status` enum('DRAFT','IN_PROGRESS','COMPLETED','REVIEW_REQUIRED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `reconciliation_notes` text,
  `reconciled_by` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `reconciled_at` datetime DEFAULT NULL,
  `reviewed_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`bank_reconciliation_id`),
  UNIQUE KEY `uq_reconciliation_reference` (`reconciliation_reference`),
  KEY `idx_reconciliation_bank_account` (`bank_account_id`),
  KEY `idx_reconciliation_period` (`financial_period_id`),
  KEY `idx_reconciliation_dates` (`reconciliation_start_date`,`reconciliation_end_date`),
  KEY `idx_reconciliation_status` (`reconciliation_status`),
  KEY `fk_reconciliation_user` (`reconciled_by`),
  KEY `fk_reconciliation_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_reconciliation_bank_account` FOREIGN KEY (`bank_account_id`) REFERENCES `bank_accounts` (`bank_account_id`),
  CONSTRAINT `fk_reconciliation_period` FOREIGN KEY (`financial_period_id`) REFERENCES `financial_periods` (`financial_period_id`),
  CONSTRAINT `fk_reconciliation_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_reconciliation_user` FOREIGN KEY (`reconciled_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_reconciliation_dates` CHECK ((`reconciliation_end_date` >= `reconciliation_start_date`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `brands`
--

DROP TABLE IF EXISTS `brands`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `brands` (
  `brand_id` bigint NOT NULL AUTO_INCREMENT,
  `brand_name` varchar(150) NOT NULL,
  `brand_slug` varchar(180) NOT NULL,
  `brand_description` text,
  `brand_logo_url` varchar(500) DEFAULT NULL,
  `website_url` varchar(500) DEFAULT NULL,
  `country_of_origin` varchar(100) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`brand_id`),
  UNIQUE KEY `brand_slug` (`brand_slug`),
  UNIQUE KEY `uq_brand_name` (`brand_name`),
  KEY `idx_brands_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `business_expenses`
--

DROP TABLE IF EXISTS `business_expenses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `business_expenses` (
  `business_expense_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `expense_reference` varchar(50) NOT NULL,
  `expense_category_id` bigint unsigned NOT NULL,
  `financial_period_id` bigint unsigned NOT NULL,
  `expense_title` varchar(200) NOT NULL,
  `expense_description` text,
  `vendor_name` varchar(200) DEFAULT NULL,
  `vendor_gstin` varchar(15) DEFAULT NULL,
  `invoice_number` varchar(100) DEFAULT NULL,
  `expense_date` date NOT NULL,
  `payment_due_date` date DEFAULT NULL,
  `subtotal_amount` decimal(15,2) NOT NULL DEFAULT '0.00',
  `tax_amount` decimal(15,2) NOT NULL DEFAULT '0.00',
  `total_amount` decimal(15,2) NOT NULL,
  `paid_amount` decimal(15,2) NOT NULL DEFAULT '0.00',
  `payment_status` enum('UNPAID','PARTIALLY_PAID','PAID','CANCELLED') NOT NULL DEFAULT 'UNPAID',
  `expense_status` enum('DRAFT','PENDING_APPROVAL','APPROVED','REJECTED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `recorded_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `receipt_file_url` varchar(1000) DEFAULT NULL,
  `internal_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`business_expense_id`),
  UNIQUE KEY `uq_expense_reference` (`expense_reference`),
  KEY `idx_business_expense_category` (`expense_category_id`),
  KEY `idx_business_expense_period` (`financial_period_id`),
  KEY `idx_business_expense_date` (`expense_date`),
  KEY `idx_business_expense_payment_status` (`payment_status`),
  KEY `idx_business_expense_status` (`expense_status`),
  KEY `fk_business_expense_recorded_by` (`recorded_by`),
  KEY `fk_business_expense_approved_by` (`approved_by`),
  CONSTRAINT `fk_business_expense_approved_by` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_business_expense_category` FOREIGN KEY (`expense_category_id`) REFERENCES `expense_categories` (`expense_category_id`),
  CONSTRAINT `fk_business_expense_period` FOREIGN KEY (`financial_period_id`) REFERENCES `financial_periods` (`financial_period_id`),
  CONSTRAINT `fk_business_expense_recorded_by` FOREIGN KEY (`recorded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_business_expense_amounts` CHECK (((`subtotal_amount` >= 0) and (`tax_amount` >= 0) and (`total_amount` >= 0) and (`paid_amount` >= 0) and (`paid_amount` <= `total_amount`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `campaign_audiences`
--

DROP TABLE IF EXISTS `campaign_audiences`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `campaign_audiences` (
  `campaign_audience_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `marketing_campaign_id` bigint unsigned NOT NULL,
  `audience_name` varchar(150) NOT NULL,
  `audience_description` varchar(1000) DEFAULT NULL,
  `audience_type` enum('ALL_CUSTOMERS','NEW_CUSTOMERS','EXISTING_CUSTOMERS','ACTIVE_MEMBERS','INACTIVE_CUSTOMERS','LOCATION_BASED','PURCHASE_BASED','CUSTOM_SEGMENT') NOT NULL,
  `audience_criteria` json DEFAULT NULL,
  `estimated_customer_count` int unsigned DEFAULT NULL,
  `actual_customer_count` int unsigned DEFAULT NULL,
  `consent_required` tinyint(1) NOT NULL DEFAULT '1',
  `audience_status` enum('DRAFT','READY','ACTIVE','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`campaign_audience_id`),
  UNIQUE KEY `uq_campaign_audience_name` (`marketing_campaign_id`,`audience_name`),
  KEY `idx_campaign_audience_campaign` (`marketing_campaign_id`),
  KEY `idx_campaign_audience_type` (`audience_type`),
  KEY `idx_campaign_audience_status` (`audience_status`),
  KEY `fk_campaign_audience_creator` (`created_by`),
  CONSTRAINT `fk_campaign_audience_campaign` FOREIGN KEY (`marketing_campaign_id`) REFERENCES `marketing_campaigns` (`marketing_campaign_id`),
  CONSTRAINT `fk_campaign_audience_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `campaign_channels`
--

DROP TABLE IF EXISTS `campaign_channels`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `campaign_channels` (
  `campaign_channel_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `marketing_campaign_id` bigint unsigned NOT NULL,
  `marketing_channel_id` bigint unsigned NOT NULL,
  `channel_campaign_reference` varchar(255) DEFAULT NULL,
  `channel_status` enum('PLANNED','ACTIVE','PAUSED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PLANNED',
  `channel_budget` decimal(14,2) NOT NULL DEFAULT '0.00',
  `actual_spend` decimal(14,2) NOT NULL DEFAULT '0.00',
  `scheduled_start_at` datetime DEFAULT NULL,
  `scheduled_end_at` datetime DEFAULT NULL,
  `launched_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`campaign_channel_id`),
  UNIQUE KEY `uq_campaign_channel` (`marketing_campaign_id`,`marketing_channel_id`),
  KEY `idx_campaign_channel_channel` (`marketing_channel_id`),
  KEY `idx_campaign_channel_status` (`channel_status`),
  CONSTRAINT `fk_campaign_channel_campaign` FOREIGN KEY (`marketing_campaign_id`) REFERENCES `marketing_campaigns` (`marketing_campaign_id`),
  CONSTRAINT `fk_campaign_channel_channel` FOREIGN KEY (`marketing_channel_id`) REFERENCES `marketing_channels` (`marketing_channel_id`),
  CONSTRAINT `chk_campaign_channel_budget` CHECK (((`channel_budget` >= 0) and (`actual_spend` >= 0))),
  CONSTRAINT `chk_campaign_channel_dates` CHECK (((`scheduled_start_at` is null) or (`scheduled_end_at` is null) or (`scheduled_end_at` >= `scheduled_start_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `campaign_events`
--

DROP TABLE IF EXISTS `campaign_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `campaign_events` (
  `campaign_event_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `marketing_campaign_id` bigint unsigned NOT NULL,
  `marketing_channel_id` bigint unsigned DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `event_type` enum('IMPRESSION','CLICK','PAGE_VIEW','COUPON_APPLIED','PURCHASE','MEMBERSHIP_REGISTRATION','LEAD_GENERATED','OTHER') NOT NULL,
  `event_reference` varchar(150) DEFAULT NULL,
  `session_reference` varchar(150) DEFAULT NULL,
  `event_data` json DEFAULT NULL,
  `device_type` enum('DESKTOP','MOBILE','TABLET','OTHER') DEFAULT NULL,
  `event_timestamp` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`campaign_event_id`),
  KEY `idx_campaign_event_campaign` (`marketing_campaign_id`),
  KEY `idx_campaign_event_channel` (`marketing_channel_id`),
  KEY `idx_campaign_event_user` (`user_id`),
  KEY `idx_campaign_event_type` (`event_type`),
  KEY `idx_campaign_event_timestamp` (`event_timestamp`),
  CONSTRAINT `fk_campaign_event_campaign` FOREIGN KEY (`marketing_campaign_id`) REFERENCES `marketing_campaigns` (`marketing_campaign_id`),
  CONSTRAINT `fk_campaign_event_channel` FOREIGN KEY (`marketing_channel_id`) REFERENCES `marketing_channels` (`marketing_channel_id`),
  CONSTRAINT `fk_campaign_event_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `chart_of_accounts`
--

DROP TABLE IF EXISTS `chart_of_accounts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chart_of_accounts` (
  `account_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `account_code` varchar(30) NOT NULL,
  `account_name` varchar(150) NOT NULL,
  `account_type` enum('ASSET','LIABILITY','EQUITY','REVENUE','EXPENSE') NOT NULL,
  `parent_account_id` bigint unsigned DEFAULT NULL,
  `account_description` varchar(500) DEFAULT NULL,
  `normal_balance` enum('DEBIT','CREDIT') NOT NULL,
  `is_system_account` tinyint(1) NOT NULL DEFAULT '0',
  `account_status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`account_id`),
  UNIQUE KEY `uq_account_code` (`account_code`),
  KEY `idx_account_type` (`account_type`),
  KEY `idx_parent_account` (`parent_account_id`),
  KEY `idx_account_status` (`account_status`),
  CONSTRAINT `fk_chart_parent_account` FOREIGN KEY (`parent_account_id`) REFERENCES `chart_of_accounts` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `compliance_action_plans`
--

DROP TABLE IF EXISTS `compliance_action_plans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `compliance_action_plans` (
  `compliance_action_plan_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `action_reference` varchar(100) NOT NULL,
  `compliance_assessment_id` bigint unsigned NOT NULL,
  `compliance_requirement_id` bigint unsigned DEFAULT NULL,
  `action_title` varchar(250) NOT NULL,
  `action_description` text NOT NULL,
  `action_type` enum('CORRECTIVE','PREVENTIVE','IMPROVEMENT') NOT NULL,
  `priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `action_status` enum('OPEN','IN_PROGRESS','PENDING_REVIEW','COMPLETED','CANCELLED') NOT NULL DEFAULT 'OPEN',
  `assigned_to` bigint DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `due_date` date DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `completion_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`compliance_action_plan_id`),
  UNIQUE KEY `uq_compliance_action_reference` (`action_reference`),
  KEY `idx_compliance_action_assessment` (`compliance_assessment_id`),
  KEY `idx_compliance_action_requirement` (`compliance_requirement_id`),
  KEY `idx_compliance_action_assignee` (`assigned_to`),
  KEY `idx_compliance_action_status` (`action_status`),
  KEY `idx_compliance_action_due_date` (`due_date`),
  KEY `fk_compliance_action_creator` (`created_by`),
  KEY `fk_compliance_action_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_compliance_action_assessment` FOREIGN KEY (`compliance_assessment_id`) REFERENCES `compliance_assessments` (`compliance_assessment_id`),
  CONSTRAINT `fk_compliance_action_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_compliance_action_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_compliance_action_requirement` FOREIGN KEY (`compliance_requirement_id`) REFERENCES `compliance_requirements` (`compliance_requirement_id`),
  CONSTRAINT `fk_compliance_action_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `compliance_assessments`
--

DROP TABLE IF EXISTS `compliance_assessments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `compliance_assessments` (
  `compliance_assessment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_reference` varchar(100) NOT NULL,
  `compliance_framework_id` bigint unsigned NOT NULL,
  `assessment_name` varchar(200) NOT NULL,
  `assessment_type` enum('INTERNAL','EXTERNAL','REGULATORY','SECURITY','PERIODIC') NOT NULL,
  `assessment_scope` text,
  `assessment_status` enum('PLANNED','IN_PROGRESS','COMPLETED','FAILED','CANCELLED') NOT NULL DEFAULT 'PLANNED',
  `assessment_result` enum('COMPLIANT','PARTIALLY_COMPLIANT','NON_COMPLIANT','NOT_DETERMINED') NOT NULL DEFAULT 'NOT_DETERMINED',
  `assessed_by` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `assessment_start_date` date NOT NULL,
  `assessment_end_date` date DEFAULT NULL,
  `findings_summary` text,
  `recommendations` text,
  `next_assessment_date` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`compliance_assessment_id`),
  UNIQUE KEY `uq_compliance_assessment_reference` (`assessment_reference`),
  KEY `idx_compliance_assessment_framework` (`compliance_framework_id`),
  KEY `idx_compliance_assessment_status` (`assessment_status`),
  KEY `idx_compliance_assessment_result` (`assessment_result`),
  KEY `idx_compliance_assessment_date` (`assessment_start_date`),
  KEY `fk_compliance_assessment_assessor` (`assessed_by`),
  KEY `fk_compliance_assessment_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_compliance_assessment_assessor` FOREIGN KEY (`assessed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_compliance_assessment_framework` FOREIGN KEY (`compliance_framework_id`) REFERENCES `compliance_frameworks` (`compliance_framework_id`),
  CONSTRAINT `fk_compliance_assessment_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_compliance_assessment_dates` CHECK (((`assessment_end_date` is null) or (`assessment_end_date` >= `assessment_start_date`))),
  CONSTRAINT `chk_compliance_next_assessment` CHECK (((`next_assessment_date` is null) or (`next_assessment_date` >= `assessment_start_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `compliance_audit_logs`
--

DROP TABLE IF EXISTS `compliance_audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `compliance_audit_logs` (
  `compliance_audit_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `audit_reference` varchar(100) NOT NULL,
  `compliance_framework_id` bigint unsigned DEFAULT NULL,
  `compliance_requirement_id` bigint unsigned DEFAULT NULL,
  `compliance_assessment_id` bigint unsigned DEFAULT NULL,
  `compliance_action_plan_id` bigint unsigned DEFAULT NULL,
  `action_type` enum('FRAMEWORK_CREATED','FRAMEWORK_UPDATED','REQUIREMENT_CREATED','REQUIREMENT_UPDATED','ASSESSMENT_CREATED','ASSESSMENT_COMPLETED','EVIDENCE_UPLOADED','EVIDENCE_VERIFIED','ACTION_CREATED','ACTION_UPDATED','STATUS_CHANGED','OTHER') NOT NULL,
  `action_description` text,
  `performed_by` bigint DEFAULT NULL,
  `occurred_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`compliance_audit_log_id`),
  UNIQUE KEY `uq_compliance_audit_reference` (`audit_reference`),
  KEY `idx_compliance_audit_framework` (`compliance_framework_id`),
  KEY `idx_compliance_audit_requirement` (`compliance_requirement_id`),
  KEY `idx_compliance_audit_assessment` (`compliance_assessment_id`),
  KEY `idx_compliance_audit_action_plan` (`compliance_action_plan_id`),
  KEY `idx_compliance_audit_user` (`performed_by`),
  KEY `idx_compliance_audit_timestamp` (`occurred_at`),
  CONSTRAINT `fk_compliance_audit_action_plan` FOREIGN KEY (`compliance_action_plan_id`) REFERENCES `compliance_action_plans` (`compliance_action_plan_id`),
  CONSTRAINT `fk_compliance_audit_assessment` FOREIGN KEY (`compliance_assessment_id`) REFERENCES `compliance_assessments` (`compliance_assessment_id`),
  CONSTRAINT `fk_compliance_audit_framework` FOREIGN KEY (`compliance_framework_id`) REFERENCES `compliance_frameworks` (`compliance_framework_id`),
  CONSTRAINT `fk_compliance_audit_requirement` FOREIGN KEY (`compliance_requirement_id`) REFERENCES `compliance_requirements` (`compliance_requirement_id`),
  CONSTRAINT `fk_compliance_audit_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `compliance_evidence`
--

DROP TABLE IF EXISTS `compliance_evidence`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `compliance_evidence` (
  `compliance_evidence_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `evidence_reference` varchar(100) NOT NULL,
  `compliance_assessment_id` bigint unsigned DEFAULT NULL,
  `compliance_requirement_id` bigint unsigned DEFAULT NULL,
  `evidence_name` varchar(250) NOT NULL,
  `evidence_description` text,
  `evidence_type` enum('DOCUMENT','CERTIFICATE','AUDIT_REPORT','SCREENSHOT','POLICY','RECORD','OTHER') NOT NULL,
  `storage_path` varchar(1000) NOT NULL,
  `original_file_name` varchar(255) DEFAULT NULL,
  `mime_type` varchar(150) DEFAULT NULL,
  `file_size_bytes` bigint unsigned DEFAULT NULL,
  `uploaded_by` bigint DEFAULT NULL,
  `verification_status` enum('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `evidence_expiry_date` date DEFAULT NULL,
  `uploaded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`compliance_evidence_id`),
  UNIQUE KEY `uq_compliance_evidence_reference` (`evidence_reference`),
  KEY `idx_compliance_evidence_assessment` (`compliance_assessment_id`),
  KEY `idx_compliance_evidence_requirement` (`compliance_requirement_id`),
  KEY `idx_compliance_evidence_status` (`verification_status`),
  KEY `idx_compliance_evidence_uploader` (`uploaded_by`),
  KEY `fk_compliance_evidence_verifier` (`verified_by`),
  CONSTRAINT `fk_compliance_evidence_assessment` FOREIGN KEY (`compliance_assessment_id`) REFERENCES `compliance_assessments` (`compliance_assessment_id`),
  CONSTRAINT `fk_compliance_evidence_requirement` FOREIGN KEY (`compliance_requirement_id`) REFERENCES `compliance_requirements` (`compliance_requirement_id`),
  CONSTRAINT `fk_compliance_evidence_uploader` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_compliance_evidence_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `compliance_frameworks`
--

DROP TABLE IF EXISTS `compliance_frameworks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `compliance_frameworks` (
  `compliance_framework_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `framework_code` varchar(100) NOT NULL,
  `framework_name` varchar(200) NOT NULL,
  `framework_type` enum('DATA_PROTECTION','INFORMATION_SECURITY','FINANCIAL','TAX','CONSUMER_PROTECTION','PAYMENT_SECURITY','INDUSTRY_SPECIFIC','OTHER') NOT NULL,
  `jurisdiction` varchar(100) NOT NULL,
  `framework_description` text,
  `issuing_authority` varchar(200) DEFAULT NULL,
  `official_reference_url` varchar(1000) DEFAULT NULL,
  `applicability_status` enum('NOT_ASSESSED','APPLICABLE','NOT_APPLICABLE','UNDER_REVIEW') NOT NULL DEFAULT 'NOT_ASSESSED',
  `implementation_status` enum('NOT_STARTED','IN_PROGRESS','IMPLEMENTED','UNDER_REVIEW','NON_COMPLIANT') NOT NULL DEFAULT 'NOT_STARTED',
  `effective_from` date DEFAULT NULL,
  `review_due_date` date DEFAULT NULL,
  `framework_status` enum('ACTIVE','INACTIVE','RETIRED') NOT NULL DEFAULT 'ACTIVE',
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`compliance_framework_id`),
  UNIQUE KEY `uq_compliance_framework_code` (`framework_code`),
  KEY `idx_compliance_framework_type` (`framework_type`),
  KEY `idx_compliance_applicability` (`applicability_status`),
  KEY `idx_compliance_implementation` (`implementation_status`),
  KEY `idx_compliance_review_date` (`review_due_date`),
  KEY `fk_compliance_framework_creator` (`created_by`),
  CONSTRAINT `fk_compliance_framework_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `compliance_requirements`
--

DROP TABLE IF EXISTS `compliance_requirements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `compliance_requirements` (
  `compliance_requirement_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `compliance_framework_id` bigint unsigned NOT NULL,
  `requirement_code` varchar(100) NOT NULL,
  `requirement_title` varchar(250) NOT NULL,
  `requirement_description` text,
  `requirement_category` enum('DATA_PROTECTION','ACCESS_CONTROL','INFORMATION_SECURITY','DOCUMENTATION','AUDIT','FINANCIAL','TAX','CONSUMER_PROTECTION','OTHER') NOT NULL,
  `compliance_status` enum('NOT_STARTED','IN_PROGRESS','COMPLIANT','NON_COMPLIANT','NOT_APPLICABLE','UNDER_REVIEW') NOT NULL DEFAULT 'NOT_STARTED',
  `priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `responsible_user_id` bigint DEFAULT NULL,
  `due_date` date DEFAULT NULL,
  `last_reviewed_at` datetime DEFAULT NULL,
  `evidence_required` tinyint(1) NOT NULL DEFAULT '1',
  `requirement_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`compliance_requirement_id`),
  UNIQUE KEY `uq_compliance_requirement_code` (`compliance_framework_id`,`requirement_code`),
  KEY `idx_compliance_requirement_status` (`compliance_status`),
  KEY `idx_compliance_requirement_priority` (`priority`),
  KEY `idx_compliance_requirement_due_date` (`due_date`),
  KEY `idx_compliance_requirement_owner` (`responsible_user_id`),
  CONSTRAINT `fk_compliance_requirement_framework` FOREIGN KEY (`compliance_framework_id`) REFERENCES `compliance_frameworks` (`compliance_framework_id`),
  CONSTRAINT `fk_compliance_requirement_owner` FOREIGN KEY (`responsible_user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `consent_audit_logs`
--

DROP TABLE IF EXISTS `consent_audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `consent_audit_logs` (
  `consent_audit_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `consent_record_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `action_type` enum('CONSENT_GRANTED','CONSENT_WITHDRAWN','CONSENT_UPDATED','CONSENT_RECORDED','OTHER') NOT NULL,
  `previous_status` enum('GRANTED','WITHDRAWN','PENDING') DEFAULT NULL,
  `new_status` enum('GRANTED','WITHDRAWN','PENDING') NOT NULL,
  `change_reason` varchar(1000) DEFAULT NULL,
  `changed_by` bigint DEFAULT NULL,
  `change_source` varchar(100) DEFAULT NULL,
  `changed_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`consent_audit_log_id`),
  KEY `idx_consent_audit_record` (`consent_record_id`),
  KEY `idx_consent_audit_user` (`user_id`),
  KEY `idx_consent_audit_action` (`action_type`),
  KEY `idx_consent_audit_timestamp` (`changed_at`),
  KEY `fk_consent_audit_changed_by` (`changed_by`),
  CONSTRAINT `fk_consent_audit_changed_by` FOREIGN KEY (`changed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_consent_audit_record` FOREIGN KEY (`consent_record_id`) REFERENCES `consent_management_records` (`consent_record_id`),
  CONSTRAINT `fk_consent_audit_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `consent_management_records`
--

DROP TABLE IF EXISTS `consent_management_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `consent_management_records` (
  `consent_record_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `consent_reference` varchar(100) NOT NULL,
  `user_id` bigint NOT NULL,
  `consent_type` enum('PRIVACY_POLICY','TERMS_AND_CONDITIONS','MARKETING_EMAIL','MARKETING_SMS','MARKETING_WHATSAPP','DATA_PROCESSING','OTHER') NOT NULL,
  `consent_status` enum('GRANTED','WITHDRAWN','PENDING') NOT NULL DEFAULT 'PENDING',
  `consent_source` enum('WEBSITE','MOBILE_APP','ADMIN_PANEL','API','OTHER') NOT NULL,
  `policy_version` varchar(50) DEFAULT NULL,
  `consent_description` varchar(1000) DEFAULT NULL,
  `consented_at` datetime DEFAULT NULL,
  `withdrawn_at` datetime DEFAULT NULL,
  `ip_address_hash` varchar(128) DEFAULT NULL,
  `recorded_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`consent_record_id`),
  UNIQUE KEY `uq_consent_reference` (`consent_reference`),
  KEY `idx_consent_user` (`user_id`),
  KEY `idx_consent_type` (`consent_type`),
  KEY `idx_consent_status` (`consent_status`),
  KEY `idx_consent_timestamp` (`consented_at`),
  KEY `fk_consent_recorded_by` (`recorded_by`),
  CONSTRAINT `fk_consent_record_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_consent_recorded_by` FOREIGN KEY (`recorded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_consent_dates` CHECK (((`withdrawn_at` is null) or (`consented_at` is null) or (`withdrawn_at` >= `consented_at`)))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `coupon_codes`
--

DROP TABLE IF EXISTS `coupon_codes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `coupon_codes` (
  `coupon_code_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `promotion_id` bigint unsigned NOT NULL,
  `coupon_code` varchar(80) NOT NULL,
  `coupon_description` varchar(500) DEFAULT NULL,
  `coupon_status` enum('ACTIVE','INACTIVE','EXPIRED','REVOKED') NOT NULL DEFAULT 'ACTIVE',
  `usage_limit` int unsigned DEFAULT NULL,
  `usage_limit_per_customer` int unsigned DEFAULT NULL,
  `total_redemption_count` int unsigned NOT NULL DEFAULT '0',
  `valid_from` datetime NOT NULL,
  `valid_until` datetime NOT NULL,
  `is_single_use` tinyint(1) NOT NULL DEFAULT '0',
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`coupon_code_id`),
  UNIQUE KEY `uq_coupon_code` (`coupon_code`),
  KEY `idx_coupon_promotion` (`promotion_id`),
  KEY `idx_coupon_status` (`coupon_status`),
  KEY `idx_coupon_validity` (`valid_from`,`valid_until`),
  KEY `fk_coupon_creator` (`created_by`),
  CONSTRAINT `fk_coupon_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_coupon_promotion` FOREIGN KEY (`promotion_id`) REFERENCES `promotions` (`promotion_id`),
  CONSTRAINT `chk_coupon_customer_usage` CHECK (((`usage_limit_per_customer` is null) or (`usage_limit_per_customer` > 0))),
  CONSTRAINT `chk_coupon_redemption_count` CHECK (((`usage_limit` is null) or (`total_redemption_count` <= `usage_limit`))),
  CONSTRAINT `chk_coupon_usage_limit` CHECK (((`usage_limit` is null) or (`usage_limit` > 0))),
  CONSTRAINT `chk_coupon_validity` CHECK ((`valid_until` > `valid_from`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `coupon_redemptions`
--

DROP TABLE IF EXISTS `coupon_redemptions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `coupon_redemptions` (
  `coupon_redemption_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `coupon_code_id` bigint unsigned NOT NULL,
  `promotion_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `order_id` bigint NOT NULL,
  `discount_amount` decimal(12,2) NOT NULL,
  `redemption_status` enum('PENDING','APPLIED','FAILED','REVERSED') NOT NULL DEFAULT 'PENDING',
  `idempotency_key` varchar(100) NOT NULL,
  `failure_reason` varchar(500) DEFAULT NULL,
  `redeemed_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reversed_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`coupon_redemption_id`),
  UNIQUE KEY `uq_coupon_redemption_idempotency` (`idempotency_key`),
  KEY `idx_coupon_redemption_code` (`coupon_code_id`),
  KEY `idx_coupon_redemption_promotion` (`promotion_id`),
  KEY `idx_coupon_redemption_user` (`user_id`),
  KEY `idx_coupon_redemption_order` (`order_id`),
  KEY `idx_coupon_redemption_status` (`redemption_status`),
  CONSTRAINT `fk_coupon_redemption_code` FOREIGN KEY (`coupon_code_id`) REFERENCES `coupon_codes` (`coupon_code_id`),
  CONSTRAINT `fk_coupon_redemption_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_coupon_redemption_promotion` FOREIGN KEY (`promotion_id`) REFERENCES `promotions` (`promotion_id`),
  CONSTRAINT `fk_coupon_redemption_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_coupon_discount_amount` CHECK ((`discount_amount` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `customer_addresses`
--

DROP TABLE IF EXISTS `customer_addresses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customer_addresses` (
  `address_id` bigint NOT NULL AUTO_INCREMENT,
  `customer_id` bigint NOT NULL,
  `address_type` enum('HOME','OFFICE','OTHER') NOT NULL DEFAULT 'HOME',
  `recipient_name` varchar(150) NOT NULL,
  `mobile_number` varchar(15) NOT NULL,
  `address_line1` varchar(255) NOT NULL,
  `address_line2` varchar(255) DEFAULT NULL,
  `landmark` varchar(150) DEFAULT NULL,
  `city` varchar(100) NOT NULL,
  `district` varchar(100) DEFAULT NULL,
  `state` varchar(100) NOT NULL,
  `country` varchar(100) NOT NULL DEFAULT 'India',
  `postal_code` varchar(10) NOT NULL,
  `is_default` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`address_id`),
  KEY `idx_customer_addresses_customer` (`customer_id`),
  KEY `idx_customer_addresses_postal_code` (`postal_code`),
  CONSTRAINT `fk_customer_addresses_customer` FOREIGN KEY (`customer_id`) REFERENCES `customer_profiles` (`customer_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `customer_memberships`
--

DROP TABLE IF EXISTS `customer_memberships`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customer_memberships` (
  `membership_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `membership_number` varchar(60) NOT NULL,
  `user_id` bigint NOT NULL,
  `membership_plan_id` bigint unsigned NOT NULL,
  `application_id` bigint unsigned DEFAULT NULL,
  `membership_status` enum('PENDING_PAYMENT','PENDING_ACTIVATION','ACTIVE','SUSPENDED','EXPIRED','CANCELLED','REVOKED') NOT NULL DEFAULT 'PENDING_PAYMENT',
  `membership_start_date` date DEFAULT NULL,
  `membership_end_date` date DEFAULT NULL,
  `activation_date` datetime DEFAULT NULL,
  `expiration_date` datetime DEFAULT NULL,
  `auto_renew` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`membership_id`),
  UNIQUE KEY `uq_membership_number` (`membership_number`),
  UNIQUE KEY `uq_membership_application` (`application_id`),
  KEY `idx_customer_membership_user` (`user_id`),
  KEY `idx_customer_membership_plan` (`membership_plan_id`),
  KEY `idx_customer_membership_status` (`membership_status`),
  KEY `idx_customer_membership_expiry` (`membership_end_date`),
  CONSTRAINT `fk_customer_membership_application` FOREIGN KEY (`application_id`) REFERENCES `membership_applications` (`application_id`),
  CONSTRAINT `fk_customer_membership_plan` FOREIGN KEY (`membership_plan_id`) REFERENCES `membership_plans` (`membership_plan_id`),
  CONSTRAINT `fk_customer_membership_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_membership_dates` CHECK (((`membership_end_date` is null) or (`membership_start_date` is null) or (`membership_end_date` >= `membership_start_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `customer_profiles`
--

DROP TABLE IF EXISTS `customer_profiles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customer_profiles` (
  `customer_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `date_of_birth` date DEFAULT NULL,
  `gender` enum('MALE','FEMALE','OTHER','PREFER_NOT_TO_SAY') DEFAULT NULL,
  `profile_image_url` varchar(500) DEFAULT NULL,
  `alternate_mobile_number` varchar(15) DEFAULT NULL,
  `preferred_language` varchar(50) DEFAULT 'English',
  `occupation` varchar(100) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`customer_id`),
  UNIQUE KEY `user_id` (`user_id`),
  CONSTRAINT `fk_customer_profiles_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `customer_wallets`
--

DROP TABLE IF EXISTS `customer_wallets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customer_wallets` (
  `wallet_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `wallet_number` varchar(50) NOT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `wallet_balance` decimal(12,2) NOT NULL DEFAULT '0.00',
  `available_balance` decimal(12,2) NOT NULL DEFAULT '0.00',
  `blocked_balance` decimal(12,2) NOT NULL DEFAULT '0.00',
  `wallet_status` enum('ACTIVE','INACTIVE','FROZEN','CLOSED') NOT NULL DEFAULT 'ACTIVE',
  `opened_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `closed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`wallet_id`),
  UNIQUE KEY `uq_wallet_number` (`wallet_number`),
  UNIQUE KEY `uq_wallet_user_currency` (`user_id`,`currency_code`),
  KEY `idx_wallet_status` (`wallet_status`),
  CONSTRAINT `fk_wallet_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_wallet_balances` CHECK (((`wallet_balance` >= 0) and (`available_balance` >= 0) and (`blocked_balance` >= 0) and (`wallet_balance` = (`available_balance` + `blocked_balance`))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `dashboard_definitions`
--

DROP TABLE IF EXISTS `dashboard_definitions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dashboard_definitions` (
  `dashboard_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `dashboard_code` varchar(100) NOT NULL,
  `dashboard_name` varchar(200) NOT NULL,
  `dashboard_description` varchar(1000) DEFAULT NULL,
  `dashboard_type` enum('ADMIN','SALES','FINANCE','INVENTORY','MARKETING','DELIVERY','CUSTOM') NOT NULL DEFAULT 'CUSTOM',
  `dashboard_configuration` json DEFAULT NULL,
  `visibility` enum('PRIVATE','ROLE_BASED','PUBLIC_INTERNAL') NOT NULL DEFAULT 'ROLE_BASED',
  `is_default` tinyint(1) NOT NULL DEFAULT '0',
  `dashboard_status` enum('ACTIVE','INACTIVE','DRAFT') NOT NULL DEFAULT 'DRAFT',
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`dashboard_id`),
  UNIQUE KEY `uq_dashboard_code` (`dashboard_code`),
  KEY `idx_dashboard_type` (`dashboard_type`),
  KEY `idx_dashboard_visibility` (`visibility`),
  KEY `idx_dashboard_status` (`dashboard_status`),
  KEY `fk_dashboard_creator` (`created_by`),
  CONSTRAINT `fk_dashboard_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `dashboard_widgets`
--

DROP TABLE IF EXISTS `dashboard_widgets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dashboard_widgets` (
  `dashboard_widget_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `dashboard_id` bigint unsigned NOT NULL,
  `widget_code` varchar(100) NOT NULL,
  `widget_title` varchar(200) NOT NULL,
  `widget_description` varchar(500) DEFAULT NULL,
  `widget_type` enum('KPI_CARD','LINE_CHART','BAR_CHART','PIE_CHART','AREA_CHART','DATA_TABLE','GAUGE','CUSTOM') NOT NULL,
  `kpi_id` bigint unsigned DEFAULT NULL,
  `report_id` bigint unsigned DEFAULT NULL,
  `widget_configuration` json DEFAULT NULL,
  `position_x` int unsigned NOT NULL DEFAULT '0',
  `position_y` int unsigned NOT NULL DEFAULT '0',
  `width` int unsigned NOT NULL DEFAULT '4',
  `height` int unsigned NOT NULL DEFAULT '3',
  `display_order` int unsigned NOT NULL DEFAULT '0',
  `widget_status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`dashboard_widget_id`),
  UNIQUE KEY `uq_dashboard_widget_code` (`dashboard_id`,`widget_code`),
  KEY `idx_dashboard_widget_dashboard` (`dashboard_id`),
  KEY `idx_dashboard_widget_kpi` (`kpi_id`),
  KEY `idx_dashboard_widget_report` (`report_id`),
  KEY `idx_dashboard_widget_type` (`widget_type`),
  CONSTRAINT `fk_dashboard_widget_dashboard` FOREIGN KEY (`dashboard_id`) REFERENCES `dashboard_definitions` (`dashboard_id`),
  CONSTRAINT `fk_dashboard_widget_kpi` FOREIGN KEY (`kpi_id`) REFERENCES `kpi_definitions` (`kpi_id`),
  CONSTRAINT `fk_dashboard_widget_report` FOREIGN KEY (`report_id`) REFERENCES `report_definitions` (`report_id`),
  CONSTRAINT `chk_dashboard_widget_dimensions` CHECK (((`width` > 0) and (`height` > 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `data_access_request_logs`
--

DROP TABLE IF EXISTS `data_access_request_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `data_access_request_logs` (
  `access_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `data_access_request_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `activity_type` enum('REQUEST_RECEIVED','IDENTITY_VERIFIED','REQUEST_REVIEWED','REQUEST_APPROVED','REQUEST_REJECTED','DATA_COLLECTION_STARTED','DATA_EXPORT_GENERATED','DATA_SHARED','REQUEST_COMPLETED','REQUEST_CANCELLED','OTHER') NOT NULL,
  `activity_description` text,
  `processing_status` enum('PENDING','SUCCESS','FAILED','SKIPPED') NOT NULL DEFAULT 'PENDING',
  `performed_by` bigint DEFAULT NULL,
  `processing_system` varchar(150) DEFAULT NULL,
  `error_details` varchar(1000) DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`access_log_id`),
  KEY `idx_access_log_request` (`data_access_request_id`),
  KEY `idx_access_log_user` (`user_id`),
  KEY `idx_access_log_activity` (`activity_type`),
  KEY `idx_access_log_status` (`processing_status`),
  KEY `idx_access_log_timestamp` (`activity_timestamp`),
  KEY `fk_access_log_performer` (`performed_by`),
  CONSTRAINT `fk_access_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_access_log_request` FOREIGN KEY (`data_access_request_id`) REFERENCES `data_access_requests` (`data_access_request_id`),
  CONSTRAINT `fk_access_log_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `data_access_requests`
--

DROP TABLE IF EXISTS `data_access_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `data_access_requests` (
  `data_access_request_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `request_reference` varchar(100) NOT NULL,
  `user_id` bigint NOT NULL,
  `request_type` enum('PERSONAL_DATA_ACCESS','DATA_COPY','DATA_CORRECTION','DATA_PORTABILITY','OTHER') NOT NULL,
  `request_description` text,
  `verification_status` enum('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `request_status` enum('SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','PROCESSING','COMPLETED','ON_HOLD','CANCELLED') NOT NULL DEFAULT 'SUBMITTED',
  `assigned_to` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `submitted_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` datetime DEFAULT NULL,
  `completion_due_date` date DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `rejection_reason` varchar(1000) DEFAULT NULL,
  `response_storage_reference` varchar(1000) DEFAULT NULL,
  `response_expiry_at` datetime DEFAULT NULL,
  `internal_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`data_access_request_id`),
  UNIQUE KEY `uq_data_access_reference` (`request_reference`),
  KEY `idx_data_access_user` (`user_id`),
  KEY `idx_data_access_status` (`request_status`),
  KEY `idx_data_access_verification` (`verification_status`),
  KEY `idx_data_access_assignee` (`assigned_to`),
  KEY `idx_data_access_reviewer` (`reviewed_by`),
  KEY `idx_data_access_submitted` (`submitted_at`),
  CONSTRAINT `fk_data_access_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_data_access_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_data_access_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `data_correction_request_logs`
--

DROP TABLE IF EXISTS `data_correction_request_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `data_correction_request_logs` (
  `correction_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `correction_request_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `activity_type` enum('REQUEST_RECEIVED','IDENTITY_VERIFIED','REQUEST_REVIEWED','CORRECTION_APPROVED','CORRECTION_REJECTED','CORRECTION_STARTED','CORRECTION_COMPLETED','REQUEST_CANCELLED','OTHER') NOT NULL,
  `activity_description` text,
  `previous_status` varchar(50) DEFAULT NULL,
  `new_status` varchar(50) DEFAULT NULL,
  `processing_status` enum('PENDING','SUCCESS','FAILED','SKIPPED') NOT NULL DEFAULT 'PENDING',
  `performed_by` bigint DEFAULT NULL,
  `processing_system` varchar(150) DEFAULT NULL,
  `error_details` varchar(1000) DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`correction_log_id`),
  KEY `idx_correction_log_request` (`correction_request_id`),
  KEY `idx_correction_log_user` (`user_id`),
  KEY `idx_correction_log_activity` (`activity_type`),
  KEY `idx_correction_log_status` (`processing_status`),
  KEY `idx_correction_log_timestamp` (`activity_timestamp`),
  KEY `fk_correction_log_performer` (`performed_by`),
  CONSTRAINT `fk_correction_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_correction_log_request` FOREIGN KEY (`correction_request_id`) REFERENCES `data_correction_requests` (`correction_request_id`),
  CONSTRAINT `fk_correction_log_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `data_correction_requests`
--

DROP TABLE IF EXISTS `data_correction_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `data_correction_requests` (
  `correction_request_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `request_reference` varchar(100) NOT NULL,
  `user_id` bigint NOT NULL,
  `data_category` enum('NAME','EMAIL','PHONE','ADDRESS','PROFILE','OTHER') NOT NULL,
  `field_name` varchar(150) NOT NULL,
  `current_value_reference` varchar(500) DEFAULT NULL,
  `requested_value_reference` varchar(500) DEFAULT NULL,
  `correction_reason` text,
  `verification_status` enum('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `request_status` enum('SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','IN_PROGRESS','COMPLETED','CANCELLED') NOT NULL DEFAULT 'SUBMITTED',
  `assigned_to` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `submitted_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `rejection_reason` varchar(1000) DEFAULT NULL,
  `internal_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`correction_request_id`),
  UNIQUE KEY `uq_correction_request_reference` (`request_reference`),
  KEY `idx_correction_user` (`user_id`),
  KEY `idx_correction_category` (`data_category`),
  KEY `idx_correction_status` (`request_status`),
  KEY `idx_correction_verification` (`verification_status`),
  KEY `idx_correction_assignee` (`assigned_to`),
  KEY `idx_correction_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_correction_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_correction_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_correction_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `data_deletion_logs`
--

DROP TABLE IF EXISTS `data_deletion_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `data_deletion_logs` (
  `deletion_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `deletion_request_id` bigint unsigned NOT NULL,
  `activity_type` enum('REQUEST_RECEIVED','IDENTITY_VERIFIED','REQUEST_REVIEWED','DELETION_APPROVED','DELETION_REJECTED','LEGAL_HOLD_APPLIED','DATA_IDENTIFIED','DATA_DELETED','DATA_ANONYMIZED','DELETION_COMPLETED','OTHER') NOT NULL,
  `affected_data_category` varchar(150) DEFAULT NULL,
  `activity_description` text,
  `processing_system` varchar(150) DEFAULT NULL,
  `processing_status` enum('PENDING','SUCCESS','FAILED','SKIPPED') NOT NULL DEFAULT 'PENDING',
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `error_details` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`deletion_log_id`),
  KEY `idx_deletion_log_request` (`deletion_request_id`),
  KEY `idx_deletion_log_activity` (`activity_type`),
  KEY `idx_deletion_log_status` (`processing_status`),
  KEY `idx_deletion_log_user` (`performed_by`),
  KEY `idx_deletion_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_deletion_log_request` FOREIGN KEY (`deletion_request_id`) REFERENCES `data_deletion_requests` (`deletion_request_id`),
  CONSTRAINT `fk_deletion_log_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `data_deletion_requests`
--

DROP TABLE IF EXISTS `data_deletion_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `data_deletion_requests` (
  `deletion_request_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `request_reference` varchar(100) NOT NULL,
  `user_id` bigint NOT NULL,
  `request_type` enum('FULL_ACCOUNT_DELETION','PERSONAL_DATA_DELETION','DATA_ANONYMIZATION','OTHER') NOT NULL,
  `request_reason` text,
  `verification_status` enum('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `request_status` enum('SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','IN_PROGRESS','COMPLETED','ON_HOLD','CANCELLED') NOT NULL DEFAULT 'SUBMITTED',
  `assigned_to` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `legal_hold_applied` tinyint(1) NOT NULL DEFAULT '0',
  `legal_hold_reason` varchar(1000) DEFAULT NULL,
  `submitted_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` datetime DEFAULT NULL,
  `completion_due_date` date DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `rejection_reason` varchar(1000) DEFAULT NULL,
  `completion_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`deletion_request_id`),
  UNIQUE KEY `uq_deletion_request_reference` (`request_reference`),
  KEY `idx_deletion_request_user` (`user_id`),
  KEY `idx_deletion_request_status` (`request_status`),
  KEY `idx_deletion_verification_status` (`verification_status`),
  KEY `idx_deletion_assignee` (`assigned_to`),
  KEY `idx_deletion_reviewer` (`reviewed_by`),
  KEY `idx_deletion_submitted_at` (`submitted_at`),
  CONSTRAINT `fk_deletion_request_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_deletion_request_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_deletion_request_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `data_retention_policies`
--

DROP TABLE IF EXISTS `data_retention_policies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `data_retention_policies` (
  `retention_policy_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `policy_code` varchar(100) NOT NULL,
  `policy_name` varchar(200) NOT NULL,
  `data_category` enum('CUSTOMER_DATA','FINANCIAL_DATA','PAYMENT_DATA','ORDER_DATA','AUTHENTICATION_DATA','SECURITY_LOGS','ANALYTICS_DATA','COMMUNICATION_DATA','OTHER') NOT NULL,
  `policy_description` text,
  `retention_period_days` int unsigned NOT NULL,
  `retention_basis` varchar(500) DEFAULT NULL,
  `disposal_method` enum('PERMANENT_DELETION','ANONYMIZATION','ARCHIVAL','MANUAL_REVIEW') NOT NULL,
  `legal_hold_enabled` tinyint(1) NOT NULL DEFAULT '0',
  `policy_status` enum('DRAFT','ACTIVE','INACTIVE','RETIRED') NOT NULL DEFAULT 'DRAFT',
  `effective_from` date NOT NULL,
  `effective_until` date DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`retention_policy_id`),
  UNIQUE KEY `uq_retention_policy_code` (`policy_code`),
  KEY `idx_retention_data_category` (`data_category`),
  KEY `idx_retention_policy_status` (`policy_status`),
  KEY `idx_retention_effective_date` (`effective_from`),
  KEY `fk_retention_policy_creator` (`created_by`),
  KEY `fk_retention_policy_approver` (`approved_by`),
  CONSTRAINT `fk_retention_policy_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_retention_policy_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_retention_policy_dates` CHECK (((`effective_until` is null) or (`effective_until` >= `effective_from`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_assignments`
--

DROP TABLE IF EXISTS `delivery_assignments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_assignments` (
  `delivery_assignment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assignment_number` varchar(60) NOT NULL,
  `order_id` bigint NOT NULL,
  `delivery_executive_id` bigint unsigned NOT NULL,
  `delivery_partner_id` bigint unsigned NOT NULL,
  `assignment_status` enum('ASSIGNED','ACCEPTED','PICKUP_PENDING','PICKED_UP','IN_TRANSIT','OUT_FOR_DELIVERY','DELIVERED','FAILED','REASSIGNED','CANCELLED') NOT NULL DEFAULT 'ASSIGNED',
  `assigned_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `accepted_at` timestamp NULL DEFAULT NULL,
  `picked_up_at` timestamp NULL DEFAULT NULL,
  `delivered_at` timestamp NULL DEFAULT NULL,
  `expected_delivery_at` datetime DEFAULT NULL,
  `reassignment_reason` varchar(1000) DEFAULT NULL,
  `delivery_notes` varchar(1000) DEFAULT NULL,
  `assigned_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_assignment_id`),
  UNIQUE KEY `uq_delivery_assignment_number` (`assignment_number`),
  KEY `idx_delivery_assignment_order` (`order_id`),
  KEY `idx_delivery_assignment_executive` (`delivery_executive_id`),
  KEY `idx_delivery_assignment_partner` (`delivery_partner_id`),
  KEY `idx_delivery_assignment_status` (`assignment_status`),
  KEY `idx_delivery_assignment_date` (`assigned_at`),
  KEY `fk_delivery_assignment_assigned_by` (`assigned_by`),
  CONSTRAINT `fk_delivery_assignment_assigned_by` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_delivery_assignment_executive` FOREIGN KEY (`delivery_executive_id`) REFERENCES `delivery_executives` (`delivery_executive_id`),
  CONSTRAINT `fk_delivery_assignment_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_delivery_assignment_partner` FOREIGN KEY (`delivery_partner_id`) REFERENCES `delivery_partners` (`delivery_partner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_attempts`
--

DROP TABLE IF EXISTS `delivery_attempts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_attempts` (
  `delivery_attempt_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `delivery_assignment_id` bigint unsigned NOT NULL,
  `attempt_number` smallint unsigned NOT NULL,
  `attempt_status` enum('SUCCESSFUL','CUSTOMER_UNAVAILABLE','WRONG_ADDRESS','CUSTOMER_REFUSED','DELIVERY_POSTPONED','OTHER_FAILURE') NOT NULL,
  `failure_reason` varchar(1000) DEFAULT NULL,
  `attempted_at` datetime NOT NULL,
  `next_attempt_at` datetime DEFAULT NULL,
  `attempted_by` bigint DEFAULT NULL,
  `customer_contacted` tinyint(1) NOT NULL DEFAULT '0',
  `customer_response` varchar(500) DEFAULT NULL,
  `location_description` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_attempt_id`),
  UNIQUE KEY `uq_delivery_attempt_number` (`delivery_assignment_id`,`attempt_number`),
  KEY `idx_delivery_attempt_assignment` (`delivery_assignment_id`),
  KEY `idx_delivery_attempt_status` (`attempt_status`),
  KEY `idx_delivery_attempt_date` (`attempted_at`),
  KEY `fk_delivery_attempt_user` (`attempted_by`),
  CONSTRAINT `fk_delivery_attempt_assignment` FOREIGN KEY (`delivery_assignment_id`) REFERENCES `delivery_assignments` (`delivery_assignment_id`),
  CONSTRAINT `fk_delivery_attempt_user` FOREIGN KEY (`attempted_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_delivery_attempt_number` CHECK ((`attempt_number` > 0)),
  CONSTRAINT `chk_delivery_next_attempt` CHECK (((`next_attempt_at` is null) or (`next_attempt_at` >= `attempted_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_charges`
--

DROP TABLE IF EXISTS `delivery_charges`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_charges` (
  `delivery_charge_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `delivery_zone_id` bigint unsigned NOT NULL,
  `charge_name` varchar(150) NOT NULL,
  `delivery_type` enum('STANDARD','EXPRESS','SAME_DAY','SCHEDULED') NOT NULL DEFAULT 'STANDARD',
  `minimum_order_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `maximum_order_amount` decimal(12,2) DEFAULT NULL,
  `delivery_fee` decimal(12,2) NOT NULL DEFAULT '0.00',
  `free_delivery_threshold` decimal(12,2) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `effective_from` datetime DEFAULT NULL,
  `effective_until` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_charge_id`),
  KEY `idx_delivery_charge_zone` (`delivery_zone_id`),
  KEY `idx_delivery_charge_type` (`delivery_type`),
  KEY `idx_delivery_charge_status` (`is_active`),
  CONSTRAINT `fk_delivery_charge_zone` FOREIGN KEY (`delivery_zone_id`) REFERENCES `delivery_zones` (`delivery_zone_id`),
  CONSTRAINT `chk_delivery_charge_amounts` CHECK (((`minimum_order_amount` >= 0) and (`delivery_fee` >= 0) and ((`maximum_order_amount` is null) or (`maximum_order_amount` >= `minimum_order_amount`)) and ((`free_delivery_threshold` is null) or (`free_delivery_threshold` >= 0)))),
  CONSTRAINT `chk_delivery_charge_dates` CHECK (((`effective_until` is null) or (`effective_from` is null) or (`effective_until` >= `effective_from`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_executives`
--

DROP TABLE IF EXISTS `delivery_executives`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_executives` (
  `delivery_executive_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `employee_code` varchar(50) NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `delivery_partner_id` bigint unsigned NOT NULL,
  `full_name` varchar(150) NOT NULL,
  `phone_number` varchar(20) NOT NULL,
  `email` varchar(150) DEFAULT NULL,
  `vehicle_type` enum('TWO_WHEELER','THREE_WHEELER','FOUR_WHEELER','VAN','TRUCK','OTHER') NOT NULL,
  `vehicle_registration_number` varchar(30) DEFAULT NULL,
  `license_number` varchar(50) DEFAULT NULL,
  `employment_status` enum('ACTIVE','INACTIVE','SUSPENDED','TERMINATED') NOT NULL DEFAULT 'ACTIVE',
  `availability_status` enum('AVAILABLE','ON_DELIVERY','OFF_DUTY') NOT NULL DEFAULT 'AVAILABLE',
  `joining_date` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_executive_id`),
  UNIQUE KEY `uq_delivery_employee_code` (`employee_code`),
  UNIQUE KEY `uq_delivery_executive_user` (`user_id`),
  KEY `idx_delivery_executive_partner` (`delivery_partner_id`),
  KEY `idx_delivery_executive_status` (`employment_status`),
  KEY `idx_delivery_executive_availability` (`availability_status`),
  KEY `idx_delivery_executive_phone` (`phone_number`),
  CONSTRAINT `fk_delivery_executive_partner` FOREIGN KEY (`delivery_partner_id`) REFERENCES `delivery_partners` (`delivery_partner_id`),
  CONSTRAINT `fk_delivery_executive_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_feedback`
--

DROP TABLE IF EXISTS `delivery_feedback`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_feedback` (
  `delivery_feedback_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `delivery_assignment_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `overall_rating` tinyint unsigned NOT NULL,
  `delivery_speed_rating` tinyint unsigned DEFAULT NULL,
  `executive_behavior_rating` tinyint unsigned DEFAULT NULL,
  `package_condition_rating` tinyint unsigned DEFAULT NULL,
  `customer_comments` varchar(2000) DEFAULT NULL,
  `feedback_status` enum('SUBMITTED','REVIEWED','FLAGGED') NOT NULL DEFAULT 'SUBMITTED',
  `reviewed_by` bigint DEFAULT NULL,
  `reviewed_at` datetime DEFAULT NULL,
  `submitted_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_feedback_id`),
  UNIQUE KEY `uq_delivery_feedback_assignment` (`delivery_assignment_id`),
  KEY `idx_delivery_feedback_user` (`user_id`),
  KEY `idx_delivery_feedback_rating` (`overall_rating`),
  KEY `idx_delivery_feedback_status` (`feedback_status`),
  KEY `fk_delivery_feedback_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_delivery_feedback_assignment` FOREIGN KEY (`delivery_assignment_id`) REFERENCES `delivery_assignments` (`delivery_assignment_id`),
  CONSTRAINT `fk_delivery_feedback_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_delivery_feedback_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_delivery_feedback_ratings` CHECK (((`overall_rating` between 1 and 5) and ((`delivery_speed_rating` is null) or (`delivery_speed_rating` between 1 and 5)) and ((`executive_behavior_rating` is null) or (`executive_behavior_rating` between 1 and 5)) and ((`package_condition_rating` is null) or (`package_condition_rating` between 1 and 5))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_partners`
--

DROP TABLE IF EXISTS `delivery_partners`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_partners` (
  `delivery_partner_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `partner_code` varchar(50) NOT NULL,
  `partner_name` varchar(150) NOT NULL,
  `partner_type` enum('IN_HOUSE','THIRD_PARTY','COURIER_COMPANY') NOT NULL,
  `contact_person` varchar(150) DEFAULT NULL,
  `contact_phone` varchar(20) DEFAULT NULL,
  `contact_email` varchar(150) DEFAULT NULL,
  `service_description` text,
  `gstin` varchar(15) DEFAULT NULL,
  `partner_status` enum('ACTIVE','INACTIVE','SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
  `contract_start_date` date DEFAULT NULL,
  `contract_end_date` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_partner_id`),
  UNIQUE KEY `uq_delivery_partner_code` (`partner_code`),
  KEY `idx_delivery_partner_name` (`partner_name`),
  KEY `idx_delivery_partner_status` (`partner_status`),
  KEY `idx_delivery_partner_type` (`partner_type`),
  CONSTRAINT `chk_delivery_partner_contract_dates` CHECK (((`contract_end_date` is null) or (`contract_start_date` is null) or (`contract_end_date` >= `contract_start_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_proofs`
--

DROP TABLE IF EXISTS `delivery_proofs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_proofs` (
  `delivery_proof_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `delivery_assignment_id` bigint unsigned NOT NULL,
  `delivery_attempt_id` bigint unsigned DEFAULT NULL,
  `proof_type` enum('OTP_VERIFICATION','CUSTOMER_SIGNATURE','DELIVERY_PHOTO','CUSTOMER_CONFIRMATION','OTHER') NOT NULL,
  `proof_reference` varchar(150) DEFAULT NULL,
  `storage_url` varchar(1000) DEFAULT NULL,
  `verification_status` enum('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `verified_by` bigint DEFAULT NULL,
  `captured_at` datetime NOT NULL,
  `verified_at` datetime DEFAULT NULL,
  `verification_notes` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_proof_id`),
  KEY `idx_delivery_proof_assignment` (`delivery_assignment_id`),
  KEY `idx_delivery_proof_attempt` (`delivery_attempt_id`),
  KEY `idx_delivery_proof_status` (`verification_status`),
  KEY `fk_delivery_proof_verifier` (`verified_by`),
  CONSTRAINT `fk_delivery_proof_assignment` FOREIGN KEY (`delivery_assignment_id`) REFERENCES `delivery_assignments` (`delivery_assignment_id`),
  CONSTRAINT `fk_delivery_proof_attempt` FOREIGN KEY (`delivery_attempt_id`) REFERENCES `delivery_attempts` (`delivery_attempt_id`),
  CONSTRAINT `fk_delivery_proof_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_route_stops`
--

DROP TABLE IF EXISTS `delivery_route_stops`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_route_stops` (
  `delivery_route_stop_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `delivery_route_id` bigint unsigned NOT NULL,
  `delivery_assignment_id` bigint unsigned NOT NULL,
  `stop_sequence` smallint unsigned NOT NULL,
  `stop_status` enum('PENDING','ARRIVED','COMPLETED','SKIPPED','FAILED') NOT NULL DEFAULT 'PENDING',
  `planned_arrival_at` datetime DEFAULT NULL,
  `actual_arrival_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `latitude` decimal(10,7) DEFAULT NULL,
  `longitude` decimal(10,7) DEFAULT NULL,
  `stop_notes` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_route_stop_id`),
  UNIQUE KEY `uq_route_stop_sequence` (`delivery_route_id`,`stop_sequence`),
  UNIQUE KEY `uq_route_assignment` (`delivery_route_id`,`delivery_assignment_id`),
  KEY `idx_route_stop_assignment` (`delivery_assignment_id`),
  KEY `idx_route_stop_status` (`stop_status`),
  CONSTRAINT `fk_route_stop_assignment` FOREIGN KEY (`delivery_assignment_id`) REFERENCES `delivery_assignments` (`delivery_assignment_id`),
  CONSTRAINT `fk_route_stop_route` FOREIGN KEY (`delivery_route_id`) REFERENCES `delivery_routes` (`delivery_route_id`),
  CONSTRAINT `chk_route_stop_latitude` CHECK (((`latitude` is null) or (`latitude` between -(90) and 90))),
  CONSTRAINT `chk_route_stop_longitude` CHECK (((`longitude` is null) or (`longitude` between -(180) and 180))),
  CONSTRAINT `chk_route_stop_sequence` CHECK ((`stop_sequence` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_routes`
--

DROP TABLE IF EXISTS `delivery_routes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_routes` (
  `delivery_route_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `route_number` varchar(60) NOT NULL,
  `delivery_executive_id` bigint unsigned NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `route_status` enum('PLANNED','ASSIGNED','IN_PROGRESS','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PLANNED',
  `route_date` date NOT NULL,
  `planned_start_time` datetime DEFAULT NULL,
  `actual_start_time` datetime DEFAULT NULL,
  `planned_end_time` datetime DEFAULT NULL,
  `actual_end_time` datetime DEFAULT NULL,
  `total_distance_km` decimal(10,2) DEFAULT NULL,
  `route_notes` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_route_id`),
  UNIQUE KEY `uq_delivery_route_number` (`route_number`),
  KEY `idx_delivery_route_executive` (`delivery_executive_id`),
  KEY `idx_delivery_route_warehouse` (`warehouse_id`),
  KEY `idx_delivery_route_date` (`route_date`),
  KEY `idx_delivery_route_status` (`route_status`),
  CONSTRAINT `fk_delivery_route_executive` FOREIGN KEY (`delivery_executive_id`) REFERENCES `delivery_executives` (`delivery_executive_id`),
  CONSTRAINT `fk_delivery_route_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`),
  CONSTRAINT `chk_delivery_route_distance` CHECK (((`total_distance_km` is null) or (`total_distance_km` >= 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_status_history`
--

DROP TABLE IF EXISTS `delivery_status_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_status_history` (
  `delivery_status_history_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `delivery_assignment_id` bigint unsigned NOT NULL,
  `previous_status` enum('ASSIGNED','ACCEPTED','PICKUP_PENDING','PICKED_UP','IN_TRANSIT','OUT_FOR_DELIVERY','DELIVERED','FAILED','REASSIGNED','CANCELLED') DEFAULT NULL,
  `new_status` enum('ASSIGNED','ACCEPTED','PICKUP_PENDING','PICKED_UP','IN_TRANSIT','OUT_FOR_DELIVERY','DELIVERED','FAILED','REASSIGNED','CANCELLED') NOT NULL,
  `changed_by` bigint DEFAULT NULL,
  `location_description` varchar(500) DEFAULT NULL,
  `change_reason` varchar(1000) DEFAULT NULL,
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_status_history_id`),
  KEY `idx_delivery_history_assignment` (`delivery_assignment_id`),
  KEY `idx_delivery_history_status` (`new_status`),
  KEY `idx_delivery_history_date` (`changed_at`),
  KEY `fk_delivery_history_user` (`changed_by`),
  CONSTRAINT `fk_delivery_history_assignment` FOREIGN KEY (`delivery_assignment_id`) REFERENCES `delivery_assignments` (`delivery_assignment_id`),
  CONSTRAINT `fk_delivery_history_user` FOREIGN KEY (`changed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_tracking_events`
--

DROP TABLE IF EXISTS `delivery_tracking_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_tracking_events` (
  `tracking_event_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `delivery_assignment_id` bigint unsigned NOT NULL,
  `event_type` enum('ASSIGNMENT_CREATED','PICKUP_CONFIRMED','PICKED_UP','WAREHOUSE_DEPARTURE','IN_TRANSIT','LOCATION_UPDATED','OUT_FOR_DELIVERY','DELIVERY_ATTEMPTED','DELIVERED','DELIVERY_FAILED','RETURN_INITIATED','RETURNED_TO_WAREHOUSE','OTHER') NOT NULL,
  `event_description` varchar(1000) DEFAULT NULL,
  `location_description` varchar(500) DEFAULT NULL,
  `latitude` decimal(10,7) DEFAULT NULL,
  `longitude` decimal(10,7) DEFAULT NULL,
  `event_source` enum('ADMIN','DELIVERY_EXECUTIVE','SYSTEM','CUSTOMER','PARTNER_API') NOT NULL DEFAULT 'SYSTEM',
  `external_event_reference` varchar(150) DEFAULT NULL,
  `recorded_by` bigint DEFAULT NULL,
  `event_time` datetime NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`tracking_event_id`),
  KEY `idx_tracking_assignment` (`delivery_assignment_id`),
  KEY `idx_tracking_event_type` (`event_type`),
  KEY `idx_tracking_event_time` (`event_time`),
  KEY `idx_tracking_external_reference` (`external_event_reference`),
  KEY `fk_tracking_user` (`recorded_by`),
  CONSTRAINT `fk_tracking_assignment` FOREIGN KEY (`delivery_assignment_id`) REFERENCES `delivery_assignments` (`delivery_assignment_id`),
  CONSTRAINT `fk_tracking_user` FOREIGN KEY (`recorded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_tracking_latitude` CHECK (((`latitude` is null) or (`latitude` between -(90) and 90))),
  CONSTRAINT `chk_tracking_longitude` CHECK (((`longitude` is null) or (`longitude` between -(180) and 180)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `delivery_zones`
--

DROP TABLE IF EXISTS `delivery_zones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_zones` (
  `delivery_zone_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `zone_code` varchar(50) NOT NULL,
  `zone_name` varchar(150) NOT NULL,
  `state_name` varchar(100) NOT NULL,
  `city_name` varchar(100) NOT NULL,
  `postal_codes` json DEFAULT NULL,
  `delivery_zone_status` enum('ACTIVE','INACTIVE','TEMPORARILY_UNAVAILABLE') NOT NULL DEFAULT 'ACTIVE',
  `standard_delivery_days` smallint unsigned NOT NULL DEFAULT '3',
  `express_delivery_available` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_zone_id`),
  UNIQUE KEY `uq_delivery_zone_code` (`zone_code`),
  KEY `idx_delivery_zone_city` (`city_name`,`state_name`),
  KEY `idx_delivery_zone_status` (`delivery_zone_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `email_logs`
--

DROP TABLE IF EXISTS `email_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `email_logs` (
  `email_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `notification_id` bigint unsigned DEFAULT NULL,
  `notification_recipient_id` bigint unsigned DEFAULT NULL,
  `recipient_email` varchar(255) NOT NULL,
  `sender_email` varchar(255) NOT NULL,
  `email_subject` varchar(255) NOT NULL,
  `provider_name` varchar(100) DEFAULT NULL,
  `provider_message_id` varchar(255) DEFAULT NULL,
  `email_status` enum('QUEUED','SENT','DELIVERED','OPENED','BOUNCED','FAILED') NOT NULL DEFAULT 'QUEUED',
  `error_code` varchar(100) DEFAULT NULL,
  `error_message` varchar(500) DEFAULT NULL,
  `sent_at` datetime DEFAULT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `opened_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`email_log_id`),
  KEY `idx_email_log_notification` (`notification_id`),
  KEY `idx_email_log_recipient` (`notification_recipient_id`),
  KEY `idx_email_log_address` (`recipient_email`),
  KEY `idx_email_log_status` (`email_status`),
  KEY `idx_email_log_provider_message` (`provider_message_id`),
  KEY `idx_email_log_created` (`created_at`),
  CONSTRAINT `fk_email_log_notification` FOREIGN KEY (`notification_id`) REFERENCES `notifications` (`notification_id`),
  CONSTRAINT `fk_email_log_recipient` FOREIGN KEY (`notification_recipient_id`) REFERENCES `notification_recipients` (`notification_recipient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exchange_requests`
--

DROP TABLE IF EXISTS `exchange_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `exchange_requests` (
  `exchange_request_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `exchange_reference` varchar(50) NOT NULL,
  `return_request_id` bigint unsigned NOT NULL,
  `return_request_item_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `original_variant_id` bigint NOT NULL,
  `replacement_variant_id` bigint NOT NULL,
  `requested_quantity` int unsigned NOT NULL,
  `approved_quantity` int unsigned NOT NULL DEFAULT '0',
  `exchange_status` enum('REQUESTED','UNDER_REVIEW','APPROVED','REJECTED','REPLACEMENT_PENDING','REPLACEMENT_DISPATCHED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'REQUESTED',
  `exchange_reason` varchar(500) DEFAULT NULL,
  `price_difference` decimal(12,2) NOT NULL DEFAULT '0.00',
  `reviewed_by` bigint DEFAULT NULL,
  `reviewed_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `rejection_reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`exchange_request_id`),
  UNIQUE KEY `uq_exchange_reference` (`exchange_reference`),
  KEY `idx_exchange_return_request` (`return_request_id`),
  KEY `idx_exchange_return_item` (`return_request_item_id`),
  KEY `idx_exchange_user` (`user_id`),
  KEY `idx_exchange_original_variant` (`original_variant_id`),
  KEY `idx_exchange_replacement_variant` (`replacement_variant_id`),
  KEY `idx_exchange_status` (`exchange_status`),
  KEY `fk_exchange_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_exchange_original_variant` FOREIGN KEY (`original_variant_id`) REFERENCES `product_variants` (`variant_id`),
  CONSTRAINT `fk_exchange_replacement_variant` FOREIGN KEY (`replacement_variant_id`) REFERENCES `product_variants` (`variant_id`),
  CONSTRAINT `fk_exchange_return_item` FOREIGN KEY (`return_request_item_id`) REFERENCES `return_request_items` (`return_request_item_id`),
  CONSTRAINT `fk_exchange_return_request` FOREIGN KEY (`return_request_id`) REFERENCES `return_requests` (`return_request_id`),
  CONSTRAINT `fk_exchange_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_exchange_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_exchange_different_variants` CHECK ((`original_variant_id` <> `replacement_variant_id`)),
  CONSTRAINT `chk_exchange_price_difference` CHECK (((`price_difference` >= 0) or (`price_difference` < 0))),
  CONSTRAINT `chk_exchange_quantities` CHECK (((`requested_quantity` > 0) and (`approved_quantity` <= `requested_quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expense_approvals`
--

DROP TABLE IF EXISTS `expense_approvals`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `expense_approvals` (
  `expense_approval_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `business_expense_id` bigint unsigned NOT NULL,
  `approver_id` bigint NOT NULL,
  `approval_level` int NOT NULL DEFAULT '1',
  `approval_status` enum('PENDING','APPROVED','REJECTED','RETURNED_FOR_REVISION') NOT NULL DEFAULT 'PENDING',
  `approval_comments` varchar(1000) DEFAULT NULL,
  `decision_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`expense_approval_id`),
  UNIQUE KEY `uq_expense_approval_level` (`business_expense_id`,`approval_level`),
  KEY `idx_expense_approval_approver` (`approver_id`),
  KEY `idx_expense_approval_status` (`approval_status`),
  CONSTRAINT `fk_expense_approval_approver` FOREIGN KEY (`approver_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_expense_approval_expense` FOREIGN KEY (`business_expense_id`) REFERENCES `business_expenses` (`business_expense_id`),
  CONSTRAINT `chk_expense_approval_level` CHECK ((`approval_level` >= 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expense_categories`
--

DROP TABLE IF EXISTS `expense_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `expense_categories` (
  `expense_category_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `category_code` varchar(50) NOT NULL,
  `category_name` varchar(150) NOT NULL,
  `parent_category_id` bigint unsigned DEFAULT NULL,
  `category_description` varchar(500) DEFAULT NULL,
  `is_tax_deductible` tinyint(1) NOT NULL DEFAULT '0',
  `requires_approval` tinyint(1) NOT NULL DEFAULT '1',
  `category_status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`expense_category_id`),
  UNIQUE KEY `uq_expense_category_code` (`category_code`),
  KEY `idx_expense_parent_category` (`parent_category_id`),
  KEY `idx_expense_category_status` (`category_status`),
  CONSTRAINT `fk_expense_parent_category` FOREIGN KEY (`parent_category_id`) REFERENCES `expense_categories` (`expense_category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `financial_periods`
--

DROP TABLE IF EXISTS `financial_periods`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `financial_periods` (
  `financial_period_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `period_name` varchar(100) NOT NULL,
  `period_code` varchar(50) NOT NULL,
  `period_type` enum('MONTHLY','QUARTERLY','HALF_YEARLY','ANNUAL') NOT NULL,
  `financial_year` varchar(20) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `period_status` enum('OPEN','CLOSING','CLOSED','LOCKED') NOT NULL DEFAULT 'OPEN',
  `closed_by` bigint DEFAULT NULL,
  `closed_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`financial_period_id`),
  UNIQUE KEY `uq_financial_period_code` (`period_code`),
  KEY `idx_financial_period_dates` (`start_date`,`end_date`),
  KEY `idx_financial_period_year` (`financial_year`),
  KEY `idx_financial_period_status` (`period_status`),
  KEY `fk_financial_period_closer` (`closed_by`),
  CONSTRAINT `fk_financial_period_closer` FOREIGN KEY (`closed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_financial_period_dates` CHECK ((`end_date` >= `start_date`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `financial_transactions`
--

DROP TABLE IF EXISTS `financial_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `financial_transactions` (
  `financial_transaction_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `transaction_reference` varchar(100) NOT NULL,
  `transaction_type` enum('CUSTOMER_PAYMENT','SUPPLIER_PAYMENT','CUSTOMER_REFUND','MEMBERSHIP_PAYMENT','BUSINESS_EXPENSE','WALLET_CREDIT','WALLET_DEBIT','OTHER') NOT NULL,
  `transaction_direction` enum('INCOMING','OUTGOING') NOT NULL,
  `reference_type` varchar(50) DEFAULT NULL,
  `reference_id` bigint unsigned DEFAULT NULL,
  `transaction_amount` decimal(15,2) NOT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `payment_method` varchar(50) DEFAULT NULL,
  `transaction_date` datetime NOT NULL,
  `transaction_status` enum('PENDING','SUCCESS','FAILED','REVERSED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `external_transaction_reference` varchar(150) DEFAULT NULL,
  `recorded_by` bigint DEFAULT NULL,
  `transaction_description` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`financial_transaction_id`),
  UNIQUE KEY `uq_financial_transaction_reference` (`transaction_reference`),
  KEY `idx_financial_transaction_type` (`transaction_type`),
  KEY `idx_financial_transaction_date` (`transaction_date`),
  KEY `idx_financial_transaction_status` (`transaction_status`),
  KEY `idx_financial_transaction_reference` (`reference_type`,`reference_id`),
  KEY `idx_external_transaction_reference` (`external_transaction_reference`),
  KEY `fk_financial_transaction_recorded_by` (`recorded_by`),
  CONSTRAINT `fk_financial_transaction_recorded_by` FOREIGN KEY (`recorded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_financial_transaction_amount` CHECK ((`transaction_amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `goods_receipt_items`
--

DROP TABLE IF EXISTS `goods_receipt_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `goods_receipt_items` (
  `receipt_item_id` bigint NOT NULL AUTO_INCREMENT,
  `goods_receipt_id` bigint NOT NULL,
  `po_item_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `delivered_quantity` decimal(12,3) NOT NULL,
  `accepted_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `rejected_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `rejection_reason` varchar(500) DEFAULT NULL,
  `batch_number` varchar(100) DEFAULT NULL,
  `manufacturing_date` date DEFAULT NULL,
  `expiry_date` date DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`receipt_item_id`),
  KEY `idx_gr_items_receipt` (`goods_receipt_id`),
  KEY `idx_gr_items_po_item` (`po_item_id`),
  KEY `idx_gr_items_variant` (`variant_id`),
  KEY `idx_gr_items_batch` (`batch_number`),
  KEY `idx_gr_items_expiry` (`expiry_date`),
  CONSTRAINT `fk_gr_items_po_item` FOREIGN KEY (`po_item_id`) REFERENCES `purchase_order_items` (`po_item_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_gr_items_receipt` FOREIGN KEY (`goods_receipt_id`) REFERENCES `goods_receipts` (`goods_receipt_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_gr_items_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_gr_item_expiry` CHECK (((`expiry_date` is null) or (`manufacturing_date` is null) or (`expiry_date` >= `manufacturing_date`))),
  CONSTRAINT `chk_gr_item_quantities` CHECK (((`delivered_quantity` > 0) and (`accepted_quantity` >= 0) and (`rejected_quantity` >= 0) and ((`accepted_quantity` + `rejected_quantity`) <= `delivered_quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `goods_receipts`
--

DROP TABLE IF EXISTS `goods_receipts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `goods_receipts` (
  `goods_receipt_id` bigint NOT NULL AUTO_INCREMENT,
  `grn_number` varchar(40) NOT NULL,
  `purchase_order_id` bigint NOT NULL,
  `supplier_id` bigint NOT NULL,
  `received_by` bigint NOT NULL,
  `receipt_date` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `supplier_delivery_reference` varchar(100) DEFAULT NULL,
  `received_status` enum('DRAFT','UNDER_VERIFICATION','ACCEPTED','PARTIALLY_ACCEPTED','REJECTED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `warehouse_notes` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`goods_receipt_id`),
  UNIQUE KEY `grn_number` (`grn_number`),
  KEY `fk_goods_receipts_user` (`received_by`),
  KEY `idx_grn_po` (`purchase_order_id`),
  KEY `idx_grn_supplier` (`supplier_id`),
  KEY `idx_grn_date` (`receipt_date`),
  KEY `idx_grn_status` (`received_status`),
  CONSTRAINT `fk_goods_receipts_po` FOREIGN KEY (`purchase_order_id`) REFERENCES `purchase_orders` (`purchase_order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_goods_receipts_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_goods_receipts_user` FOREIGN KEY (`received_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inventory_adjustments`
--

DROP TABLE IF EXISTS `inventory_adjustments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_adjustments` (
  `adjustment_id` bigint NOT NULL AUTO_INCREMENT,
  `adjustment_reference` varchar(60) NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `batch_id` bigint DEFAULT NULL,
  `adjustment_type` enum('INCREASE','DECREASE','DAMAGE','EXPIRY','CORRECTION') NOT NULL,
  `system_quantity` decimal(14,3) NOT NULL,
  `physical_quantity` decimal(14,3) NOT NULL,
  `adjustment_quantity` decimal(14,3) NOT NULL,
  `adjustment_reason` varchar(500) NOT NULL,
  `requested_by` bigint NOT NULL,
  `approved_by` bigint DEFAULT NULL,
  `adjustment_status` enum('PENDING','APPROVED','REJECTED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `approved_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`adjustment_id`),
  UNIQUE KEY `adjustment_reference` (`adjustment_reference`),
  KEY `fk_inventory_adjustment_batch` (`batch_id`),
  KEY `fk_inventory_adjustment_requester` (`requested_by`),
  KEY `fk_inventory_adjustment_approver` (`approved_by`),
  KEY `idx_inventory_adjustment_warehouse` (`warehouse_id`),
  KEY `idx_inventory_adjustment_variant` (`variant_id`),
  KEY `idx_inventory_adjustment_status` (`adjustment_status`),
  KEY `idx_inventory_adjustment_date` (`created_at`),
  CONSTRAINT `fk_inventory_adjustment_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_adjustment_batch` FOREIGN KEY (`batch_id`) REFERENCES `inventory_batches` (`batch_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_adjustment_requester` FOREIGN KEY (`requested_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_adjustment_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_adjustment_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_inventory_adjustment_quantities` CHECK (((`system_quantity` >= 0) and (`physical_quantity` >= 0) and (`adjustment_quantity` >= 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inventory_alerts`
--

DROP TABLE IF EXISTS `inventory_alerts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_alerts` (
  `alert_id` bigint NOT NULL AUTO_INCREMENT,
  `alert_reference` varchar(60) NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `location_id` bigint DEFAULT NULL,
  `variant_id` bigint NOT NULL,
  `batch_id` bigint DEFAULT NULL,
  `alert_type` enum('LOW_STOCK','OUT_OF_STOCK','EXPIRING_SOON','EXPIRED','DAMAGED_STOCK','REORDER_REQUIRED') NOT NULL,
  `alert_severity` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `alert_message` varchar(500) NOT NULL,
  `threshold_quantity` decimal(14,3) DEFAULT NULL,
  `current_quantity` decimal(14,3) DEFAULT NULL,
  `alert_status` enum('OPEN','ACKNOWLEDGED','RESOLVED','DISMISSED') NOT NULL DEFAULT 'OPEN',
  `assigned_to` bigint DEFAULT NULL,
  `acknowledged_at` datetime DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`alert_id`),
  UNIQUE KEY `alert_reference` (`alert_reference`),
  KEY `fk_inventory_alert_location` (`location_id`),
  KEY `fk_inventory_alert_assignee` (`assigned_to`),
  KEY `idx_inventory_alert_warehouse` (`warehouse_id`),
  KEY `idx_inventory_alert_variant` (`variant_id`),
  KEY `idx_inventory_alert_batch` (`batch_id`),
  KEY `idx_inventory_alert_type` (`alert_type`),
  KEY `idx_inventory_alert_severity` (`alert_severity`),
  KEY `idx_inventory_alert_status` (`alert_status`),
  KEY `idx_inventory_alert_created` (`created_at`),
  CONSTRAINT `fk_inventory_alert_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_alert_batch` FOREIGN KEY (`batch_id`) REFERENCES `inventory_batches` (`batch_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_alert_location` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`location_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_alert_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_alert_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_inventory_alert_quantities` CHECK ((((`threshold_quantity` is null) or (`threshold_quantity` >= 0)) and ((`current_quantity` is null) or (`current_quantity` >= 0))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inventory_batches`
--

DROP TABLE IF EXISTS `inventory_batches`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_batches` (
  `batch_id` bigint NOT NULL AUTO_INCREMENT,
  `warehouse_id` bigint NOT NULL,
  `location_id` bigint DEFAULT NULL,
  `variant_id` bigint NOT NULL,
  `supplier_id` bigint DEFAULT NULL,
  `goods_receipt_item_id` bigint DEFAULT NULL,
  `batch_number` varchar(100) NOT NULL,
  `manufacturing_date` date DEFAULT NULL,
  `expiry_date` date DEFAULT NULL,
  `received_quantity` decimal(14,3) NOT NULL,
  `available_quantity` decimal(14,3) NOT NULL,
  `damaged_quantity` decimal(14,3) NOT NULL DEFAULT '0.000',
  `purchase_cost` decimal(12,2) DEFAULT NULL,
  `batch_status` enum('ACTIVE','EXPIRED','QUARANTINED','DEPLETED','RECALLED') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`batch_id`),
  UNIQUE KEY `uq_inventory_batch` (`warehouse_id`,`variant_id`,`batch_number`),
  KEY `fk_inventory_batches_location` (`location_id`),
  KEY `fk_inventory_batches_supplier` (`supplier_id`),
  KEY `idx_inventory_batches_variant` (`variant_id`),
  KEY `idx_inventory_batches_warehouse` (`warehouse_id`),
  KEY `idx_inventory_batches_expiry` (`expiry_date`),
  KEY `idx_inventory_batches_status` (`batch_status`),
  KEY `idx_inventory_batches_receipt` (`goods_receipt_item_id`),
  CONSTRAINT `fk_inventory_batches_location` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`location_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_batches_receipt_item` FOREIGN KEY (`goods_receipt_item_id`) REFERENCES `goods_receipt_items` (`receipt_item_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_batches_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_batches_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_batches_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_inventory_batch_cost` CHECK (((`purchase_cost` is null) or (`purchase_cost` >= 0))),
  CONSTRAINT `chk_inventory_batch_dates` CHECK (((`expiry_date` is null) or (`manufacturing_date` is null) or (`expiry_date` >= `manufacturing_date`))),
  CONSTRAINT `chk_inventory_batch_quantities` CHECK (((`received_quantity` > 0) and (`available_quantity` >= 0) and (`damaged_quantity` >= 0) and ((`available_quantity` + `damaged_quantity`) <= `received_quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inventory_reservations`
--

DROP TABLE IF EXISTS `inventory_reservations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_reservations` (
  `reservation_id` bigint NOT NULL AUTO_INCREMENT,
  `reservation_reference` varchar(60) NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `location_id` bigint DEFAULT NULL,
  `variant_id` bigint NOT NULL,
  `batch_id` bigint DEFAULT NULL,
  `order_id` bigint NOT NULL,
  `reserved_quantity` decimal(14,3) NOT NULL,
  `reservation_status` enum('ACTIVE','RELEASED','CONSUMED','EXPIRED','CANCELLED') NOT NULL DEFAULT 'ACTIVE',
  `reserved_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `expires_at` datetime DEFAULT NULL,
  `released_at` datetime DEFAULT NULL,
  `notes` varchar(500) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`reservation_id`),
  UNIQUE KEY `reservation_reference` (`reservation_reference`),
  KEY `fk_inventory_reservation_location` (`location_id`),
  KEY `idx_reservation_warehouse` (`warehouse_id`),
  KEY `idx_reservation_variant` (`variant_id`),
  KEY `idx_reservation_batch` (`batch_id`),
  KEY `idx_reservation_order` (`order_id`),
  KEY `idx_reservation_status` (`reservation_status`),
  KEY `idx_reservation_expiry` (`expires_at`),
  CONSTRAINT `fk_inventory_reservation_batch` FOREIGN KEY (`batch_id`) REFERENCES `inventory_batches` (`batch_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_reservation_location` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`location_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_reservation_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_reservation_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_inventory_reservation_expiry` CHECK (((`expires_at` is null) or (`expires_at` > `reserved_at`))),
  CONSTRAINT `chk_inventory_reservation_quantity` CHECK ((`reserved_quantity` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inventory_stock`
--

DROP TABLE IF EXISTS `inventory_stock`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_stock` (
  `inventory_stock_id` bigint NOT NULL AUTO_INCREMENT,
  `warehouse_id` bigint NOT NULL,
  `location_id` bigint DEFAULT NULL,
  `variant_id` bigint NOT NULL,
  `total_quantity` decimal(14,3) NOT NULL DEFAULT '0.000',
  `reserved_quantity` decimal(14,3) NOT NULL DEFAULT '0.000',
  `damaged_quantity` decimal(14,3) NOT NULL DEFAULT '0.000',
  `available_quantity` decimal(14,3) GENERATED ALWAYS AS (((`total_quantity` - `reserved_quantity`) - `damaged_quantity`)) STORED,
  `last_stock_updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`inventory_stock_id`),
  UNIQUE KEY `uq_warehouse_variant_location` (`warehouse_id`,`variant_id`,(coalesce(`location_id`,0))),
  KEY `idx_inventory_stock_warehouse` (`warehouse_id`),
  KEY `idx_inventory_stock_variant` (`variant_id`),
  KEY `idx_inventory_stock_location` (`location_id`),
  KEY `idx_inventory_available` (`available_quantity`),
  CONSTRAINT `fk_inventory_stock_location` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`location_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_stock_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_stock_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_inventory_quantities` CHECK (((`total_quantity` >= 0) and (`reserved_quantity` >= 0) and (`damaged_quantity` >= 0) and ((`reserved_quantity` + `damaged_quantity`) <= `total_quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inventory_stock_count_items`
--

DROP TABLE IF EXISTS `inventory_stock_count_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_stock_count_items` (
  `count_item_id` bigint NOT NULL AUTO_INCREMENT,
  `stock_count_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `location_id` bigint DEFAULT NULL,
  `batch_id` bigint DEFAULT NULL,
  `system_quantity` decimal(14,3) NOT NULL,
  `physical_quantity` decimal(14,3) DEFAULT NULL,
  `variance_quantity` decimal(14,3) GENERATED ALWAYS AS ((`physical_quantity` - `system_quantity`)) STORED,
  `counting_status` enum('PENDING','COUNTED','RECOUNT_REQUIRED','VERIFIED') NOT NULL DEFAULT 'PENDING',
  `counted_by` bigint DEFAULT NULL,
  `counted_at` datetime DEFAULT NULL,
  `verification_notes` varchar(500) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`count_item_id`),
  UNIQUE KEY `uq_stock_count_variant_location_batch` (`stock_count_id`,`variant_id`,(coalesce(`location_id`,0)),(coalesce(`batch_id`,0))),
  KEY `fk_stock_count_items_location` (`location_id`),
  KEY `fk_stock_count_items_batch` (`batch_id`),
  KEY `idx_stock_count_items_session` (`stock_count_id`),
  KEY `idx_stock_count_items_variant` (`variant_id`),
  KEY `idx_stock_count_items_status` (`counting_status`),
  KEY `idx_stock_count_items_counter` (`counted_by`),
  CONSTRAINT `fk_stock_count_items_batch` FOREIGN KEY (`batch_id`) REFERENCES `inventory_batches` (`batch_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_count_items_counter` FOREIGN KEY (`counted_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_count_items_location` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`location_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_count_items_session` FOREIGN KEY (`stock_count_id`) REFERENCES `inventory_stock_counts` (`stock_count_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_count_items_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_stock_count_item_physical_quantity` CHECK (((`physical_quantity` is null) or (`physical_quantity` >= 0))),
  CONSTRAINT `chk_stock_count_item_system_quantity` CHECK ((`system_quantity` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inventory_stock_counts`
--

DROP TABLE IF EXISTS `inventory_stock_counts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_stock_counts` (
  `stock_count_id` bigint NOT NULL AUTO_INCREMENT,
  `count_reference` varchar(60) NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `count_type` enum('FULL','PARTIAL','CYCLE_COUNT','AUDIT') NOT NULL DEFAULT 'FULL',
  `count_status` enum('DRAFT','IN_PROGRESS','SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `scheduled_date` date DEFAULT NULL,
  `started_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `initiated_by` bigint NOT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `notes` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`stock_count_id`),
  UNIQUE KEY `count_reference` (`count_reference`),
  KEY `fk_stock_counts_reviewer` (`reviewed_by`),
  KEY `fk_stock_counts_approver` (`approved_by`),
  KEY `idx_stock_counts_warehouse` (`warehouse_id`),
  KEY `idx_stock_counts_status` (`count_status`),
  KEY `idx_stock_counts_scheduled_date` (`scheduled_date`),
  KEY `idx_stock_counts_initiator` (`initiated_by`),
  CONSTRAINT `fk_stock_counts_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_counts_initiator` FOREIGN KEY (`initiated_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_counts_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_counts_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inventory_transactions`
--

DROP TABLE IF EXISTS `inventory_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_transactions` (
  `transaction_id` bigint NOT NULL AUTO_INCREMENT,
  `transaction_reference` varchar(60) NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `location_id` bigint DEFAULT NULL,
  `variant_id` bigint NOT NULL,
  `batch_id` bigint DEFAULT NULL,
  `transaction_type` enum('PURCHASE_RECEIPT','SALE','CUSTOMER_RETURN','SUPPLIER_RETURN','DAMAGE','ADJUSTMENT','TRANSFER_IN','TRANSFER_OUT') NOT NULL,
  `quantity` decimal(14,3) NOT NULL,
  `stock_direction` enum('IN','OUT') NOT NULL,
  `reference_type` varchar(50) DEFAULT NULL,
  `reference_id` bigint DEFAULT NULL,
  `unit_cost` decimal(12,2) DEFAULT NULL,
  `performed_by` bigint NOT NULL,
  `transaction_notes` varchar(500) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`transaction_id`),
  UNIQUE KEY `transaction_reference` (`transaction_reference`),
  KEY `fk_inventory_txn_location` (`location_id`),
  KEY `fk_inventory_txn_user` (`performed_by`),
  KEY `idx_inventory_txn_warehouse` (`warehouse_id`),
  KEY `idx_inventory_txn_variant` (`variant_id`),
  KEY `idx_inventory_txn_batch` (`batch_id`),
  KEY `idx_inventory_txn_type` (`transaction_type`),
  KEY `idx_inventory_txn_created` (`created_at`),
  KEY `idx_inventory_txn_reference` (`reference_type`,`reference_id`),
  CONSTRAINT `fk_inventory_txn_batch` FOREIGN KEY (`batch_id`) REFERENCES `inventory_batches` (`batch_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_txn_location` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`location_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_txn_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_txn_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inventory_txn_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_inventory_txn_cost` CHECK (((`unit_cost` is null) or (`unit_cost` >= 0))),
  CONSTRAINT `chk_inventory_txn_quantity` CHECK ((`quantity` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `journal_entries`
--

DROP TABLE IF EXISTS `journal_entries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `journal_entries` (
  `journal_entry_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `journal_number` varchar(50) NOT NULL,
  `financial_period_id` bigint unsigned NOT NULL,
  `entry_date` date NOT NULL,
  `entry_type` enum('GENERAL','SALES','PURCHASE','PAYMENT','RECEIPT','REFUND','ADJUSTMENT','REVERSAL') NOT NULL,
  `reference_type` varchar(50) DEFAULT NULL,
  `reference_id` bigint unsigned DEFAULT NULL,
  `narration` varchar(500) NOT NULL,
  `total_debit` decimal(15,2) NOT NULL DEFAULT '0.00',
  `total_credit` decimal(15,2) NOT NULL DEFAULT '0.00',
  `entry_status` enum('DRAFT','POSTED','REVERSED') NOT NULL DEFAULT 'DRAFT',
  `created_by` bigint DEFAULT NULL,
  `posted_by` bigint DEFAULT NULL,
  `posted_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`journal_entry_id`),
  UNIQUE KEY `uq_journal_number` (`journal_number`),
  KEY `idx_journal_period` (`financial_period_id`),
  KEY `idx_journal_entry_date` (`entry_date`),
  KEY `idx_journal_entry_type` (`entry_type`),
  KEY `idx_journal_entry_status` (`entry_status`),
  KEY `idx_journal_reference` (`reference_type`,`reference_id`),
  KEY `fk_journal_created_by` (`created_by`),
  KEY `fk_journal_posted_by` (`posted_by`),
  CONSTRAINT `fk_journal_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_journal_financial_period` FOREIGN KEY (`financial_period_id`) REFERENCES `financial_periods` (`financial_period_id`),
  CONSTRAINT `fk_journal_posted_by` FOREIGN KEY (`posted_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_journal_totals` CHECK (((`total_debit` >= 0) and (`total_credit` >= 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `journal_entry_lines`
--

DROP TABLE IF EXISTS `journal_entry_lines`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `journal_entry_lines` (
  `journal_entry_line_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `journal_entry_id` bigint unsigned NOT NULL,
  `account_id` bigint unsigned NOT NULL,
  `line_description` varchar(300) DEFAULT NULL,
  `debit_amount` decimal(15,2) NOT NULL DEFAULT '0.00',
  `credit_amount` decimal(15,2) NOT NULL DEFAULT '0.00',
  `reference_type` varchar(50) DEFAULT NULL,
  `reference_id` bigint unsigned DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`journal_entry_line_id`),
  KEY `idx_journal_line_entry` (`journal_entry_id`),
  KEY `idx_journal_line_account` (`account_id`),
  KEY `idx_journal_line_reference` (`reference_type`,`reference_id`),
  CONSTRAINT `fk_journal_line_account` FOREIGN KEY (`account_id`) REFERENCES `chart_of_accounts` (`account_id`),
  CONSTRAINT `fk_journal_line_entry` FOREIGN KEY (`journal_entry_id`) REFERENCES `journal_entries` (`journal_entry_id`),
  CONSTRAINT `chk_journal_line_amounts` CHECK (((`debit_amount` >= 0) and (`credit_amount` >= 0) and (((`debit_amount` > 0) and (`credit_amount` = 0)) or ((`credit_amount` > 0) and (`debit_amount` = 0)))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `kpi_definitions`
--

DROP TABLE IF EXISTS `kpi_definitions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kpi_definitions` (
  `kpi_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `kpi_code` varchar(100) NOT NULL,
  `kpi_name` varchar(200) NOT NULL,
  `kpi_description` varchar(1000) DEFAULT NULL,
  `kpi_category` enum('SALES','CUSTOMER','ORDERS','INVENTORY','MEMBERSHIP','FINANCE','DELIVERY','MARKETING','OPERATIONS') NOT NULL,
  `calculation_method` text NOT NULL,
  `measurement_unit` enum('COUNT','CURRENCY','PERCENTAGE','RATIO','DURATION','QUANTITY') NOT NULL,
  `target_value` decimal(18,4) DEFAULT NULL,
  `aggregation_period` enum('DAILY','WEEKLY','MONTHLY','QUARTERLY','YEARLY') NOT NULL DEFAULT 'MONTHLY',
  `is_system_kpi` tinyint(1) NOT NULL DEFAULT '0',
  `kpi_status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`kpi_id`),
  UNIQUE KEY `uq_kpi_code` (`kpi_code`),
  KEY `idx_kpi_category` (`kpi_category`),
  KEY `idx_kpi_status` (`kpi_status`),
  KEY `idx_kpi_aggregation_period` (`aggregation_period`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `kpi_measurements`
--

DROP TABLE IF EXISTS `kpi_measurements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kpi_measurements` (
  `kpi_measurement_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `kpi_id` bigint unsigned NOT NULL,
  `measurement_period` enum('DAILY','WEEKLY','MONTHLY','QUARTERLY','YEARLY') NOT NULL,
  `period_start_date` date NOT NULL,
  `period_end_date` date NOT NULL,
  `actual_value` decimal(18,4) NOT NULL,
  `target_value` decimal(18,4) DEFAULT NULL,
  `previous_period_value` decimal(18,4) DEFAULT NULL,
  `achievement_percentage` decimal(9,4) DEFAULT NULL,
  `calculation_status` enum('PENDING','CALCULATED','VERIFIED','FAILED') NOT NULL DEFAULT 'PENDING',
  `calculated_at` datetime DEFAULT NULL,
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `calculation_notes` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`kpi_measurement_id`),
  UNIQUE KEY `uq_kpi_measurement_period` (`kpi_id`,`measurement_period`,`period_start_date`,`period_end_date`),
  KEY `idx_kpi_measurement_dates` (`period_start_date`,`period_end_date`),
  KEY `idx_kpi_measurement_status` (`calculation_status`),
  KEY `fk_kpi_measurement_verifier` (`verified_by`),
  CONSTRAINT `fk_kpi_measurement_definition` FOREIGN KEY (`kpi_id`) REFERENCES `kpi_definitions` (`kpi_id`),
  CONSTRAINT `fk_kpi_measurement_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_kpi_achievement` CHECK (((`achievement_percentage` is null) or (`achievement_percentage` >= 0))),
  CONSTRAINT `chk_kpi_measurement_dates` CHECK ((`period_end_date` >= `period_start_date`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `marketing_campaigns`
--

DROP TABLE IF EXISTS `marketing_campaigns`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `marketing_campaigns` (
  `marketing_campaign_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `campaign_name` varchar(200) NOT NULL,
  `campaign_code` varchar(60) NOT NULL,
  `campaign_description` text,
  `campaign_type` enum('ACQUISITION','RETENTION','PRODUCT_PROMOTION','MEMBERSHIP_PROMOTION','BRAND_AWARENESS','FESTIVAL_CAMPAIGN','OTHER') NOT NULL,
  `campaign_status` enum('DRAFT','SCHEDULED','ACTIVE','PAUSED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `start_date` datetime DEFAULT NULL,
  `end_date` datetime DEFAULT NULL,
  `budget` decimal(14,2) NOT NULL DEFAULT '0.00',
  `actual_spend` decimal(14,2) NOT NULL DEFAULT '0.00',
  `target_customer_count` int unsigned DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`marketing_campaign_id`),
  UNIQUE KEY `uq_marketing_campaign_code` (`campaign_code`),
  KEY `idx_marketing_campaign_status` (`campaign_status`),
  KEY `idx_marketing_campaign_type` (`campaign_type`),
  KEY `idx_marketing_campaign_dates` (`start_date`,`end_date`),
  KEY `idx_marketing_campaign_creator` (`created_by`),
  KEY `fk_marketing_campaign_approver` (`approved_by`),
  CONSTRAINT `fk_marketing_campaign_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_marketing_campaign_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_marketing_campaign_budget` CHECK (((`budget` >= 0) and (`actual_spend` >= 0))),
  CONSTRAINT `chk_marketing_campaign_dates` CHECK (((`start_date` is null) or (`end_date` is null) or (`end_date` >= `start_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `marketing_channels`
--

DROP TABLE IF EXISTS `marketing_channels`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `marketing_channels` (
  `marketing_channel_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `channel_name` varchar(120) NOT NULL,
  `channel_code` varchar(50) NOT NULL,
  `channel_type` enum('EMAIL','SMS','WHATSAPP','SOCIAL_MEDIA','SEARCH_ENGINE','WEBSITE','MOBILE_APP','OTHER') NOT NULL,
  `platform_name` varchar(120) DEFAULT NULL,
  `channel_description` varchar(500) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `configuration_reference` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`marketing_channel_id`),
  UNIQUE KEY `uq_marketing_channel_name` (`channel_name`),
  UNIQUE KEY `uq_marketing_channel_code` (`channel_code`),
  KEY `idx_marketing_channel_type` (`channel_type`),
  KEY `idx_marketing_channel_status` (`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_applications`
--

DROP TABLE IF EXISTS `membership_applications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_applications` (
  `application_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `application_number` varchar(60) NOT NULL,
  `user_id` bigint NOT NULL,
  `membership_plan_id` bigint unsigned NOT NULL,
  `application_status` enum('SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','PAYMENT_PENDING','COMPLETED','CANCELLED') NOT NULL DEFAULT 'SUBMITTED',
  `applicant_notes` text,
  `rejection_reason` varchar(1000) DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `submitted_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` timestamp NULL DEFAULT NULL,
  `completed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`application_id`),
  UNIQUE KEY `uq_membership_application_number` (`application_number`),
  KEY `idx_membership_application_user` (`user_id`),
  KEY `idx_membership_application_plan` (`membership_plan_id`),
  KEY `idx_membership_application_status` (`application_status`),
  KEY `fk_membership_application_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_membership_application_plan` FOREIGN KEY (`membership_plan_id`) REFERENCES `membership_plans` (`membership_plan_id`),
  CONSTRAINT `fk_membership_application_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_membership_application_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_audit_logs`
--

DROP TABLE IF EXISTS `membership_audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_audit_logs` (
  `membership_audit_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `membership_id` bigint unsigned DEFAULT NULL,
  `application_id` bigint unsigned DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `action_type` enum('APPLICATION_CREATED','APPLICATION_APPROVED','APPLICATION_REJECTED','MEMBERSHIP_ACTIVATED','MEMBERSHIP_SUSPENDED','MEMBERSHIP_CANCELLED','MEMBERSHIP_RENEWED','BENEFIT_USED','KIT_ASSIGNED','KIT_DISPATCHED','KIT_DELIVERED','ADMIN_ACTION','OTHER') NOT NULL,
  `entity_type` varchar(100) NOT NULL,
  `entity_id` bigint DEFAULT NULL,
  `old_value` json DEFAULT NULL,
  `new_value` json DEFAULT NULL,
  `action_description` varchar(1000) DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`membership_audit_id`),
  KEY `idx_membership_audit_membership` (`membership_id`),
  KEY `idx_membership_audit_application` (`application_id`),
  KEY `idx_membership_audit_user` (`user_id`),
  KEY `idx_membership_audit_action` (`action_type`),
  KEY `idx_membership_audit_date` (`created_at`),
  CONSTRAINT `fk_membership_audit_application` FOREIGN KEY (`application_id`) REFERENCES `membership_applications` (`application_id`),
  CONSTRAINT `fk_membership_audit_membership` FOREIGN KEY (`membership_id`) REFERENCES `customer_memberships` (`membership_id`),
  CONSTRAINT `fk_membership_audit_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_benefit_usage`
--

DROP TABLE IF EXISTS `membership_benefit_usage`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_benefit_usage` (
  `benefit_usage_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `membership_id` bigint unsigned NOT NULL,
  `membership_benefit_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `usage_reference` varchar(100) NOT NULL,
  `usage_status` enum('REQUESTED','APPROVED','IN_PROGRESS','COMPLETED','REJECTED','CANCELLED') NOT NULL DEFAULT 'REQUESTED',
  `service_description` text,
  `benefit_value` decimal(12,2) DEFAULT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `requested_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `completed_at` timestamp NULL DEFAULT NULL,
  `handled_by` bigint DEFAULT NULL,
  `service_notes` varchar(2000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`benefit_usage_id`),
  UNIQUE KEY `uq_benefit_usage_reference` (`usage_reference`),
  KEY `idx_benefit_usage_membership` (`membership_id`),
  KEY `idx_benefit_usage_benefit` (`membership_benefit_id`),
  KEY `idx_benefit_usage_user` (`user_id`),
  KEY `idx_benefit_usage_status` (`usage_status`),
  KEY `fk_benefit_usage_handler` (`handled_by`),
  CONSTRAINT `fk_benefit_usage_benefit` FOREIGN KEY (`membership_benefit_id`) REFERENCES `membership_benefits` (`membership_benefit_id`),
  CONSTRAINT `fk_benefit_usage_handler` FOREIGN KEY (`handled_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_benefit_usage_membership` FOREIGN KEY (`membership_id`) REFERENCES `customer_memberships` (`membership_id`),
  CONSTRAINT `fk_benefit_usage_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_benefit_usage_value` CHECK (((`benefit_value` is null) or (`benefit_value` >= 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_benefits`
--

DROP TABLE IF EXISTS `membership_benefits`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_benefits` (
  `membership_benefit_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `benefit_code` varchar(50) NOT NULL,
  `benefit_name` varchar(150) NOT NULL,
  `benefit_category` enum('FMCG','INSURANCE','REAL_ESTATE','EDUCATION','HEALTHCARE','EMPLOYMENT','BUSINESS','OTHER') NOT NULL,
  `benefit_description` text,
  `benefit_type` enum('DISCOUNT','SERVICE_ASSISTANCE','PRIORITY_ACCESS','FREE_SERVICE','OTHER') NOT NULL,
  `benefit_value` decimal(12,2) DEFAULT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `terms_and_conditions` text,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`membership_benefit_id`),
  UNIQUE KEY `uq_membership_benefit_code` (`benefit_code`),
  KEY `idx_membership_benefit_category` (`benefit_category`,`is_active`),
  KEY `idx_membership_benefit_type` (`benefit_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_kit_items`
--

DROP TABLE IF EXISTS `membership_kit_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_kit_items` (
  `membership_kit_item_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `membership_kit_id` bigint unsigned NOT NULL,
  `variant_id` bigint NOT NULL,
  `product_name_snapshot` varchar(200) NOT NULL,
  `sku_snapshot` varchar(100) DEFAULT NULL,
  `quantity` decimal(12,3) NOT NULL,
  `unit_price` decimal(12,2) NOT NULL DEFAULT '0.00',
  `item_status` enum('SELECTED','APPROVED','PACKED','DISPATCHED','DELIVERED','CANCELLED') NOT NULL DEFAULT 'SELECTED',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`membership_kit_item_id`),
  KEY `idx_membership_kit_item_kit` (`membership_kit_id`),
  KEY `idx_membership_kit_item_variant` (`variant_id`),
  CONSTRAINT `fk_membership_kit_item_kit` FOREIGN KEY (`membership_kit_id`) REFERENCES `membership_kits` (`membership_kit_id`),
  CONSTRAINT `fk_membership_kit_item_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`),
  CONSTRAINT `chk_membership_kit_item_price` CHECK ((`unit_price` >= 0)),
  CONSTRAINT `chk_membership_kit_item_quantity` CHECK ((`quantity` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_kits`
--

DROP TABLE IF EXISTS `membership_kits`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_kits` (
  `membership_kit_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `kit_number` varchar(60) NOT NULL,
  `membership_id` bigint unsigned NOT NULL,
  `kit_status` enum('NOT_PREPARED','PREPARING','READY','DISPATCHED','IN_TRANSIT','DELIVERED','CANCELLED','RETURNED') NOT NULL DEFAULT 'NOT_PREPARED',
  `total_items` int unsigned NOT NULL DEFAULT '0',
  `delivery_partner` varchar(150) DEFAULT NULL,
  `tracking_number` varchar(150) DEFAULT NULL,
  `dispatched_at` datetime DEFAULT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `delivery_notes` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`membership_kit_id`),
  UNIQUE KEY `uq_membership_kit_number` (`kit_number`),
  KEY `idx_membership_kit_membership` (`membership_id`),
  KEY `idx_membership_kit_status` (`kit_status`),
  KEY `idx_membership_kit_tracking` (`tracking_number`),
  CONSTRAINT `fk_membership_kit_membership` FOREIGN KEY (`membership_id`) REFERENCES `customer_memberships` (`membership_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_payments`
--

DROP TABLE IF EXISTS `membership_payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_payments` (
  `membership_payment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `membership_id` bigint unsigned NOT NULL,
  `payment_id` bigint unsigned NOT NULL,
  `payment_purpose` enum('INITIAL_PURCHASE','RENEWAL','UPGRADE','OTHER') NOT NULL,
  `amount` decimal(12,2) NOT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `payment_status` enum('PENDING','SUCCESS','FAILED','REFUNDED') NOT NULL DEFAULT 'PENDING',
  `paid_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`membership_payment_id`),
  UNIQUE KEY `uq_membership_payment` (`membership_id`,`payment_id`),
  KEY `idx_membership_payment_status` (`payment_status`),
  KEY `fk_membership_payment_payment` (`payment_id`),
  CONSTRAINT `fk_membership_payment_membership` FOREIGN KEY (`membership_id`) REFERENCES `customer_memberships` (`membership_id`),
  CONSTRAINT `fk_membership_payment_payment` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`payment_id`),
  CONSTRAINT `chk_membership_payment_amount` CHECK ((`amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_plan_benefits`
--

DROP TABLE IF EXISTS `membership_plan_benefits`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_plan_benefits` (
  `plan_benefit_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `membership_plan_id` bigint unsigned NOT NULL,
  `membership_benefit_id` bigint unsigned NOT NULL,
  `benefit_limit` int unsigned DEFAULT NULL,
  `benefit_limit_period` enum('ONCE','DAILY','MONTHLY','YEARLY','UNLIMITED') NOT NULL DEFAULT 'UNLIMITED',
  `is_mandatory` tinyint(1) NOT NULL DEFAULT '1',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `eligibility_conditions` json DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`plan_benefit_id`),
  UNIQUE KEY `uq_plan_benefit` (`membership_plan_id`,`membership_benefit_id`),
  KEY `fk_plan_benefit_benefit` (`membership_benefit_id`),
  CONSTRAINT `fk_plan_benefit_benefit` FOREIGN KEY (`membership_benefit_id`) REFERENCES `membership_benefits` (`membership_benefit_id`),
  CONSTRAINT `fk_plan_benefit_plan` FOREIGN KEY (`membership_plan_id`) REFERENCES `membership_plans` (`membership_plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_plans`
--

DROP TABLE IF EXISTS `membership_plans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_plans` (
  `membership_plan_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `plan_code` varchar(50) NOT NULL,
  `plan_name` varchar(150) NOT NULL,
  `plan_description` text,
  `membership_fee` decimal(12,2) NOT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `validity_days` int unsigned DEFAULT NULL,
  `membership_type` enum('ONE_TIME','TIME_BASED','LIFETIME') NOT NULL DEFAULT 'ONE_TIME',
  `is_renewable` tinyint(1) NOT NULL DEFAULT '0',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `display_order` smallint unsigned NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`membership_plan_id`),
  UNIQUE KEY `uq_membership_plan_code` (`plan_code`),
  KEY `idx_membership_plan_status` (`is_active`),
  KEY `idx_membership_plan_type` (`membership_type`),
  CONSTRAINT `chk_membership_fee` CHECK ((`membership_fee` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_renewals`
--

DROP TABLE IF EXISTS `membership_renewals`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_renewals` (
  `renewal_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `renewal_number` varchar(60) NOT NULL,
  `membership_id` bigint unsigned NOT NULL,
  `payment_id` bigint unsigned DEFAULT NULL,
  `renewal_status` enum('INITIATED','PAYMENT_PENDING','CONFIRMED','FAILED','CANCELLED') NOT NULL DEFAULT 'INITIATED',
  `previous_expiry_date` date DEFAULT NULL,
  `new_expiry_date` date DEFAULT NULL,
  `renewal_amount` decimal(12,2) NOT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `initiated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `confirmed_at` timestamp NULL DEFAULT NULL,
  `processed_by` bigint DEFAULT NULL,
  `renewal_notes` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`renewal_id`),
  UNIQUE KEY `uq_membership_renewal_number` (`renewal_number`),
  KEY `idx_membership_renewal_membership` (`membership_id`),
  KEY `idx_membership_renewal_payment` (`payment_id`),
  KEY `idx_membership_renewal_status` (`renewal_status`),
  KEY `fk_membership_renewal_processor` (`processed_by`),
  CONSTRAINT `fk_membership_renewal_membership` FOREIGN KEY (`membership_id`) REFERENCES `customer_memberships` (`membership_id`),
  CONSTRAINT `fk_membership_renewal_payment` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`payment_id`),
  CONSTRAINT `fk_membership_renewal_processor` FOREIGN KEY (`processed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_membership_renewal_amount` CHECK ((`renewal_amount` > 0)),
  CONSTRAINT `chk_membership_renewal_dates` CHECK (((`new_expiry_date` is null) or (`previous_expiry_date` is null) or (`new_expiry_date` >= `previous_expiry_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `membership_status_history`
--

DROP TABLE IF EXISTS `membership_status_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_status_history` (
  `status_history_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `membership_id` bigint unsigned NOT NULL,
  `previous_status` enum('PENDING_PAYMENT','PENDING_ACTIVATION','ACTIVE','SUSPENDED','EXPIRED','CANCELLED','REVOKED') DEFAULT NULL,
  `new_status` enum('PENDING_PAYMENT','PENDING_ACTIVATION','ACTIVE','SUSPENDED','EXPIRED','CANCELLED','REVOKED') NOT NULL,
  `changed_by` bigint DEFAULT NULL,
  `change_reason` varchar(1000) DEFAULT NULL,
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`status_history_id`),
  KEY `idx_membership_history_membership` (`membership_id`),
  KEY `idx_membership_history_status` (`new_status`),
  KEY `idx_membership_history_date` (`changed_at`),
  KEY `fk_membership_history_user` (`changed_by`),
  CONSTRAINT `fk_membership_history_membership` FOREIGN KEY (`membership_id`) REFERENCES `customer_memberships` (`membership_id`),
  CONSTRAINT `fk_membership_history_user` FOREIGN KEY (`changed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification_channels`
--

DROP TABLE IF EXISTS `notification_channels`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_channels` (
  `notification_channel_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `channel_name` varchar(100) NOT NULL,
  `channel_code` varchar(50) NOT NULL,
  `channel_type` enum('EMAIL','SMS','WHATSAPP','PUSH','IN_APP') NOT NULL,
  `provider_name` varchar(100) DEFAULT NULL,
  `provider_configuration` json DEFAULT NULL,
  `channel_status` enum('ACTIVE','INACTIVE','MAINTENANCE') NOT NULL DEFAULT 'INACTIVE',
  `is_default` tinyint(1) NOT NULL DEFAULT '0',
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_channel_id`),
  UNIQUE KEY `uq_notification_channel_code` (`channel_code`),
  KEY `idx_notification_channel_type` (`channel_type`),
  KEY `idx_notification_channel_status` (`channel_status`),
  KEY `fk_notification_channel_creator` (`created_by`),
  CONSTRAINT `fk_notification_channel_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification_delivery_logs`
--

DROP TABLE IF EXISTS `notification_delivery_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_delivery_logs` (
  `notification_delivery_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `notification_recipient_id` bigint unsigned NOT NULL,
  `notification_channel_id` bigint unsigned NOT NULL,
  `attempt_number` int unsigned NOT NULL DEFAULT '1',
  `provider_name` varchar(100) DEFAULT NULL,
  `provider_message_id` varchar(255) DEFAULT NULL,
  `delivery_status` enum('QUEUED','PROCESSING','SENT','DELIVERED','FAILED','BOUNCED') NOT NULL DEFAULT 'QUEUED',
  `provider_response` json DEFAULT NULL,
  `error_code` varchar(100) DEFAULT NULL,
  `error_message` varchar(500) DEFAULT NULL,
  `attempted_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `completed_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_delivery_log_id`),
  UNIQUE KEY `uq_notification_delivery_attempt` (`notification_recipient_id`,`attempt_number`),
  KEY `idx_delivery_log_channel` (`notification_channel_id`),
  KEY `idx_delivery_log_status` (`delivery_status`),
  KEY `idx_delivery_log_provider_message` (`provider_message_id`),
  KEY `idx_delivery_log_attempted_at` (`attempted_at`),
  CONSTRAINT `fk_delivery_log_channel` FOREIGN KEY (`notification_channel_id`) REFERENCES `notification_channels` (`notification_channel_id`),
  CONSTRAINT `fk_delivery_log_recipient` FOREIGN KEY (`notification_recipient_id`) REFERENCES `notification_recipients` (`notification_recipient_id`),
  CONSTRAINT `chk_notification_delivery_attempt_number` CHECK ((`attempt_number` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification_events`
--

DROP TABLE IF EXISTS `notification_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_events` (
  `notification_event_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `event_code` varchar(100) NOT NULL,
  `event_name` varchar(150) NOT NULL,
  `event_description` varchar(500) DEFAULT NULL,
  `notification_type` enum('TRANSACTIONAL','PROMOTIONAL','SECURITY','SERVICE_UPDATE') NOT NULL,
  `source_module` varchar(100) NOT NULL,
  `default_channel_type` enum('EMAIL','SMS','WHATSAPP','PUSH','IN_APP') DEFAULT NULL,
  `event_payload` json DEFAULT NULL,
  `event_status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `occurred_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_event_id`),
  UNIQUE KEY `uq_notification_event_code` (`event_code`),
  KEY `idx_notification_event_type` (`notification_type`),
  KEY `idx_notification_event_module` (`source_module`),
  KEY `idx_notification_event_status` (`event_status`),
  KEY `idx_notification_event_occurred` (`occurred_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification_preferences`
--

DROP TABLE IF EXISTS `notification_preferences`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_preferences` (
  `notification_preference_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `channel_type` enum('EMAIL','SMS','WHATSAPP','PUSH','IN_APP') NOT NULL,
  `transactional_enabled` tinyint(1) NOT NULL DEFAULT '1',
  `promotional_enabled` tinyint(1) NOT NULL DEFAULT '0',
  `security_enabled` tinyint(1) NOT NULL DEFAULT '1',
  `service_updates_enabled` tinyint(1) NOT NULL DEFAULT '1',
  `consent_status` enum('NOT_GIVEN','GRANTED','WITHDRAWN') NOT NULL DEFAULT 'NOT_GIVEN',
  `consent_source` varchar(100) DEFAULT NULL,
  `consent_given_at` datetime DEFAULT NULL,
  `consent_withdrawn_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_preference_id`),
  UNIQUE KEY `uq_user_notification_channel` (`user_id`,`channel_type`),
  KEY `idx_notification_preference_user` (`user_id`),
  KEY `idx_notification_consent_status` (`consent_status`),
  CONSTRAINT `fk_notification_preference_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_notification_consent_dates` CHECK (((`consent_withdrawn_at` is null) or (`consent_given_at` is null) or (`consent_withdrawn_at` >= `consent_given_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification_queue`
--

DROP TABLE IF EXISTS `notification_queue`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_queue` (
  `notification_queue_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `notification_id` bigint unsigned NOT NULL,
  `notification_recipient_id` bigint unsigned NOT NULL,
  `queue_status` enum('PENDING','PROCESSING','COMPLETED','FAILED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `priority` enum('LOW','NORMAL','HIGH','URGENT') NOT NULL DEFAULT 'NORMAL',
  `attempt_count` int unsigned NOT NULL DEFAULT '0',
  `maximum_attempts` int unsigned NOT NULL DEFAULT '5',
  `scheduled_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `processing_started_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `next_retry_at` datetime DEFAULT NULL,
  `worker_identifier` varchar(100) DEFAULT NULL,
  `last_error` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_queue_id`),
  KEY `idx_notification_queue_status` (`queue_status`,`scheduled_at`),
  KEY `idx_notification_queue_priority` (`priority`,`scheduled_at`),
  KEY `idx_notification_queue_retry` (`next_retry_at`),
  KEY `idx_notification_queue_notification` (`notification_id`),
  KEY `idx_notification_queue_recipient` (`notification_recipient_id`),
  CONSTRAINT `fk_notification_queue_notification` FOREIGN KEY (`notification_id`) REFERENCES `notifications` (`notification_id`),
  CONSTRAINT `fk_notification_queue_recipient` FOREIGN KEY (`notification_recipient_id`) REFERENCES `notification_recipients` (`notification_recipient_id`),
  CONSTRAINT `chk_notification_queue_attempts` CHECK (((`maximum_attempts` > 0) and (`attempt_count` <= `maximum_attempts`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification_recipients`
--

DROP TABLE IF EXISTS `notification_recipients`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_recipients` (
  `notification_recipient_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `notification_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `recipient_address` varchar(255) DEFAULT NULL,
  `delivery_status` enum('PENDING','PROCESSING','SENT','DELIVERED','FAILED','BOUNCED') NOT NULL DEFAULT 'PENDING',
  `read_status` enum('UNREAD','READ') NOT NULL DEFAULT 'UNREAD',
  `sent_at` datetime DEFAULT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `read_at` datetime DEFAULT NULL,
  `failure_reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_recipient_id`),
  UNIQUE KEY `uq_notification_recipient` (`notification_id`,`user_id`),
  KEY `idx_notification_recipient_user` (`user_id`),
  KEY `idx_notification_recipient_delivery` (`delivery_status`),
  KEY `idx_notification_recipient_read` (`read_status`),
  CONSTRAINT `fk_notification_recipient_notification` FOREIGN KEY (`notification_id`) REFERENCES `notifications` (`notification_id`),
  CONSTRAINT `fk_notification_recipient_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification_templates`
--

DROP TABLE IF EXISTS `notification_templates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_templates` (
  `notification_template_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `template_name` varchar(150) NOT NULL,
  `template_code` varchar(100) NOT NULL,
  `notification_type` enum('TRANSACTIONAL','PROMOTIONAL','SECURITY','SERVICE_UPDATE') NOT NULL,
  `channel_type` enum('EMAIL','SMS','WHATSAPP','PUSH','IN_APP') NOT NULL,
  `subject` varchar(255) DEFAULT NULL,
  `message_body` text NOT NULL,
  `language_code` varchar(10) NOT NULL DEFAULT 'en',
  `template_status` enum('DRAFT','ACTIVE','INACTIVE','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `version_number` int unsigned NOT NULL DEFAULT '1',
  `created_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_template_id`),
  UNIQUE KEY `uq_notification_template_code_version` (`template_code`,`channel_type`,`language_code`,`version_number`),
  KEY `idx_notification_template_status` (`template_status`),
  KEY `idx_notification_template_type` (`notification_type`),
  KEY `fk_notification_template_creator` (`created_by`),
  KEY `fk_notification_template_approver` (`approved_by`),
  CONSTRAINT `fk_notification_template_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_notification_template_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notifications` (
  `notification_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `notification_template_id` bigint unsigned DEFAULT NULL,
  `notification_channel_id` bigint unsigned NOT NULL,
  `notification_title` varchar(255) DEFAULT NULL,
  `notification_body` text NOT NULL,
  `notification_type` enum('TRANSACTIONAL','PROMOTIONAL','SECURITY','SERVICE_UPDATE') NOT NULL,
  `reference_type` varchar(50) DEFAULT NULL,
  `reference_id` bigint DEFAULT NULL,
  `notification_priority` enum('LOW','NORMAL','HIGH','URGENT') NOT NULL DEFAULT 'NORMAL',
  `notification_status` enum('DRAFT','PENDING','PROCESSING','SENT','FAILED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `scheduled_at` datetime DEFAULT NULL,
  `sent_at` datetime DEFAULT NULL,
  `failure_reason` varchar(500) DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_id`),
  KEY `idx_notification_template` (`notification_template_id`),
  KEY `idx_notification_channel` (`notification_channel_id`),
  KEY `idx_notification_status` (`notification_status`),
  KEY `idx_notification_type` (`notification_type`),
  KEY `idx_notification_schedule` (`scheduled_at`),
  KEY `idx_notification_reference` (`reference_type`,`reference_id`),
  KEY `fk_notification_creator` (`created_by`),
  CONSTRAINT `fk_notification_channel` FOREIGN KEY (`notification_channel_id`) REFERENCES `notification_channels` (`notification_channel_id`),
  CONSTRAINT `fk_notification_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_notification_template` FOREIGN KEY (`notification_template_id`) REFERENCES `notification_templates` (`notification_template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_addresses`
--

DROP TABLE IF EXISTS `order_addresses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_addresses` (
  `order_address_id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `address_type` enum('SHIPPING','BILLING') NOT NULL,
  `recipient_name` varchar(150) NOT NULL,
  `recipient_phone` varchar(20) NOT NULL,
  `address_line1` varchar(255) NOT NULL,
  `address_line2` varchar(255) DEFAULT NULL,
  `landmark` varchar(150) DEFAULT NULL,
  `city` varchar(100) NOT NULL,
  `district` varchar(100) DEFAULT NULL,
  `state` varchar(100) NOT NULL,
  `postal_code` varchar(10) NOT NULL,
  `country` varchar(100) NOT NULL DEFAULT 'India',
  `address_snapshot` json DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_address_id`),
  UNIQUE KEY `uq_order_address_type` (`order_id`,`address_type`),
  KEY `idx_order_addresses_postal_code` (`postal_code`),
  CONSTRAINT `fk_order_addresses_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_cancellations`
--

DROP TABLE IF EXISTS `order_cancellations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_cancellations` (
  `cancellation_id` bigint NOT NULL AUTO_INCREMENT,
  `cancellation_reference` varchar(60) NOT NULL,
  `order_id` bigint NOT NULL,
  `requested_by` bigint NOT NULL,
  `approved_by` bigint DEFAULT NULL,
  `cancellation_reason` varchar(500) NOT NULL,
  `cancellation_category` enum('CUSTOMER_REQUEST','PAYMENT_ISSUE','PRODUCT_UNAVAILABLE','DELIVERY_ISSUE','DUPLICATE_ORDER','OTHER') NOT NULL DEFAULT 'CUSTOMER_REQUEST',
  `cancellation_status` enum('REQUESTED','UNDER_REVIEW','APPROVED','REJECTED','PROCESSED') NOT NULL DEFAULT 'REQUESTED',
  `refund_required` tinyint(1) NOT NULL DEFAULT '0',
  `requested_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` datetime DEFAULT NULL,
  `processed_at` datetime DEFAULT NULL,
  `admin_notes` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`cancellation_id`),
  UNIQUE KEY `uq_cancellation_reference` (`cancellation_reference`),
  KEY `idx_cancellation_order` (`order_id`),
  KEY `idx_cancellation_requester` (`requested_by`),
  KEY `idx_cancellation_approver` (`approved_by`),
  KEY `idx_cancellation_status` (`cancellation_status`),
  KEY `idx_cancellation_date` (`requested_at`),
  CONSTRAINT `fk_cancellation_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_cancellation_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_cancellation_requester` FOREIGN KEY (`requested_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_invoices`
--

DROP TABLE IF EXISTS `order_invoices`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_invoices` (
  `invoice_id` bigint NOT NULL AUTO_INCREMENT,
  `invoice_number` varchar(60) NOT NULL,
  `order_id` bigint NOT NULL,
  `invoice_type` enum('TAX_INVOICE','BILL_OF_SUPPLY','CREDIT_NOTE','DEBIT_NOTE') NOT NULL DEFAULT 'TAX_INVOICE',
  `invoice_status` enum('DRAFT','ISSUED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `seller_gstin` varchar(15) DEFAULT NULL,
  `buyer_gstin` varchar(15) DEFAULT NULL,
  `taxable_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `cgst_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `sgst_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `igst_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `cess_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `total_tax` decimal(12,2) NOT NULL DEFAULT '0.00',
  `invoice_total` decimal(12,2) NOT NULL DEFAULT '0.00',
  `invoice_document_url` varchar(500) DEFAULT NULL,
  `issued_at` datetime DEFAULT NULL,
  `cancelled_at` datetime DEFAULT NULL,
  `cancellation_reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`invoice_id`),
  UNIQUE KEY `uq_invoice_number` (`invoice_number`),
  KEY `idx_order_invoices_order` (`order_id`),
  KEY `idx_order_invoices_status` (`invoice_status`),
  KEY `idx_order_invoices_type` (`invoice_type`),
  KEY `idx_order_invoices_issued` (`issued_at`),
  CONSTRAINT `fk_order_invoices_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_order_invoice_amounts` CHECK (((`taxable_amount` >= 0) and (`cgst_amount` >= 0) and (`sgst_amount` >= 0) and (`igst_amount` >= 0) and (`cess_amount` >= 0) and (`total_tax` >= 0) and (`invoice_total` >= 0))),
  CONSTRAINT `chk_order_invoice_tax_total` CHECK ((`total_tax` = (((`cgst_amount` + `sgst_amount`) + `igst_amount`) + `cess_amount`))),
  CONSTRAINT `chk_order_invoice_total` CHECK ((`invoice_total` = (`taxable_amount` + `total_tax`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_items`
--

DROP TABLE IF EXISTS `order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `order_item_id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `product_name_snapshot` varchar(255) NOT NULL,
  `variant_name_snapshot` varchar(255) DEFAULT NULL,
  `sku_snapshot` varchar(100) NOT NULL,
  `quantity` decimal(12,3) NOT NULL,
  `fulfilled_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `cancelled_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `unit_price` decimal(12,2) NOT NULL,
  `discount_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `tax_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `line_total` decimal(12,2) NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_item_id`),
  KEY `idx_order_items_order` (`order_id`),
  KEY `idx_order_items_variant` (`variant_id`),
  KEY `idx_order_items_sku` (`sku_snapshot`),
  CONSTRAINT `fk_order_items_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_order_items_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_order_item_amounts` CHECK (((`unit_price` >= 0) and (`discount_amount` >= 0) and (`discount_amount` <= (`unit_price` * `quantity`)) and (`tax_amount` >= 0) and (`line_total` >= 0))),
  CONSTRAINT `chk_order_item_quantities` CHECK (((`quantity` > 0) and (`fulfilled_quantity` >= 0) and (`cancelled_quantity` >= 0) and ((`fulfilled_quantity` + `cancelled_quantity`) <= `quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_notes`
--

DROP TABLE IF EXISTS `order_notes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_notes` (
  `note_id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `created_by` bigint NOT NULL,
  `note_type` enum('CUSTOMER_REQUEST','CUSTOMER_SUPPORT','DELIVERY','WAREHOUSE','PAYMENT','INTERNAL','OTHER') NOT NULL DEFAULT 'INTERNAL',
  `visibility` enum('INTERNAL','CUSTOMER_VISIBLE') NOT NULL DEFAULT 'INTERNAL',
  `note_content` text NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`note_id`),
  KEY `idx_order_notes_order` (`order_id`),
  KEY `idx_order_notes_user` (`created_by`),
  KEY `idx_order_notes_type` (`note_type`),
  KEY `idx_order_notes_visibility` (`visibility`),
  KEY `idx_order_notes_created` (`created_at`),
  CONSTRAINT `fk_order_notes_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_order_notes_user` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_refunds`
--

DROP TABLE IF EXISTS `order_refunds`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_refunds` (
  `refund_id` bigint NOT NULL AUTO_INCREMENT,
  `refund_reference` varchar(60) NOT NULL,
  `order_id` bigint NOT NULL,
  `return_id` bigint DEFAULT NULL,
  `cancellation_id` bigint DEFAULT NULL,
  `refund_amount` decimal(12,2) NOT NULL,
  `refund_reason` enum('ORDER_CANCELLATION','PRODUCT_RETURN','DAMAGED_PRODUCT','WRONG_PRODUCT','OVERPAYMENT','OTHER') NOT NULL,
  `refund_status` enum('PENDING','APPROVED','PROCESSING','PROCESSED','FAILED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `refund_method` enum('ORIGINAL_PAYMENT_METHOD','BANK_TRANSFER','STORE_CREDIT') NOT NULL DEFAULT 'ORIGINAL_PAYMENT_METHOD',
  `gateway_refund_id` varchar(150) DEFAULT NULL,
  `initiated_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `initiated_at` datetime DEFAULT NULL,
  `processed_at` datetime DEFAULT NULL,
  `failure_reason` varchar(1000) DEFAULT NULL,
  `internal_notes` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`refund_id`),
  UNIQUE KEY `uq_refund_reference` (`refund_reference`),
  UNIQUE KEY `uq_gateway_refund_id` (`gateway_refund_id`),
  KEY `idx_refunds_order` (`order_id`),
  KEY `idx_refunds_return` (`return_id`),
  KEY `idx_refunds_cancellation` (`cancellation_id`),
  KEY `idx_refunds_status` (`refund_status`),
  KEY `idx_refunds_initiator` (`initiated_by`),
  KEY `idx_refunds_approver` (`approved_by`),
  CONSTRAINT `fk_refunds_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_refunds_cancellation` FOREIGN KEY (`cancellation_id`) REFERENCES `order_cancellations` (`cancellation_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_refunds_initiator` FOREIGN KEY (`initiated_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_refunds_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_refunds_return` FOREIGN KEY (`return_id`) REFERENCES `order_returns` (`return_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_refund_amount` CHECK ((`refund_amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_return_items`
--

DROP TABLE IF EXISTS `order_return_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_return_items` (
  `return_item_id` bigint NOT NULL AUTO_INCREMENT,
  `return_id` bigint NOT NULL,
  `order_item_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `requested_quantity` decimal(12,3) NOT NULL,
  `approved_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `received_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `accepted_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `rejected_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `unit_refund_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `item_condition` enum('UNINSPECTED','SEALED','OPENED','DAMAGED','EXPIRED','OTHER') NOT NULL DEFAULT 'UNINSPECTED',
  `inspection_notes` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_item_id`),
  KEY `idx_return_items_return` (`return_id`),
  KEY `idx_return_items_order_item` (`order_item_id`),
  KEY `idx_return_items_variant` (`variant_id`),
  CONSTRAINT `fk_return_items_order_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`order_item_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_return_items_return` FOREIGN KEY (`return_id`) REFERENCES `order_returns` (`return_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_return_items_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_return_item_quantities` CHECK (((`requested_quantity` > 0) and (`approved_quantity` >= 0) and (`approved_quantity` <= `requested_quantity`) and (`received_quantity` >= 0) and (`received_quantity` <= `approved_quantity`) and (`accepted_quantity` >= 0) and (`rejected_quantity` >= 0) and ((`accepted_quantity` + `rejected_quantity`) <= `received_quantity`))),
  CONSTRAINT `chk_return_item_refund` CHECK ((`unit_refund_amount` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_returns`
--

DROP TABLE IF EXISTS `order_returns`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_returns` (
  `return_id` bigint NOT NULL AUTO_INCREMENT,
  `return_reference` varchar(60) NOT NULL,
  `order_id` bigint NOT NULL,
  `requested_by` bigint NOT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `return_reason` varchar(500) NOT NULL,
  `return_category` enum('DAMAGED_PRODUCT','WRONG_PRODUCT','EXPIRED_PRODUCT','MISSING_PRODUCT','QUALITY_ISSUE','OTHER') NOT NULL,
  `return_status` enum('REQUESTED','UNDER_REVIEW','APPROVED','REJECTED','PICKUP_SCHEDULED','IN_TRANSIT','RECEIVED','INSPECTED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'REQUESTED',
  `return_method` enum('PICKUP','DROP_OFF') NOT NULL DEFAULT 'PICKUP',
  `requested_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` datetime DEFAULT NULL,
  `received_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `customer_notes` varchar(1000) DEFAULT NULL,
  `admin_notes` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_id`),
  UNIQUE KEY `uq_order_return_reference` (`return_reference`),
  KEY `idx_order_returns_order` (`order_id`),
  KEY `idx_order_returns_requester` (`requested_by`),
  KEY `idx_order_returns_reviewer` (`reviewed_by`),
  KEY `idx_order_returns_status` (`return_status`),
  KEY `idx_order_returns_date` (`requested_at`),
  CONSTRAINT `fk_order_returns_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_order_returns_requester` FOREIGN KEY (`requested_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_order_returns_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_shipment_items`
--

DROP TABLE IF EXISTS `order_shipment_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_shipment_items` (
  `shipment_item_id` bigint NOT NULL AUTO_INCREMENT,
  `shipment_id` bigint NOT NULL,
  `order_item_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `shipped_quantity` decimal(12,3) NOT NULL,
  `delivered_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `damaged_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`shipment_item_id`),
  UNIQUE KEY `uq_shipment_order_item` (`shipment_id`,`order_item_id`),
  KEY `idx_shipment_items_order_item` (`order_item_id`),
  KEY `idx_shipment_items_variant` (`variant_id`),
  CONSTRAINT `fk_shipment_items_order_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`order_item_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_shipment_items_shipment` FOREIGN KEY (`shipment_id`) REFERENCES `order_shipments` (`shipment_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_shipment_items_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_shipment_item_quantities` CHECK (((`shipped_quantity` > 0) and (`delivered_quantity` >= 0) and (`damaged_quantity` >= 0) and ((`delivered_quantity` + `damaged_quantity`) <= `shipped_quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_shipments`
--

DROP TABLE IF EXISTS `order_shipments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_shipments` (
  `shipment_id` bigint NOT NULL AUTO_INCREMENT,
  `shipment_reference` varchar(60) NOT NULL,
  `order_id` bigint NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `shipment_status` enum('PENDING','READY_FOR_DISPATCH','DISPATCHED','IN_TRANSIT','OUT_FOR_DELIVERY','DELIVERED','DELIVERY_FAILED','RETURN_TO_ORIGIN','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `delivery_partner` varchar(150) DEFAULT NULL,
  `tracking_number` varchar(150) DEFAULT NULL,
  `tracking_url` varchar(500) DEFAULT NULL,
  `dispatched_by` bigint DEFAULT NULL,
  `delivered_to` varchar(150) DEFAULT NULL,
  `delivery_proof_url` varchar(500) DEFAULT NULL,
  `dispatch_notes` varchar(1000) DEFAULT NULL,
  `failure_reason` varchar(500) DEFAULT NULL,
  `expected_delivery_at` datetime DEFAULT NULL,
  `dispatched_at` datetime DEFAULT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`shipment_id`),
  UNIQUE KEY `uq_shipment_reference` (`shipment_reference`),
  KEY `idx_shipments_order` (`order_id`),
  KEY `idx_shipments_warehouse` (`warehouse_id`),
  KEY `idx_shipments_status` (`shipment_status`),
  KEY `idx_shipments_tracking` (`tracking_number`),
  KEY `idx_shipments_dispatch_date` (`dispatched_at`),
  KEY `fk_shipments_dispatcher` (`dispatched_by`),
  CONSTRAINT `fk_shipments_dispatcher` FOREIGN KEY (`dispatched_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_shipments_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_shipments_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_status_history`
--

DROP TABLE IF EXISTS `order_status_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_status_history` (
  `history_id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `previous_status` enum('DRAFT','PENDING_CONFIRMATION','CONFIRMED','PROCESSING','PARTIALLY_SHIPPED','SHIPPED','DELIVERED','CANCELLED','RETURNED','CLOSED') DEFAULT NULL,
  `new_status` enum('DRAFT','PENDING_CONFIRMATION','CONFIRMED','PROCESSING','PARTIALLY_SHIPPED','SHIPPED','DELIVERED','CANCELLED','RETURNED','CLOSED') NOT NULL,
  `changed_by` bigint DEFAULT NULL,
  `change_reason` varchar(500) DEFAULT NULL,
  `changed_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`history_id`),
  KEY `idx_order_history_order` (`order_id`),
  KEY `idx_order_history_user` (`changed_by`),
  KEY `idx_order_history_date` (`changed_at`),
  CONSTRAINT `fk_order_history_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_order_history_user` FOREIGN KEY (`changed_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `order_id` bigint NOT NULL AUTO_INCREMENT,
  `order_number` varchar(60) NOT NULL,
  `user_id` bigint NOT NULL,
  `order_type` enum('PRODUCT','MEMBERSHIP','MIXED') NOT NULL DEFAULT 'PRODUCT',
  `order_status` enum('DRAFT','PENDING_CONFIRMATION','CONFIRMED','PROCESSING','PARTIALLY_SHIPPED','SHIPPED','DELIVERED','CANCELLED','RETURNED','CLOSED') NOT NULL DEFAULT 'PENDING_CONFIRMATION',
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `items_subtotal` decimal(12,2) NOT NULL DEFAULT '0.00',
  `discount_total` decimal(12,2) NOT NULL DEFAULT '0.00',
  `tax_total` decimal(12,2) NOT NULL DEFAULT '0.00',
  `shipping_fee` decimal(12,2) NOT NULL DEFAULT '0.00',
  `handling_fee` decimal(12,2) NOT NULL DEFAULT '0.00',
  `grand_total` decimal(12,2) NOT NULL DEFAULT '0.00',
  `customer_notes` varchar(1000) DEFAULT NULL,
  `placed_at` datetime DEFAULT NULL,
  `confirmed_at` datetime DEFAULT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `cancelled_at` datetime DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uq_orders_order_number` (`order_number`),
  KEY `idx_orders_user` (`user_id`),
  KEY `idx_orders_status` (`order_status`),
  KEY `idx_orders_type` (`order_type`),
  KEY `idx_orders_placed_at` (`placed_at`),
  KEY `idx_orders_created_at` (`created_at`),
  CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_orders_amounts` CHECK (((`items_subtotal` >= 0) and (`discount_total` >= 0) and (`tax_total` >= 0) and (`shipping_fee` >= 0) and (`handling_fee` >= 0) and (`grand_total` >= 0) and (`discount_total` <= `items_subtotal`))),
  CONSTRAINT `chk_orders_grand_total` CHECK ((`grand_total` = ((((`items_subtotal` - `discount_total`) + `tax_total`) + `shipping_fee`) + `handling_fee`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_audit_logs`
--

DROP TABLE IF EXISTS `payment_audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_audit_logs` (
  `audit_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `payment_id` bigint unsigned DEFAULT NULL,
  `payment_refund_id` bigint unsigned DEFAULT NULL,
  `wallet_id` bigint unsigned DEFAULT NULL,
  `action_type` enum('PAYMENT_CREATED','PAYMENT_STATUS_CHANGED','PAYMENT_VERIFIED','PAYMENT_CAPTURED','PAYMENT_FAILED','REFUND_REQUESTED','REFUND_APPROVED','REFUND_REJECTED','REFUND_PROCESSED','WALLET_CREDITED','WALLET_DEBITED','WALLET_ADJUSTED','RECONCILIATION_COMPLETED','ADMIN_ACTION','OTHER') NOT NULL,
  `entity_type` varchar(100) NOT NULL,
  `entity_id` bigint DEFAULT NULL,
  `old_value` json DEFAULT NULL,
  `new_value` json DEFAULT NULL,
  `action_description` varchar(1000) DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`audit_log_id`),
  KEY `idx_payment_audit_user` (`user_id`),
  KEY `idx_payment_audit_payment` (`payment_id`),
  KEY `idx_payment_audit_refund` (`payment_refund_id`),
  KEY `idx_payment_audit_wallet` (`wallet_id`),
  KEY `idx_payment_audit_action` (`action_type`),
  KEY `idx_payment_audit_created` (`created_at`),
  KEY `idx_payment_audit_entity` (`entity_type`,`entity_id`),
  CONSTRAINT `fk_payment_audit_payment` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`payment_id`),
  CONSTRAINT `fk_payment_audit_refund` FOREIGN KEY (`payment_refund_id`) REFERENCES `payment_refunds` (`payment_refund_id`),
  CONSTRAINT `fk_payment_audit_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_payment_audit_wallet` FOREIGN KEY (`wallet_id`) REFERENCES `customer_wallets` (`wallet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_gateway_logs`
--

DROP TABLE IF EXISTS `payment_gateway_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_gateway_logs` (
  `gateway_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `payment_id` bigint unsigned DEFAULT NULL,
  `transaction_id` bigint unsigned DEFAULT NULL,
  `payment_provider` varchar(100) NOT NULL,
  `event_type` enum('ORDER_CREATE_REQUEST','ORDER_CREATE_RESPONSE','PAYMENT_CALLBACK','PAYMENT_VERIFICATION','CAPTURE_REQUEST','CAPTURE_RESPONSE','REFUND_REQUEST','REFUND_RESPONSE','WEBHOOK_RECEIVED','API_ERROR','OTHER') NOT NULL,
  `direction` enum('OUTGOING','INCOMING') NOT NULL,
  `gateway_event_id` varchar(150) DEFAULT NULL,
  `request_reference` varchar(150) DEFAULT NULL,
  `response_status_code` smallint unsigned DEFAULT NULL,
  `request_payload` json DEFAULT NULL,
  `response_payload` json DEFAULT NULL,
  `processing_status` enum('RECEIVED','PROCESSED','FAILED','IGNORED') NOT NULL DEFAULT 'RECEIVED',
  `error_message` varchar(1000) DEFAULT NULL,
  `occurred_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `processed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`gateway_log_id`),
  KEY `idx_gateway_log_payment` (`payment_id`),
  KEY `idx_gateway_log_transaction` (`transaction_id`),
  KEY `idx_gateway_log_event` (`event_type`),
  KEY `idx_gateway_log_status` (`processing_status`),
  KEY `idx_gateway_log_provider` (`payment_provider`),
  KEY `idx_gateway_log_occurred_at` (`occurred_at`),
  CONSTRAINT `fk_gateway_log_payment` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`payment_id`),
  CONSTRAINT `fk_gateway_log_transaction` FOREIGN KEY (`transaction_id`) REFERENCES `payment_transactions` (`transaction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_methods`
--

DROP TABLE IF EXISTS `payment_methods`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_methods` (
  `payment_method_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `method_code` varchar(50) NOT NULL,
  `method_name` varchar(100) NOT NULL,
  `method_type` enum('UPI','CARD','NET_BANKING','WALLET','CASH_ON_DELIVERY','BANK_TRANSFER','EMI','PAY_LATER') NOT NULL,
  `payment_provider` varchar(100) DEFAULT NULL,
  `is_online` tinyint(1) NOT NULL DEFAULT '1',
  `supports_refunds` tinyint(1) NOT NULL DEFAULT '1',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `display_order` smallint unsigned NOT NULL DEFAULT '0',
  `configuration` json DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`payment_method_id`),
  UNIQUE KEY `uq_payment_method_code` (`method_code`),
  KEY `idx_payment_method_type_status` (`method_type`,`is_active`),
  KEY `idx_payment_method_display_order` (`display_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_reconciliation_items`
--

DROP TABLE IF EXISTS `payment_reconciliation_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_reconciliation_items` (
  `reconciliation_item_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `reconciliation_id` bigint unsigned NOT NULL,
  `payment_id` bigint unsigned DEFAULT NULL,
  `transaction_id` bigint unsigned DEFAULT NULL,
  `gateway_transaction_reference` varchar(150) DEFAULT NULL,
  `gateway_order_reference` varchar(150) DEFAULT NULL,
  `item_type` enum('PAYMENT','REFUND','SETTLEMENT','FEE','TAX','ADJUSTMENT') NOT NULL,
  `match_status` enum('MATCHED','AMOUNT_MISMATCH','MISSING_IN_GATEWAY','MISSING_IN_INTERNAL','REFERENCE_MISMATCH','DUPLICATE','UNDER_REVIEW') NOT NULL DEFAULT 'UNDER_REVIEW',
  `internal_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `gateway_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `discrepancy_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `gateway_transaction_date` datetime DEFAULT NULL,
  `internal_transaction_date` datetime DEFAULT NULL,
  `investigation_notes` varchar(2000) DEFAULT NULL,
  `resolved_by` bigint DEFAULT NULL,
  `resolved_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`reconciliation_item_id`),
  KEY `idx_reconciliation_item_parent` (`reconciliation_id`),
  KEY `idx_reconciliation_item_payment` (`payment_id`),
  KEY `idx_reconciliation_item_transaction` (`transaction_id`),
  KEY `idx_reconciliation_item_status` (`match_status`),
  KEY `idx_reconciliation_gateway_reference` (`gateway_transaction_reference`),
  KEY `fk_reconciliation_item_resolver` (`resolved_by`),
  CONSTRAINT `fk_reconciliation_item_parent` FOREIGN KEY (`reconciliation_id`) REFERENCES `payment_reconciliations` (`reconciliation_id`),
  CONSTRAINT `fk_reconciliation_item_payment` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`payment_id`),
  CONSTRAINT `fk_reconciliation_item_resolver` FOREIGN KEY (`resolved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_reconciliation_item_transaction` FOREIGN KEY (`transaction_id`) REFERENCES `payment_transactions` (`transaction_id`),
  CONSTRAINT `chk_reconciliation_item_amounts` CHECK (((`internal_amount` >= 0) and (`gateway_amount` >= 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_reconciliations`
--

DROP TABLE IF EXISTS `payment_reconciliations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_reconciliations` (
  `reconciliation_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `reconciliation_number` varchar(50) NOT NULL,
  `payment_provider` varchar(100) NOT NULL,
  `reconciliation_type` enum('DAILY','WEEKLY','MONTHLY','SETTLEMENT','MANUAL') NOT NULL DEFAULT 'DAILY',
  `reconciliation_status` enum('PENDING','IN_PROGRESS','COMPLETED','COMPLETED_WITH_DISCREPANCIES','FAILED') NOT NULL DEFAULT 'PENDING',
  `period_start` datetime NOT NULL,
  `period_end` datetime NOT NULL,
  `total_gateway_transactions` int unsigned NOT NULL DEFAULT '0',
  `total_internal_transactions` int unsigned NOT NULL DEFAULT '0',
  `gateway_total_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `internal_total_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `discrepancy_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `initiated_by` bigint DEFAULT NULL,
  `completed_by` bigint DEFAULT NULL,
  `started_at` timestamp NULL DEFAULT NULL,
  `completed_at` timestamp NULL DEFAULT NULL,
  `reconciliation_notes` varchar(2000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`reconciliation_id`),
  UNIQUE KEY `uq_reconciliation_number` (`reconciliation_number`),
  KEY `idx_reconciliation_provider` (`payment_provider`),
  KEY `idx_reconciliation_status` (`reconciliation_status`),
  KEY `idx_reconciliation_period` (`period_start`,`period_end`),
  KEY `fk_reconciliation_initiator` (`initiated_by`),
  KEY `fk_reconciliation_completer` (`completed_by`),
  CONSTRAINT `fk_reconciliation_completer` FOREIGN KEY (`completed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_reconciliation_initiator` FOREIGN KEY (`initiated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_reconciliation_amounts` CHECK (((`gateway_total_amount` >= 0) and (`internal_total_amount` >= 0))),
  CONSTRAINT `chk_reconciliation_period` CHECK ((`period_end` >= `period_start`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_refund_transactions`
--

DROP TABLE IF EXISTS `payment_refund_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_refund_transactions` (
  `refund_transaction_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `payment_refund_id` bigint unsigned NOT NULL,
  `transaction_reference` varchar(150) NOT NULL,
  `gateway_transaction_id` varchar(150) DEFAULT NULL,
  `transaction_status` enum('INITIATED','PENDING','SUCCESS','FAILED','CANCELLED') NOT NULL DEFAULT 'INITIATED',
  `transaction_amount` decimal(12,2) NOT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `gateway_response_code` varchar(100) DEFAULT NULL,
  `gateway_response_message` varchar(500) DEFAULT NULL,
  `failure_reason` varchar(1000) DEFAULT NULL,
  `initiated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `completed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`refund_transaction_id`),
  UNIQUE KEY `uq_refund_transaction_reference` (`transaction_reference`),
  UNIQUE KEY `uq_gateway_refund_transaction` (`gateway_transaction_id`),
  KEY `idx_refund_transaction_refund` (`payment_refund_id`),
  KEY `idx_refund_transaction_status` (`transaction_status`),
  CONSTRAINT `fk_refund_transaction_payment_refund` FOREIGN KEY (`payment_refund_id`) REFERENCES `payment_refunds` (`payment_refund_id`),
  CONSTRAINT `chk_refund_transaction_amount` CHECK ((`transaction_amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_refunds`
--

DROP TABLE IF EXISTS `payment_refunds`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_refunds` (
  `payment_refund_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `refund_number` varchar(50) NOT NULL,
  `payment_id` bigint unsigned NOT NULL,
  `order_id` bigint NOT NULL,
  `order_refund_id` bigint DEFAULT NULL,
  `refund_reason` enum('ORDER_CANCELLED','PRODUCT_RETURN','DAMAGED_PRODUCT','WRONG_PRODUCT','DUPLICATE_PAYMENT','PAYMENT_FAILURE','CUSTOMER_REQUEST','OTHER') NOT NULL,
  `refund_status` enum('REQUESTED','UNDER_REVIEW','APPROVED','REJECTED','PROCESSING','PROCESSED','FAILED','CANCELLED') NOT NULL DEFAULT 'REQUESTED',
  `refund_amount` decimal(12,2) NOT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `refund_method` enum('ORIGINAL_PAYMENT_METHOD','BANK_TRANSFER','UPI','WALLET','OTHER') NOT NULL DEFAULT 'ORIGINAL_PAYMENT_METHOD',
  `gateway_refund_id` varchar(150) DEFAULT NULL,
  `requested_by` bigint NOT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `customer_reason` varchar(1000) DEFAULT NULL,
  `admin_notes` varchar(1000) DEFAULT NULL,
  `requested_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` timestamp NULL DEFAULT NULL,
  `processed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`payment_refund_id`),
  UNIQUE KEY `uq_refund_number` (`refund_number`),
  UNIQUE KEY `uq_gateway_refund_id` (`gateway_refund_id`),
  KEY `idx_refund_payment` (`payment_id`),
  KEY `idx_refund_order` (`order_id`),
  KEY `idx_refund_status` (`refund_status`),
  KEY `idx_refund_requester` (`requested_by`),
  KEY `idx_refund_reviewed_by` (`reviewed_by`),
  KEY `fk_payment_refund_order_refund` (`order_refund_id`),
  CONSTRAINT `fk_payment_refund_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_payment_refund_order_refund` FOREIGN KEY (`order_refund_id`) REFERENCES `order_refunds` (`refund_id`),
  CONSTRAINT `fk_payment_refund_payment` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`payment_id`),
  CONSTRAINT `fk_payment_refund_requester` FOREIGN KEY (`requested_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_payment_refund_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_payment_refund_amount` CHECK ((`refund_amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_transactions`
--

DROP TABLE IF EXISTS `payment_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_transactions` (
  `transaction_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `payment_id` bigint unsigned NOT NULL,
  `transaction_reference` varchar(150) NOT NULL,
  `provider_transaction_id` varchar(150) DEFAULT NULL,
  `transaction_type` enum('PAYMENT_INITIATION','AUTHORIZATION','CAPTURE','VOID','REFUND','REVERSAL','VERIFICATION') NOT NULL,
  `transaction_status` enum('INITIATED','PENDING','SUCCESS','FAILED','CANCELLED') NOT NULL DEFAULT 'INITIATED',
  `transaction_amount` decimal(12,2) NOT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `provider_response_code` varchar(100) DEFAULT NULL,
  `provider_response_message` varchar(500) DEFAULT NULL,
  `request_reference` varchar(150) DEFAULT NULL,
  `transaction_started_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `transaction_completed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`transaction_id`),
  UNIQUE KEY `uq_transaction_reference` (`transaction_reference`),
  UNIQUE KEY `uq_provider_transaction_id` (`provider_transaction_id`),
  KEY `idx_transaction_payment` (`payment_id`),
  KEY `idx_transaction_status` (`transaction_status`),
  KEY `idx_transaction_type` (`transaction_type`),
  KEY `idx_transaction_created_at` (`created_at`),
  CONSTRAINT `fk_transaction_payment` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`payment_id`),
  CONSTRAINT `chk_transaction_amount` CHECK ((`transaction_amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_webhook_events`
--

DROP TABLE IF EXISTS `payment_webhook_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_webhook_events` (
  `webhook_event_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `payment_id` bigint unsigned DEFAULT NULL,
  `transaction_id` bigint unsigned DEFAULT NULL,
  `payment_provider` varchar(100) NOT NULL,
  `provider_event_id` varchar(150) NOT NULL,
  `event_type` varchar(150) NOT NULL,
  `signature_verified` tinyint(1) NOT NULL DEFAULT '0',
  `processing_status` enum('RECEIVED','PROCESSING','PROCESSED','FAILED','IGNORED') NOT NULL DEFAULT 'RECEIVED',
  `payload` json DEFAULT NULL,
  `processing_attempts` smallint unsigned NOT NULL DEFAULT '0',
  `error_message` varchar(1000) DEFAULT NULL,
  `received_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `processed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`webhook_event_id`),
  UNIQUE KEY `uq_provider_webhook_event` (`payment_provider`,`provider_event_id`),
  KEY `idx_webhook_payment` (`payment_id`),
  KEY `idx_webhook_transaction` (`transaction_id`),
  KEY `idx_webhook_status` (`processing_status`),
  KEY `idx_webhook_event_type` (`event_type`),
  KEY `idx_webhook_received_at` (`received_at`),
  CONSTRAINT `fk_webhook_payment` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`payment_id`),
  CONSTRAINT `fk_webhook_transaction` FOREIGN KEY (`transaction_id`) REFERENCES `payment_transactions` (`transaction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `payment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `payment_number` varchar(50) NOT NULL,
  `order_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `payment_method_id` bigint unsigned DEFAULT NULL,
  `payment_provider` varchar(100) DEFAULT NULL,
  `payment_status` enum('INITIATED','PENDING','AUTHORIZED','CAPTURED','FAILED','CANCELLED','PARTIALLY_REFUNDED','REFUNDED') NOT NULL DEFAULT 'INITIATED',
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `payment_amount` decimal(12,2) NOT NULL,
  `provider_order_id` varchar(150) DEFAULT NULL,
  `provider_payment_id` varchar(150) DEFAULT NULL,
  `idempotency_key` varchar(150) NOT NULL,
  `initiated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `authorized_at` timestamp NULL DEFAULT NULL,
  `captured_at` timestamp NULL DEFAULT NULL,
  `failed_at` timestamp NULL DEFAULT NULL,
  `failure_code` varchar(100) DEFAULT NULL,
  `failure_reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`payment_id`),
  UNIQUE KEY `uq_payment_number` (`payment_number`),
  UNIQUE KEY `uq_payment_idempotency` (`idempotency_key`),
  UNIQUE KEY `uq_provider_payment_id` (`provider_payment_id`),
  KEY `idx_payment_order` (`order_id`),
  KEY `idx_payment_user` (`user_id`),
  KEY `idx_payment_status` (`payment_status`),
  KEY `idx_payment_provider_order` (`provider_order_id`),
  KEY `idx_payment_created_at` (`created_at`),
  KEY `fk_payment_method` (`payment_method_id`),
  CONSTRAINT `fk_payment_method` FOREIGN KEY (`payment_method_id`) REFERENCES `payment_methods` (`payment_method_id`),
  CONSTRAINT `fk_payment_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_payment_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_payment_amount` CHECK ((`payment_amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `permissions`
--

DROP TABLE IF EXISTS `permissions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permissions` (
  `permission_id` bigint NOT NULL AUTO_INCREMENT,
  `permission_name` varchar(100) NOT NULL,
  `module_name` varchar(50) NOT NULL,
  `permission_description` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`permission_id`),
  UNIQUE KEY `permission_name` (`permission_name`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_attribute_values`
--

DROP TABLE IF EXISTS `product_attribute_values`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_attribute_values` (
  `attribute_value_id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `variant_id` bigint DEFAULT NULL,
  `attribute_id` bigint NOT NULL,
  `value_text` text,
  `value_number` decimal(15,4) DEFAULT NULL,
  `value_boolean` tinyint(1) DEFAULT NULL,
  `value_date` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`attribute_value_id`),
  UNIQUE KEY `uq_product_attribute_variant` (`product_id`,`variant_id`,`attribute_id`),
  KEY `idx_attribute_values_product` (`product_id`),
  KEY `idx_attribute_values_attribute` (`attribute_id`),
  KEY `idx_attribute_values_variant` (`variant_id`),
  CONSTRAINT `fk_attribute_values_attribute` FOREIGN KEY (`attribute_id`) REFERENCES `product_attributes` (`attribute_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_attribute_values_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_attribute_values_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_attributes`
--

DROP TABLE IF EXISTS `product_attributes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_attributes` (
  `attribute_id` bigint NOT NULL AUTO_INCREMENT,
  `attribute_name` varchar(100) NOT NULL,
  `attribute_code` varchar(100) NOT NULL,
  `attribute_description` varchar(255) DEFAULT NULL,
  `data_type` enum('TEXT','NUMBER','DECIMAL','BOOLEAN','DATE') NOT NULL DEFAULT 'TEXT',
  `unit_of_measure` varchar(30) DEFAULT NULL,
  `is_filterable` tinyint(1) NOT NULL DEFAULT '0',
  `is_required` tinyint(1) NOT NULL DEFAULT '0',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`attribute_id`),
  UNIQUE KEY `attribute_code` (`attribute_code`),
  UNIQUE KEY `uq_attribute_name` (`attribute_name`),
  KEY `idx_product_attributes_active` (`is_active`),
  KEY `idx_product_attributes_filterable` (`is_filterable`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_categories`
--

DROP TABLE IF EXISTS `product_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_categories` (
  `category_id` bigint NOT NULL AUTO_INCREMENT,
  `parent_category_id` bigint DEFAULT NULL,
  `category_name` varchar(150) NOT NULL,
  `category_slug` varchar(180) NOT NULL,
  `category_description` text,
  `category_image_url` varchar(500) DEFAULT NULL,
  `display_order` int NOT NULL DEFAULT '0',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`category_id`),
  UNIQUE KEY `category_slug` (`category_slug`),
  KEY `idx_product_categories_parent` (`parent_category_id`),
  KEY `idx_product_categories_active` (`is_active`),
  CONSTRAINT `fk_product_categories_parent` FOREIGN KEY (`parent_category_id`) REFERENCES `product_categories` (`category_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_discounts`
--

DROP TABLE IF EXISTS `product_discounts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_discounts` (
  `discount_id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `variant_id` bigint DEFAULT NULL,
  `discount_name` varchar(150) NOT NULL,
  `discount_type` enum('PERCENTAGE','FIXED_AMOUNT') NOT NULL,
  `discount_value` decimal(12,2) NOT NULL,
  `minimum_quantity` int unsigned NOT NULL DEFAULT '1',
  `maximum_discount_amount` decimal(12,2) DEFAULT NULL,
  `start_date` datetime NOT NULL,
  `end_date` datetime NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`discount_id`),
  KEY `fk_product_discounts_user` (`created_by`),
  KEY `idx_product_discounts_product` (`product_id`),
  KEY `idx_product_discounts_variant` (`variant_id`),
  KEY `idx_product_discounts_dates` (`start_date`,`end_date`),
  KEY `idx_product_discounts_active` (`is_active`),
  CONSTRAINT `fk_product_discounts_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_product_discounts_user` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_product_discounts_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_discount_dates` CHECK ((`end_date` > `start_date`)),
  CONSTRAINT `chk_discount_maximum` CHECK (((`maximum_discount_amount` is null) or (`maximum_discount_amount` >= 0))),
  CONSTRAINT `chk_discount_value` CHECK ((`discount_value` > 0)),
  CONSTRAINT `chk_percentage_discount` CHECK (((`discount_type` <> _utf8mb4'PERCENTAGE') or (`discount_value` <= 100)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_images`
--

DROP TABLE IF EXISTS `product_images`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_images` (
  `image_id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `variant_id` bigint DEFAULT NULL,
  `image_url` varchar(500) NOT NULL,
  `image_alt_text` varchar(255) DEFAULT NULL,
  `image_type` enum('MAIN','GALLERY','FRONT','BACK','SIDE','OTHER') NOT NULL DEFAULT 'GALLERY',
  `display_order` int NOT NULL DEFAULT '0',
  `is_primary` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`image_id`),
  KEY `idx_product_images_product` (`product_id`),
  KEY `idx_product_images_variant` (`variant_id`),
  KEY `idx_product_images_display` (`product_id`,`display_order`),
  CONSTRAINT `fk_product_images_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_product_images_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_price_history`
--

DROP TABLE IF EXISTS `product_price_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_price_history` (
  `price_history_id` bigint NOT NULL AUTO_INCREMENT,
  `variant_id` bigint NOT NULL,
  `mrp` decimal(12,2) NOT NULL,
  `selling_price` decimal(12,2) NOT NULL,
  `cost_price` decimal(12,2) DEFAULT NULL,
  `effective_from` datetime NOT NULL,
  `effective_until` datetime DEFAULT NULL,
  `changed_by` bigint DEFAULT NULL,
  `change_reason` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`price_history_id`),
  KEY `fk_price_history_user` (`changed_by`),
  KEY `idx_price_history_variant` (`variant_id`),
  KEY `idx_price_history_effective` (`variant_id`,`effective_from`),
  CONSTRAINT `fk_price_history_user` FOREIGN KEY (`changed_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_price_history_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_price_history_cost` CHECK (((`cost_price` is null) or (`cost_price` >= 0))),
  CONSTRAINT `chk_price_history_dates` CHECK (((`effective_until` is null) or (`effective_until` > `effective_from`))),
  CONSTRAINT `chk_price_history_mrp` CHECK ((`mrp` >= 0)),
  CONSTRAINT `chk_price_history_selling` CHECK (((`selling_price` >= 0) and (`selling_price` <= `mrp`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_related_items`
--

DROP TABLE IF EXISTS `product_related_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_related_items` (
  `related_item_id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `related_product_id` bigint NOT NULL,
  `relationship_type` enum('SIMILAR','COMPLEMENTARY','FREQUENTLY_BOUGHT_TOGETHER','ALTERNATIVE','RECOMMENDED') NOT NULL,
  `display_order` int NOT NULL DEFAULT '0',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`related_item_id`),
  UNIQUE KEY `uq_product_related_item` (`product_id`,`related_product_id`,`relationship_type`),
  KEY `idx_related_items_product` (`product_id`,`is_active`),
  KEY `idx_related_items_related_product` (`related_product_id`),
  CONSTRAINT `fk_related_items_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_related_items_related_product` FOREIGN KEY (`related_product_id`) REFERENCES `products` (`product_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_validate_related_product_insert` BEFORE INSERT ON `product_related_items` FOR EACH ROW BEGIN
    IF NEW.product_id = NEW.related_product_id THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
        'A product cannot be related to itself';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_validate_related_product_update` BEFORE UPDATE ON `product_related_items` FOR EACH ROW BEGIN
    IF NEW.product_id = NEW.related_product_id THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
        'A product cannot be related to itself';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `product_reviews`
--

DROP TABLE IF EXISTS `product_reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_reviews` (
  `review_id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `variant_id` bigint DEFAULT NULL,
  `customer_id` bigint NOT NULL,
  `rating` tinyint unsigned NOT NULL,
  `review_title` varchar(200) DEFAULT NULL,
  `review_comment` text,
  `is_verified_purchase` tinyint(1) NOT NULL DEFAULT '0',
  `review_status` enum('PENDING','APPROVED','REJECTED','HIDDEN') NOT NULL DEFAULT 'PENDING',
  `moderated_by` bigint DEFAULT NULL,
  `moderated_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`review_id`),
  KEY `fk_reviews_variant` (`variant_id`),
  KEY `fk_reviews_moderator` (`moderated_by`),
  KEY `idx_reviews_product_status` (`product_id`,`review_status`),
  KEY `idx_reviews_customer` (`customer_id`),
  KEY `idx_reviews_created` (`created_at`),
  CONSTRAINT `fk_reviews_customer` FOREIGN KEY (`customer_id`) REFERENCES `customer_profiles` (`customer_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_reviews_moderator` FOREIGN KEY (`moderated_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_reviews_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_reviews_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_review_rating` CHECK ((`rating` between 1 and 5))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_tag_mapping`
--

DROP TABLE IF EXISTS `product_tag_mapping`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_tag_mapping` (
  `mapping_id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `tag_id` bigint NOT NULL,
  `assigned_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`mapping_id`),
  UNIQUE KEY `uq_product_tag` (`product_id`,`tag_id`),
  KEY `idx_product_tag_mapping_tag` (`tag_id`),
  CONSTRAINT `fk_product_tag_mapping_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_product_tag_mapping_tag` FOREIGN KEY (`tag_id`) REFERENCES `product_tags` (`tag_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_tags`
--

DROP TABLE IF EXISTS `product_tags`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_tags` (
  `tag_id` bigint NOT NULL AUTO_INCREMENT,
  `tag_name` varchar(100) NOT NULL,
  `tag_slug` varchar(120) NOT NULL,
  `tag_description` varchar(255) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`tag_id`),
  UNIQUE KEY `tag_slug` (`tag_slug`),
  UNIQUE KEY `uq_product_tag_name` (`tag_name`),
  KEY `idx_product_tags_active` (`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_variants`
--

DROP TABLE IF EXISTS `product_variants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_variants` (
  `variant_id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `sku` varchar(100) NOT NULL,
  `barcode` varchar(100) DEFAULT NULL,
  `variant_name` varchar(150) NOT NULL,
  `pack_quantity` decimal(12,3) NOT NULL,
  `unit_of_measure` enum('GRAM','KILOGRAM','MILLILITRE','LITRE','PIECE','PACK','BOX','DOZEN') NOT NULL,
  `mrp` decimal(12,2) NOT NULL,
  `selling_price` decimal(12,2) NOT NULL,
  `cost_price` decimal(12,2) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`variant_id`),
  UNIQUE KEY `sku` (`sku`),
  UNIQUE KEY `barcode` (`barcode`),
  KEY `idx_product_variants_product` (`product_id`),
  KEY `idx_product_variants_active` (`is_active`),
  CONSTRAINT `fk_product_variants_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_variant_cost_price` CHECK (((`cost_price` is null) or (`cost_price` >= 0))),
  CONSTRAINT `chk_variant_mrp` CHECK ((`mrp` >= 0)),
  CONSTRAINT `chk_variant_quantity` CHECK ((`pack_quantity` > 0)),
  CONSTRAINT `chk_variant_selling_price` CHECK (((`selling_price` >= 0) and (`selling_price` <= `mrp`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `product_id` bigint NOT NULL AUTO_INCREMENT,
  `category_id` bigint NOT NULL,
  `brand_id` bigint DEFAULT NULL,
  `product_name` varchar(200) NOT NULL,
  `product_slug` varchar(220) NOT NULL,
  `product_description` text,
  `product_short_description` varchar(500) DEFAULT NULL,
  `manufacturer_name` varchar(200) DEFAULT NULL,
  `product_type` enum('FOOD','BEVERAGE','PERSONAL_CARE','HOME_CARE','HEALTH_CARE','BABY_CARE','OTHER') NOT NULL DEFAULT 'OTHER',
  `gst_rate` decimal(5,2) NOT NULL DEFAULT '0.00',
  `hsn_code` varchar(20) DEFAULT NULL,
  `country_of_origin` varchar(100) DEFAULT 'India',
  `is_returnable` tinyint(1) NOT NULL DEFAULT '1',
  `product_status` enum('DRAFT','ACTIVE','INACTIVE','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`product_id`),
  UNIQUE KEY `product_slug` (`product_slug`),
  KEY `idx_products_category` (`category_id`),
  KEY `idx_products_brand` (`brand_id`),
  KEY `idx_products_status` (`product_status`),
  KEY `idx_products_type` (`product_type`),
  KEY `idx_products_name` (`product_name`),
  CONSTRAINT `fk_products_brand` FOREIGN KEY (`brand_id`) REFERENCES `brands` (`brand_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `product_categories` (`category_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_products_gst_rate` CHECK (((`gst_rate` >= 0) and (`gst_rate` <= 100)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `promotion_rules`
--

DROP TABLE IF EXISTS `promotion_rules`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `promotion_rules` (
  `promotion_rule_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `promotion_id` bigint unsigned NOT NULL,
  `rule_name` varchar(150) NOT NULL,
  `rule_type` enum('MINIMUM_ORDER_AMOUNT','MINIMUM_QUANTITY','SPECIFIC_PRODUCT','PRODUCT_CATEGORY','CUSTOMER_TYPE','MEMBERSHIP_REQUIRED','FIRST_ORDER_ONLY','LOCATION_BASED','OTHER') NOT NULL,
  `comparison_operator` enum('EQUALS','NOT_EQUALS','GREATER_THAN','GREATER_THAN_OR_EQUAL','LESS_THAN','LESS_THAN_OR_EQUAL','IN','NOT_IN') NOT NULL DEFAULT 'EQUALS',
  `rule_value` json NOT NULL,
  `is_mandatory` tinyint(1) NOT NULL DEFAULT '1',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`promotion_rule_id`),
  UNIQUE KEY `uq_promotion_rule_name` (`promotion_id`,`rule_name`),
  KEY `idx_promotion_rule_promotion` (`promotion_id`),
  KEY `idx_promotion_rule_type` (`rule_type`),
  KEY `idx_promotion_rule_status` (`is_active`),
  CONSTRAINT `fk_promotion_rule_promotion` FOREIGN KEY (`promotion_id`) REFERENCES `promotions` (`promotion_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `promotions`
--

DROP TABLE IF EXISTS `promotions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `promotions` (
  `promotion_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `promotion_name` varchar(200) NOT NULL,
  `promotion_code` varchar(60) NOT NULL,
  `promotion_description` text,
  `promotion_type` enum('PERCENTAGE_DISCOUNT','FIXED_DISCOUNT','FREE_DELIVERY','BUY_X_GET_Y','MEMBERSHIP_DISCOUNT','SPECIAL_OFFER') NOT NULL,
  `discount_value` decimal(12,2) NOT NULL DEFAULT '0.00',
  `maximum_discount_amount` decimal(12,2) DEFAULT NULL,
  `minimum_order_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `promotion_status` enum('DRAFT','SCHEDULED','ACTIVE','PAUSED','EXPIRED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `applicable_to` enum('ALL_PRODUCTS','SPECIFIC_PRODUCTS','PRODUCT_CATEGORIES','MEMBERSHIPS','DELIVERY') NOT NULL DEFAULT 'ALL_PRODUCTS',
  `usage_limit` int unsigned DEFAULT NULL,
  `usage_limit_per_customer` int unsigned DEFAULT NULL,
  `total_usage_count` int unsigned NOT NULL DEFAULT '0',
  `start_date` datetime NOT NULL,
  `end_date` datetime NOT NULL,
  `created_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`promotion_id`),
  UNIQUE KEY `uq_promotion_code` (`promotion_code`),
  KEY `idx_promotion_status` (`promotion_status`),
  KEY `idx_promotion_type` (`promotion_type`),
  KEY `idx_promotion_dates` (`start_date`,`end_date`),
  KEY `idx_promotion_applicable` (`applicable_to`),
  KEY `fk_promotion_creator` (`created_by`),
  KEY `fk_promotion_approver` (`approved_by`),
  CONSTRAINT `fk_promotion_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_promotion_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_promotion_customer_usage` CHECK (((`usage_limit_per_customer` is null) or (`usage_limit_per_customer` > 0))),
  CONSTRAINT `chk_promotion_dates` CHECK ((`end_date` > `start_date`)),
  CONSTRAINT `chk_promotion_discount` CHECK (((`discount_value` >= 0) and (`minimum_order_amount` >= 0) and ((`maximum_discount_amount` is null) or (`maximum_discount_amount` >= 0)))),
  CONSTRAINT `chk_promotion_total_usage` CHECK (((`usage_limit` is null) or (`total_usage_count` <= `usage_limit`))),
  CONSTRAINT `chk_promotion_usage` CHECK (((`usage_limit` is null) or (`usage_limit` > 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `purchase_order_items`
--

DROP TABLE IF EXISTS `purchase_order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `purchase_order_items` (
  `po_item_id` bigint NOT NULL AUTO_INCREMENT,
  `purchase_order_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `ordered_quantity` decimal(12,3) NOT NULL,
  `received_quantity` decimal(12,3) NOT NULL DEFAULT '0.000',
  `unit_price` decimal(12,2) NOT NULL,
  `discount_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `tax_rate` decimal(5,2) NOT NULL DEFAULT '0.00',
  `tax_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `line_total` decimal(14,2) NOT NULL,
  `item_notes` varchar(500) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`po_item_id`),
  KEY `idx_po_items_order` (`purchase_order_id`),
  KEY `idx_po_items_variant` (`variant_id`),
  CONSTRAINT `fk_po_items_order` FOREIGN KEY (`purchase_order_id`) REFERENCES `purchase_orders` (`purchase_order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_po_items_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_po_item_ordered_quantity` CHECK ((`ordered_quantity` > 0)),
  CONSTRAINT `chk_po_item_prices` CHECK (((`unit_price` >= 0) and (`discount_amount` >= 0) and (`discount_amount` <= (`ordered_quantity` * `unit_price`)) and (`tax_rate` >= 0) and (`tax_rate` <= 100) and (`tax_amount` >= 0) and (`line_total` >= 0))),
  CONSTRAINT `chk_po_item_received_quantity` CHECK (((`received_quantity` >= 0) and (`received_quantity` <= `ordered_quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `purchase_orders`
--

DROP TABLE IF EXISTS `purchase_orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `purchase_orders` (
  `purchase_order_id` bigint NOT NULL AUTO_INCREMENT,
  `po_number` varchar(40) NOT NULL,
  `supplier_id` bigint NOT NULL,
  `created_by` bigint NOT NULL,
  `order_date` date NOT NULL,
  `expected_delivery_date` date DEFAULT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `subtotal` decimal(14,2) NOT NULL DEFAULT '0.00',
  `tax_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `shipping_charge` decimal(12,2) NOT NULL DEFAULT '0.00',
  `discount_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `total_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `payment_terms_days` smallint unsigned DEFAULT '0',
  `purchase_order_status` enum('DRAFT','PENDING_APPROVAL','APPROVED','SENT','CONFIRMED','PARTIALLY_RECEIVED','FULLY_RECEIVED','CANCELLED','CLOSED') NOT NULL DEFAULT 'DRAFT',
  `notes` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`purchase_order_id`),
  UNIQUE KEY `po_number` (`po_number`),
  KEY `fk_purchase_orders_created_by` (`created_by`),
  KEY `idx_po_supplier` (`supplier_id`),
  KEY `idx_po_status` (`purchase_order_status`),
  KEY `idx_po_order_date` (`order_date`),
  KEY `idx_po_expected_delivery` (`expected_delivery_date`),
  CONSTRAINT `fk_purchase_orders_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_purchase_orders_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_po_amounts` CHECK (((`subtotal` >= 0) and (`tax_amount` >= 0) and (`shipping_charge` >= 0) and (`discount_amount` >= 0) and (`total_amount` >= 0))),
  CONSTRAINT `chk_po_delivery_date` CHECK (((`expected_delivery_date` is null) or (`expected_delivery_date` >= `order_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `push_notification_tokens`
--

DROP TABLE IF EXISTS `push_notification_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `push_notification_tokens` (
  `push_notification_token_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `device_token` varchar(500) NOT NULL,
  `device_platform` enum('ANDROID','IOS','WEB') NOT NULL,
  `device_name` varchar(150) DEFAULT NULL,
  `application_version` varchar(50) DEFAULT NULL,
  `token_status` enum('ACTIVE','INACTIVE','EXPIRED') NOT NULL DEFAULT 'ACTIVE',
  `last_used_at` datetime DEFAULT NULL,
  `registered_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`push_notification_token_id`),
  UNIQUE KEY `uq_push_device_token` (`device_token`),
  KEY `idx_push_token_user` (`user_id`),
  KEY `idx_push_token_status` (`token_status`),
  KEY `idx_push_token_platform` (`device_platform`),
  CONSTRAINT `fk_push_token_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `referral_programs`
--

DROP TABLE IF EXISTS `referral_programs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `referral_programs` (
  `referral_program_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `program_name` varchar(150) NOT NULL,
  `program_description` text,
  `program_code` varchar(50) NOT NULL,
  `reward_model` enum('NO_REWARD','PRODUCT_DISCOUNT','STORE_CREDIT','FIXED_REWARD','OTHER') NOT NULL DEFAULT 'NO_REWARD',
  `referrer_reward_value` decimal(12,2) NOT NULL DEFAULT '0.00',
  `referred_customer_reward_value` decimal(12,2) NOT NULL DEFAULT '0.00',
  `qualification_type` enum('FIRST_COMPLETED_ORDER','MINIMUM_PURCHASE','MANUAL_VERIFICATION','OTHER') NOT NULL DEFAULT 'FIRST_COMPLETED_ORDER',
  `minimum_purchase_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `program_status` enum('DRAFT','UNDER_REVIEW','APPROVED','ACTIVE','PAUSED','CLOSED') NOT NULL DEFAULT 'DRAFT',
  `legal_approval_status` enum('NOT_REVIEWED','PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'NOT_REVIEWED',
  `legal_approval_reference` varchar(255) DEFAULT NULL,
  `start_date` datetime DEFAULT NULL,
  `end_date` datetime DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`referral_program_id`),
  UNIQUE KEY `uq_referral_program_code` (`program_code`),
  KEY `idx_referral_program_status` (`program_status`),
  KEY `idx_referral_legal_status` (`legal_approval_status`),
  KEY `fk_referral_program_creator` (`created_by`),
  KEY `fk_referral_program_approver` (`approved_by`),
  CONSTRAINT `fk_referral_program_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_referral_program_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_referral_minimum_purchase` CHECK ((`minimum_purchase_amount` >= 0)),
  CONSTRAINT `chk_referral_program_dates` CHECK (((`start_date` is null) or (`end_date` is null) or (`end_date` > `start_date`))),
  CONSTRAINT `chk_referral_reward_values` CHECK (((`referrer_reward_value` >= 0) and (`referred_customer_reward_value` >= 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `referral_relationships`
--

DROP TABLE IF EXISTS `referral_relationships`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `referral_relationships` (
  `referral_relationship_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `referral_program_id` bigint unsigned NOT NULL,
  `referrer_user_id` bigint NOT NULL,
  `referred_user_id` bigint NOT NULL,
  `referral_code` varchar(80) NOT NULL,
  `referral_status` enum('PENDING','VERIFIED','REJECTED','EXPIRED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `qualification_order_id` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `rejection_reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`referral_relationship_id`),
  UNIQUE KEY `uq_referred_customer` (`referred_user_id`),
  KEY `idx_referral_referrer` (`referrer_user_id`),
  KEY `idx_referral_program` (`referral_program_id`),
  KEY `idx_referral_code` (`referral_code`),
  KEY `idx_referral_status` (`referral_status`),
  KEY `fk_referral_qualification_order` (`qualification_order_id`),
  CONSTRAINT `fk_referral_qualification_order` FOREIGN KEY (`qualification_order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_referral_relationship_program` FOREIGN KEY (`referral_program_id`) REFERENCES `referral_programs` (`referral_program_id`),
  CONSTRAINT `fk_referral_relationship_referred` FOREIGN KEY (`referred_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_referral_relationship_referrer` FOREIGN KEY (`referrer_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_referral_different_customers` CHECK ((`referrer_user_id` <> `referred_user_id`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `referral_rewards`
--

DROP TABLE IF EXISTS `referral_rewards`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `referral_rewards` (
  `referral_reward_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `referral_relationship_id` bigint unsigned NOT NULL,
  `referral_program_id` bigint unsigned NOT NULL,
  `beneficiary_user_id` bigint NOT NULL,
  `reward_type` enum('PRODUCT_DISCOUNT','STORE_CREDIT','FIXED_REWARD','OTHER') NOT NULL,
  `reward_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `reward_status` enum('PENDING_REVIEW','BLOCKED','APPROVED','ISSUED','REJECTED','REVERSED','EXPIRED') NOT NULL DEFAULT 'BLOCKED',
  `compliance_review_status` enum('NOT_REVIEWED','PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'NOT_REVIEWED',
  `compliance_reference` varchar(255) DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `issued_at` datetime DEFAULT NULL,
  `expires_at` datetime DEFAULT NULL,
  `rejection_reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`referral_reward_id`),
  UNIQUE KEY `uq_referral_reward_relationship_beneficiary` (`referral_relationship_id`,`beneficiary_user_id`),
  KEY `idx_referral_reward_program` (`referral_program_id`),
  KEY `idx_referral_reward_beneficiary` (`beneficiary_user_id`),
  KEY `idx_referral_reward_status` (`reward_status`),
  KEY `idx_referral_reward_compliance` (`compliance_review_status`),
  KEY `fk_referral_reward_approver` (`approved_by`),
  CONSTRAINT `fk_referral_reward_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_referral_reward_beneficiary` FOREIGN KEY (`beneficiary_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_referral_reward_program` FOREIGN KEY (`referral_program_id`) REFERENCES `referral_programs` (`referral_program_id`),
  CONSTRAINT `fk_referral_reward_relationship` FOREIGN KEY (`referral_relationship_id`) REFERENCES `referral_relationships` (`referral_relationship_id`),
  CONSTRAINT `chk_referral_reward_amount` CHECK ((`reward_amount` >= 0)),
  CONSTRAINT `chk_referral_reward_expiry` CHECK (((`expires_at` is null) or (`issued_at` is null) or (`expires_at` > `issued_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `report_categories`
--

DROP TABLE IF EXISTS `report_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `report_categories` (
  `report_category_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `category_code` varchar(50) NOT NULL,
  `category_name` varchar(150) NOT NULL,
  `category_description` varchar(500) DEFAULT NULL,
  `parent_category_id` bigint unsigned DEFAULT NULL,
  `display_order` int NOT NULL DEFAULT '0',
  `category_status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`report_category_id`),
  UNIQUE KEY `uq_report_category_code` (`category_code`),
  KEY `idx_report_parent_category` (`parent_category_id`),
  KEY `idx_report_category_status` (`category_status`),
  CONSTRAINT `fk_report_parent_category` FOREIGN KEY (`parent_category_id`) REFERENCES `report_categories` (`report_category_id`),
  CONSTRAINT `chk_report_display_order` CHECK ((`display_order` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `report_definitions`
--

DROP TABLE IF EXISTS `report_definitions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `report_definitions` (
  `report_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `report_code` varchar(100) NOT NULL,
  `report_name` varchar(200) NOT NULL,
  `report_category_id` bigint unsigned NOT NULL,
  `report_description` varchar(1000) DEFAULT NULL,
  `report_type` enum('TABULAR','SUMMARY','CHART','DASHBOARD','CUSTOM') NOT NULL DEFAULT 'TABULAR',
  `data_source` varchar(150) NOT NULL,
  `query_configuration` json DEFAULT NULL,
  `filter_configuration` json DEFAULT NULL,
  `output_formats` json DEFAULT NULL,
  `access_level` enum('PUBLIC','INTERNAL','RESTRICTED','CONFIDENTIAL') NOT NULL DEFAULT 'INTERNAL',
  `is_system_report` tinyint(1) NOT NULL DEFAULT '0',
  `report_status` enum('ACTIVE','INACTIVE','DRAFT') NOT NULL DEFAULT 'DRAFT',
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`report_id`),
  UNIQUE KEY `uq_report_code` (`report_code`),
  KEY `idx_report_category` (`report_category_id`),
  KEY `idx_report_type` (`report_type`),
  KEY `idx_report_status` (`report_status`),
  KEY `idx_report_access_level` (`access_level`),
  KEY `fk_report_definition_creator` (`created_by`),
  CONSTRAINT `fk_report_definition_category` FOREIGN KEY (`report_category_id`) REFERENCES `report_categories` (`report_category_id`),
  CONSTRAINT `fk_report_definition_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `report_execution_logs`
--

DROP TABLE IF EXISTS `report_execution_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `report_execution_logs` (
  `report_execution_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `report_id` bigint unsigned NOT NULL,
  `execution_reference` varchar(100) NOT NULL,
  `executed_by` bigint DEFAULT NULL,
  `execution_type` enum('MANUAL','SCHEDULED','SYSTEM') NOT NULL DEFAULT 'MANUAL',
  `filter_parameters` json DEFAULT NULL,
  `output_format` enum('PDF','XLSX','CSV','JSON','HTML') NOT NULL,
  `execution_status` enum('QUEUED','RUNNING','COMPLETED','FAILED','CANCELLED') NOT NULL DEFAULT 'QUEUED',
  `started_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `execution_duration_seconds` int unsigned DEFAULT NULL,
  `output_file_url` varchar(1000) DEFAULT NULL,
  `output_file_size_bytes` bigint unsigned DEFAULT NULL,
  `error_message` varchar(2000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`report_execution_id`),
  UNIQUE KEY `uq_report_execution_reference` (`execution_reference`),
  KEY `idx_report_execution_report` (`report_id`),
  KEY `idx_report_execution_user` (`executed_by`),
  KEY `idx_report_execution_status` (`execution_status`),
  KEY `idx_report_execution_created` (`created_at`),
  CONSTRAINT `fk_report_execution_definition` FOREIGN KEY (`report_id`) REFERENCES `report_definitions` (`report_id`),
  CONSTRAINT `fk_report_execution_user` FOREIGN KEY (`executed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_report_execution_dates` CHECK (((`completed_at` is null) or (`started_at` is null) or (`completed_at` >= `started_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_approvals`
--

DROP TABLE IF EXISTS `return_approvals`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_approvals` (
  `return_approval_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `return_request_id` bigint unsigned NOT NULL,
  `reviewed_by` bigint NOT NULL,
  `approval_status` enum('PENDING','APPROVED','PARTIALLY_APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `approval_notes` text,
  `rejection_reason` varchar(500) DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_approval_id`),
  KEY `idx_return_approval_request` (`return_request_id`),
  KEY `idx_return_approval_reviewer` (`reviewed_by`),
  KEY `idx_return_approval_status` (`approval_status`),
  CONSTRAINT `fk_return_approval_request` FOREIGN KEY (`return_request_id`) REFERENCES `return_requests` (`return_request_id`),
  CONSTRAINT `fk_return_approval_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_audit_logs`
--

DROP TABLE IF EXISTS `return_audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_audit_logs` (
  `return_audit_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `return_request_id` bigint unsigned DEFAULT NULL,
  `return_inspection_id` bigint unsigned DEFAULT NULL,
  `return_disposition_id` bigint unsigned DEFAULT NULL,
  `performed_by` bigint DEFAULT NULL,
  `action_type` enum('REQUEST_CREATED','REQUEST_UPDATED','RETURN_APPROVED','RETURN_REJECTED','PICKUP_SCHEDULED','PRODUCT_COLLECTED','INSPECTION_STARTED','INSPECTION_COMPLETED','DISPOSITION_CREATED','DISPOSITION_COMPLETED','EXCHANGE_REQUESTED','EXCHANGE_APPROVED','EXCHANGE_REJECTED','RETURN_CANCELLED','OTHER') NOT NULL,
  `action_description` varchar(1000) DEFAULT NULL,
  `old_values` json DEFAULT NULL,
  `new_values` json DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `performed_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_audit_log_id`),
  KEY `idx_return_audit_request` (`return_request_id`),
  KEY `idx_return_audit_inspection` (`return_inspection_id`),
  KEY `idx_return_audit_disposition` (`return_disposition_id`),
  KEY `idx_return_audit_user` (`performed_by`),
  KEY `idx_return_audit_action` (`action_type`),
  KEY `idx_return_audit_date` (`performed_at`),
  CONSTRAINT `fk_return_audit_disposition` FOREIGN KEY (`return_disposition_id`) REFERENCES `return_dispositions` (`return_disposition_id`),
  CONSTRAINT `fk_return_audit_inspection` FOREIGN KEY (`return_inspection_id`) REFERENCES `return_inspections` (`return_inspection_id`),
  CONSTRAINT `fk_return_audit_request` FOREIGN KEY (`return_request_id`) REFERENCES `return_requests` (`return_request_id`),
  CONSTRAINT `fk_return_audit_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_dispositions`
--

DROP TABLE IF EXISTS `return_dispositions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_dispositions` (
  `return_disposition_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `return_inspection_id` bigint unsigned NOT NULL,
  `return_inspection_item_id` bigint unsigned NOT NULL,
  `disposition_type` enum('RESTOCK','QUARANTINE','DISPOSAL','RETURN_TO_SUPPLIER','REPAIR','OTHER') NOT NULL,
  `disposition_quantity` int unsigned NOT NULL,
  `disposition_status` enum('PENDING','APPROVED','IN_PROGRESS','COMPLETED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `disposition_reason` varchar(500) DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `executed_by` bigint DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `executed_at` datetime DEFAULT NULL,
  `execution_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_disposition_id`),
  KEY `idx_return_disposition_inspection` (`return_inspection_id`),
  KEY `idx_return_disposition_item` (`return_inspection_item_id`),
  KEY `idx_return_disposition_type` (`disposition_type`),
  KEY `idx_return_disposition_status` (`disposition_status`),
  KEY `idx_return_disposition_approver` (`approved_by`),
  KEY `fk_return_disposition_executor` (`executed_by`),
  CONSTRAINT `fk_return_disposition_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_return_disposition_executor` FOREIGN KEY (`executed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_return_disposition_inspection` FOREIGN KEY (`return_inspection_id`) REFERENCES `return_inspections` (`return_inspection_id`),
  CONSTRAINT `fk_return_disposition_inspection_item` FOREIGN KEY (`return_inspection_item_id`) REFERENCES `return_inspection_items` (`return_inspection_item_id`),
  CONSTRAINT `chk_return_disposition_quantity` CHECK ((`disposition_quantity` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_inspection_items`
--

DROP TABLE IF EXISTS `return_inspection_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_inspection_items` (
  `return_inspection_item_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `return_inspection_id` bigint unsigned NOT NULL,
  `return_request_item_id` bigint unsigned NOT NULL,
  `inspected_quantity` int unsigned NOT NULL,
  `accepted_quantity` int unsigned NOT NULL DEFAULT '0',
  `rejected_quantity` int unsigned NOT NULL DEFAULT '0',
  `inspection_result` enum('PENDING','ACCEPTED','PARTIALLY_ACCEPTED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `product_condition` enum('UNOPENED','OPENED','DAMAGED','EXPIRED','DEFECTIVE','CONTAMINATED','UNSAFE','OTHER') NOT NULL DEFAULT 'OTHER',
  `expiry_date` date DEFAULT NULL,
  `batch_number` varchar(100) DEFAULT NULL,
  `inspection_notes` varchar(1000) DEFAULT NULL,
  `inspected_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_inspection_item_id`),
  UNIQUE KEY `uq_inspection_request_item` (`return_inspection_id`,`return_request_item_id`),
  KEY `idx_inspection_item_request` (`return_request_item_id`),
  KEY `idx_inspection_item_result` (`inspection_result`),
  CONSTRAINT `fk_inspection_item_inspection` FOREIGN KEY (`return_inspection_id`) REFERENCES `return_inspections` (`return_inspection_id`),
  CONSTRAINT `fk_inspection_item_request` FOREIGN KEY (`return_request_item_id`) REFERENCES `return_request_items` (`return_request_item_id`),
  CONSTRAINT `chk_rii_quantities` CHECK (((`inspected_quantity` > 0) and ((`accepted_quantity` + `rejected_quantity`) <= `inspected_quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_inspections`
--

DROP TABLE IF EXISTS `return_inspections`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_inspections` (
  `return_inspection_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `return_inspection_reference` varchar(50) NOT NULL,
  `return_request_id` bigint unsigned NOT NULL,
  `return_pickup_id` bigint unsigned DEFAULT NULL,
  `warehouse_id` bigint NOT NULL,
  `inspected_by` bigint DEFAULT NULL,
  `inspection_status` enum('PENDING','IN_PROGRESS','PASSED','PARTIALLY_PASSED','FAILED','COMPLETED') NOT NULL DEFAULT 'PENDING',
  `inspection_started_at` datetime DEFAULT NULL,
  `inspection_completed_at` datetime DEFAULT NULL,
  `inspection_notes` text,
  `overall_quality_result` enum('ACCEPTABLE','DAMAGED','DEFECTIVE','EXPIRED','CONTAMINATED','UNSAFE','NOT_ASSESSABLE') DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_inspection_id`),
  UNIQUE KEY `uq_return_inspection_reference` (`return_inspection_reference`),
  KEY `idx_return_inspection_request` (`return_request_id`),
  KEY `idx_return_inspection_pickup` (`return_pickup_id`),
  KEY `idx_return_inspection_warehouse` (`warehouse_id`),
  KEY `idx_return_inspection_employee` (`inspected_by`),
  KEY `idx_return_inspection_status` (`inspection_status`),
  CONSTRAINT `fk_return_inspection_employee` FOREIGN KEY (`inspected_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_return_inspection_pickup` FOREIGN KEY (`return_pickup_id`) REFERENCES `return_pickups` (`return_pickup_id`),
  CONSTRAINT `fk_return_inspection_request` FOREIGN KEY (`return_request_id`) REFERENCES `return_requests` (`return_request_id`),
  CONSTRAINT `fk_return_inspection_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_pickup_items`
--

DROP TABLE IF EXISTS `return_pickup_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_pickup_items` (
  `return_pickup_item_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `return_pickup_id` bigint unsigned NOT NULL,
  `return_request_item_id` bigint unsigned NOT NULL,
  `scheduled_quantity` int unsigned NOT NULL,
  `collected_quantity` int unsigned NOT NULL DEFAULT '0',
  `pickup_item_status` enum('PENDING','COLLECTED','PARTIALLY_COLLECTED','NOT_COLLECTED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `collection_notes` varchar(500) DEFAULT NULL,
  `collected_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_pickup_item_id`),
  UNIQUE KEY `uq_pickup_request_item` (`return_pickup_id`,`return_request_item_id`),
  KEY `idx_pickup_item_request` (`return_request_item_id`),
  KEY `idx_pickup_item_status` (`pickup_item_status`),
  CONSTRAINT `fk_pickup_item_pickup` FOREIGN KEY (`return_pickup_id`) REFERENCES `return_pickups` (`return_pickup_id`),
  CONSTRAINT `fk_pickup_item_request` FOREIGN KEY (`return_request_item_id`) REFERENCES `return_request_items` (`return_request_item_id`),
  CONSTRAINT `chk_pickup_item_quantities` CHECK (((`scheduled_quantity` > 0) and (`collected_quantity` <= `scheduled_quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_pickups`
--

DROP TABLE IF EXISTS `return_pickups`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_pickups` (
  `return_pickup_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `return_pickup_reference` varchar(50) NOT NULL,
  `return_request_id` bigint unsigned NOT NULL,
  `delivery_executive_id` bigint unsigned DEFAULT NULL,
  `warehouse_id` bigint DEFAULT NULL,
  `pickup_address` text NOT NULL,
  `scheduled_pickup_at` datetime DEFAULT NULL,
  `actual_pickup_at` datetime DEFAULT NULL,
  `pickup_status` enum('PENDING','SCHEDULED','ASSIGNED','IN_PROGRESS','PICKED_UP','FAILED','RESCHEDULED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `pickup_attempt_count` int unsigned NOT NULL DEFAULT '0',
  `failure_reason` varchar(500) DEFAULT NULL,
  `pickup_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_pickup_id`),
  UNIQUE KEY `uq_return_pickup_reference` (`return_pickup_reference`),
  KEY `idx_return_pickup_request` (`return_request_id`),
  KEY `idx_return_pickup_executive` (`delivery_executive_id`),
  KEY `idx_return_pickup_warehouse` (`warehouse_id`),
  KEY `idx_return_pickup_status` (`pickup_status`),
  KEY `idx_return_pickup_schedule` (`scheduled_pickup_at`),
  CONSTRAINT `fk_return_pickup_executive` FOREIGN KEY (`delivery_executive_id`) REFERENCES `delivery_executives` (`delivery_executive_id`),
  CONSTRAINT `fk_return_pickup_request` FOREIGN KEY (`return_request_id`) REFERENCES `return_requests` (`return_request_id`),
  CONSTRAINT `fk_return_pickup_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`),
  CONSTRAINT `chk_return_pickup_attempt_count` CHECK ((`pickup_attempt_count` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_policies`
--

DROP TABLE IF EXISTS `return_policies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_policies` (
  `return_policy_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `policy_name` varchar(150) NOT NULL,
  `policy_code` varchar(50) NOT NULL,
  `policy_description` text,
  `applicable_to` enum('ALL_PRODUCTS','SPECIFIC_PRODUCTS','PRODUCT_CATEGORIES','BRANDS') NOT NULL DEFAULT 'ALL_PRODUCTS',
  `return_window_days` int unsigned NOT NULL DEFAULT '7',
  `exchange_allowed` tinyint(1) NOT NULL DEFAULT '1',
  `refund_allowed` tinyint(1) NOT NULL DEFAULT '1',
  `requires_original_packaging` tinyint(1) NOT NULL DEFAULT '0',
  `requires_photo_evidence` tinyint(1) NOT NULL DEFAULT '0',
  `requires_quality_inspection` tinyint(1) NOT NULL DEFAULT '1',
  `policy_status` enum('DRAFT','ACTIVE','INACTIVE','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `effective_from` datetime NOT NULL,
  `effective_until` datetime DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_policy_id`),
  UNIQUE KEY `uq_return_policy_code` (`policy_code`),
  KEY `idx_return_policy_status` (`policy_status`),
  KEY `idx_return_policy_effective_dates` (`effective_from`,`effective_until`),
  KEY `fk_return_policy_creator` (`created_by`),
  KEY `fk_return_policy_approver` (`approved_by`),
  CONSTRAINT `fk_return_policy_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_return_policy_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_return_policy_dates` CHECK (((`effective_until` is null) or (`effective_until` > `effective_from`))),
  CONSTRAINT `chk_return_policy_window` CHECK ((`return_window_days` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_reasons`
--

DROP TABLE IF EXISTS `return_reasons`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_reasons` (
  `return_reason_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `reason_code` varchar(50) NOT NULL,
  `reason_name` varchar(150) NOT NULL,
  `reason_description` varchar(500) DEFAULT NULL,
  `requires_photo_evidence` tinyint(1) NOT NULL DEFAULT '0',
  `requires_inspection` tinyint(1) NOT NULL DEFAULT '1',
  `reason_status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_reason_id`),
  UNIQUE KEY `uq_return_reason_code` (`reason_code`),
  KEY `idx_return_reason_status` (`reason_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_request_items`
--

DROP TABLE IF EXISTS `return_request_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_request_items` (
  `return_request_item_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `return_request_id` bigint unsigned NOT NULL,
  `order_item_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `requested_quantity` int unsigned NOT NULL,
  `approved_quantity` int unsigned NOT NULL DEFAULT '0',
  `returned_quantity` int unsigned NOT NULL DEFAULT '0',
  `unit_price` decimal(12,2) NOT NULL,
  `requested_refund_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `approved_refund_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `item_condition` enum('UNOPENED','OPENED','DAMAGED','EXPIRED','DEFECTIVE','OTHER') NOT NULL DEFAULT 'OTHER',
  `item_description` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_request_item_id`),
  UNIQUE KEY `uq_return_request_order_item` (`return_request_id`,`order_item_id`),
  KEY `idx_return_request_item_variant` (`variant_id`),
  KEY `idx_return_request_item_order` (`order_item_id`),
  CONSTRAINT `fk_return_item_order_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`order_item_id`),
  CONSTRAINT `fk_return_item_request` FOREIGN KEY (`return_request_id`) REFERENCES `return_requests` (`return_request_id`),
  CONSTRAINT `fk_return_item_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`),
  CONSTRAINT `chk_rr_item_prices` CHECK (((`unit_price` >= 0) and (`requested_refund_amount` >= 0) and (`approved_refund_amount` >= 0))),
  CONSTRAINT `chk_rr_item_quantities` CHECK (((`requested_quantity` > 0) and (`approved_quantity` <= `requested_quantity`) and (`returned_quantity` <= `approved_quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `return_requests`
--

DROP TABLE IF EXISTS `return_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_requests` (
  `return_request_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `return_reference` varchar(50) NOT NULL,
  `order_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `return_policy_id` bigint unsigned DEFAULT NULL,
  `return_reason_id` bigint unsigned NOT NULL,
  `request_type` enum('REFUND','EXCHANGE','REPLACEMENT') NOT NULL DEFAULT 'REFUND',
  `return_description` text,
  `request_status` enum('SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','PICKUP_SCHEDULED','PICKED_UP','INSPECTION_PENDING','COMPLETED','CANCELLED') NOT NULL DEFAULT 'SUBMITTED',
  `requested_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `rejection_reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`return_request_id`),
  UNIQUE KEY `uq_return_reference` (`return_reference`),
  KEY `idx_return_order` (`order_id`),
  KEY `idx_return_user` (`user_id`),
  KEY `idx_return_policy` (`return_policy_id`),
  KEY `idx_return_reason` (`return_reason_id`),
  KEY `idx_return_status` (`request_status`),
  KEY `idx_return_requested_date` (`requested_at`),
  KEY `fk_return_request_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_return_request_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_return_request_policy` FOREIGN KEY (`return_policy_id`) REFERENCES `return_policies` (`return_policy_id`),
  CONSTRAINT `fk_return_request_reason` FOREIGN KEY (`return_reason_id`) REFERENCES `return_reasons` (`return_reason_id`),
  CONSTRAINT `fk_return_request_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_return_request_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `role_permissions`
--

DROP TABLE IF EXISTS `role_permissions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_permissions` (
  `role_permission_id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL,
  `permission_id` bigint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`role_permission_id`),
  UNIQUE KEY `uq_role_permission` (`role_id`,`permission_id`),
  KEY `fk_role_permissions_permission` (`permission_id`),
  CONSTRAINT `fk_role_permissions_permission` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`permission_id`),
  CONSTRAINT `fk_role_permissions_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=45 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `role_id` bigint NOT NULL AUTO_INCREMENT,
  `role_name` varchar(50) NOT NULL,
  `role_description` varchar(255) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `role_name` (`role_name`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `scheduled_reports`
--

DROP TABLE IF EXISTS `scheduled_reports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `scheduled_reports` (
  `scheduled_report_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `report_id` bigint unsigned NOT NULL,
  `schedule_name` varchar(200) NOT NULL,
  `schedule_frequency` enum('DAILY','WEEKLY','MONTHLY','QUARTERLY','YEARLY') NOT NULL,
  `schedule_time` time NOT NULL,
  `day_of_week` tinyint unsigned DEFAULT NULL,
  `day_of_month` tinyint unsigned DEFAULT NULL,
  `output_format` enum('PDF','XLSX','CSV','JSON') NOT NULL DEFAULT 'PDF',
  `recipient_configuration` json DEFAULT NULL,
  `filter_configuration` json DEFAULT NULL,
  `timezone` varchar(64) NOT NULL DEFAULT 'Asia/Kolkata',
  `next_run_at` datetime DEFAULT NULL,
  `last_run_at` datetime DEFAULT NULL,
  `schedule_status` enum('ACTIVE','PAUSED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'ACTIVE',
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`scheduled_report_id`),
  UNIQUE KEY `uq_scheduled_report_name` (`report_id`,`schedule_name`),
  KEY `idx_scheduled_report_next_run` (`schedule_status`,`next_run_at`),
  KEY `idx_scheduled_report_frequency` (`schedule_frequency`),
  KEY `idx_scheduled_report_creator` (`created_by`),
  CONSTRAINT `fk_scheduled_report_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scheduled_report_definition` FOREIGN KEY (`report_id`) REFERENCES `report_definitions` (`report_id`),
  CONSTRAINT `chk_scheduled_report_monthday` CHECK (((`day_of_month` is null) or (`day_of_month` between 1 and 31))),
  CONSTRAINT `chk_scheduled_report_weekday` CHECK (((`day_of_week` is null) or (`day_of_week` between 1 and 7)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_access_review_items`
--

DROP TABLE IF EXISTS `security_access_review_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_access_review_items` (
  `access_review_item_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `access_review_id` bigint unsigned NOT NULL,
  `reviewed_user_id` bigint NOT NULL,
  `resource_type` enum('APPLICATION','DATABASE','MODULE','ROLE','PERMISSION','ADMIN_PANEL','OTHER') NOT NULL,
  `resource_name` varchar(255) NOT NULL,
  `current_access_level` varchar(150) DEFAULT NULL,
  `recommended_access_level` varchar(150) DEFAULT NULL,
  `review_decision` enum('RETAIN_ACCESS','REDUCE_ACCESS','REVOKE_ACCESS','INVESTIGATE') NOT NULL DEFAULT 'INVESTIGATE',
  `review_status` enum('PENDING','REVIEWED','ACTION_REQUIRED','ACTION_COMPLETED','EXCEPTION_APPROVED') NOT NULL DEFAULT 'PENDING',
  `review_comments` text,
  `reviewed_by` bigint DEFAULT NULL,
  `reviewed_at` datetime DEFAULT NULL,
  `action_completed_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`access_review_item_id`),
  KEY `idx_access_item_review` (`access_review_id`),
  KEY `idx_access_item_user` (`reviewed_user_id`),
  KEY `idx_access_item_resource` (`resource_type`,`resource_name`),
  KEY `idx_access_item_decision` (`review_decision`),
  KEY `idx_access_item_status` (`review_status`),
  KEY `idx_access_item_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_access_item_review` FOREIGN KEY (`access_review_id`) REFERENCES `security_access_reviews` (`access_review_id`),
  CONSTRAINT `fk_access_item_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_access_item_user` FOREIGN KEY (`reviewed_user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_access_review_logs`
--

DROP TABLE IF EXISTS `security_access_review_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_access_review_logs` (
  `access_review_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `access_review_id` bigint unsigned NOT NULL,
  `access_review_item_id` bigint unsigned DEFAULT NULL,
  `activity_type` enum('REVIEW_CREATED','REVIEW_STARTED','ITEM_REVIEWED','ACCESS_RETAINED','ACCESS_REDUCED','ACCESS_REVOKED','ACTION_COMPLETED','REVIEW_APPROVED','REVIEW_COMPLETED','REVIEW_CANCELLED','OTHER') NOT NULL,
  `previous_status` varchar(50) DEFAULT NULL,
  `new_status` varchar(50) DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`access_review_log_id`),
  KEY `idx_access_review_log_review` (`access_review_id`),
  KEY `idx_access_review_log_item` (`access_review_item_id`),
  KEY `idx_access_review_log_activity` (`activity_type`),
  KEY `idx_access_review_log_performer` (`performed_by`),
  KEY `idx_access_review_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_access_review_log_item` FOREIGN KEY (`access_review_item_id`) REFERENCES `security_access_review_items` (`access_review_item_id`),
  CONSTRAINT `fk_access_review_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_access_review_log_review` FOREIGN KEY (`access_review_id`) REFERENCES `security_access_reviews` (`access_review_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_access_reviews`
--

DROP TABLE IF EXISTS `security_access_reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_access_reviews` (
  `access_review_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `review_reference` varchar(100) NOT NULL,
  `review_title` varchar(255) NOT NULL,
  `review_scope` enum('USER_ACCESS','ROLE_ACCESS','APPLICATION_ACCESS','DATABASE_ACCESS','ADMIN_ACCESS','ALL_ACCESS','OTHER') NOT NULL,
  `review_status` enum('DRAFT','IN_PROGRESS','UNDER_REVIEW','APPROVED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `review_period_start` date DEFAULT NULL,
  `review_period_end` date DEFAULT NULL,
  `total_accounts_reviewed` int unsigned NOT NULL DEFAULT '0',
  `excessive_access_count` int unsigned NOT NULL DEFAULT '0',
  `inactive_accounts_count` int unsigned NOT NULL DEFAULT '0',
  `access_removal_required_count` int unsigned NOT NULL DEFAULT '0',
  `review_summary` text,
  `initiated_by` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `started_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `next_review_date` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`access_review_id`),
  UNIQUE KEY `uq_access_review_reference` (`review_reference`),
  KEY `idx_access_review_status` (`review_status`),
  KEY `idx_access_review_scope` (`review_scope`),
  KEY `idx_access_review_period` (`review_period_start`,`review_period_end`),
  KEY `idx_access_review_initiator` (`initiated_by`),
  KEY `fk_access_review_reviewer` (`reviewed_by`),
  KEY `fk_access_review_approver` (`approved_by`),
  CONSTRAINT `fk_access_review_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_access_review_initiator` FOREIGN KEY (`initiated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_access_review_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_access_review_counts` CHECK (((`excessive_access_count` <= `total_accounts_reviewed`) and (`inactive_accounts_count` <= `total_accounts_reviewed`) and (`access_removal_required_count` <= `total_accounts_reviewed`))),
  CONSTRAINT `chk_access_review_period` CHECK (((`review_period_start` is null) or (`review_period_end` is null) or (`review_period_end` >= `review_period_start`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_audit_logs`
--

DROP TABLE IF EXISTS `security_audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_audit_logs` (
  `security_audit_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `audit_reference` varchar(100) NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `action_type` enum('LOGIN','LOGOUT','ACCESS_DENIED','ROLE_CHANGED','PERMISSION_CHANGED','POLICY_CREATED','POLICY_UPDATED','POLICY_DELETED','ACCOUNT_SUSPENDED','SECURITY_CONFIGURATION_CHANGED','OTHER') NOT NULL,
  `resource_type` varchar(100) DEFAULT NULL,
  `resource_id` bigint unsigned DEFAULT NULL,
  `action_description` varchar(1000) DEFAULT NULL,
  `ip_address_hash` varchar(128) DEFAULT NULL,
  `user_agent` varchar(500) DEFAULT NULL,
  `action_status` enum('SUCCESS','FAILED','BLOCKED') NOT NULL,
  `occurred_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`security_audit_log_id`),
  UNIQUE KEY `uq_security_audit_reference` (`audit_reference`),
  KEY `idx_security_audit_user` (`user_id`),
  KEY `idx_security_audit_action` (`action_type`),
  KEY `idx_security_audit_resource` (`resource_type`,`resource_id`),
  KEY `idx_security_audit_status` (`action_status`),
  KEY `idx_security_audit_occurred` (`occurred_at`),
  CONSTRAINT `fk_security_audit_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_backup_logs`
--

DROP TABLE IF EXISTS `security_backup_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_backup_logs` (
  `backup_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `backup_id` bigint unsigned NOT NULL,
  `activity_type` enum('BACKUP_CREATED','BACKUP_SCHEDULED','BACKUP_STARTED','BACKUP_COMPLETED','BACKUP_FAILED','BACKUP_CANCELLED','VERIFICATION_STARTED','VERIFICATION_PASSED','VERIFICATION_FAILED','RESTORE_STARTED','RESTORE_COMPLETED','RESTORE_FAILED','OTHER') NOT NULL,
  `previous_status` enum('SCHEDULED','RUNNING','COMPLETED','FAILED','CANCELLED') DEFAULT NULL,
  `new_status` enum('SCHEDULED','RUNNING','COMPLETED','FAILED','CANCELLED') DEFAULT NULL,
  `activity_description` text,
  `processing_status` enum('PENDING','SUCCESS','FAILED','SKIPPED') NOT NULL DEFAULT 'PENDING',
  `performed_by` bigint DEFAULT NULL,
  `error_details` varchar(1000) DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`backup_log_id`),
  KEY `idx_backup_log_backup` (`backup_id`),
  KEY `idx_backup_log_activity` (`activity_type`),
  KEY `idx_backup_log_status` (`processing_status`),
  KEY `idx_backup_log_performer` (`performed_by`),
  KEY `idx_backup_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_backup_log_backup` FOREIGN KEY (`backup_id`) REFERENCES `security_backup_management` (`backup_id`),
  CONSTRAINT `fk_backup_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_backup_management`
--

DROP TABLE IF EXISTS `security_backup_management`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_backup_management` (
  `backup_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `backup_reference` varchar(100) NOT NULL,
  `backup_name` varchar(255) NOT NULL,
  `backup_type` enum('FULL','INCREMENTAL','DIFFERENTIAL','SNAPSHOT','OTHER') NOT NULL,
  `backup_scope` enum('DATABASE','APPLICATION','FILE_STORAGE','CLOUD_INFRASTRUCTURE','FULL_SYSTEM','OTHER') NOT NULL,
  `source_system` varchar(255) NOT NULL,
  `backup_storage_provider` varchar(150) DEFAULT NULL,
  `backup_storage_reference` varchar(1000) DEFAULT NULL,
  `backup_frequency` enum('HOURLY','DAILY','WEEKLY','MONTHLY','MANUAL') NOT NULL DEFAULT 'DAILY',
  `backup_status` enum('SCHEDULED','RUNNING','COMPLETED','FAILED','CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
  `backup_size_bytes` bigint unsigned DEFAULT NULL,
  `encryption_enabled` tinyint(1) NOT NULL DEFAULT '1',
  `checksum_value` varchar(255) DEFAULT NULL,
  `retention_period_days` int unsigned DEFAULT NULL,
  `scheduled_at` datetime DEFAULT NULL,
  `started_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `initiated_by` bigint DEFAULT NULL,
  `failure_reason` varchar(1000) DEFAULT NULL,
  `verification_status` enum('PENDING','VERIFIED','FAILED','NOT_REQUIRED') NOT NULL DEFAULT 'PENDING',
  `last_verified_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`backup_id`),
  UNIQUE KEY `uq_backup_reference` (`backup_reference`),
  KEY `idx_backup_type` (`backup_type`),
  KEY `idx_backup_scope` (`backup_scope`),
  KEY `idx_backup_status` (`backup_status`),
  KEY `idx_backup_source` (`source_system`),
  KEY `idx_backup_schedule` (`scheduled_at`),
  KEY `idx_backup_initiator` (`initiated_by`),
  CONSTRAINT `fk_backup_initiator` FOREIGN KEY (`initiated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_backup_dates` CHECK (((`completed_at` is null) or (`started_at` is null) or (`completed_at` >= `started_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_dashboard_logs`
--

DROP TABLE IF EXISTS `security_compliance_dashboard_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_dashboard_logs` (
  `dashboard_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `dashboard_metric_id` bigint unsigned DEFAULT NULL,
  `activity_type` enum('METRIC_CREATED','METRIC_UPDATED','REFRESH_STARTED','REFRESH_COMPLETED','REFRESH_FAILED','METRIC_ARCHIVED','METRIC_ACTIVATED','OTHER') NOT NULL,
  `activity_status` enum('PENDING','IN_PROGRESS','SUCCESS','FAILED','SKIPPED') NOT NULL DEFAULT 'PENDING',
  `previous_value` decimal(18,4) DEFAULT NULL,
  `new_value` decimal(18,4) DEFAULT NULL,
  `activity_description` text,
  `error_details` varchar(1000) DEFAULT NULL,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`dashboard_log_id`),
  KEY `idx_dashboard_log_metric` (`dashboard_metric_id`),
  KEY `idx_dashboard_log_activity` (`activity_type`),
  KEY `idx_dashboard_log_status` (`activity_status`),
  KEY `idx_dashboard_log_performer` (`performed_by`),
  KEY `idx_dashboard_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_dashboard_log_metric` FOREIGN KEY (`dashboard_metric_id`) REFERENCES `security_compliance_dashboard_metrics` (`dashboard_metric_id`),
  CONSTRAINT `fk_dashboard_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_dashboard_metrics`
--

DROP TABLE IF EXISTS `security_compliance_dashboard_metrics`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_dashboard_metrics` (
  `dashboard_metric_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `metric_reference` varchar(100) NOT NULL,
  `metric_name` varchar(150) NOT NULL,
  `metric_category` enum('SECURITY_INCIDENTS','VULNERABILITIES','COMPLIANCE','DATA_PRIVACY','ACCESS_CONTROL','BACKUP','DISASTER_RECOVERY','PATCH_MANAGEMENT','THIRD_PARTY_RISK','OTHER') NOT NULL,
  `metric_description` varchar(1000) DEFAULT NULL,
  `metric_value` decimal(18,4) NOT NULL DEFAULT '0.0000',
  `metric_unit` varchar(50) DEFAULT NULL,
  `aggregation_period` enum('HOURLY','DAILY','WEEKLY','MONTHLY','QUARTERLY','YEARLY') NOT NULL DEFAULT 'DAILY',
  `period_start` datetime NOT NULL,
  `period_end` datetime NOT NULL,
  `calculation_method` varchar(1000) DEFAULT NULL,
  `metric_status` enum('ACTIVE','INACTIVE','ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
  `generated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`dashboard_metric_id`),
  UNIQUE KEY `uq_security_metric_reference` (`metric_reference`),
  KEY `idx_security_metric_name` (`metric_name`),
  KEY `idx_security_metric_category` (`metric_category`),
  KEY `idx_security_metric_period` (`period_start`,`period_end`),
  KEY `idx_security_metric_generated` (`generated_at`),
  KEY `idx_security_metric_status` (`metric_status`),
  CONSTRAINT `chk_security_metric_period` CHECK ((`period_end` > `period_start`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_finding_logs`
--

DROP TABLE IF EXISTS `security_compliance_finding_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_finding_logs` (
  `finding_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `compliance_finding_id` bigint unsigned NOT NULL,
  `activity_type` enum('FINDING_CREATED','STATUS_CHANGED','ASSIGNED','REASSIGNED','REMEDIATION_STARTED','REMEDIATION_UPDATED','REMEDIATION_COMPLETED','VERIFICATION_STARTED','VERIFICATION_COMPLETED','RISK_ACCEPTED','FINDING_CLOSED','OTHER') NOT NULL,
  `previous_status` enum('OPEN','UNDER_REVIEW','IN_PROGRESS','RESOLVED','ACCEPTED_RISK','CLOSED') DEFAULT NULL,
  `new_status` enum('OPEN','UNDER_REVIEW','IN_PROGRESS','RESOLVED','ACCEPTED_RISK','CLOSED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`finding_log_id`),
  KEY `idx_finding_log_finding` (`compliance_finding_id`),
  KEY `idx_finding_log_activity` (`activity_type`),
  KEY `idx_finding_log_performer` (`performed_by`),
  KEY `idx_finding_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_finding_log_finding` FOREIGN KEY (`compliance_finding_id`) REFERENCES `security_compliance_findings` (`compliance_finding_id`),
  CONSTRAINT `fk_finding_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_findings`
--

DROP TABLE IF EXISTS `security_compliance_findings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_findings` (
  `compliance_finding_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `finding_reference` varchar(100) NOT NULL,
  `compliance_report_id` bigint unsigned NOT NULL,
  `finding_title` varchar(255) NOT NULL,
  `finding_description` text NOT NULL,
  `finding_category` enum('SECURITY','DATA_PRIVACY','ACCESS_CONTROL','DATA_PROTECTION','REGULATORY','OPERATIONAL','OTHER') NOT NULL,
  `severity` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `finding_status` enum('OPEN','UNDER_REVIEW','IN_PROGRESS','RESOLVED','ACCEPTED_RISK','CLOSED') NOT NULL DEFAULT 'OPEN',
  `affected_system` varchar(150) DEFAULT NULL,
  `identified_by` bigint DEFAULT NULL,
  `assigned_to` bigint DEFAULT NULL,
  `identified_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `target_resolution_date` date DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL,
  `resolution_description` text,
  `verification_notes` text,
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`compliance_finding_id`),
  UNIQUE KEY `uq_compliance_finding_reference` (`finding_reference`),
  KEY `idx_finding_report` (`compliance_report_id`),
  KEY `idx_finding_severity` (`severity`),
  KEY `idx_finding_status` (`finding_status`),
  KEY `idx_finding_category` (`finding_category`),
  KEY `idx_finding_assignee` (`assigned_to`),
  KEY `idx_finding_identified_at` (`identified_at`),
  KEY `fk_finding_identified_by` (`identified_by`),
  KEY `fk_finding_verified_by` (`verified_by`),
  CONSTRAINT `fk_finding_assigned_to` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_finding_identified_by` FOREIGN KEY (`identified_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_finding_report` FOREIGN KEY (`compliance_report_id`) REFERENCES `security_compliance_reports` (`compliance_report_id`),
  CONSTRAINT `fk_finding_verified_by` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_finding_resolution_date` CHECK (((`resolved_at` is null) or (`resolved_at` >= `identified_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_notification_logs`
--

DROP TABLE IF EXISTS `security_compliance_notification_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_notification_logs` (
  `notification_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `compliance_notification_id` bigint unsigned NOT NULL,
  `activity_type` enum('NOTIFICATION_CREATED','DELIVERY_ATTEMPTED','NOTIFICATION_SENT','NOTIFICATION_DELIVERED','DELIVERY_FAILED','DELIVERY_RETRIED','NOTIFICATION_READ','NOTIFICATION_CANCELLED','OTHER') NOT NULL,
  `delivery_channel` enum('EMAIL','SMS','IN_APP','PUSH','OTHER') NOT NULL,
  `delivery_status` enum('PENDING','SENT','DELIVERED','FAILED','READ') NOT NULL DEFAULT 'PENDING',
  `provider_reference` varchar(255) DEFAULT NULL,
  `attempt_number` int unsigned NOT NULL DEFAULT '1',
  `activity_description` text,
  `error_details` varchar(1000) DEFAULT NULL,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_log_id`),
  KEY `idx_compliance_notification_log` (`compliance_notification_id`),
  KEY `idx_compliance_notification_log_activity` (`activity_type`),
  KEY `idx_compliance_notification_log_status` (`delivery_status`),
  KEY `idx_compliance_notification_log_timestamp` (`activity_timestamp`),
  KEY `idx_compliance_notification_log_performer` (`performed_by`),
  CONSTRAINT `fk_compliance_notification_log_notification` FOREIGN KEY (`compliance_notification_id`) REFERENCES `security_compliance_notifications` (`compliance_notification_id`),
  CONSTRAINT `fk_compliance_notification_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_compliance_notification_attempt` CHECK ((`attempt_number` >= 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_notifications`
--

DROP TABLE IF EXISTS `security_compliance_notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_notifications` (
  `compliance_notification_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `notification_reference` varchar(100) NOT NULL,
  `recipient_user_id` bigint NOT NULL,
  `security_incident_id` bigint unsigned DEFAULT NULL,
  `notification_type` enum('SECURITY_ALERT','COMPLIANCE_ALERT','VULNERABILITY_ALERT','DATA_BREACH_ALERT','POLICY_VIOLATION','AUDIT_ALERT','BACKUP_FAILURE','DISASTER_RECOVERY_ALERT','APPROVAL_REQUIRED','OTHER') NOT NULL,
  `priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `notification_title` varchar(255) NOT NULL,
  `notification_message` text NOT NULL,
  `delivery_channel` enum('EMAIL','SMS','IN_APP','PUSH','OTHER') NOT NULL DEFAULT 'IN_APP',
  `delivery_status` enum('PENDING','SENT','DELIVERED','FAILED','READ') NOT NULL DEFAULT 'PENDING',
  `sent_at` datetime DEFAULT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `read_at` datetime DEFAULT NULL,
  `failure_reason` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`compliance_notification_id`),
  UNIQUE KEY `uq_compliance_notification_reference` (`notification_reference`),
  KEY `idx_compliance_notification_recipient` (`recipient_user_id`),
  KEY `idx_compliance_notification_incident` (`security_incident_id`),
  KEY `idx_compliance_notification_type` (`notification_type`),
  KEY `idx_compliance_notification_priority` (`priority`),
  KEY `idx_compliance_notification_status` (`delivery_status`),
  KEY `idx_compliance_notification_created` (`created_at`),
  CONSTRAINT `fk_compliance_notification_incident` FOREIGN KEY (`security_incident_id`) REFERENCES `security_incidents` (`security_incident_id`),
  CONSTRAINT `fk_compliance_notification_recipient` FOREIGN KEY (`recipient_user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_policy_review_logs`
--

DROP TABLE IF EXISTS `security_compliance_policy_review_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_policy_review_logs` (
  `policy_review_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `policy_review_id` bigint unsigned NOT NULL,
  `activity_type` enum('REVIEW_CREATED','REVIEW_SCHEDULED','REVIEW_STARTED','FINDINGS_RECORDED','CHANGES_RECOMMENDED','REVIEW_SUBMITTED','REVIEW_APPROVED','REVIEW_REJECTED','REVIEW_COMPLETED','REVIEW_CANCELLED','OTHER') NOT NULL,
  `previous_status` enum('SCHEDULED','IN_PROGRESS','UNDER_REVIEW','APPROVED','REJECTED','COMPLETED','CANCELLED') DEFAULT NULL,
  `new_status` enum('SCHEDULED','IN_PROGRESS','UNDER_REVIEW','APPROVED','REJECTED','COMPLETED','CANCELLED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`policy_review_log_id`),
  KEY `idx_policy_review_log_review` (`policy_review_id`),
  KEY `idx_policy_review_log_activity` (`activity_type`),
  KEY `idx_policy_review_log_performer` (`performed_by`),
  KEY `idx_policy_review_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_policy_review_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_policy_review_log_review` FOREIGN KEY (`policy_review_id`) REFERENCES `security_compliance_policy_reviews` (`policy_review_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_policy_reviews`
--

DROP TABLE IF EXISTS `security_compliance_policy_reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_policy_reviews` (
  `policy_review_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `review_reference` varchar(100) NOT NULL,
  `security_policy_id` bigint unsigned NOT NULL,
  `review_title` varchar(255) NOT NULL,
  `review_type` enum('PERIODIC_REVIEW','REGULATORY_UPDATE','SECURITY_INCIDENT_REVIEW','POLICY_CHANGE','AUDIT_RECOMMENDATION','OTHER') NOT NULL,
  `review_description` text,
  `review_status` enum('SCHEDULED','IN_PROGRESS','UNDER_REVIEW','APPROVED','REJECTED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
  `review_findings` text,
  `recommended_changes` text,
  `policy_version_before` varchar(50) DEFAULT NULL,
  `proposed_policy_version` varchar(50) DEFAULT NULL,
  `initiated_by` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `scheduled_date` date DEFAULT NULL,
  `started_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `next_review_date` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`policy_review_id`),
  UNIQUE KEY `uq_policy_review_reference` (`review_reference`),
  KEY `idx_policy_review_policy` (`security_policy_id`),
  KEY `idx_policy_review_type` (`review_type`),
  KEY `idx_policy_review_status` (`review_status`),
  KEY `idx_policy_review_date` (`scheduled_date`),
  KEY `idx_policy_review_initiator` (`initiated_by`),
  KEY `fk_policy_review_reviewer` (`reviewed_by`),
  KEY `fk_policy_review_approver` (`approved_by`),
  CONSTRAINT `fk_policy_review_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_policy_review_initiator` FOREIGN KEY (`initiated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_policy_review_policy` FOREIGN KEY (`security_policy_id`) REFERENCES `security_policies` (`security_policy_id`),
  CONSTRAINT `fk_policy_review_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_policy_review_dates` CHECK (((`completed_at` is null) or (`started_at` is null) or (`completed_at` >= `started_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_reports`
--

DROP TABLE IF EXISTS `security_compliance_reports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_reports` (
  `compliance_report_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `report_reference` varchar(100) NOT NULL,
  `report_title` varchar(255) NOT NULL,
  `report_type` enum('SECURITY_AUDIT','PRIVACY_AUDIT','COMPLIANCE_REVIEW','RISK_ASSESSMENT','INTERNAL_AUDIT','EXTERNAL_AUDIT','OTHER') NOT NULL,
  `compliance_framework_id` bigint unsigned DEFAULT NULL,
  `reporting_period_start` date DEFAULT NULL,
  `reporting_period_end` date DEFAULT NULL,
  `report_status` enum('DRAFT','IN_PROGRESS','UNDER_REVIEW','APPROVED','REJECTED','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `overall_result` enum('COMPLIANT','PARTIALLY_COMPLIANT','NON_COMPLIANT','NEEDS_IMPROVEMENT','NOT_ASSESSED') NOT NULL DEFAULT 'NOT_ASSESSED',
  `findings_count` int unsigned NOT NULL DEFAULT '0',
  `critical_findings_count` int unsigned NOT NULL DEFAULT '0',
  `report_storage_reference` varchar(1000) DEFAULT NULL,
  `prepared_by` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `prepared_at` datetime DEFAULT NULL,
  `reviewed_at` datetime DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `report_summary` text,
  `internal_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`compliance_report_id`),
  UNIQUE KEY `uq_compliance_report_reference` (`report_reference`),
  KEY `idx_compliance_report_type` (`report_type`),
  KEY `idx_compliance_report_status` (`report_status`),
  KEY `idx_compliance_report_result` (`overall_result`),
  KEY `idx_compliance_report_framework` (`compliance_framework_id`),
  KEY `idx_compliance_report_period` (`reporting_period_start`,`reporting_period_end`),
  KEY `idx_compliance_report_preparer` (`prepared_by`),
  KEY `fk_compliance_report_reviewer` (`reviewed_by`),
  KEY `fk_compliance_report_approver` (`approved_by`),
  CONSTRAINT `fk_compliance_report_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_compliance_report_framework` FOREIGN KEY (`compliance_framework_id`) REFERENCES `compliance_frameworks` (`compliance_framework_id`),
  CONSTRAINT `fk_compliance_report_preparer` FOREIGN KEY (`prepared_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_compliance_report_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_compliance_report_period` CHECK (((`reporting_period_start` is null) or (`reporting_period_end` is null) or (`reporting_period_end` >= `reporting_period_start`))),
  CONSTRAINT `chk_critical_findings_count` CHECK ((`critical_findings_count` <= `findings_count`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_settings`
--

DROP TABLE IF EXISTS `security_compliance_settings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_settings` (
  `setting_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `setting_key` varchar(150) NOT NULL,
  `setting_name` varchar(255) NOT NULL,
  `setting_category` enum('AUTHENTICATION','PASSWORD_POLICY','SESSION_SECURITY','ACCESS_CONTROL','DATA_PROTECTION','AUDIT','INCIDENT_MANAGEMENT','BACKUP','COMPLIANCE','NOTIFICATIONS','OTHER') NOT NULL,
  `setting_value` json NOT NULL,
  `setting_description` varchar(1000) DEFAULT NULL,
  `is_enabled` tinyint(1) NOT NULL DEFAULT '1',
  `is_system_managed` tinyint(1) NOT NULL DEFAULT '0',
  `updated_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `effective_from` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`setting_id`),
  UNIQUE KEY `uq_security_setting_key` (`setting_key`),
  KEY `idx_security_setting_category` (`setting_category`),
  KEY `idx_security_setting_enabled` (`is_enabled`),
  KEY `idx_security_setting_updated_by` (`updated_by`),
  KEY `fk_security_setting_approved_by` (`approved_by`),
  CONSTRAINT `fk_security_setting_approved_by` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_security_setting_updated_by` FOREIGN KEY (`updated_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_settings_logs`
--

DROP TABLE IF EXISTS `security_compliance_settings_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_settings_logs` (
  `setting_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `setting_id` bigint unsigned NOT NULL,
  `activity_type` enum('SETTING_CREATED','SETTING_UPDATED','SETTING_ENABLED','SETTING_DISABLED','SETTING_APPROVED','SETTING_REJECTED','SETTING_DELETED','OTHER') NOT NULL,
  `previous_value` json DEFAULT NULL,
  `new_value` json DEFAULT NULL,
  `previous_enabled_status` tinyint(1) DEFAULT NULL,
  `new_enabled_status` tinyint(1) DEFAULT NULL,
  `change_reason` varchar(1000) DEFAULT NULL,
  `performed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`setting_log_id`),
  KEY `idx_setting_log_setting` (`setting_id`),
  KEY `idx_setting_log_activity` (`activity_type`),
  KEY `idx_setting_log_performer` (`performed_by`),
  KEY `idx_setting_log_approver` (`approved_by`),
  KEY `idx_setting_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_setting_log_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_setting_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_setting_log_setting` FOREIGN KEY (`setting_id`) REFERENCES `security_compliance_settings` (`setting_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessment_answers`
--

DROP TABLE IF EXISTS `security_compliance_training_assessment_answers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessment_answers` (
  `answer_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `question_id` bigint unsigned NOT NULL,
  `correct_answer` json NOT NULL,
  `accepted_answers` json DEFAULT NULL,
  `evaluation_method` enum('EXACT_MATCH','CASE_INSENSITIVE','MULTIPLE_SELECT','MANUAL_REVIEW','CUSTOM_RULE') NOT NULL DEFAULT 'EXACT_MATCH',
  `answer_explanation` text,
  `partial_marking_allowed` tinyint(1) NOT NULL DEFAULT '0',
  `answer_status` enum('DRAFT','ACTIVE','INACTIVE') NOT NULL DEFAULT 'DRAFT',
  `created_by` bigint DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`answer_id`),
  UNIQUE KEY `uq_question_answer` (`question_id`),
  KEY `idx_assessment_answer_status` (`answer_status`),
  KEY `idx_assessment_answer_creator` (`created_by`),
  KEY `fk_assessment_answer_updater` (`updated_by`),
  CONSTRAINT `fk_assessment_answer_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_assessment_answer_question` FOREIGN KEY (`question_id`) REFERENCES `security_compliance_training_assessment_questions` (`question_id`),
  CONSTRAINT `fk_assessment_answer_updater` FOREIGN KEY (`updated_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessment_attempt_logs`
--

DROP TABLE IF EXISTS `security_compliance_training_assessment_attempt_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessment_attempt_logs` (
  `attempt_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `attempt_id` bigint unsigned NOT NULL,
  `activity_type` enum('ATTEMPT_STARTED','ANSWER_SUBMITTED','ATTEMPT_SUBMITTED','ATTEMPT_EVALUATED','ATTEMPT_ABANDONED','ATTEMPT_INVALIDATED','RESULT_UPDATED','OTHER') NOT NULL,
  `previous_status` enum('STARTED','SUBMITTED','EVALUATED','ABANDONED','INVALIDATED') DEFAULT NULL,
  `new_status` enum('STARTED','SUBMITTED','EVALUATED','ABANDONED','INVALIDATED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`attempt_log_id`),
  KEY `idx_attempt_log_attempt` (`attempt_id`),
  KEY `idx_attempt_log_activity` (`activity_type`),
  KEY `idx_attempt_log_performer` (`performed_by`),
  KEY `idx_attempt_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_attempt_log_attempt` FOREIGN KEY (`attempt_id`) REFERENCES `security_compliance_training_assessment_attempts` (`attempt_id`),
  CONSTRAINT `fk_attempt_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessment_attempts`
--

DROP TABLE IF EXISTS `security_compliance_training_assessment_attempts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessment_attempts` (
  `attempt_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_id` bigint unsigned NOT NULL,
  `question_user_id` bigint NOT NULL,
  `enrollment_id` bigint unsigned DEFAULT NULL,
  `attempt_number` int unsigned NOT NULL,
  `attempt_status` enum('STARTED','SUBMITTED','EVALUATED','ABANDONED','INVALIDATED') NOT NULL DEFAULT 'STARTED',
  `obtained_marks` decimal(8,2) DEFAULT NULL,
  `total_marks` decimal(8,2) NOT NULL,
  `percentage_score` decimal(5,2) DEFAULT NULL,
  `result_status` enum('PENDING','PASSED','FAILED') NOT NULL DEFAULT 'PENDING',
  `started_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `submitted_at` datetime DEFAULT NULL,
  `evaluated_at` datetime DEFAULT NULL,
  `evaluated_by` bigint DEFAULT NULL,
  `evaluation_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`attempt_id`),
  UNIQUE KEY `uq_assessment_user_attempt` (`assessment_id`,`question_user_id`,`attempt_number`),
  KEY `idx_attempt_assessment` (`assessment_id`),
  KEY `idx_attempt_user` (`question_user_id`),
  KEY `idx_attempt_enrollment` (`enrollment_id`),
  KEY `idx_attempt_status` (`attempt_status`),
  KEY `idx_attempt_result` (`result_status`),
  KEY `fk_attempt_evaluator` (`evaluated_by`),
  CONSTRAINT `fk_attempt_assessment` FOREIGN KEY (`assessment_id`) REFERENCES `security_compliance_training_assessments` (`assessment_id`),
  CONSTRAINT `fk_attempt_enrollment` FOREIGN KEY (`enrollment_id`) REFERENCES `security_compliance_training_program_enrollments` (`enrollment_id`),
  CONSTRAINT `fk_attempt_evaluator` FOREIGN KEY (`evaluated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_attempt_user` FOREIGN KEY (`question_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_attempt_dates` CHECK (((`submitted_at` is null) or (`submitted_at` >= `started_at`))),
  CONSTRAINT `chk_attempt_marks` CHECK (((`total_marks` > 0) and ((`obtained_marks` is null) or ((`obtained_marks` >= 0) and (`obtained_marks` <= `total_marks`))))),
  CONSTRAINT `chk_attempt_number` CHECK ((`attempt_number` > 0)),
  CONSTRAINT `chk_attempt_percentage` CHECK (((`percentage_score` is null) or ((`percentage_score` >= 0) and (`percentage_score` <= 100))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessment_feedback`
--

DROP TABLE IF EXISTS `security_compliance_training_assessment_feedback`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessment_feedback` (
  `assessment_feedback_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_id` bigint unsigned NOT NULL,
  `attempt_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `difficulty_rating` tinyint unsigned NOT NULL,
  `question_clarity_rating` tinyint unsigned DEFAULT NULL,
  `relevance_rating` tinyint unsigned DEFAULT NULL,
  `feedback_comments` text,
  `improvement_suggestions` text,
  `submitted_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`assessment_feedback_id`),
  UNIQUE KEY `uq_assessment_attempt_feedback` (`attempt_id`),
  KEY `idx_assessment_feedback_assessment` (`assessment_id`),
  KEY `idx_assessment_feedback_user` (`user_id`),
  KEY `idx_assessment_feedback_date` (`submitted_at`),
  CONSTRAINT `fk_assessment_feedback_assessment` FOREIGN KEY (`assessment_id`) REFERENCES `security_compliance_training_assessments` (`assessment_id`),
  CONSTRAINT `fk_assessment_feedback_attempt` FOREIGN KEY (`attempt_id`) REFERENCES `security_compliance_training_assessment_attempts` (`attempt_id`),
  CONSTRAINT `fk_assessment_feedback_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_assessment_clarity_rating` CHECK (((`question_clarity_rating` is null) or (`question_clarity_rating` between 1 and 5))),
  CONSTRAINT `chk_assessment_difficulty_rating` CHECK ((`difficulty_rating` between 1 and 5)),
  CONSTRAINT `chk_assessment_relevance_rating` CHECK (((`relevance_rating` is null) or (`relevance_rating` between 1 and 5)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessment_feedback_logs`
--

DROP TABLE IF EXISTS `security_compliance_training_assessment_feedback_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessment_feedback_logs` (
  `feedback_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_feedback_id` bigint unsigned NOT NULL,
  `activity_type` enum('FEEDBACK_SUBMITTED','FEEDBACK_REVIEWED','FEEDBACK_FLAGGED','FEEDBACK_APPROVED','FEEDBACK_HIDDEN','FEEDBACK_UPDATED','FEEDBACK_DELETED','OTHER') NOT NULL,
  `previous_action` varchar(100) DEFAULT NULL,
  `new_action` varchar(100) DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`feedback_log_id`),
  KEY `idx_assessment_feedback_log_feedback` (`assessment_feedback_id`),
  KEY `idx_assessment_feedback_log_activity` (`activity_type`),
  KEY `idx_assessment_feedback_log_performer` (`performed_by`),
  KEY `idx_assessment_feedback_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_assessment_feedback_log_feedback` FOREIGN KEY (`assessment_feedback_id`) REFERENCES `security_compliance_training_assessment_feedback` (`assessment_feedback_id`),
  CONSTRAINT `fk_assessment_feedback_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessment_question_categories`
--

DROP TABLE IF EXISTS `security_compliance_training_assessment_question_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessment_question_categories` (
  `question_category_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `category_code` varchar(100) NOT NULL,
  `category_name` varchar(255) NOT NULL,
  `category_description` text,
  `parent_category_id` bigint unsigned DEFAULT NULL,
  `category_status` enum('ACTIVE','INACTIVE','ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
  `display_order` int unsigned NOT NULL DEFAULT '0',
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`question_category_id`),
  UNIQUE KEY `uq_question_category_code` (`category_code`),
  KEY `idx_question_category_parent` (`parent_category_id`),
  KEY `idx_question_category_status` (`category_status`),
  KEY `idx_question_category_creator` (`created_by`),
  CONSTRAINT `fk_question_category_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_question_category_parent` FOREIGN KEY (`parent_category_id`) REFERENCES `security_compliance_training_assessment_question_categories` (`question_category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessment_questions`
--

DROP TABLE IF EXISTS `security_compliance_training_assessment_questions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessment_questions` (
  `question_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_id` bigint unsigned NOT NULL,
  `question_number` int unsigned NOT NULL,
  `question_text` text NOT NULL,
  `question_type` enum('MCQ','MULTIPLE_SELECT','TRUE_FALSE','SHORT_ANSWER','SCENARIO_BASED') NOT NULL DEFAULT 'MCQ',
  `question_options` json DEFAULT NULL,
  `question_marks` decimal(8,2) NOT NULL DEFAULT '1.00',
  `negative_marks` decimal(8,2) NOT NULL DEFAULT '0.00',
  `difficulty_level` enum('EASY','MEDIUM','HARD') NOT NULL DEFAULT 'MEDIUM',
  `question_explanation` text,
  `question_status` enum('DRAFT','PUBLISHED','INACTIVE') NOT NULL DEFAULT 'DRAFT',
  `display_order` int unsigned NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`question_id`),
  UNIQUE KEY `uq_assessment_question_number` (`assessment_id`,`question_number`),
  UNIQUE KEY `uq_assessment_question_order` (`assessment_id`,`display_order`),
  KEY `idx_assessment_question_type` (`question_type`),
  KEY `idx_assessment_question_status` (`question_status`),
  KEY `idx_assessment_question_difficulty` (`difficulty_level`),
  CONSTRAINT `fk_assessment_question` FOREIGN KEY (`assessment_id`) REFERENCES `security_compliance_training_assessments` (`assessment_id`),
  CONSTRAINT `chk_question_marks` CHECK ((`question_marks` > 0)),
  CONSTRAINT `chk_question_negative_marks` CHECK ((`negative_marks` >= 0)),
  CONSTRAINT `chk_question_number` CHECK ((`question_number` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessment_result_logs`
--

DROP TABLE IF EXISTS `security_compliance_training_assessment_result_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessment_result_logs` (
  `result_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_result_id` bigint unsigned NOT NULL,
  `activity_type` enum('RESULT_CREATED','RESULT_VERIFIED','RESULT_CORRECTED','RESULT_INVALIDATED','RESULT_REINSTATED','RESULT_REVIEWED','OTHER') NOT NULL,
  `previous_status` enum('PASSED','FAILED','UNDER_REVIEW','INVALIDATED') DEFAULT NULL,
  `new_status` enum('PASSED','FAILED','UNDER_REVIEW','INVALIDATED') DEFAULT NULL,
  `previous_marks` decimal(8,2) DEFAULT NULL,
  `new_marks` decimal(8,2) DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`result_log_id`),
  KEY `idx_result_log_result` (`assessment_result_id`),
  KEY `idx_result_log_activity` (`activity_type`),
  KEY `idx_result_log_performer` (`performed_by`),
  KEY `idx_result_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_result_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_result_log_result` FOREIGN KEY (`assessment_result_id`) REFERENCES `security_compliance_training_assessment_results` (`assessment_result_id`),
  CONSTRAINT `chk_result_log_new_marks` CHECK (((`new_marks` is null) or (`new_marks` >= 0))),
  CONSTRAINT `chk_result_log_previous_marks` CHECK (((`previous_marks` is null) or (`previous_marks` >= 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessment_results`
--

DROP TABLE IF EXISTS `security_compliance_training_assessment_results`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessment_results` (
  `assessment_result_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `attempt_id` bigint unsigned NOT NULL,
  `assessment_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `total_marks` decimal(8,2) NOT NULL,
  `obtained_marks` decimal(8,2) NOT NULL,
  `percentage_score` decimal(5,2) NOT NULL,
  `result_status` enum('PASSED','FAILED','UNDER_REVIEW','INVALIDATED') NOT NULL,
  `passing_marks` decimal(8,2) NOT NULL,
  `evaluated_by` bigint DEFAULT NULL,
  `evaluated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `result_remarks` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`assessment_result_id`),
  UNIQUE KEY `uq_assessment_attempt_result` (`attempt_id`),
  KEY `idx_assessment_result_assessment` (`assessment_id`),
  KEY `idx_assessment_result_user` (`user_id`),
  KEY `idx_assessment_result_status` (`result_status`),
  KEY `idx_assessment_result_date` (`evaluated_at`),
  KEY `fk_assessment_result_evaluator` (`evaluated_by`),
  CONSTRAINT `fk_assessment_result_assessment` FOREIGN KEY (`assessment_id`) REFERENCES `security_compliance_training_assessments` (`assessment_id`),
  CONSTRAINT `fk_assessment_result_attempt` FOREIGN KEY (`attempt_id`) REFERENCES `security_compliance_training_assessment_attempts` (`attempt_id`),
  CONSTRAINT `fk_assessment_result_evaluator` FOREIGN KEY (`evaluated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_assessment_result_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_assessment_result_marks` CHECK (((`total_marks` > 0) and (`passing_marks` >= 0) and (`passing_marks` <= `total_marks`) and (`obtained_marks` >= 0) and (`obtained_marks` <= `total_marks`))),
  CONSTRAINT `chk_assessment_result_percentage` CHECK (((`percentage_score` >= 0) and (`percentage_score` <= 100)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessment_submissions`
--

DROP TABLE IF EXISTS `security_compliance_training_assessment_submissions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessment_submissions` (
  `submission_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `attempt_id` bigint unsigned NOT NULL,
  `question_id` bigint unsigned NOT NULL,
  `submitted_answer` json NOT NULL,
  `awarded_marks` decimal(8,2) DEFAULT NULL,
  `is_correct` tinyint(1) DEFAULT NULL,
  `evaluation_status` enum('PENDING','AUTO_EVALUATED','MANUALLY_EVALUATED','REQUIRES_REVIEW') NOT NULL DEFAULT 'PENDING',
  `evaluated_by` bigint DEFAULT NULL,
  `evaluation_feedback` text,
  `submitted_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `evaluated_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`submission_id`),
  UNIQUE KEY `uq_attempt_question` (`attempt_id`,`question_id`),
  KEY `idx_submission_question` (`question_id`),
  KEY `idx_submission_evaluation` (`evaluation_status`),
  KEY `idx_submission_evaluator` (`evaluated_by`),
  CONSTRAINT `fk_submission_attempt` FOREIGN KEY (`attempt_id`) REFERENCES `security_compliance_training_assessment_attempts` (`attempt_id`),
  CONSTRAINT `fk_submission_evaluator` FOREIGN KEY (`evaluated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_submission_question` FOREIGN KEY (`question_id`) REFERENCES `security_compliance_training_assessment_questions` (`question_id`),
  CONSTRAINT `chk_submission_awarded_marks` CHECK (((`awarded_marks` is null) or (`awarded_marks` >= 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_assessments`
--

DROP TABLE IF EXISTS `security_compliance_training_assessments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_assessments` (
  `assessment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_reference` varchar(100) NOT NULL,
  `training_program_id` bigint unsigned NOT NULL,
  `assessment_title` varchar(255) NOT NULL,
  `assessment_description` text,
  `assessment_type` enum('QUIZ','KNOWLEDGE_TEST','PRACTICAL_TEST','FINAL_ASSESSMENT','OTHER') NOT NULL DEFAULT 'QUIZ',
  `total_questions` int unsigned NOT NULL DEFAULT '0',
  `total_marks` decimal(8,2) NOT NULL,
  `passing_marks` decimal(8,2) NOT NULL,
  `duration_minutes` int unsigned DEFAULT NULL,
  `maximum_attempts` int unsigned NOT NULL DEFAULT '3',
  `assessment_status` enum('DRAFT','PUBLISHED','ACTIVE','INACTIVE','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `available_from` datetime DEFAULT NULL,
  `available_until` datetime DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`assessment_id`),
  UNIQUE KEY `uq_assessment_reference` (`assessment_reference`),
  KEY `idx_assessment_program` (`training_program_id`),
  KEY `idx_assessment_status` (`assessment_status`),
  KEY `idx_assessment_creator` (`created_by`),
  KEY `fk_assessment_approver` (`approved_by`),
  CONSTRAINT `fk_assessment_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_assessment_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_assessment_training_program` FOREIGN KEY (`training_program_id`) REFERENCES `security_compliance_training_programs` (`training_program_id`),
  CONSTRAINT `chk_assessment_attempts` CHECK ((`maximum_attempts` > 0)),
  CONSTRAINT `chk_assessment_availability` CHECK (((`available_from` is null) or (`available_until` is null) or (`available_until` >= `available_from`))),
  CONSTRAINT `chk_assessment_marks` CHECK (((`total_marks` > 0) and (`passing_marks` >= 0) and (`passing_marks` <= `total_marks`))),
  CONSTRAINT `chk_assessment_questions` CHECK ((`total_questions` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_certificate_logs`
--

DROP TABLE IF EXISTS `security_compliance_training_certificate_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_certificate_logs` (
  `certificate_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `certificate_id` bigint unsigned NOT NULL,
  `activity_type` enum('CERTIFICATE_ISSUED','CERTIFICATE_VERIFIED','CERTIFICATE_REJECTED','CERTIFICATE_RENEWED','CERTIFICATE_EXPIRED','CERTIFICATE_REVOKED','CERTIFICATE_UPDATED','OTHER') NOT NULL,
  `previous_status` enum('PENDING','VERIFIED','REJECTED','EXPIRED') DEFAULT NULL,
  `new_status` enum('PENDING','VERIFIED','REJECTED','EXPIRED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`certificate_log_id`),
  KEY `idx_certificate_log_certificate` (`certificate_id`),
  KEY `idx_certificate_log_activity` (`activity_type`),
  KEY `idx_certificate_log_performer` (`performed_by`),
  KEY `idx_certificate_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_certificate_log_certificate` FOREIGN KEY (`certificate_id`) REFERENCES `security_compliance_training_certificates` (`certificate_id`),
  CONSTRAINT `fk_certificate_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_certificates`
--

DROP TABLE IF EXISTS `security_compliance_training_certificates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_certificates` (
  `certificate_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `certificate_reference` varchar(150) NOT NULL,
  `training_record_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `certificate_title` varchar(255) NOT NULL,
  `issuing_organization` varchar(255) DEFAULT NULL,
  `issue_date` date NOT NULL,
  `expiry_date` date DEFAULT NULL,
  `certificate_file_reference` varchar(1000) DEFAULT NULL,
  `verification_status` enum('PENDING','VERIFIED','REJECTED','EXPIRED') NOT NULL DEFAULT 'PENDING',
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `verification_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`certificate_id`),
  UNIQUE KEY `uq_certificate_reference` (`certificate_reference`),
  KEY `idx_certificate_training_record` (`training_record_id`),
  KEY `idx_certificate_user` (`user_id`),
  KEY `idx_certificate_expiry` (`expiry_date`),
  KEY `idx_certificate_status` (`verification_status`),
  KEY `fk_certificate_verifier` (`verified_by`),
  CONSTRAINT `fk_certificate_training_record` FOREIGN KEY (`training_record_id`) REFERENCES `security_compliance_training_records` (`training_record_id`),
  CONSTRAINT `fk_certificate_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_certificate_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_certificate_dates` CHECK (((`expiry_date` is null) or (`expiry_date` >= `issue_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_feedback`
--

DROP TABLE IF EXISTS `security_compliance_training_feedback`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_feedback` (
  `feedback_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `training_program_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `enrollment_id` bigint unsigned DEFAULT NULL,
  `overall_rating` tinyint unsigned NOT NULL,
  `content_quality_rating` tinyint unsigned DEFAULT NULL,
  `trainer_rating` tinyint unsigned DEFAULT NULL,
  `practical_relevance_rating` tinyint unsigned DEFAULT NULL,
  `feedback_comments` text,
  `improvement_suggestions` text,
  `would_recommend` tinyint(1) DEFAULT NULL,
  `submitted_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`feedback_id`),
  UNIQUE KEY `uq_program_feedback_user` (`training_program_id`,`user_id`),
  KEY `idx_training_feedback_user` (`user_id`),
  KEY `idx_training_feedback_program` (`training_program_id`),
  KEY `idx_training_feedback_date` (`submitted_at`),
  KEY `fk_training_feedback_enrollment` (`enrollment_id`),
  CONSTRAINT `fk_training_feedback_enrollment` FOREIGN KEY (`enrollment_id`) REFERENCES `security_compliance_training_program_enrollments` (`enrollment_id`),
  CONSTRAINT `fk_training_feedback_program` FOREIGN KEY (`training_program_id`) REFERENCES `security_compliance_training_programs` (`training_program_id`),
  CONSTRAINT `fk_training_feedback_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_training_feedback_content` CHECK (((`content_quality_rating` is null) or (`content_quality_rating` between 1 and 5))),
  CONSTRAINT `chk_training_feedback_overall` CHECK ((`overall_rating` between 1 and 5)),
  CONSTRAINT `chk_training_feedback_relevance` CHECK (((`practical_relevance_rating` is null) or (`practical_relevance_rating` between 1 and 5))),
  CONSTRAINT `chk_training_feedback_trainer` CHECK (((`trainer_rating` is null) or (`trainer_rating` between 1 and 5)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_feedback_logs`
--

DROP TABLE IF EXISTS `security_compliance_training_feedback_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_feedback_logs` (
  `feedback_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `feedback_id` bigint unsigned NOT NULL,
  `activity_type` enum('FEEDBACK_SUBMITTED','FEEDBACK_REVIEWED','FEEDBACK_FLAGGED','FEEDBACK_APPROVED','FEEDBACK_HIDDEN','FEEDBACK_UPDATED','FEEDBACK_DELETED','OTHER') NOT NULL,
  `previous_action` varchar(100) DEFAULT NULL,
  `new_action` varchar(100) DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`feedback_log_id`),
  KEY `idx_feedback_log_feedback` (`feedback_id`),
  KEY `idx_feedback_log_activity` (`activity_type`),
  KEY `idx_feedback_log_performer` (`performed_by`),
  KEY `idx_feedback_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_feedback_log_feedback` FOREIGN KEY (`feedback_id`) REFERENCES `security_compliance_training_feedback` (`feedback_id`),
  CONSTRAINT `fk_feedback_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_logs`
--

DROP TABLE IF EXISTS `security_compliance_training_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_logs` (
  `training_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `training_record_id` bigint unsigned NOT NULL,
  `activity_type` enum('TRAINING_ASSIGNED','TRAINING_STARTED','PROGRESS_UPDATED','ASSESSMENT_ATTEMPTED','ASSESSMENT_PASSED','ASSESSMENT_FAILED','TRAINING_COMPLETED','CERTIFICATE_VERIFIED','TRAINING_EXPIRED','TRAINING_CANCELLED','OTHER') NOT NULL,
  `previous_status` enum('ASSIGNED','IN_PROGRESS','COMPLETED','FAILED','EXPIRED','CANCELLED') DEFAULT NULL,
  `new_status` enum('ASSIGNED','IN_PROGRESS','COMPLETED','FAILED','EXPIRED','CANCELLED') DEFAULT NULL,
  `assessment_score` decimal(5,2) DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`training_log_id`),
  KEY `idx_training_log_record` (`training_record_id`),
  KEY `idx_training_log_activity` (`activity_type`),
  KEY `idx_training_log_performer` (`performed_by`),
  KEY `idx_training_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_training_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_training_log_record` FOREIGN KEY (`training_record_id`) REFERENCES `security_compliance_training_records` (`training_record_id`),
  CONSTRAINT `chk_training_log_score` CHECK (((`assessment_score` is null) or ((`assessment_score` >= 0) and (`assessment_score` <= 100))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_program_enrollments`
--

DROP TABLE IF EXISTS `security_compliance_training_program_enrollments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_program_enrollments` (
  `enrollment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `training_program_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `training_record_id` bigint unsigned DEFAULT NULL,
  `enrollment_status` enum('ENROLLED','IN_PROGRESS','COMPLETED','FAILED','WITHDRAWN','CANCELLED') NOT NULL DEFAULT 'ENROLLED',
  `enrolled_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `started_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `enrollment_deadline` date DEFAULT NULL,
  `enrolled_by` bigint DEFAULT NULL,
  `enrollment_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`enrollment_id`),
  UNIQUE KEY `uq_program_user` (`training_program_id`,`user_id`),
  KEY `idx_enrollment_user` (`user_id`),
  KEY `idx_enrollment_status` (`enrollment_status`),
  KEY `idx_enrollment_deadline` (`enrollment_deadline`),
  KEY `idx_enrollment_record` (`training_record_id`),
  KEY `fk_enrollment_enrolled_by` (`enrolled_by`),
  CONSTRAINT `fk_enrollment_enrolled_by` FOREIGN KEY (`enrolled_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_enrollment_program` FOREIGN KEY (`training_program_id`) REFERENCES `security_compliance_training_programs` (`training_program_id`),
  CONSTRAINT `fk_enrollment_training_record` FOREIGN KEY (`training_record_id`) REFERENCES `security_compliance_training_records` (`training_record_id`),
  CONSTRAINT `fk_enrollment_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_enrollment_dates` CHECK (((`started_at` is null) or (`completed_at` is null) or (`completed_at` >= `started_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_program_logs`
--

DROP TABLE IF EXISTS `security_compliance_training_program_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_program_logs` (
  `program_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `training_program_id` bigint unsigned NOT NULL,
  `activity_type` enum('PROGRAM_CREATED','PROGRAM_UPDATED','PROGRAM_APPROVED','PROGRAM_ACTIVATED','PROGRAM_COMPLETED','PROGRAM_CANCELLED','PROGRAM_ARCHIVED','OTHER') NOT NULL,
  `previous_status` enum('DRAFT','SCHEDULED','ACTIVE','COMPLETED','CANCELLED','ARCHIVED') DEFAULT NULL,
  `new_status` enum('DRAFT','SCHEDULED','ACTIVE','COMPLETED','CANCELLED','ARCHIVED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`program_log_id`),
  KEY `idx_program_log_program` (`training_program_id`),
  KEY `idx_program_log_activity` (`activity_type`),
  KEY `idx_program_log_performer` (`performed_by`),
  KEY `idx_program_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_program_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_program_log_program` FOREIGN KEY (`training_program_id`) REFERENCES `security_compliance_training_programs` (`training_program_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_programs`
--

DROP TABLE IF EXISTS `security_compliance_training_programs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_programs` (
  `training_program_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `program_reference` varchar(100) NOT NULL,
  `program_name` varchar(255) NOT NULL,
  `program_description` text,
  `training_category` enum('CYBERSECURITY','DATA_PRIVACY','PASSWORD_SECURITY','PHISHING_AWARENESS','INCIDENT_RESPONSE','REGULATORY_COMPLIANCE','ACCESS_CONTROL','OTHER') NOT NULL,
  `target_audience` enum('ALL_EMPLOYEES','ADMINISTRATORS','DEVELOPERS','MANAGERS','CUSTOMER_SUPPORT','FINANCE_TEAM','OTHER') NOT NULL DEFAULT 'ALL_EMPLOYEES',
  `delivery_method` enum('ONLINE','CLASSROOM','WORKSHOP','SELF_PACED','HYBRID') NOT NULL DEFAULT 'ONLINE',
  `program_status` enum('DRAFT','SCHEDULED','ACTIVE','COMPLETED','CANCELLED','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `mandatory` tinyint(1) NOT NULL DEFAULT '1',
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `passing_score` decimal(5,2) DEFAULT NULL,
  `program_owner` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `program_material_reference` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`training_program_id`),
  UNIQUE KEY `uq_training_program_reference` (`program_reference`),
  KEY `idx_training_program_category` (`training_category`),
  KEY `idx_training_program_audience` (`target_audience`),
  KEY `idx_training_program_status` (`program_status`),
  KEY `idx_training_program_dates` (`start_date`,`end_date`),
  KEY `idx_training_program_owner` (`program_owner`),
  KEY `fk_training_program_approver` (`approved_by`),
  CONSTRAINT `fk_training_program_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_training_program_owner` FOREIGN KEY (`program_owner`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_training_program_dates` CHECK (((`start_date` is null) or (`end_date` is null) or (`end_date` >= `start_date`))),
  CONSTRAINT `chk_training_program_passing_score` CHECK (((`passing_score` is null) or ((`passing_score` >= 0) and (`passing_score` <= 100))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_compliance_training_records`
--

DROP TABLE IF EXISTS `security_compliance_training_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_compliance_training_records` (
  `training_record_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `training_reference` varchar(100) NOT NULL,
  `user_id` bigint NOT NULL,
  `training_title` varchar(255) NOT NULL,
  `training_category` enum('CYBERSECURITY','DATA_PRIVACY','PASSWORD_SECURITY','PHISHING_AWARENESS','INCIDENT_RESPONSE','REGULATORY_COMPLIANCE','ACCESS_CONTROL','OTHER') NOT NULL,
  `training_provider` varchar(255) DEFAULT NULL,
  `training_status` enum('ASSIGNED','IN_PROGRESS','COMPLETED','FAILED','EXPIRED','CANCELLED') NOT NULL DEFAULT 'ASSIGNED',
  `assessment_score` decimal(5,2) DEFAULT NULL,
  `passing_score` decimal(5,2) DEFAULT NULL,
  `assigned_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `started_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `expiry_date` date DEFAULT NULL,
  `certificate_reference` varchar(1000) DEFAULT NULL,
  `verified_by` bigint DEFAULT NULL,
  `verification_status` enum('PENDING','VERIFIED','REJECTED','NOT_REQUIRED') NOT NULL DEFAULT 'PENDING',
  `training_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`training_record_id`),
  UNIQUE KEY `uq_training_reference` (`training_reference`),
  KEY `idx_training_user` (`user_id`),
  KEY `idx_training_category` (`training_category`),
  KEY `idx_training_status` (`training_status`),
  KEY `idx_training_completion` (`completed_at`),
  KEY `idx_training_expiry` (`expiry_date`),
  KEY `fk_training_verifier` (`verified_by`),
  CONSTRAINT `fk_training_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_training_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_training_dates` CHECK (((`started_at` is null) or (`completed_at` is null) or (`completed_at` >= `started_at`))),
  CONSTRAINT `chk_training_score` CHECK ((((`assessment_score` is null) or ((`assessment_score` >= 0) and (`assessment_score` <= 100))) and ((`passing_score` is null) or ((`passing_score` >= 0) and (`passing_score` <= 100)))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_disaster_recovery_logs`
--

DROP TABLE IF EXISTS `security_disaster_recovery_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_disaster_recovery_logs` (
  `recovery_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `disaster_recovery_plan_id` bigint unsigned NOT NULL,
  `activity_type` enum('RECOVERY_TEST_SCHEDULED','RECOVERY_TEST_STARTED','RECOVERY_TEST_COMPLETED','RECOVERY_TEST_FAILED','DISASTER_DECLARED','RECOVERY_STARTED','SYSTEM_RESTORED','DATA_RESTORED','RECOVERY_COMPLETED','RECOVERY_FAILED','POST_RECOVERY_REVIEW','OTHER') NOT NULL,
  `activity_status` enum('PENDING','IN_PROGRESS','SUCCESS','FAILED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `actual_rto_minutes` int unsigned DEFAULT NULL,
  `actual_rpo_minutes` int unsigned DEFAULT NULL,
  `systems_recovered` text,
  `activity_description` text,
  `issues_encountered` text,
  `lessons_learned` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_started_at` datetime DEFAULT NULL,
  `activity_completed_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`recovery_log_id`),
  KEY `idx_recovery_log_plan` (`disaster_recovery_plan_id`),
  KEY `idx_recovery_log_activity` (`activity_type`),
  KEY `idx_recovery_log_status` (`activity_status`),
  KEY `idx_recovery_log_performer` (`performed_by`),
  KEY `idx_recovery_log_timestamp` (`activity_started_at`),
  CONSTRAINT `fk_recovery_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_recovery_log_plan` FOREIGN KEY (`disaster_recovery_plan_id`) REFERENCES `security_disaster_recovery_plans` (`disaster_recovery_plan_id`),
  CONSTRAINT `chk_recovery_log_dates` CHECK (((`activity_completed_at` is null) or (`activity_started_at` is null) or (`activity_completed_at` >= `activity_started_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_disaster_recovery_plans`
--

DROP TABLE IF EXISTS `security_disaster_recovery_plans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_disaster_recovery_plans` (
  `disaster_recovery_plan_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `plan_reference` varchar(100) NOT NULL,
  `plan_title` varchar(255) NOT NULL,
  `plan_description` text,
  `disaster_type` enum('CYBER_ATTACK','RANSOMWARE','DATABASE_FAILURE','CLOUD_OUTAGE','NETWORK_FAILURE','HARDWARE_FAILURE','NATURAL_DISASTER','DATA_LOSS','OTHER') NOT NULL,
  `affected_system` varchar(255) NOT NULL,
  `recovery_strategy` text NOT NULL,
  `recovery_priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'HIGH',
  `recovery_point_objective_minutes` int unsigned DEFAULT NULL,
  `recovery_time_objective_minutes` int unsigned DEFAULT NULL,
  `plan_status` enum('DRAFT','UNDER_REVIEW','APPROVED','ACTIVE','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `plan_owner` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `last_tested_at` datetime DEFAULT NULL,
  `next_test_date` date DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `plan_storage_reference` varchar(1000) DEFAULT NULL,
  `internal_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`disaster_recovery_plan_id`),
  UNIQUE KEY `uq_disaster_recovery_reference` (`plan_reference`),
  KEY `idx_recovery_plan_type` (`disaster_type`),
  KEY `idx_recovery_plan_priority` (`recovery_priority`),
  KEY `idx_recovery_plan_status` (`plan_status`),
  KEY `idx_recovery_plan_owner` (`plan_owner`),
  KEY `idx_recovery_plan_next_test` (`next_test_date`),
  KEY `fk_recovery_plan_reviewer` (`reviewed_by`),
  KEY `fk_recovery_plan_approver` (`approved_by`),
  CONSTRAINT `fk_recovery_plan_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_recovery_plan_owner` FOREIGN KEY (`plan_owner`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_recovery_plan_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_exception_request_logs`
--

DROP TABLE IF EXISTS `security_exception_request_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_exception_request_logs` (
  `exception_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `exception_request_id` bigint unsigned NOT NULL,
  `activity_type` enum('REQUEST_SUBMITTED','REQUEST_REVIEWED','REQUEST_APPROVED','REQUEST_REJECTED','EXCEPTION_ACTIVATED','EXCEPTION_RENEWED','EXCEPTION_REVOKED','EXCEPTION_EXPIRED','REQUEST_CANCELLED','OTHER') NOT NULL,
  `previous_status` enum('SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','ACTIVE','EXPIRED','REVOKED','CANCELLED') DEFAULT NULL,
  `new_status` enum('SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','ACTIVE','EXPIRED','REVOKED','CANCELLED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`exception_log_id`),
  KEY `idx_exception_log_request` (`exception_request_id`),
  KEY `idx_exception_log_activity` (`activity_type`),
  KEY `idx_exception_log_performer` (`performed_by`),
  KEY `idx_exception_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_exception_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_exception_log_request` FOREIGN KEY (`exception_request_id`) REFERENCES `security_exception_requests` (`exception_request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_exception_requests`
--

DROP TABLE IF EXISTS `security_exception_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_exception_requests` (
  `exception_request_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `exception_reference` varchar(100) NOT NULL,
  `security_policy_id` bigint unsigned NOT NULL,
  `requested_by` bigint NOT NULL,
  `exception_title` varchar(255) NOT NULL,
  `exception_description` text NOT NULL,
  `business_justification` text NOT NULL,
  `risk_assessment` text,
  `compensating_controls` text,
  `exception_status` enum('SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','ACTIVE','EXPIRED','REVOKED','CANCELLED') NOT NULL DEFAULT 'SUBMITTED',
  `risk_level` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `reviewed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `submitted_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` datetime DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `valid_from` datetime DEFAULT NULL,
  `valid_until` datetime DEFAULT NULL,
  `rejection_reason` varchar(1000) DEFAULT NULL,
  `revocation_reason` varchar(1000) DEFAULT NULL,
  `internal_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`exception_request_id`),
  UNIQUE KEY `uq_exception_reference` (`exception_reference`),
  KEY `idx_exception_policy` (`security_policy_id`),
  KEY `idx_exception_requester` (`requested_by`),
  KEY `idx_exception_status` (`exception_status`),
  KEY `idx_exception_risk` (`risk_level`),
  KEY `idx_exception_validity` (`valid_from`,`valid_until`),
  KEY `fk_exception_reviewer` (`reviewed_by`),
  KEY `fk_exception_approver` (`approved_by`),
  CONSTRAINT `fk_exception_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_exception_policy` FOREIGN KEY (`security_policy_id`) REFERENCES `security_policies` (`security_policy_id`),
  CONSTRAINT `fk_exception_requester` FOREIGN KEY (`requested_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_exception_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_exception_validity` CHECK (((`valid_from` is null) or (`valid_until` is null) or (`valid_until` > `valid_from`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_incident_logs`
--

DROP TABLE IF EXISTS `security_incident_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_incident_logs` (
  `incident_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `security_incident_id` bigint unsigned NOT NULL,
  `activity_type` enum('INCIDENT_CREATED','INVESTIGATION_STARTED','EVIDENCE_COLLECTED','THREAT_IDENTIFIED','THREAT_CONTAINED','STATUS_UPDATED','INCIDENT_RESOLVED','INCIDENT_CLOSED','OTHER') NOT NULL,
  `activity_description` text NOT NULL,
  `previous_status` varchar(50) DEFAULT NULL,
  `new_status` varchar(50) DEFAULT NULL,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `evidence_reference` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`incident_log_id`),
  KEY `idx_incident_log_incident` (`security_incident_id`),
  KEY `idx_incident_log_user` (`performed_by`),
  KEY `idx_incident_log_timestamp` (`activity_timestamp`),
  KEY `idx_incident_log_activity` (`activity_type`),
  CONSTRAINT `fk_incident_log_incident` FOREIGN KEY (`security_incident_id`) REFERENCES `security_incidents` (`security_incident_id`),
  CONSTRAINT `fk_incident_log_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_incident_response_logs`
--

DROP TABLE IF EXISTS `security_incident_response_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_incident_response_logs` (
  `response_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `response_plan_id` bigint unsigned NOT NULL,
  `security_incident_id` bigint unsigned DEFAULT NULL,
  `activity_type` enum('INCIDENT_DETECTED','INCIDENT_REPORTED','INVESTIGATION_STARTED','INCIDENT_CONFIRMED','CONTAINMENT_STARTED','CONTAINMENT_COMPLETED','EVIDENCE_COLLECTED','RECOVERY_STARTED','RECOVERY_COMPLETED','COMMUNICATION_SENT','INCIDENT_ESCALATED','POST_INCIDENT_REVIEW','RESPONSE_COMPLETED','OTHER') NOT NULL,
  `activity_status` enum('PENDING','IN_PROGRESS','SUCCESS','FAILED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `activity_description` text,
  `actions_taken` text,
  `evidence_reference` varchar(1000) DEFAULT NULL,
  `issues_encountered` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`response_log_id`),
  KEY `idx_response_log_plan` (`response_plan_id`),
  KEY `idx_response_log_incident` (`security_incident_id`),
  KEY `idx_response_log_activity` (`activity_type`),
  KEY `idx_response_log_status` (`activity_status`),
  KEY `idx_response_log_performer` (`performed_by`),
  KEY `idx_response_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_response_log_incident` FOREIGN KEY (`security_incident_id`) REFERENCES `security_incidents` (`security_incident_id`),
  CONSTRAINT `fk_response_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_response_log_plan` FOREIGN KEY (`response_plan_id`) REFERENCES `security_incident_response_plans` (`response_plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_incident_response_plans`
--

DROP TABLE IF EXISTS `security_incident_response_plans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_incident_response_plans` (
  `response_plan_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `plan_reference` varchar(100) NOT NULL,
  `plan_title` varchar(255) NOT NULL,
  `incident_type` enum('DATA_BREACH','RANSOMWARE','MALWARE','UNAUTHORIZED_ACCESS','PHISHING','DDOS_ATTACK','SYSTEM_COMPROMISE','SERVICE_DISRUPTION','OTHER') NOT NULL,
  `plan_description` text NOT NULL,
  `response_priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'HIGH',
  `response_procedure` text NOT NULL,
  `containment_procedure` text,
  `recovery_procedure` text,
  `communication_procedure` text,
  `escalation_procedure` text,
  `plan_status` enum('DRAFT','UNDER_REVIEW','APPROVED','ACTIVE','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `plan_owner` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `last_tested_at` datetime DEFAULT NULL,
  `next_review_date` date DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`response_plan_id`),
  UNIQUE KEY `uq_incident_response_reference` (`plan_reference`),
  KEY `idx_response_plan_type` (`incident_type`),
  KEY `idx_response_plan_priority` (`response_priority`),
  KEY `idx_response_plan_status` (`plan_status`),
  KEY `idx_response_plan_owner` (`plan_owner`),
  KEY `idx_response_plan_review_date` (`next_review_date`),
  KEY `fk_response_plan_reviewer` (`reviewed_by`),
  KEY `fk_response_plan_approver` (`approved_by`),
  CONSTRAINT `fk_response_plan_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_response_plan_owner` FOREIGN KEY (`plan_owner`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_response_plan_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_incidents`
--

DROP TABLE IF EXISTS `security_incidents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_incidents` (
  `security_incident_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `incident_reference` varchar(100) NOT NULL,
  `incident_title` varchar(200) NOT NULL,
  `incident_description` text,
  `incident_category` enum('UNAUTHORIZED_ACCESS','ACCOUNT_COMPROMISE','DATA_BREACH','MALWARE','API_ATTACK','SUSPICIOUS_ACTIVITY','SYSTEM_VULNERABILITY','OTHER') NOT NULL,
  `severity` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `incident_status` enum('OPEN','INVESTIGATING','CONTAINED','RESOLVED','CLOSED') NOT NULL DEFAULT 'OPEN',
  `affected_user_id` bigint DEFAULT NULL,
  `detected_at` datetime NOT NULL,
  `reported_by` bigint DEFAULT NULL,
  `assigned_to` bigint DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL,
  `resolution_summary` text,
  `evidence_storage_path` varchar(1000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`security_incident_id`),
  UNIQUE KEY `uq_security_incident_reference` (`incident_reference`),
  KEY `idx_security_incident_severity` (`severity`),
  KEY `idx_security_incident_status` (`incident_status`),
  KEY `idx_security_incident_category` (`incident_category`),
  KEY `idx_security_incident_detected` (`detected_at`),
  KEY `idx_security_incident_affected_user` (`affected_user_id`),
  KEY `idx_security_incident_assigned_to` (`assigned_to`),
  KEY `fk_security_incident_reporter` (`reported_by`),
  CONSTRAINT `fk_security_incident_affected_user` FOREIGN KEY (`affected_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_security_incident_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_security_incident_reporter` FOREIGN KEY (`reported_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_security_incident_resolution_date` CHECK (((`resolved_at` is null) or (`resolved_at` >= `detected_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_patch_logs`
--

DROP TABLE IF EXISTS `security_patch_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_patch_logs` (
  `patch_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `security_patch_id` bigint unsigned NOT NULL,
  `activity_type` enum('PATCH_CREATED','PATCH_APPROVED','PATCH_SCHEDULED','INSTALLATION_STARTED','INSTALLATION_COMPLETED','INSTALLATION_FAILED','VERIFICATION_STARTED','VERIFICATION_PASSED','VERIFICATION_FAILED','ROLLBACK_STARTED','ROLLBACK_COMPLETED','PATCH_CANCELLED','OTHER') NOT NULL,
  `previous_status` enum('IDENTIFIED','APPROVED','SCHEDULED','IN_PROGRESS','INSTALLED','VERIFIED','FAILED','ROLLED_BACK','CANCELLED') DEFAULT NULL,
  `new_status` enum('IDENTIFIED','APPROVED','SCHEDULED','IN_PROGRESS','INSTALLED','VERIFIED','FAILED','ROLLED_BACK','CANCELLED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`patch_log_id`),
  KEY `idx_patch_log_patch` (`security_patch_id`),
  KEY `idx_patch_log_activity` (`activity_type`),
  KEY `idx_patch_log_performer` (`performed_by`),
  KEY `idx_patch_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_patch_log_patch` FOREIGN KEY (`security_patch_id`) REFERENCES `security_patch_management` (`security_patch_id`),
  CONSTRAINT `fk_patch_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_patch_management`
--

DROP TABLE IF EXISTS `security_patch_management`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_patch_management` (
  `security_patch_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `patch_reference` varchar(100) NOT NULL,
  `patch_title` varchar(255) NOT NULL,
  `patch_description` text,
  `patch_type` enum('SECURITY_PATCH','SOFTWARE_UPDATE','DEPENDENCY_UPDATE','DATABASE_PATCH','OPERATING_SYSTEM_PATCH','INFRASTRUCTURE_PATCH','OTHER') NOT NULL,
  `affected_system` varchar(255) NOT NULL,
  `affected_component` varchar(255) DEFAULT NULL,
  `patch_version` varchar(100) DEFAULT NULL,
  `severity` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `patch_status` enum('IDENTIFIED','APPROVED','SCHEDULED','IN_PROGRESS','INSTALLED','VERIFIED','FAILED','ROLLED_BACK','CANCELLED') NOT NULL DEFAULT 'IDENTIFIED',
  `vulnerability_finding_id` bigint unsigned DEFAULT NULL,
  `assigned_to` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `scheduled_at` datetime DEFAULT NULL,
  `installed_at` datetime DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `rollback_required` tinyint(1) NOT NULL DEFAULT '0',
  `patch_notes` text,
  `verification_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`security_patch_id`),
  UNIQUE KEY `uq_security_patch_reference` (`patch_reference`),
  KEY `idx_security_patch_type` (`patch_type`),
  KEY `idx_security_patch_status` (`patch_status`),
  KEY `idx_security_patch_severity` (`severity`),
  KEY `idx_security_patch_system` (`affected_system`),
  KEY `idx_security_patch_finding` (`vulnerability_finding_id`),
  KEY `idx_security_patch_assignee` (`assigned_to`),
  KEY `idx_security_patch_schedule` (`scheduled_at`),
  KEY `fk_security_patch_approver` (`approved_by`),
  CONSTRAINT `fk_security_patch_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_security_patch_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_security_patch_finding` FOREIGN KEY (`vulnerability_finding_id`) REFERENCES `security_vulnerability_findings` (`vulnerability_finding_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_policies`
--

DROP TABLE IF EXISTS `security_policies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_policies` (
  `security_policy_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `policy_code` varchar(100) NOT NULL,
  `policy_name` varchar(200) NOT NULL,
  `policy_category` enum('AUTHENTICATION','AUTHORIZATION','PASSWORD','SESSION','DATA_PROTECTION','API_SECURITY','NETWORK_SECURITY','ACCESS_CONTROL','GENERAL') NOT NULL,
  `policy_description` text,
  `policy_configuration` json DEFAULT NULL,
  `enforcement_level` enum('MANDATORY','RECOMMENDED','OPTIONAL') NOT NULL DEFAULT 'MANDATORY',
  `policy_version` varchar(30) NOT NULL DEFAULT '1.0',
  `effective_from` date NOT NULL,
  `effective_until` date DEFAULT NULL,
  `policy_status` enum('DRAFT','ACTIVE','INACTIVE','RETIRED') NOT NULL DEFAULT 'DRAFT',
  `created_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`security_policy_id`),
  UNIQUE KEY `uq_security_policy_code` (`policy_code`),
  KEY `idx_security_policy_category` (`policy_category`),
  KEY `idx_security_policy_status` (`policy_status`),
  KEY `idx_security_policy_effective_date` (`effective_from`),
  KEY `fk_security_policy_creator` (`created_by`),
  KEY `fk_security_policy_approver` (`approved_by`),
  CONSTRAINT `fk_security_policy_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_security_policy_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_security_policy_dates` CHECK (((`effective_until` is null) or (`effective_until` >= `effective_from`)))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_policy_assignments`
--

DROP TABLE IF EXISTS `security_policy_assignments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_policy_assignments` (
  `policy_assignment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `security_policy_id` bigint unsigned NOT NULL,
  `assignment_type` enum('GLOBAL','ROLE','USER') NOT NULL,
  `role_id` bigint DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `assigned_by` bigint DEFAULT NULL,
  `assigned_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `assignment_status` enum('ACTIVE','INACTIVE','REVOKED') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`policy_assignment_id`),
  KEY `idx_policy_assignment_policy` (`security_policy_id`),
  KEY `idx_policy_assignment_role` (`role_id`),
  KEY `idx_policy_assignment_user` (`user_id`),
  KEY `idx_policy_assignment_status` (`assignment_status`),
  KEY `fk_policy_assignment_assigned_by` (`assigned_by`),
  CONSTRAINT `fk_policy_assignment_assigned_by` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_policy_assignment_policy` FOREIGN KEY (`security_policy_id`) REFERENCES `security_policies` (`security_policy_id`),
  CONSTRAINT `fk_policy_assignment_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`),
  CONSTRAINT `fk_policy_assignment_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_policy_assignment_target` CHECK ((((`assignment_type` = _utf8mb4'GLOBAL') and (`role_id` is null) and (`user_id` is null)) or ((`assignment_type` = _utf8mb4'ROLE') and (`role_id` is not null) and (`user_id` is null)) or ((`assignment_type` = _utf8mb4'USER') and (`user_id` is not null) and (`role_id` is null))))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_risk_assessments`
--

DROP TABLE IF EXISTS `security_risk_assessments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_risk_assessments` (
  `risk_assessment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_reference` varchar(100) NOT NULL,
  `assessment_title` varchar(255) NOT NULL,
  `assessment_scope` text,
  `assessment_type` enum('APPLICATION_SECURITY','DATA_PRIVACY','INFRASTRUCTURE','NETWORK_SECURITY','ACCESS_CONTROL','OPERATIONAL_RISK','THIRD_PARTY_RISK','OTHER') NOT NULL,
  `risk_description` text NOT NULL,
  `affected_system` varchar(150) DEFAULT NULL,
  `likelihood` enum('RARE','UNLIKELY','POSSIBLE','LIKELY','ALMOST_CERTAIN') NOT NULL,
  `impact` enum('INSIGNIFICANT','MINOR','MODERATE','MAJOR','SEVERE') NOT NULL,
  `risk_level` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL,
  `mitigation_strategy` text,
  `assessment_status` enum('DRAFT','IN_PROGRESS','UNDER_REVIEW','APPROVED','CLOSED') NOT NULL DEFAULT 'DRAFT',
  `assessed_by` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `assessment_date` date NOT NULL,
  `next_review_date` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`risk_assessment_id`),
  UNIQUE KEY `uq_risk_assessment_reference` (`assessment_reference`),
  KEY `idx_risk_assessment_type` (`assessment_type`),
  KEY `idx_risk_assessment_level` (`risk_level`),
  KEY `idx_risk_assessment_status` (`assessment_status`),
  KEY `idx_risk_assessment_date` (`assessment_date`),
  KEY `idx_risk_assessed_by` (`assessed_by`),
  KEY `fk_risk_reviewed_by` (`reviewed_by`),
  KEY `fk_risk_approved_by` (`approved_by`),
  CONSTRAINT `fk_risk_approved_by` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_risk_assessed_by` FOREIGN KEY (`assessed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_risk_reviewed_by` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_risk_review_date` CHECK (((`next_review_date` is null) or (`next_review_date` >= `assessment_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_risk_mitigation_logs`
--

DROP TABLE IF EXISTS `security_risk_mitigation_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_risk_mitigation_logs` (
  `mitigation_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `mitigation_plan_id` bigint unsigned NOT NULL,
  `activity_type` enum('PLAN_CREATED','PLAN_APPROVED','PLAN_REJECTED','PLAN_STARTED','PROGRESS_UPDATED','PLAN_ON_HOLD','PLAN_RESUMED','PLAN_COMPLETED','VERIFICATION_STARTED','VERIFICATION_PASSED','VERIFICATION_FAILED','PLAN_CANCELLED','OTHER') NOT NULL,
  `previous_status` enum('PROPOSED','APPROVED','IN_PROGRESS','ON_HOLD','COMPLETED','CANCELLED') DEFAULT NULL,
  `new_status` enum('PROPOSED','APPROVED','IN_PROGRESS','ON_HOLD','COMPLETED','CANCELLED') DEFAULT NULL,
  `progress_percentage` tinyint unsigned DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`mitigation_log_id`),
  KEY `idx_mitigation_log_plan` (`mitigation_plan_id`),
  KEY `idx_mitigation_log_activity` (`activity_type`),
  KEY `idx_mitigation_log_performer` (`performed_by`),
  KEY `idx_mitigation_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_mitigation_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_mitigation_log_plan` FOREIGN KEY (`mitigation_plan_id`) REFERENCES `security_risk_mitigation_plans` (`mitigation_plan_id`),
  CONSTRAINT `chk_mitigation_progress` CHECK (((`progress_percentage` is null) or (`progress_percentage` <= 100)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_risk_mitigation_plans`
--

DROP TABLE IF EXISTS `security_risk_mitigation_plans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_risk_mitigation_plans` (
  `mitigation_plan_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `mitigation_reference` varchar(100) NOT NULL,
  `risk_assessment_id` bigint unsigned NOT NULL,
  `plan_title` varchar(255) NOT NULL,
  `mitigation_description` text NOT NULL,
  `mitigation_strategy` enum('AVOID','REDUCE','TRANSFER','ACCEPT') NOT NULL DEFAULT 'REDUCE',
  `priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `plan_status` enum('PROPOSED','APPROVED','IN_PROGRESS','ON_HOLD','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PROPOSED',
  `assigned_to` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `target_completion_date` date DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `completion_notes` text,
  `verification_status` enum('PENDING','PASSED','FAILED','NOT_REQUIRED') NOT NULL DEFAULT 'PENDING',
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`mitigation_plan_id`),
  UNIQUE KEY `uq_mitigation_reference` (`mitigation_reference`),
  KEY `idx_mitigation_risk` (`risk_assessment_id`),
  KEY `idx_mitigation_status` (`plan_status`),
  KEY `idx_mitigation_priority` (`priority`),
  KEY `idx_mitigation_assignee` (`assigned_to`),
  KEY `idx_mitigation_target_date` (`target_completion_date`),
  KEY `fk_mitigation_approver` (`approved_by`),
  KEY `fk_mitigation_verifier` (`verified_by`),
  CONSTRAINT `fk_mitigation_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_mitigation_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_mitigation_risk` FOREIGN KEY (`risk_assessment_id`) REFERENCES `security_risk_assessments` (`risk_assessment_id`),
  CONSTRAINT `fk_mitigation_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_mitigation_dates` CHECK (((`start_date` is null) or (`target_completion_date` is null) or (`target_completion_date` >= `start_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_analytics`
--

DROP TABLE IF EXISTS `security_training_assessment_analytics`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_analytics` (
  `analytics_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_id` bigint unsigned NOT NULL,
  `reporting_period_start` date NOT NULL,
  `reporting_period_end` date NOT NULL,
  `total_assigned` int unsigned NOT NULL DEFAULT '0',
  `total_started` int unsigned NOT NULL DEFAULT '0',
  `total_submitted` int unsigned NOT NULL DEFAULT '0',
  `total_passed` int unsigned NOT NULL DEFAULT '0',
  `total_failed` int unsigned NOT NULL DEFAULT '0',
  `total_pending` int unsigned NOT NULL DEFAULT '0',
  `average_score` decimal(5,2) DEFAULT NULL,
  `pass_percentage` decimal(5,2) DEFAULT NULL,
  `completion_percentage` decimal(5,2) DEFAULT NULL,
  `generated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `generated_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`analytics_id`),
  UNIQUE KEY `uq_assessment_analytics_period` (`assessment_id`,`reporting_period_start`,`reporting_period_end`),
  KEY `idx_sta_generated_at` (`generated_at`),
  KEY `idx_sta_generated_by` (`generated_by`),
  CONSTRAINT `fk_sta_assessment` FOREIGN KEY (`assessment_id`) REFERENCES `security_compliance_training_assessments` (`assessment_id`),
  CONSTRAINT `fk_sta_generator` FOREIGN KEY (`generated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_sta_average_score` CHECK (((`average_score` is null) or (`average_score` between 0 and 100))),
  CONSTRAINT `chk_sta_completion_percentage` CHECK (((`completion_percentage` is null) or (`completion_percentage` between 0 and 100))),
  CONSTRAINT `chk_sta_pass_percentage` CHECK (((`pass_percentage` is null) or (`pass_percentage` between 0 and 100))),
  CONSTRAINT `chk_sta_reporting_period` CHECK ((`reporting_period_end` >= `reporting_period_start`)),
  CONSTRAINT `chk_sta_result_count` CHECK (((`total_passed` + `total_failed`) <= `total_submitted`)),
  CONSTRAINT `chk_sta_started_count` CHECK ((`total_started` <= `total_assigned`)),
  CONSTRAINT `chk_sta_submitted_count` CHECK ((`total_submitted` <= `total_started`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_analytics_logs`
--

DROP TABLE IF EXISTS `security_training_assessment_analytics_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_analytics_logs` (
  `analytics_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `analytics_id` bigint unsigned NOT NULL,
  `activity_type` enum('ANALYTICS_CREATED','ANALYTICS_GENERATED','ANALYTICS_REFRESHED','ANALYTICS_CORRECTED','ANALYTICS_REVIEWED','ANALYTICS_ARCHIVED','OTHER') NOT NULL,
  `previous_generated_at` datetime DEFAULT NULL,
  `new_generated_at` datetime DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`analytics_log_id`),
  KEY `idx_stal_analytics` (`analytics_id`),
  KEY `idx_stal_activity` (`activity_type`),
  KEY `idx_stal_performer` (`performed_by`),
  KEY `idx_stal_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_stal_analytics` FOREIGN KEY (`analytics_id`) REFERENCES `security_training_assessment_analytics` (`analytics_id`),
  CONSTRAINT `fk_stal_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_compliance_action_plans`
--

DROP TABLE IF EXISTS `security_training_assessment_compliance_action_plans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_compliance_action_plans` (
  `action_plan_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `plan_reference` varchar(100) NOT NULL,
  `plan_title` varchar(255) NOT NULL,
  `plan_description` text,
  `plan_category` enum('CYBERSECURITY','DATA_PRIVACY','EMPLOYEE_TRAINING','ACCESS_CONTROL','REGULATORY_COMPLIANCE','PROCESS_IMPROVEMENT','OTHER') NOT NULL,
  `plan_priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `plan_status` enum('DRAFT','PENDING_APPROVAL','APPROVED','IN_PROGRESS','UNDER_REVIEW','COMPLETED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `responsible_user_id` bigint DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `target_completion_date` date DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `approval_notes` text,
  `completion_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`action_plan_id`),
  UNIQUE KEY `uq_stacap_reference` (`plan_reference`),
  KEY `idx_stacap_category` (`plan_category`),
  KEY `idx_stacap_priority` (`plan_priority`),
  KEY `idx_stacap_status` (`plan_status`),
  KEY `idx_stacap_responsible` (`responsible_user_id`),
  KEY `idx_stacap_deadline` (`target_completion_date`),
  KEY `fk_stacap_creator` (`created_by`),
  KEY `fk_stacap_approver` (`approved_by`),
  CONSTRAINT `fk_stacap_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_stacap_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_stacap_responsible` FOREIGN KEY (`responsible_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_stacap_completion` CHECK (((`completed_at` is null) or (`plan_status` = _utf8mb4'COMPLETED'))),
  CONSTRAINT `chk_stacap_dates` CHECK (((`start_date` is null) or (`target_completion_date` is null) or (`target_completion_date` >= `start_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_compliance_finding_logs`
--

DROP TABLE IF EXISTS `security_training_assessment_compliance_finding_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_compliance_finding_logs` (
  `finding_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `finding_id` bigint unsigned NOT NULL,
  `activity_type` enum('FINDING_CREATED','FINDING_REVIEWED','FINDING_ASSIGNED','SEVERITY_CHANGED','STATUS_CHANGED','ACTION_STARTED','FINDING_RESOLVED','FINDING_CLOSED','OTHER') NOT NULL,
  `previous_status` enum('OPEN','UNDER_REVIEW','ACTION_REQUIRED','RESOLVED','ACCEPTED','CLOSED') DEFAULT NULL,
  `new_status` enum('OPEN','UNDER_REVIEW','ACTION_REQUIRED','RESOLVED','ACCEPTED','CLOSED') DEFAULT NULL,
  `previous_severity` enum('LOW','MEDIUM','HIGH','CRITICAL') DEFAULT NULL,
  `new_severity` enum('LOW','MEDIUM','HIGH','CRITICAL') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`finding_log_id`),
  KEY `idx_sacfl_finding` (`finding_id`),
  KEY `idx_sacfl_activity` (`activity_type`),
  KEY `idx_sacfl_performer` (`performed_by`),
  KEY `idx_sacfl_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_sacfl_finding` FOREIGN KEY (`finding_id`) REFERENCES `security_training_assessment_compliance_findings` (`finding_id`),
  CONSTRAINT `fk_sacfl_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_compliance_findings`
--

DROP TABLE IF EXISTS `security_training_assessment_compliance_findings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_compliance_findings` (
  `finding_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `finding_reference` varchar(100) NOT NULL,
  `compliance_report_id` bigint unsigned NOT NULL,
  `assessment_id` bigint unsigned DEFAULT NULL,
  `finding_title` varchar(255) NOT NULL,
  `finding_description` text NOT NULL,
  `finding_category` enum('TRAINING_INCOMPLETE','ASSESSMENT_FAILED','ASSESSMENT_OVERDUE','POLICY_VIOLATION','KNOWLEDGE_GAP','OTHER') NOT NULL,
  `severity` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `finding_status` enum('OPEN','UNDER_REVIEW','ACTION_REQUIRED','RESOLVED','ACCEPTED','CLOSED') NOT NULL DEFAULT 'OPEN',
  `identified_by` bigint DEFAULT NULL,
  `assigned_to` bigint DEFAULT NULL,
  `identified_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `target_resolution_date` date DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL,
  `resolution_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`finding_id`),
  UNIQUE KEY `uq_stacf_reference` (`finding_reference`),
  KEY `idx_stacf_report` (`compliance_report_id`),
  KEY `idx_stacf_assessment` (`assessment_id`),
  KEY `idx_stacf_status` (`finding_status`),
  KEY `idx_stacf_severity` (`severity`),
  KEY `idx_stacf_assignee` (`assigned_to`),
  KEY `fk_stacf_identifier` (`identified_by`),
  CONSTRAINT `fk_stacf_assessment` FOREIGN KEY (`assessment_id`) REFERENCES `security_compliance_training_assessments` (`assessment_id`),
  CONSTRAINT `fk_stacf_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_stacf_identifier` FOREIGN KEY (`identified_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_stacf_report` FOREIGN KEY (`compliance_report_id`) REFERENCES `security_training_assessment_compliance_reports` (`compliance_report_id`),
  CONSTRAINT `chk_stacf_resolution_date` CHECK (((`resolved_at` is null) or (`resolved_at` >= `identified_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_compliance_report_logs`
--

DROP TABLE IF EXISTS `security_training_assessment_compliance_report_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_compliance_report_logs` (
  `report_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `compliance_report_id` bigint unsigned NOT NULL,
  `activity_type` enum('REPORT_CREATED','REPORT_GENERATED','REPORT_REVIEWED','REPORT_APPROVED','REPORT_REJECTED','REPORT_UPDATED','REPORT_ARCHIVED','OTHER') NOT NULL,
  `previous_status` enum('DRAFT','GENERATED','REVIEWED','APPROVED','REJECTED','ARCHIVED') DEFAULT NULL,
  `new_status` enum('DRAFT','GENERATED','REVIEWED','APPROVED','REJECTED','ARCHIVED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`report_log_id`),
  KEY `idx_report_log_report` (`compliance_report_id`),
  KEY `idx_report_log_activity` (`activity_type`),
  KEY `idx_report_log_performer` (`performed_by`),
  KEY `idx_report_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_report_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_report_log_report` FOREIGN KEY (`compliance_report_id`) REFERENCES `security_training_assessment_compliance_reports` (`compliance_report_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_compliance_reports`
--

DROP TABLE IF EXISTS `security_training_assessment_compliance_reports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_compliance_reports` (
  `compliance_report_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `report_reference` varchar(100) NOT NULL,
  `report_title` varchar(255) NOT NULL,
  `training_program_id` bigint unsigned DEFAULT NULL,
  `assessment_id` bigint unsigned DEFAULT NULL,
  `reporting_period_start` date NOT NULL,
  `reporting_period_end` date NOT NULL,
  `total_employees` int unsigned NOT NULL DEFAULT '0',
  `employees_assigned` int unsigned NOT NULL DEFAULT '0',
  `employees_completed` int unsigned NOT NULL DEFAULT '0',
  `employees_passed` int unsigned NOT NULL DEFAULT '0',
  `employees_failed` int unsigned NOT NULL DEFAULT '0',
  `employees_pending` int unsigned NOT NULL DEFAULT '0',
  `compliance_percentage` decimal(5,2) DEFAULT NULL,
  `report_status` enum('DRAFT','GENERATED','REVIEWED','APPROVED','REJECTED','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `report_file_reference` varchar(1000) DEFAULT NULL,
  `generated_by` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `generated_at` datetime DEFAULT NULL,
  `reviewed_at` datetime DEFAULT NULL,
  `approved_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`compliance_report_id`),
  UNIQUE KEY `uq_stacr_reference` (`report_reference`),
  KEY `idx_stacr_program` (`training_program_id`),
  KEY `idx_stacr_assessment` (`assessment_id`),
  KEY `idx_stacr_status` (`report_status`),
  KEY `idx_stacr_period` (`reporting_period_start`,`reporting_period_end`),
  KEY `fk_stacr_generator` (`generated_by`),
  KEY `fk_stacr_reviewer` (`reviewed_by`),
  KEY `fk_stacr_approver` (`approved_by`),
  CONSTRAINT `fk_stacr_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_stacr_assessment` FOREIGN KEY (`assessment_id`) REFERENCES `security_compliance_training_assessments` (`assessment_id`),
  CONSTRAINT `fk_stacr_generator` FOREIGN KEY (`generated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_stacr_program` FOREIGN KEY (`training_program_id`) REFERENCES `security_compliance_training_programs` (`training_program_id`),
  CONSTRAINT `fk_stacr_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_stacr_completed` CHECK ((`employees_completed` <= `employees_assigned`)),
  CONSTRAINT `chk_stacr_compliance` CHECK (((`compliance_percentage` is null) or (`compliance_percentage` between 0 and 100))),
  CONSTRAINT `chk_stacr_period` CHECK ((`reporting_period_end` >= `reporting_period_start`)),
  CONSTRAINT `chk_stacr_results` CHECK (((`employees_passed` + `employees_failed`) <= `employees_completed`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_corrective_action_evidence`
--

DROP TABLE IF EXISTS `security_training_assessment_corrective_action_evidence`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_corrective_action_evidence` (
  `evidence_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `corrective_action_id` bigint unsigned NOT NULL,
  `evidence_reference` varchar(100) NOT NULL,
  `evidence_type` enum('CERTIFICATE','ASSESSMENT_RESULT','DOCUMENT','SCREENSHOT','POLICY_DOCUMENT','APPROVAL_DOCUMENT','OTHER') NOT NULL,
  `evidence_title` varchar(255) NOT NULL,
  `evidence_description` text,
  `file_reference` varchar(1000) NOT NULL,
  `uploaded_by` bigint NOT NULL,
  `verification_status` enum('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `verification_notes` text,
  `uploaded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`evidence_id`),
  UNIQUE KEY `uq_scae_reference` (`evidence_reference`),
  KEY `idx_scae_action` (`corrective_action_id`),
  KEY `idx_scae_uploader` (`uploaded_by`),
  KEY `idx_scae_verifier` (`verified_by`),
  KEY `idx_scae_status` (`verification_status`),
  CONSTRAINT `fk_scae_action` FOREIGN KEY (`corrective_action_id`) REFERENCES `security_training_assessment_corrective_actions` (`corrective_action_id`),
  CONSTRAINT `fk_scae_uploader` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scae_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_corrective_actions`
--

DROP TABLE IF EXISTS `security_training_assessment_corrective_actions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_corrective_actions` (
  `corrective_action_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `action_reference` varchar(100) NOT NULL,
  `finding_id` bigint unsigned NOT NULL,
  `action_title` varchar(255) NOT NULL,
  `action_description` text NOT NULL,
  `action_type` enum('ADDITIONAL_TRAINING','ASSESSMENT_RETAKE','POLICY_REVIEW','AWARENESS_SESSION','PROCESS_IMPROVEMENT','OTHER') NOT NULL,
  `action_priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `action_status` enum('OPEN','ASSIGNED','IN_PROGRESS','PENDING_VERIFICATION','COMPLETED','CANCELLED') NOT NULL DEFAULT 'OPEN',
  `assigned_to` bigint DEFAULT NULL,
  `assigned_by` bigint DEFAULT NULL,
  `target_completion_date` date DEFAULT NULL,
  `started_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `completion_notes` text,
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`corrective_action_id`),
  UNIQUE KEY `uq_stca_reference` (`action_reference`),
  KEY `idx_stca_finding` (`finding_id`),
  KEY `idx_stca_assignee` (`assigned_to`),
  KEY `idx_stca_status` (`action_status`),
  KEY `idx_stca_priority` (`action_priority`),
  KEY `idx_stca_deadline` (`target_completion_date`),
  KEY `fk_stca_assigner` (`assigned_by`),
  KEY `fk_stca_verifier` (`verified_by`),
  CONSTRAINT `fk_stca_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_stca_assigner` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_stca_finding` FOREIGN KEY (`finding_id`) REFERENCES `security_training_assessment_compliance_findings` (`finding_id`),
  CONSTRAINT `fk_stca_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_stca_completion_date` CHECK (((`completed_at` is null) or (`started_at` is null) or (`completed_at` >= `started_at`))),
  CONSTRAINT `chk_stca_verification_date` CHECK (((`verified_at` is null) or (`completed_at` is not null)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_qmap_logs`
--

DROP TABLE IF EXISTS `security_training_assessment_qmap_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_qmap_logs` (
  `mapping_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `mapping_id` bigint unsigned NOT NULL,
  `activity_type` enum('QUESTION_ASSIGNED','QUESTION_REMOVED','MARKS_UPDATED','ORDER_UPDATED','MANDATORY_STATUS_UPDATED','OTHER') NOT NULL,
  `previous_marks` decimal(8,2) DEFAULT NULL,
  `new_marks` decimal(8,2) DEFAULT NULL,
  `previous_display_order` int unsigned DEFAULT NULL,
  `new_display_order` int unsigned DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`mapping_log_id`),
  KEY `idx_qmap_log_mapping` (`mapping_id`),
  KEY `idx_qmap_log_activity` (`activity_type`),
  KEY `idx_qmap_log_performer` (`performed_by`),
  KEY `idx_qmap_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_qmap_log_mapping` FOREIGN KEY (`mapping_id`) REFERENCES `security_training_assessment_question_map` (`mapping_id`),
  CONSTRAINT `fk_qmap_log_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_qmap_log_marks` CHECK ((((`previous_marks` is null) or (`previous_marks` > 0)) and ((`new_marks` is null) or (`new_marks` > 0))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_question_bank`
--

DROP TABLE IF EXISTS `security_training_assessment_question_bank`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_question_bank` (
  `bank_question_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `question_reference` varchar(100) NOT NULL,
  `question_category_id` bigint unsigned NOT NULL,
  `question_text` text NOT NULL,
  `question_type` enum('MCQ','MULTIPLE_SELECT','TRUE_FALSE','SHORT_ANSWER','SCENARIO_BASED') NOT NULL DEFAULT 'MCQ',
  `question_options` json DEFAULT NULL,
  `difficulty_level` enum('EASY','MEDIUM','HARD') NOT NULL DEFAULT 'MEDIUM',
  `default_marks` decimal(8,2) NOT NULL DEFAULT '1.00',
  `question_status` enum('DRAFT','ACTIVE','INACTIVE','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `created_by` bigint DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`bank_question_id`),
  UNIQUE KEY `uq_bank_question_ref` (`question_reference`),
  KEY `idx_bank_question_category` (`question_category_id`),
  KEY `idx_bank_question_type` (`question_type`),
  KEY `idx_bank_question_status` (`question_status`),
  KEY `fk_bank_question_creator` (`created_by`),
  KEY `fk_bank_question_updater` (`updated_by`),
  CONSTRAINT `fk_bank_question_category` FOREIGN KEY (`question_category_id`) REFERENCES `security_compliance_training_assessment_question_categories` (`question_category_id`),
  CONSTRAINT `fk_bank_question_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_bank_question_updater` FOREIGN KEY (`updated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_bank_question_marks` CHECK ((`default_marks` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_question_map`
--

DROP TABLE IF EXISTS `security_training_assessment_question_map`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_question_map` (
  `mapping_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_id` bigint unsigned NOT NULL,
  `bank_question_id` bigint unsigned NOT NULL,
  `display_order` int unsigned NOT NULL,
  `assigned_marks` decimal(8,2) NOT NULL DEFAULT '1.00',
  `is_mandatory` tinyint(1) NOT NULL DEFAULT '1',
  `assigned_by` bigint DEFAULT NULL,
  `assigned_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`mapping_id`),
  UNIQUE KEY `uq_assessment_bank_question` (`assessment_id`,`bank_question_id`),
  UNIQUE KEY `uq_assessment_display_order` (`assessment_id`,`display_order`),
  KEY `idx_staqm_bank_question` (`bank_question_id`),
  KEY `idx_staqm_assigner` (`assigned_by`),
  CONSTRAINT `fk_staqm_assessment` FOREIGN KEY (`assessment_id`) REFERENCES `security_compliance_training_assessments` (`assessment_id`),
  CONSTRAINT `fk_staqm_assigner` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_staqm_bank_question` FOREIGN KEY (`bank_question_id`) REFERENCES `security_training_assessment_question_bank` (`bank_question_id`),
  CONSTRAINT `chk_staqm_display_order` CHECK ((`display_order` > 0)),
  CONSTRAINT `chk_staqm_marks` CHECK ((`assigned_marks` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_reminder_logs`
--

DROP TABLE IF EXISTS `security_training_assessment_reminder_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_reminder_logs` (
  `reminder_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `reminder_id` bigint unsigned NOT NULL,
  `activity_type` enum('REMINDER_CREATED','DELIVERY_ATTEMPTED','REMINDER_SENT','DELIVERY_FAILED','RETRY_SCHEDULED','REMINDER_CANCELLED','OTHER') NOT NULL,
  `delivery_status` enum('PENDING','PROCESSING','SENT','FAILED','CANCELLED') DEFAULT NULL,
  `provider_reference` varchar(255) DEFAULT NULL,
  `failure_reason` text,
  `attempt_number` int unsigned NOT NULL DEFAULT '1',
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`reminder_log_id`),
  KEY `idx_sarl_reminder` (`reminder_id`),
  KEY `idx_sarl_activity` (`activity_type`),
  KEY `idx_sarl_status` (`delivery_status`),
  KEY `idx_sarl_timestamp` (`activity_timestamp`),
  KEY `fk_sarl_performer` (`performed_by`),
  CONSTRAINT `fk_sarl_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_sarl_reminder` FOREIGN KEY (`reminder_id`) REFERENCES `security_training_assessment_schedule_reminders` (`reminder_id`),
  CONSTRAINT `chk_sarl_attempt` CHECK ((`attempt_number` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_schedule_logs`
--

DROP TABLE IF EXISTS `security_training_assessment_schedule_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_schedule_logs` (
  `schedule_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `schedule_id` bigint unsigned NOT NULL,
  `activity_type` enum('SCHEDULE_CREATED','SCHEDULE_UPDATED','ASSESSMENT_RESCHEDULED','DEADLINE_CHANGED','SCHEDULE_CANCELLED','SCHEDULE_ACTIVATED','SCHEDULE_COMPLETED','OTHER') NOT NULL,
  `previous_status` enum('SCHEDULED','AVAILABLE','IN_PROGRESS','COMPLETED','OVERDUE','CANCELLED') DEFAULT NULL,
  `new_status` enum('SCHEDULED','AVAILABLE','IN_PROGRESS','COMPLETED','OVERDUE','CANCELLED') DEFAULT NULL,
  `previous_start` datetime DEFAULT NULL,
  `new_start` datetime DEFAULT NULL,
  `previous_deadline` datetime DEFAULT NULL,
  `new_deadline` datetime DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`schedule_log_id`),
  KEY `idx_sasl_schedule` (`schedule_id`),
  KEY `idx_sasl_activity` (`activity_type`),
  KEY `idx_sasl_performer` (`performed_by`),
  KEY `idx_sasl_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_sasl_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_sasl_schedule` FOREIGN KEY (`schedule_id`) REFERENCES `security_training_assessment_schedules` (`schedule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_schedule_reminders`
--

DROP TABLE IF EXISTS `security_training_assessment_schedule_reminders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_schedule_reminders` (
  `reminder_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `schedule_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `reminder_type` enum('UPCOMING','DUE_TODAY','OVERDUE','RESCHEDULED','FINAL_NOTICE') NOT NULL,
  `notification_channel` enum('EMAIL','SMS','WHATSAPP','PUSH','IN_APP') NOT NULL DEFAULT 'IN_APP',
  `scheduled_at` datetime NOT NULL,
  `sent_at` datetime DEFAULT NULL,
  `reminder_status` enum('PENDING','PROCESSING','SENT','FAILED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `retry_count` int unsigned NOT NULL DEFAULT '0',
  `failure_reason` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`reminder_id`),
  KEY `idx_sasr_schedule` (`schedule_id`),
  KEY `idx_sasr_user` (`user_id`),
  KEY `idx_sasr_status_time` (`reminder_status`,`scheduled_at`),
  KEY `idx_sasr_sent_at` (`sent_at`),
  CONSTRAINT `fk_sasr_schedule` FOREIGN KEY (`schedule_id`) REFERENCES `security_training_assessment_schedules` (`schedule_id`),
  CONSTRAINT `fk_sasr_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_sasr_retry_count` CHECK ((`retry_count` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_schedules`
--

DROP TABLE IF EXISTS `security_training_assessment_schedules`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_schedules` (
  `schedule_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `schedule_reference` varchar(100) NOT NULL,
  `assessment_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `enrollment_id` bigint unsigned DEFAULT NULL,
  `scheduled_start` datetime NOT NULL,
  `scheduled_end` datetime NOT NULL,
  `submission_deadline` datetime NOT NULL,
  `schedule_status` enum('SCHEDULED','AVAILABLE','IN_PROGRESS','COMPLETED','OVERDUE','CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
  `reminder_enabled` tinyint(1) NOT NULL DEFAULT '1',
  `scheduled_by` bigint DEFAULT NULL,
  `schedule_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`schedule_id`),
  UNIQUE KEY `uq_schedule_reference` (`schedule_reference`),
  KEY `idx_schedule_assessment` (`assessment_id`),
  KEY `idx_schedule_user` (`user_id`),
  KEY `idx_schedule_enrollment` (`enrollment_id`),
  KEY `idx_schedule_status` (`schedule_status`),
  KEY `idx_schedule_deadline` (`submission_deadline`),
  KEY `fk_schedule_creator` (`scheduled_by`),
  CONSTRAINT `fk_schedule_assessment` FOREIGN KEY (`assessment_id`) REFERENCES `security_compliance_training_assessments` (`assessment_id`),
  CONSTRAINT `fk_schedule_creator` FOREIGN KEY (`scheduled_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_schedule_enrollment` FOREIGN KEY (`enrollment_id`) REFERENCES `security_compliance_training_program_enrollments` (`enrollment_id`),
  CONSTRAINT `fk_schedule_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_schedule_dates` CHECK (((`scheduled_end` > `scheduled_start`) and (`submission_deadline` >= `scheduled_start`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_template_logs`
--

DROP TABLE IF EXISTS `security_training_assessment_template_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_template_logs` (
  `template_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `template_id` bigint unsigned NOT NULL,
  `activity_type` enum('TEMPLATE_CREATED','TEMPLATE_UPDATED','TEMPLATE_APPROVED','TEMPLATE_ACTIVATED','TEMPLATE_DEACTIVATED','TEMPLATE_ARCHIVED','TEMPLATE_RESTORED','OTHER') NOT NULL,
  `previous_status` enum('DRAFT','ACTIVE','INACTIVE','ARCHIVED') DEFAULT NULL,
  `new_status` enum('DRAFT','ACTIVE','INACTIVE','ARCHIVED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`template_log_id`),
  KEY `idx_tmplog_template` (`template_id`),
  KEY `idx_tmplog_activity` (`activity_type`),
  KEY `idx_tmplog_performer` (`performed_by`),
  KEY `idx_tmplog_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_tmplog_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_tmplog_template` FOREIGN KEY (`template_id`) REFERENCES `security_training_assessment_templates` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_template_questions`
--

DROP TABLE IF EXISTS `security_training_assessment_template_questions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_template_questions` (
  `template_question_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `template_id` bigint unsigned NOT NULL,
  `bank_question_id` bigint unsigned NOT NULL,
  `display_order` int unsigned NOT NULL,
  `assigned_marks` decimal(8,2) NOT NULL DEFAULT '1.00',
  `is_mandatory` tinyint(1) NOT NULL DEFAULT '1',
  `assigned_by` bigint DEFAULT NULL,
  `assigned_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`template_question_id`),
  UNIQUE KEY `uq_tq_question` (`template_id`,`bank_question_id`),
  UNIQUE KEY `uq_tq_order` (`template_id`,`display_order`),
  KEY `idx_tq_bank_question` (`bank_question_id`),
  KEY `idx_tq_assigner` (`assigned_by`),
  CONSTRAINT `fk_tq_assigner` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_tq_bank_question` FOREIGN KEY (`bank_question_id`) REFERENCES `security_training_assessment_question_bank` (`bank_question_id`),
  CONSTRAINT `fk_tq_template` FOREIGN KEY (`template_id`) REFERENCES `security_training_assessment_templates` (`template_id`),
  CONSTRAINT `chk_tq_marks` CHECK ((`assigned_marks` > 0)),
  CONSTRAINT `chk_tq_order` CHECK ((`display_order` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_template_version_logs`
--

DROP TABLE IF EXISTS `security_training_assessment_template_version_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_template_version_logs` (
  `version_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `version_id` bigint unsigned NOT NULL,
  `activity_type` enum('VERSION_CREATED','VERSION_REVIEWED','VERSION_APPROVED','VERSION_REJECTED','VERSION_ARCHIVED','VERSION_RESTORED','OTHER') NOT NULL,
  `previous_action` varchar(100) DEFAULT NULL,
  `new_action` varchar(100) DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`version_log_id`),
  KEY `idx_tmpl_vlog_version` (`version_id`),
  KEY `idx_tmpl_vlog_activity` (`activity_type`),
  KEY `idx_tmpl_vlog_user` (`performed_by`),
  KEY `idx_tmpl_vlog_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_tmpl_vlog_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_tmpl_vlog_version` FOREIGN KEY (`version_id`) REFERENCES `security_training_assessment_template_versions` (`version_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_template_versions`
--

DROP TABLE IF EXISTS `security_training_assessment_template_versions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_template_versions` (
  `version_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `template_id` bigint unsigned NOT NULL,
  `version_number` int unsigned NOT NULL,
  `template_name` varchar(255) NOT NULL,
  `template_description` text,
  `assessment_type` enum('QUIZ','KNOWLEDGE_TEST','PRACTICAL_TEST','FINAL_ASSESSMENT','OTHER') NOT NULL,
  `target_audience` enum('ALL_EMPLOYEES','ADMINISTRATORS','DEVELOPERS','MANAGERS','CUSTOMER_SUPPORT','FINANCE_TEAM','OTHER') NOT NULL,
  `default_total_marks` decimal(8,2) NOT NULL,
  `default_passing_marks` decimal(8,2) NOT NULL,
  `default_duration_minutes` int unsigned DEFAULT NULL,
  `default_maximum_attempts` int unsigned NOT NULL,
  `randomize_questions` tinyint(1) NOT NULL DEFAULT '0',
  `randomize_options` tinyint(1) NOT NULL DEFAULT '0',
  `template_configuration` json DEFAULT NULL,
  `change_reason` text,
  `changed_by` bigint DEFAULT NULL,
  `version_created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`version_id`),
  UNIQUE KEY `uq_tmpl_version` (`template_id`,`version_number`),
  KEY `idx_tmpl_version_user` (`changed_by`),
  CONSTRAINT `fk_tmpl_version_template` FOREIGN KEY (`template_id`) REFERENCES `security_training_assessment_templates` (`template_id`),
  CONSTRAINT `fk_tmpl_version_user` FOREIGN KEY (`changed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_tmpl_version_attempts` CHECK ((`default_maximum_attempts` > 0)),
  CONSTRAINT `chk_tmpl_version_marks` CHECK (((`default_total_marks` > 0) and (`default_passing_marks` >= 0) and (`default_passing_marks` <= `default_total_marks`))),
  CONSTRAINT `chk_tmpl_version_number` CHECK ((`version_number` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_assessment_templates`
--

DROP TABLE IF EXISTS `security_training_assessment_templates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_assessment_templates` (
  `template_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `template_reference` varchar(100) NOT NULL,
  `template_name` varchar(255) NOT NULL,
  `template_description` text,
  `training_program_id` bigint unsigned DEFAULT NULL,
  `assessment_type` enum('QUIZ','KNOWLEDGE_TEST','PRACTICAL_TEST','FINAL_ASSESSMENT','OTHER') NOT NULL DEFAULT 'QUIZ',
  `target_audience` enum('ALL_EMPLOYEES','ADMINISTRATORS','DEVELOPERS','MANAGERS','CUSTOMER_SUPPORT','FINANCE_TEAM','OTHER') NOT NULL DEFAULT 'ALL_EMPLOYEES',
  `default_total_marks` decimal(8,2) NOT NULL,
  `default_passing_marks` decimal(8,2) NOT NULL,
  `default_duration_minutes` int unsigned DEFAULT NULL,
  `default_maximum_attempts` int unsigned NOT NULL DEFAULT '3',
  `randomize_questions` tinyint(1) NOT NULL DEFAULT '0',
  `randomize_options` tinyint(1) NOT NULL DEFAULT '0',
  `template_status` enum('DRAFT','ACTIVE','INACTIVE','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  `template_configuration` json DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`template_id`),
  UNIQUE KEY `uq_sat_reference` (`template_reference`),
  KEY `idx_sat_program` (`training_program_id`),
  KEY `idx_sat_audience` (`target_audience`),
  KEY `idx_sat_status` (`template_status`),
  KEY `idx_sat_creator` (`created_by`),
  KEY `fk_sat_approver` (`approved_by`),
  CONSTRAINT `fk_sat_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_sat_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_sat_program` FOREIGN KEY (`training_program_id`) REFERENCES `security_compliance_training_programs` (`training_program_id`),
  CONSTRAINT `chk_sat_attempts` CHECK ((`default_maximum_attempts` > 0)),
  CONSTRAINT `chk_sat_marks` CHECK (((`default_total_marks` > 0) and (`default_passing_marks` >= 0) and (`default_passing_marks` <= `default_total_marks`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_findings`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_findings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_findings` (
  `mapping_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `action_plan_id` bigint unsigned NOT NULL,
  `finding_id` bigint unsigned NOT NULL,
  `mapping_notes` text,
  `mapped_by` bigint DEFAULT NULL,
  `mapped_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`mapping_id`),
  UNIQUE KEY `uq_capf_plan_finding` (`action_plan_id`,`finding_id`),
  KEY `idx_capf_finding` (`finding_id`),
  KEY `idx_capf_mapped_by` (`mapped_by`),
  CONSTRAINT `fk_capf_finding` FOREIGN KEY (`finding_id`) REFERENCES `security_training_assessment_compliance_findings` (`finding_id`),
  CONSTRAINT `fk_capf_plan` FOREIGN KEY (`action_plan_id`) REFERENCES `security_training_assessment_compliance_action_plans` (`action_plan_id`),
  CONSTRAINT `fk_capf_user` FOREIGN KEY (`mapped_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_logs`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_logs` (
  `plan_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `action_plan_id` bigint unsigned NOT NULL,
  `activity_type` enum('PLAN_CREATED','PLAN_UPDATED','PLAN_ASSIGNED','PLAN_SUBMITTED_FOR_APPROVAL','PLAN_APPROVED','PLAN_REJECTED','PLAN_STARTED','PROGRESS_UPDATED','PLAN_COMPLETED','PLAN_CANCELLED','OTHER') NOT NULL,
  `previous_status` enum('DRAFT','PENDING_APPROVAL','APPROVED','IN_PROGRESS','UNDER_REVIEW','COMPLETED','CANCELLED') DEFAULT NULL,
  `new_status` enum('DRAFT','PENDING_APPROVAL','APPROVED','IN_PROGRESS','UNDER_REVIEW','COMPLETED','CANCELLED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`plan_log_id`),
  KEY `idx_tcapl_plan` (`action_plan_id`),
  KEY `idx_tcapl_activity` (`activity_type`),
  KEY `idx_tcapl_performer` (`performed_by`),
  KEY `idx_tcapl_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_tcapl_plan` FOREIGN KEY (`action_plan_id`) REFERENCES `security_training_assessment_compliance_action_plans` (`action_plan_id`),
  CONSTRAINT `fk_tcapl_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_milestone_evidence`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_milestone_evidence`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_milestone_evidence` (
  `evidence_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `milestone_id` bigint unsigned NOT NULL,
  `evidence_reference` varchar(100) NOT NULL,
  `evidence_type` enum('DOCUMENT','CERTIFICATE','SCREENSHOT','AUDIT_REPORT','APPROVAL_DOCUMENT','ASSESSMENT_RESULT','OTHER') NOT NULL,
  `evidence_title` varchar(255) NOT NULL,
  `evidence_description` text,
  `file_reference` varchar(1000) NOT NULL,
  `uploaded_by` bigint NOT NULL,
  `verification_status` enum('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `verification_notes` text,
  `uploaded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`evidence_id`),
  UNIQUE KEY `uq_scapme_reference` (`evidence_reference`),
  KEY `idx_scapme_milestone` (`milestone_id`),
  KEY `idx_scapme_uploader` (`uploaded_by`),
  KEY `idx_scapme_verifier` (`verified_by`),
  KEY `idx_scapme_status` (`verification_status`),
  CONSTRAINT `fk_scapme_milestone` FOREIGN KEY (`milestone_id`) REFERENCES `security_training_compliance_action_plan_milestones` (`milestone_id`),
  CONSTRAINT `fk_scapme_uploader` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scapme_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_milestone_evidence_logs`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_milestone_evidence_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_milestone_evidence_logs` (
  `evidence_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `evidence_id` bigint unsigned NOT NULL,
  `activity_type` enum('EVIDENCE_UPLOADED','EVIDENCE_REVIEWED','EVIDENCE_VERIFIED','EVIDENCE_REJECTED','EVIDENCE_REPLACED','EVIDENCE_ARCHIVED','OTHER') NOT NULL,
  `previous_status` enum('PENDING','VERIFIED','REJECTED') DEFAULT NULL,
  `new_status` enum('PENDING','VERIFIED','REJECTED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`evidence_log_id`),
  KEY `idx_scapmel_evidence` (`evidence_id`),
  KEY `idx_scapmel_activity` (`activity_type`),
  KEY `idx_scapmel_performer` (`performed_by`),
  KEY `idx_scapmel_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_scapmel_evidence` FOREIGN KEY (`evidence_id`) REFERENCES `security_training_compliance_action_plan_milestone_evidence` (`evidence_id`),
  CONSTRAINT `fk_scapmel_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_milestone_logs`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_milestone_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_milestone_logs` (
  `milestone_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `milestone_id` bigint unsigned NOT NULL,
  `activity_type` enum('MILESTONE_CREATED','MILESTONE_UPDATED','MILESTONE_ASSIGNED','MILESTONE_STARTED','PROGRESS_UPDATED','DEADLINE_CHANGED','MILESTONE_SUBMITTED_FOR_REVIEW','MILESTONE_APPROVED','MILESTONE_REJECTED','MILESTONE_COMPLETED','MILESTONE_DELAYED','MILESTONE_CANCELLED','OTHER') NOT NULL,
  `previous_status` enum('NOT_STARTED','IN_PROGRESS','PENDING_REVIEW','COMPLETED','DELAYED','CANCELLED') DEFAULT NULL,
  `new_status` enum('NOT_STARTED','IN_PROGRESS','PENDING_REVIEW','COMPLETED','DELAYED','CANCELLED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`milestone_log_id`),
  KEY `idx_scapml_milestone` (`milestone_id`),
  KEY `idx_scapml_activity` (`activity_type`),
  KEY `idx_scapml_performer` (`performed_by`),
  KEY `idx_scapml_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_scapml_milestone` FOREIGN KEY (`milestone_id`) REFERENCES `security_training_compliance_action_plan_milestones` (`milestone_id`),
  CONSTRAINT `fk_scapml_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_milestones`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_milestones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_milestones` (
  `milestone_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `action_plan_id` bigint unsigned NOT NULL,
  `milestone_reference` varchar(100) NOT NULL,
  `milestone_title` varchar(255) NOT NULL,
  `milestone_description` text,
  `milestone_status` enum('NOT_STARTED','IN_PROGRESS','PENDING_REVIEW','COMPLETED','DELAYED','CANCELLED') NOT NULL DEFAULT 'NOT_STARTED',
  `milestone_priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `assigned_to` bigint DEFAULT NULL,
  `target_date` date DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `completion_notes` text,
  `created_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`milestone_id`),
  UNIQUE KEY `uq_scapm_reference` (`milestone_reference`),
  KEY `idx_scapm_plan` (`action_plan_id`),
  KEY `idx_scapm_status` (`milestone_status`),
  KEY `idx_scapm_assignee` (`assigned_to`),
  KEY `idx_scapm_target` (`target_date`),
  KEY `fk_scapm_creator` (`created_by`),
  CONSTRAINT `fk_scapm_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scapm_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scapm_plan` FOREIGN KEY (`action_plan_id`) REFERENCES `security_training_assessment_compliance_action_plans` (`action_plan_id`),
  CONSTRAINT `chk_scapm_completion` CHECK (((`completed_at` is null) or (`milestone_status` = _utf8mb4'COMPLETED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_review_evidence`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_review_evidence`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_review_evidence` (
  `evidence_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `review_id` bigint unsigned NOT NULL,
  `review_finding_id` bigint unsigned DEFAULT NULL,
  `evidence_reference` varchar(100) NOT NULL,
  `evidence_type` enum('AUDIT_REPORT','SECURITY_ASSESSMENT','POLICY_DOCUMENT','APPROVAL_DOCUMENT','REMEDIATION_PROOF','SCREENSHOT','OTHER') NOT NULL,
  `evidence_title` varchar(255) NOT NULL,
  `evidence_description` text,
  `file_reference` varchar(1000) NOT NULL,
  `uploaded_by` bigint NOT NULL,
  `verification_status` enum('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `verification_notes` text,
  `uploaded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`evidence_id`),
  UNIQUE KEY `uq_scapre_reference` (`evidence_reference`),
  KEY `idx_scapre_review` (`review_id`),
  KEY `idx_scapre_finding` (`review_finding_id`),
  KEY `idx_scapre_uploader` (`uploaded_by`),
  KEY `idx_scapre_verifier` (`verified_by`),
  KEY `idx_scapre_status` (`verification_status`),
  CONSTRAINT `fk_scapre_finding` FOREIGN KEY (`review_finding_id`) REFERENCES `security_training_compliance_action_plan_review_findings` (`review_finding_id`),
  CONSTRAINT `fk_scapre_review` FOREIGN KEY (`review_id`) REFERENCES `security_training_compliance_action_plan_reviews` (`review_id`),
  CONSTRAINT `fk_scapre_uploader` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scapre_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_review_evidence_logs`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_review_evidence_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_review_evidence_logs` (
  `evidence_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `evidence_id` bigint unsigned NOT NULL,
  `activity_type` enum('EVIDENCE_UPLOADED','EVIDENCE_REVIEWED','EVIDENCE_VERIFIED','EVIDENCE_REJECTED','EVIDENCE_REPLACED','EVIDENCE_ARCHIVED','OTHER') NOT NULL,
  `previous_status` enum('PENDING','VERIFIED','REJECTED') DEFAULT NULL,
  `new_status` enum('PENDING','VERIFIED','REJECTED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`evidence_log_id`),
  KEY `idx_scaprel_evidence` (`evidence_id`),
  KEY `idx_scaprel_activity` (`activity_type`),
  KEY `idx_scaprel_user` (`performed_by`),
  KEY `idx_scaprel_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_scaprel_evidence` FOREIGN KEY (`evidence_id`) REFERENCES `security_training_compliance_action_plan_review_evidence` (`evidence_id`),
  CONSTRAINT `fk_scaprel_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_review_finding_logs`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_review_finding_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_review_finding_logs` (
  `finding_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `review_finding_id` bigint unsigned NOT NULL,
  `activity_type` enum('FINDING_CREATED','FINDING_UPDATED','FINDING_ASSIGNED','SEVERITY_CHANGED','STATUS_CHANGED','ACTION_RECOMMENDED','RESOLUTION_SUBMITTED','FINDING_RESOLVED','RISK_ACCEPTED','FINDING_CLOSED','OTHER') NOT NULL,
  `previous_status` enum('OPEN','UNDER_REVIEW','ACTION_REQUIRED','RESOLVED','ACCEPTED_RISK','CLOSED') DEFAULT NULL,
  `new_status` enum('OPEN','UNDER_REVIEW','ACTION_REQUIRED','RESOLVED','ACCEPTED_RISK','CLOSED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`finding_log_id`),
  KEY `idx_scaprfl_finding` (`review_finding_id`),
  KEY `idx_scaprfl_activity` (`activity_type`),
  KEY `idx_scaprfl_user` (`performed_by`),
  KEY `idx_scaprfl_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_scaprfl_finding` FOREIGN KEY (`review_finding_id`) REFERENCES `security_training_compliance_action_plan_review_findings` (`review_finding_id`),
  CONSTRAINT `fk_scaprfl_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_review_findings`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_review_findings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_review_findings` (
  `review_finding_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `review_id` bigint unsigned NOT NULL,
  `finding_reference` varchar(100) NOT NULL,
  `finding_title` varchar(255) NOT NULL,
  `finding_description` text NOT NULL,
  `finding_category` enum('CONTROL_GAP','POLICY_GAP','TRAINING_GAP','PROCESS_GAP','EVIDENCE_GAP','SECURITY_RISK','OTHER') NOT NULL,
  `finding_severity` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `finding_status` enum('OPEN','UNDER_REVIEW','ACTION_REQUIRED','RESOLVED','ACCEPTED_RISK','CLOSED') NOT NULL DEFAULT 'OPEN',
  `recommended_action` text,
  `assigned_to` bigint DEFAULT NULL,
  `target_resolution_date` date DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL,
  `resolution_notes` text,
  `identified_by` bigint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`review_finding_id`),
  UNIQUE KEY `uq_scaprf_reference` (`finding_reference`),
  KEY `idx_scaprf_review` (`review_id`),
  KEY `idx_scaprf_severity` (`finding_severity`),
  KEY `idx_scaprf_status` (`finding_status`),
  KEY `idx_scaprf_assignee` (`assigned_to`),
  KEY `fk_scaprf_identifier` (`identified_by`),
  CONSTRAINT `fk_scaprf_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scaprf_identifier` FOREIGN KEY (`identified_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scaprf_review` FOREIGN KEY (`review_id`) REFERENCES `security_training_compliance_action_plan_reviews` (`review_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_review_logs`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_review_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_review_logs` (
  `review_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `review_id` bigint unsigned NOT NULL,
  `activity_type` enum('REVIEW_CREATED','REVIEW_UPDATED','REVIEW_STARTED','FINDINGS_RECORDED','REVIEW_APPROVED','REVIEW_REJECTED','FOLLOW_UP_REQUIRED','REVIEW_CLOSED','REVIEW_RESCHEDULED','OTHER') NOT NULL,
  `previous_status` enum('SCHEDULED','IN_PROGRESS','APPROVED','REJECTED','FOLLOW_UP_REQUIRED','CLOSED') DEFAULT NULL,
  `new_status` enum('SCHEDULED','IN_PROGRESS','APPROVED','REJECTED','FOLLOW_UP_REQUIRED','CLOSED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`review_log_id`),
  KEY `idx_scaprl_review` (`review_id`),
  KEY `idx_scaprl_activity` (`activity_type`),
  KEY `idx_scaprl_user` (`performed_by`),
  KEY `idx_scaprl_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_scaprl_review` FOREIGN KEY (`review_id`) REFERENCES `security_training_compliance_action_plan_reviews` (`review_id`),
  CONSTRAINT `fk_scaprl_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_review_recommendations`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_review_recommendations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_review_recommendations` (
  `recommendation_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `review_id` bigint unsigned NOT NULL,
  `review_finding_id` bigint unsigned DEFAULT NULL,
  `recommendation_reference` varchar(100) NOT NULL,
  `recommendation_title` varchar(255) NOT NULL,
  `recommendation_description` text NOT NULL,
  `recommendation_priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `recommendation_status` enum('PROPOSED','APPROVED','IN_PROGRESS','IMPLEMENTED','REJECTED','CANCELLED') NOT NULL DEFAULT 'PROPOSED',
  `assigned_to` bigint DEFAULT NULL,
  `target_date` date DEFAULT NULL,
  `implemented_at` datetime DEFAULT NULL,
  `implementation_notes` text,
  `created_by` bigint NOT NULL,
  `approved_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`recommendation_id`),
  UNIQUE KEY `uq_scaprr_reference` (`recommendation_reference`),
  KEY `idx_scaprr_review` (`review_id`),
  KEY `idx_scaprr_finding` (`review_finding_id`),
  KEY `idx_scaprr_status` (`recommendation_status`),
  KEY `idx_scaprr_priority` (`recommendation_priority`),
  KEY `idx_scaprr_assignee` (`assigned_to`),
  KEY `fk_scaprr_creator` (`created_by`),
  KEY `fk_scaprr_approver` (`approved_by`),
  CONSTRAINT `fk_scaprr_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scaprr_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scaprr_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scaprr_finding` FOREIGN KEY (`review_finding_id`) REFERENCES `security_training_compliance_action_plan_review_findings` (`review_finding_id`),
  CONSTRAINT `fk_scaprr_review` FOREIGN KEY (`review_id`) REFERENCES `security_training_compliance_action_plan_reviews` (`review_id`),
  CONSTRAINT `chk_scaprr_implementation` CHECK (((`implemented_at` is null) or (`recommendation_status` = _utf8mb4'IMPLEMENTED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_reviews`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_reviews` (
  `review_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `action_plan_id` bigint unsigned NOT NULL,
  `review_reference` varchar(100) NOT NULL,
  `review_type` enum('INITIAL_REVIEW','PROGRESS_REVIEW','EFFECTIVENESS_REVIEW','FINAL_REVIEW','FOLLOW_UP_REVIEW') NOT NULL,
  `review_status` enum('SCHEDULED','IN_PROGRESS','APPROVED','REJECTED','FOLLOW_UP_REQUIRED','CLOSED') NOT NULL DEFAULT 'SCHEDULED',
  `review_date` date DEFAULT NULL,
  `reviewer_id` bigint NOT NULL,
  `overall_findings` text,
  `identified_risks` text,
  `recommendations` text,
  `effectiveness_score` decimal(5,2) DEFAULT NULL,
  `next_review_date` date DEFAULT NULL,
  `reviewed_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`review_id`),
  UNIQUE KEY `uq_scapr_reference` (`review_reference`),
  KEY `idx_scapr_plan` (`action_plan_id`),
  KEY `idx_scapr_reviewer` (`reviewer_id`),
  KEY `idx_scapr_status` (`review_status`),
  KEY `idx_scapr_date` (`review_date`),
  CONSTRAINT `fk_scapr_plan` FOREIGN KEY (`action_plan_id`) REFERENCES `security_training_assessment_compliance_action_plans` (`action_plan_id`),
  CONSTRAINT `fk_scapr_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_scapr_review_dates` CHECK (((`next_review_date` is null) or (`review_date` is null) or (`next_review_date` >= `review_date`))),
  CONSTRAINT `chk_scapr_score` CHECK (((`effectiveness_score` is null) or (`effectiveness_score` between 0 and 100)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_task_evidence`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_task_evidence`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_task_evidence` (
  `evidence_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `task_id` bigint unsigned NOT NULL,
  `evidence_reference` varchar(100) NOT NULL,
  `evidence_type` enum('DOCUMENT','CERTIFICATE','SCREENSHOT','ASSESSMENT_RESULT','APPROVAL_DOCUMENT','OTHER') NOT NULL,
  `evidence_title` varchar(255) NOT NULL,
  `evidence_description` text,
  `file_reference` varchar(1000) NOT NULL,
  `uploaded_by` bigint NOT NULL,
  `verification_status` enum('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `verification_notes` text,
  `uploaded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`evidence_id`),
  UNIQUE KEY `uq_scap_te_ref` (`evidence_reference`),
  KEY `idx_scap_te_task` (`task_id`),
  KEY `idx_scap_te_uploader` (`uploaded_by`),
  KEY `idx_scap_te_verifier` (`verified_by`),
  KEY `idx_scap_te_status` (`verification_status`),
  CONSTRAINT `fk_scap_te_task` FOREIGN KEY (`task_id`) REFERENCES `security_training_compliance_action_plan_tasks` (`task_id`),
  CONSTRAINT `fk_scap_te_uploader` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scap_te_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_task_evidence_logs`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_task_evidence_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_task_evidence_logs` (
  `evidence_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `evidence_id` bigint unsigned NOT NULL,
  `activity_type` enum('EVIDENCE_UPLOADED','EVIDENCE_REVIEWED','EVIDENCE_VERIFIED','EVIDENCE_REJECTED','EVIDENCE_REPLACED','EVIDENCE_ARCHIVED','OTHER') NOT NULL,
  `previous_status` enum('PENDING','VERIFIED','REJECTED') DEFAULT NULL,
  `new_status` enum('PENDING','VERIFIED','REJECTED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`evidence_log_id`),
  KEY `idx_scap_tel_evidence` (`evidence_id`),
  KEY `idx_scap_tel_activity` (`activity_type`),
  KEY `idx_scap_tel_user` (`performed_by`),
  KEY `idx_scap_tel_time` (`activity_timestamp`),
  CONSTRAINT `fk_scap_tel_evidence` FOREIGN KEY (`evidence_id`) REFERENCES `security_training_compliance_action_plan_task_evidence` (`evidence_id`),
  CONSTRAINT `fk_scap_tel_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_task_logs`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_task_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_task_logs` (
  `task_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `task_id` bigint unsigned NOT NULL,
  `activity_type` enum('TASK_CREATED','TASK_UPDATED','TASK_ASSIGNED','TASK_STARTED','PROGRESS_UPDATED','DEADLINE_CHANGED','TASK_SUBMITTED_FOR_REVIEW','TASK_APPROVED','TASK_REJECTED','TASK_COMPLETED','TASK_BLOCKED','TASK_CANCELLED','OTHER') NOT NULL,
  `previous_status` enum('OPEN','ASSIGNED','IN_PROGRESS','PENDING_REVIEW','COMPLETED','BLOCKED','CANCELLED') DEFAULT NULL,
  `new_status` enum('OPEN','ASSIGNED','IN_PROGRESS','PENDING_REVIEW','COMPLETED','BLOCKED','CANCELLED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`task_log_id`),
  KEY `idx_scap_tl_task` (`task_id`),
  KEY `idx_scap_tl_activity` (`activity_type`),
  KEY `idx_scap_tl_user` (`performed_by`),
  KEY `idx_scap_tl_time` (`activity_timestamp`),
  CONSTRAINT `fk_scap_tl_task` FOREIGN KEY (`task_id`) REFERENCES `security_training_compliance_action_plan_tasks` (`task_id`),
  CONSTRAINT `fk_scap_tl_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_compliance_action_plan_tasks`
--

DROP TABLE IF EXISTS `security_training_compliance_action_plan_tasks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_compliance_action_plan_tasks` (
  `task_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `action_plan_id` bigint unsigned NOT NULL,
  `task_reference` varchar(100) NOT NULL,
  `task_title` varchar(255) NOT NULL,
  `task_description` text,
  `task_priority` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `task_status` enum('OPEN','ASSIGNED','IN_PROGRESS','PENDING_REVIEW','COMPLETED','BLOCKED','CANCELLED') NOT NULL DEFAULT 'OPEN',
  `assigned_to` bigint DEFAULT NULL,
  `assigned_by` bigint DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `due_date` date DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `completion_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`task_id`),
  UNIQUE KEY `uq_scap_task_ref` (`task_reference`),
  KEY `idx_scap_task_plan` (`action_plan_id`),
  KEY `idx_scap_task_assignee` (`assigned_to`),
  KEY `idx_scap_task_status` (`task_status`),
  KEY `idx_scap_task_due` (`due_date`),
  KEY `fk_scap_task_assigner` (`assigned_by`),
  CONSTRAINT `fk_scap_task_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scap_task_assigner` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_scap_task_plan` FOREIGN KEY (`action_plan_id`) REFERENCES `security_training_assessment_compliance_action_plans` (`action_plan_id`),
  CONSTRAINT `chk_scap_task_completion` CHECK (((`completed_at` is null) or (`task_status` = _utf8mb4'COMPLETED'))),
  CONSTRAINT `chk_scap_task_dates` CHECK (((`start_date` is null) or (`due_date` is null) or (`due_date` >= `start_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_corrective_action_evidence_logs`
--

DROP TABLE IF EXISTS `security_training_corrective_action_evidence_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_corrective_action_evidence_logs` (
  `evidence_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `evidence_id` bigint unsigned NOT NULL,
  `activity_type` enum('EVIDENCE_UPLOADED','EVIDENCE_REVIEWED','EVIDENCE_VERIFIED','EVIDENCE_REJECTED','EVIDENCE_REPLACED','EVIDENCE_ARCHIVED','OTHER') NOT NULL,
  `previous_status` enum('PENDING','VERIFIED','REJECTED') DEFAULT NULL,
  `new_status` enum('PENDING','VERIFIED','REJECTED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`evidence_log_id`),
  KEY `idx_cae_log_evidence` (`evidence_id`),
  KEY `idx_cae_log_activity` (`activity_type`),
  KEY `idx_cae_log_performer` (`performed_by`),
  KEY `idx_cae_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_cae_log_evidence` FOREIGN KEY (`evidence_id`) REFERENCES `security_training_assessment_corrective_action_evidence` (`evidence_id`),
  CONSTRAINT `fk_cae_log_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_corrective_action_logs`
--

DROP TABLE IF EXISTS `security_training_corrective_action_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_corrective_action_logs` (
  `action_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `corrective_action_id` bigint unsigned NOT NULL,
  `activity_type` enum('ACTION_CREATED','ACTION_ASSIGNED','ACTION_STARTED','PROGRESS_UPDATED','DEADLINE_CHANGED','ACTION_SUBMITTED','ACTION_VERIFIED','ACTION_COMPLETED','ACTION_REJECTED','ACTION_CANCELLED','OTHER') NOT NULL,
  `previous_status` enum('OPEN','ASSIGNED','IN_PROGRESS','PENDING_VERIFICATION','COMPLETED','CANCELLED') DEFAULT NULL,
  `new_status` enum('OPEN','ASSIGNED','IN_PROGRESS','PENDING_VERIFICATION','COMPLETED','CANCELLED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`action_log_id`),
  KEY `idx_scal_action` (`corrective_action_id`),
  KEY `idx_scal_activity` (`activity_type`),
  KEY `idx_scal_performer` (`performed_by`),
  KEY `idx_scal_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_scal_action` FOREIGN KEY (`corrective_action_id`) REFERENCES `security_training_assessment_corrective_actions` (`corrective_action_id`),
  CONSTRAINT `fk_scal_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_question_bank_answer_keys`
--

DROP TABLE IF EXISTS `security_training_question_bank_answer_keys`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_question_bank_answer_keys` (
  `answer_key_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `bank_question_id` bigint unsigned NOT NULL,
  `correct_answer` json NOT NULL,
  `accepted_answers` json DEFAULT NULL,
  `evaluation_method` enum('EXACT_MATCH','CASE_INSENSITIVE','MULTIPLE_SELECT','MANUAL_REVIEW','CUSTOM_RULE') NOT NULL DEFAULT 'EXACT_MATCH',
  `answer_explanation` text,
  `partial_marking_allowed` tinyint(1) NOT NULL DEFAULT '0',
  `answer_status` enum('DRAFT','ACTIVE','INACTIVE') NOT NULL DEFAULT 'DRAFT',
  `created_by` bigint DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`answer_key_id`),
  UNIQUE KEY `uq_bank_answer_question` (`bank_question_id`),
  KEY `idx_bank_answer_status` (`answer_status`),
  KEY `idx_bank_answer_creator` (`created_by`),
  KEY `fk_bank_answer_updater` (`updated_by`),
  CONSTRAINT `fk_bank_answer_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_bank_answer_question` FOREIGN KEY (`bank_question_id`) REFERENCES `security_training_assessment_question_bank` (`bank_question_id`),
  CONSTRAINT `fk_bank_answer_updater` FOREIGN KEY (`updated_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_question_bank_logs`
--

DROP TABLE IF EXISTS `security_training_question_bank_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_question_bank_logs` (
  `bank_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `bank_question_id` bigint unsigned NOT NULL,
  `activity_type` enum('QUESTION_CREATED','QUESTION_UPDATED','QUESTION_ACTIVATED','QUESTION_DEACTIVATED','QUESTION_ARCHIVED','QUESTION_RESTORED','ANSWER_KEY_UPDATED','OTHER') NOT NULL,
  `previous_status` enum('DRAFT','ACTIVE','INACTIVE','ARCHIVED') DEFAULT NULL,
  `new_status` enum('DRAFT','ACTIVE','INACTIVE','ARCHIVED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`bank_log_id`),
  KEY `idx_qbank_log_question` (`bank_question_id`),
  KEY `idx_qbank_log_activity` (`activity_type`),
  KEY `idx_qbank_log_performer` (`performed_by`),
  KEY `idx_qbank_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_qbank_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_qbank_log_question` FOREIGN KEY (`bank_question_id`) REFERENCES `security_training_assessment_question_bank` (`bank_question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_question_bank_version_logs`
--

DROP TABLE IF EXISTS `security_training_question_bank_version_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_question_bank_version_logs` (
  `version_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `version_id` bigint unsigned NOT NULL,
  `activity_type` enum('VERSION_CREATED','VERSION_REVIEWED','VERSION_APPROVED','VERSION_REJECTED','VERSION_ARCHIVED','VERSION_RESTORED','OTHER') NOT NULL,
  `previous_action` varchar(100) DEFAULT NULL,
  `new_action` varchar(100) DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`version_log_id`),
  KEY `idx_qbank_vlog_version` (`version_id`),
  KEY `idx_qbank_vlog_activity` (`activity_type`),
  KEY `idx_qbank_vlog_performer` (`performed_by`),
  KEY `idx_qbank_vlog_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_qbank_vlog_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_qbank_vlog_version` FOREIGN KEY (`version_id`) REFERENCES `security_training_question_bank_versions` (`version_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_question_bank_versions`
--

DROP TABLE IF EXISTS `security_training_question_bank_versions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_question_bank_versions` (
  `version_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `bank_question_id` bigint unsigned NOT NULL,
  `version_number` int unsigned NOT NULL,
  `question_text` text NOT NULL,
  `question_type` enum('MCQ','MULTIPLE_SELECT','TRUE_FALSE','SHORT_ANSWER','SCENARIO_BASED') NOT NULL,
  `question_options` json DEFAULT NULL,
  `difficulty_level` enum('EASY','MEDIUM','HARD') NOT NULL,
  `default_marks` decimal(8,2) NOT NULL,
  `change_reason` text,
  `changed_by` bigint DEFAULT NULL,
  `version_created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`version_id`),
  UNIQUE KEY `uq_qbank_version` (`bank_question_id`,`version_number`),
  KEY `idx_qbank_version_user` (`changed_by`),
  CONSTRAINT `fk_qbank_version_question` FOREIGN KEY (`bank_question_id`) REFERENCES `security_training_assessment_question_bank` (`bank_question_id`),
  CONSTRAINT `fk_qbank_version_user` FOREIGN KEY (`changed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_qbank_version_marks` CHECK ((`default_marks` > 0)),
  CONSTRAINT `chk_qbank_version_number` CHECK ((`version_number` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_question_category_logs`
--

DROP TABLE IF EXISTS `security_training_question_category_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_question_category_logs` (
  `category_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `question_category_id` bigint unsigned NOT NULL,
  `activity_type` enum('CATEGORY_CREATED','CATEGORY_UPDATED','CATEGORY_ACTIVATED','CATEGORY_DEACTIVATED','CATEGORY_ARCHIVED','CATEGORY_RESTORED','OTHER') NOT NULL,
  `previous_status` enum('ACTIVE','INACTIVE','ARCHIVED') DEFAULT NULL,
  `new_status` enum('ACTIVE','INACTIVE','ARCHIVED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`category_log_id`),
  KEY `idx_stqcl_category` (`question_category_id`),
  KEY `idx_stqcl_activity` (`activity_type`),
  KEY `idx_stqcl_performer` (`performed_by`),
  KEY `idx_stqcl_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_stqcl_category` FOREIGN KEY (`question_category_id`) REFERENCES `security_compliance_training_assessment_question_categories` (`question_category_id`),
  CONSTRAINT `fk_stqcl_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_question_category_map`
--

DROP TABLE IF EXISTS `security_training_question_category_map`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_question_category_map` (
  `mapping_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `question_id` bigint unsigned NOT NULL,
  `question_category_id` bigint unsigned NOT NULL,
  `is_primary` tinyint(1) NOT NULL DEFAULT '0',
  `assigned_by` bigint DEFAULT NULL,
  `assigned_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`mapping_id`),
  UNIQUE KEY `uq_qcat_map` (`question_id`,`question_category_id`),
  KEY `idx_qcat_category` (`question_category_id`),
  KEY `idx_qcat_assigner` (`assigned_by`),
  CONSTRAINT `fk_qcat_assigner` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_qcat_category` FOREIGN KEY (`question_category_id`) REFERENCES `security_compliance_training_assessment_question_categories` (`question_category_id`),
  CONSTRAINT `fk_qcat_question` FOREIGN KEY (`question_id`) REFERENCES `security_compliance_training_assessment_questions` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_review_recommendation_evidence`
--

DROP TABLE IF EXISTS `security_training_review_recommendation_evidence`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_review_recommendation_evidence` (
  `evidence_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `recommendation_id` bigint unsigned NOT NULL,
  `evidence_reference` varchar(100) NOT NULL,
  `evidence_type` enum('DOCUMENT','CERTIFICATE','SCREENSHOT','AUDIT_REPORT','POLICY_DOCUMENT','APPROVAL_DOCUMENT','ASSESSMENT_RESULT','OTHER') NOT NULL,
  `evidence_title` varchar(255) NOT NULL,
  `evidence_description` text,
  `file_reference` varchar(1000) NOT NULL,
  `uploaded_by` bigint NOT NULL,
  `verification_status` enum('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `verification_notes` text,
  `uploaded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`evidence_id`),
  UNIQUE KEY `uq_strre_reference` (`evidence_reference`),
  KEY `idx_strre_recommendation` (`recommendation_id`),
  KEY `idx_strre_uploader` (`uploaded_by`),
  KEY `idx_strre_verifier` (`verified_by`),
  KEY `idx_strre_status` (`verification_status`),
  CONSTRAINT `fk_strre_recommendation` FOREIGN KEY (`recommendation_id`) REFERENCES `security_training_compliance_action_plan_review_recommendations` (`recommendation_id`),
  CONSTRAINT `fk_strre_uploader` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_strre_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_review_recommendation_evidence_logs`
--

DROP TABLE IF EXISTS `security_training_review_recommendation_evidence_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_review_recommendation_evidence_logs` (
  `evidence_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `evidence_id` bigint unsigned NOT NULL,
  `activity_type` enum('EVIDENCE_UPLOADED','EVIDENCE_REVIEWED','EVIDENCE_VERIFIED','EVIDENCE_REJECTED','EVIDENCE_REPLACED','EVIDENCE_ARCHIVED','OTHER') NOT NULL,
  `previous_status` enum('PENDING','VERIFIED','REJECTED') DEFAULT NULL,
  `new_status` enum('PENDING','VERIFIED','REJECTED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`evidence_log_id`),
  KEY `idx_strrel_evidence` (`evidence_id`),
  KEY `idx_strrel_activity` (`activity_type`),
  KEY `idx_strrel_user` (`performed_by`),
  KEY `idx_strrel_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_strrel_evidence` FOREIGN KEY (`evidence_id`) REFERENCES `security_training_review_recommendation_evidence` (`evidence_id`),
  CONSTRAINT `fk_strrel_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_training_review_recommendation_logs`
--

DROP TABLE IF EXISTS `security_training_review_recommendation_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_training_review_recommendation_logs` (
  `recommendation_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `recommendation_id` bigint unsigned NOT NULL,
  `activity_type` enum('RECOMMENDATION_CREATED','RECOMMENDATION_UPDATED','RECOMMENDATION_ASSIGNED','RECOMMENDATION_APPROVED','RECOMMENDATION_REJECTED','IMPLEMENTATION_STARTED','PROGRESS_UPDATED','IMPLEMENTATION_SUBMITTED','RECOMMENDATION_IMPLEMENTED','RECOMMENDATION_CANCELLED','OTHER') NOT NULL,
  `previous_status` enum('PROPOSED','APPROVED','IN_PROGRESS','IMPLEMENTED','REJECTED','CANCELLED') DEFAULT NULL,
  `new_status` enum('PROPOSED','APPROVED','IN_PROGRESS','IMPLEMENTED','REJECTED','CANCELLED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`recommendation_log_id`),
  KEY `idx_strrl_recommendation` (`recommendation_id`),
  KEY `idx_strrl_activity` (`activity_type`),
  KEY `idx_strrl_user` (`performed_by`),
  KEY `idx_strrl_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_strrl_recommendation` FOREIGN KEY (`recommendation_id`) REFERENCES `security_training_compliance_action_plan_review_recommendations` (`recommendation_id`),
  CONSTRAINT `fk_strrl_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_vulnerability_finding_logs`
--

DROP TABLE IF EXISTS `security_vulnerability_finding_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_vulnerability_finding_logs` (
  `vulnerability_finding_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `vulnerability_finding_id` bigint unsigned NOT NULL,
  `activity_type` enum('FINDING_CREATED','FINDING_ASSIGNED','FINDING_REASSIGNED','STATUS_CHANGED','REMEDIATION_STARTED','REMEDIATION_UPDATED','REMEDIATION_COMPLETED','VERIFICATION_STARTED','VERIFICATION_PASSED','VERIFICATION_FAILED','RISK_ACCEPTED','FALSE_POSITIVE_CONFIRMED','FINDING_CLOSED','OTHER') NOT NULL,
  `previous_status` enum('OPEN','UNDER_REVIEW','IN_PROGRESS','FIXED','VERIFIED','ACCEPTED_RISK','FALSE_POSITIVE','CLOSED') DEFAULT NULL,
  `new_status` enum('OPEN','UNDER_REVIEW','IN_PROGRESS','FIXED','VERIFIED','ACCEPTED_RISK','FALSE_POSITIVE','CLOSED') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`vulnerability_finding_log_id`),
  KEY `idx_vulnerability_log_finding` (`vulnerability_finding_id`),
  KEY `idx_vulnerability_log_activity` (`activity_type`),
  KEY `idx_vulnerability_log_performer` (`performed_by`),
  KEY `idx_vulnerability_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_vulnerability_log_finding` FOREIGN KEY (`vulnerability_finding_id`) REFERENCES `security_vulnerability_findings` (`vulnerability_finding_id`),
  CONSTRAINT `fk_vulnerability_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_vulnerability_findings`
--

DROP TABLE IF EXISTS `security_vulnerability_findings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_vulnerability_findings` (
  `vulnerability_finding_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `finding_reference` varchar(100) NOT NULL,
  `vulnerability_scan_id` bigint unsigned NOT NULL,
  `finding_title` varchar(255) NOT NULL,
  `finding_description` text NOT NULL,
  `vulnerability_type` enum('SQL_INJECTION','CROSS_SITE_SCRIPTING','BROKEN_AUTHENTICATION','ACCESS_CONTROL','SECURITY_MISCONFIGURATION','OUTDATED_DEPENDENCY','DATA_EXPOSURE','NETWORK_VULNERABILITY','OTHER') NOT NULL,
  `severity` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL,
  `affected_component` varchar(255) DEFAULT NULL,
  `affected_resource` varchar(500) DEFAULT NULL,
  `cve_identifier` varchar(50) DEFAULT NULL,
  `cvss_score` decimal(3,1) DEFAULT NULL,
  `finding_status` enum('OPEN','UNDER_REVIEW','IN_PROGRESS','FIXED','VERIFIED','ACCEPTED_RISK','FALSE_POSITIVE','CLOSED') NOT NULL DEFAULT 'OPEN',
  `remediation_recommendation` text,
  `assigned_to` bigint DEFAULT NULL,
  `identified_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `target_resolution_date` date DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL,
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `resolution_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`vulnerability_finding_id`),
  UNIQUE KEY `uq_vulnerability_finding_reference` (`finding_reference`),
  KEY `idx_vulnerability_finding_scan` (`vulnerability_scan_id`),
  KEY `idx_vulnerability_finding_severity` (`severity`),
  KEY `idx_vulnerability_finding_status` (`finding_status`),
  KEY `idx_vulnerability_finding_type` (`vulnerability_type`),
  KEY `idx_vulnerability_finding_assignee` (`assigned_to`),
  KEY `idx_vulnerability_finding_date` (`identified_at`),
  KEY `fk_vulnerability_finding_verifier` (`verified_by`),
  CONSTRAINT `fk_vulnerability_finding_assignee` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_vulnerability_finding_scan` FOREIGN KEY (`vulnerability_scan_id`) REFERENCES `security_vulnerability_scans` (`vulnerability_scan_id`),
  CONSTRAINT `fk_vulnerability_finding_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_vulnerability_cvss` CHECK (((`cvss_score` is null) or ((`cvss_score` >= 0) and (`cvss_score` <= 10)))),
  CONSTRAINT `chk_vulnerability_resolution_date` CHECK (((`resolved_at` is null) or (`resolved_at` >= `identified_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `security_vulnerability_scans`
--

DROP TABLE IF EXISTS `security_vulnerability_scans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_vulnerability_scans` (
  `vulnerability_scan_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `scan_reference` varchar(100) NOT NULL,
  `scan_title` varchar(255) NOT NULL,
  `scan_type` enum('WEB_APPLICATION','DATABASE','NETWORK','CLOUD_INFRASTRUCTURE','DEPENDENCY','SOURCE_CODE','OTHER') NOT NULL,
  `target_system` varchar(255) NOT NULL,
  `scanning_tool` varchar(150) DEFAULT NULL,
  `scan_status` enum('SCHEDULED','RUNNING','COMPLETED','FAILED','CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
  `scan_result` enum('NOT_AVAILABLE','NO_VULNERABILITIES','VULNERABILITIES_FOUND','ERROR') NOT NULL DEFAULT 'NOT_AVAILABLE',
  `critical_findings` int unsigned NOT NULL DEFAULT '0',
  `high_findings` int unsigned NOT NULL DEFAULT '0',
  `medium_findings` int unsigned NOT NULL DEFAULT '0',
  `low_findings` int unsigned NOT NULL DEFAULT '0',
  `scan_initiated_by` bigint DEFAULT NULL,
  `scan_started_at` datetime DEFAULT NULL,
  `scan_completed_at` datetime DEFAULT NULL,
  `scan_report_reference` varchar(1000) DEFAULT NULL,
  `scan_summary` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`vulnerability_scan_id`),
  UNIQUE KEY `uq_vulnerability_scan_reference` (`scan_reference`),
  KEY `idx_vulnerability_scan_type` (`scan_type`),
  KEY `idx_vulnerability_scan_status` (`scan_status`),
  KEY `idx_vulnerability_scan_result` (`scan_result`),
  KEY `idx_vulnerability_scan_target` (`target_system`),
  KEY `idx_vulnerability_scan_date` (`scan_started_at`),
  KEY `fk_vulnerability_scan_initiator` (`scan_initiated_by`),
  CONSTRAINT `fk_vulnerability_scan_initiator` FOREIGN KEY (`scan_initiated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_vulnerability_scan_dates` CHECK (((`scan_completed_at` is null) or (`scan_started_at` is null) or (`scan_completed_at` >= `scan_started_at`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `sms_logs`
--

DROP TABLE IF EXISTS `sms_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sms_logs` (
  `sms_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `notification_id` bigint unsigned DEFAULT NULL,
  `notification_recipient_id` bigint unsigned DEFAULT NULL,
  `recipient_mobile` varchar(20) NOT NULL,
  `sender_id` varchar(20) DEFAULT NULL,
  `message_type` enum('TRANSACTIONAL','PROMOTIONAL','SECURITY','SERVICE_UPDATE') NOT NULL,
  `provider_name` varchar(100) DEFAULT NULL,
  `provider_message_id` varchar(255) DEFAULT NULL,
  `sms_status` enum('QUEUED','SENT','DELIVERED','FAILED','REJECTED','EXPIRED') NOT NULL DEFAULT 'QUEUED',
  `error_code` varchar(100) DEFAULT NULL,
  `error_message` varchar(500) DEFAULT NULL,
  `sent_at` datetime DEFAULT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`sms_log_id`),
  KEY `idx_sms_log_notification` (`notification_id`),
  KEY `idx_sms_log_recipient` (`notification_recipient_id`),
  KEY `idx_sms_log_mobile` (`recipient_mobile`),
  KEY `idx_sms_log_status` (`sms_status`),
  KEY `idx_sms_log_provider_message` (`provider_message_id`),
  KEY `idx_sms_log_created` (`created_at`),
  CONSTRAINT `fk_sms_log_notification` FOREIGN KEY (`notification_id`) REFERENCES `notifications` (`notification_id`),
  CONSTRAINT `fk_sms_log_recipient` FOREIGN KEY (`notification_recipient_id`) REFERENCES `notification_recipients` (`notification_recipient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `stock_transfer_items`
--

DROP TABLE IF EXISTS `stock_transfer_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_transfer_items` (
  `transfer_item_id` bigint NOT NULL AUTO_INCREMENT,
  `transfer_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `source_batch_id` bigint DEFAULT NULL,
  `destination_batch_id` bigint DEFAULT NULL,
  `requested_quantity` decimal(14,3) NOT NULL,
  `dispatched_quantity` decimal(14,3) NOT NULL DEFAULT '0.000',
  `received_quantity` decimal(14,3) NOT NULL DEFAULT '0.000',
  `damaged_quantity` decimal(14,3) NOT NULL DEFAULT '0.000',
  `item_notes` varchar(500) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`transfer_item_id`),
  KEY `idx_transfer_items_transfer` (`transfer_id`),
  KEY `idx_transfer_items_variant` (`variant_id`),
  KEY `idx_transfer_items_source_batch` (`source_batch_id`),
  KEY `idx_transfer_items_destination_batch` (`destination_batch_id`),
  CONSTRAINT `fk_transfer_items_destination_batch` FOREIGN KEY (`destination_batch_id`) REFERENCES `inventory_batches` (`batch_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_transfer_items_source_batch` FOREIGN KEY (`source_batch_id`) REFERENCES `inventory_batches` (`batch_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_transfer_items_transfer` FOREIGN KEY (`transfer_id`) REFERENCES `stock_transfers` (`transfer_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_transfer_items_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_transfer_item_quantities` CHECK (((`requested_quantity` > 0) and (`dispatched_quantity` >= 0) and (`dispatched_quantity` <= `requested_quantity`) and (`received_quantity` >= 0) and (`damaged_quantity` >= 0) and ((`received_quantity` + `damaged_quantity`) <= `dispatched_quantity`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `stock_transfers`
--

DROP TABLE IF EXISTS `stock_transfers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_transfers` (
  `transfer_id` bigint NOT NULL AUTO_INCREMENT,
  `transfer_reference` varchar(60) NOT NULL,
  `source_warehouse_id` bigint NOT NULL,
  `destination_warehouse_id` bigint NOT NULL,
  `requested_by` bigint NOT NULL,
  `approved_by` bigint DEFAULT NULL,
  `dispatched_by` bigint DEFAULT NULL,
  `received_by` bigint DEFAULT NULL,
  `transfer_date` datetime DEFAULT NULL,
  `expected_arrival_date` datetime DEFAULT NULL,
  `received_at` datetime DEFAULT NULL,
  `transfer_status` enum('DRAFT','PENDING_APPROVAL','APPROVED','DISPATCHED','IN_TRANSIT','PARTIALLY_RECEIVED','RECEIVED','REJECTED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `transport_reference` varchar(100) DEFAULT NULL,
  `notes` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`transfer_id`),
  UNIQUE KEY `transfer_reference` (`transfer_reference`),
  KEY `fk_stock_transfer_requester` (`requested_by`),
  KEY `fk_stock_transfer_approver` (`approved_by`),
  KEY `fk_stock_transfer_dispatcher` (`dispatched_by`),
  KEY `fk_stock_transfer_receiver` (`received_by`),
  KEY `idx_stock_transfer_source` (`source_warehouse_id`),
  KEY `idx_stock_transfer_destination` (`destination_warehouse_id`),
  KEY `idx_stock_transfer_status` (`transfer_status`),
  KEY `idx_stock_transfer_date` (`transfer_date`),
  CONSTRAINT `fk_stock_transfer_approver` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_transfer_destination` FOREIGN KEY (`destination_warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_transfer_dispatcher` FOREIGN KEY (`dispatched_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_transfer_receiver` FOREIGN KEY (`received_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_transfer_requester` FOREIGN KEY (`requested_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_stock_transfer_source` FOREIGN KEY (`source_warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_stock_transfer_dates` CHECK (((`expected_arrival_date` is null) or (`transfer_date` is null) or (`expected_arrival_date` >= `transfer_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_validate_stock_transfer_insert` BEFORE INSERT ON `stock_transfers` FOR EACH ROW BEGIN
    IF NEW.source_warehouse_id = NEW.destination_warehouse_id THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Source and destination warehouses must be different';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_validate_stock_transfer_update` BEFORE UPDATE ON `stock_transfers` FOR EACH ROW BEGIN
    IF NEW.source_warehouse_id = NEW.destination_warehouse_id THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Source and destination warehouses must be different';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `supplier_contacts`
--

DROP TABLE IF EXISTS `supplier_contacts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_contacts` (
  `contact_id` bigint NOT NULL AUTO_INCREMENT,
  `supplier_id` bigint NOT NULL,
  `contact_name` varchar(120) NOT NULL,
  `designation` varchar(100) DEFAULT NULL,
  `department` varchar(100) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `phone` varchar(15) NOT NULL,
  `alternate_phone` varchar(15) DEFAULT NULL,
  `is_primary` tinyint(1) NOT NULL DEFAULT '0',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `notes` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`contact_id`),
  KEY `idx_supplier_contacts_supplier` (`supplier_id`),
  KEY `idx_supplier_contacts_phone` (`phone`),
  KEY `idx_supplier_contacts_active` (`is_active`),
  CONSTRAINT `fk_supplier_contacts_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `supplier_documents`
--

DROP TABLE IF EXISTS `supplier_documents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_documents` (
  `document_id` bigint NOT NULL AUTO_INCREMENT,
  `supplier_id` bigint NOT NULL,
  `document_type` enum('GST_CERTIFICATE','PAN_CARD','BUSINESS_REGISTRATION','FSSAI_LICENSE','PRODUCT_CERTIFICATE','OTHER') NOT NULL,
  `document_number` varchar(100) DEFAULT NULL,
  `document_name` varchar(200) NOT NULL,
  `document_url` varchar(500) NOT NULL,
  `issue_date` date DEFAULT NULL,
  `expiry_date` date DEFAULT NULL,
  `verification_status` enum('PENDING','VERIFIED','REJECTED','EXPIRED') NOT NULL DEFAULT 'PENDING',
  `verified_by` bigint DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `rejection_reason` varchar(500) DEFAULT NULL,
  `uploaded_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`document_id`),
  KEY `fk_supplier_documents_verifier` (`verified_by`),
  KEY `idx_supplier_documents_supplier` (`supplier_id`),
  KEY `idx_supplier_documents_type` (`document_type`),
  KEY `idx_supplier_documents_status` (`verification_status`),
  KEY `idx_supplier_documents_expiry` (`expiry_date`),
  CONSTRAINT `fk_supplier_documents_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_supplier_documents_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_supplier_document_dates` CHECK (((`expiry_date` is null) or (`issue_date` is null) or (`expiry_date` >= `issue_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `supplier_invoice_items`
--

DROP TABLE IF EXISTS `supplier_invoice_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_invoice_items` (
  `invoice_item_id` bigint NOT NULL AUTO_INCREMENT,
  `supplier_invoice_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `po_item_id` bigint DEFAULT NULL,
  `goods_receipt_item_id` bigint DEFAULT NULL,
  `billed_quantity` decimal(12,3) NOT NULL,
  `unit_price` decimal(12,2) NOT NULL,
  `discount_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `tax_rate` decimal(5,2) NOT NULL DEFAULT '0.00',
  `tax_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `line_total` decimal(14,2) NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`invoice_item_id`),
  KEY `idx_invoice_items_invoice` (`supplier_invoice_id`),
  KEY `idx_invoice_items_variant` (`variant_id`),
  KEY `idx_invoice_items_po_item` (`po_item_id`),
  KEY `idx_invoice_items_gr_item` (`goods_receipt_item_id`),
  CONSTRAINT `fk_invoice_items_gr_item` FOREIGN KEY (`goods_receipt_item_id`) REFERENCES `goods_receipt_items` (`receipt_item_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_invoice_items_invoice` FOREIGN KEY (`supplier_invoice_id`) REFERENCES `supplier_invoices` (`supplier_invoice_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_invoice_items_po_item` FOREIGN KEY (`po_item_id`) REFERENCES `purchase_order_items` (`po_item_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_invoice_items_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_invoice_item_amounts` CHECK (((`unit_price` >= 0) and (`discount_amount` >= 0) and (`discount_amount` <= (`billed_quantity` * `unit_price`)) and (`tax_rate` >= 0) and (`tax_rate` <= 100) and (`tax_amount` >= 0) and (`line_total` >= 0))),
  CONSTRAINT `chk_invoice_item_quantity` CHECK ((`billed_quantity` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `supplier_invoices`
--

DROP TABLE IF EXISTS `supplier_invoices`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_invoices` (
  `supplier_invoice_id` bigint NOT NULL AUTO_INCREMENT,
  `invoice_number` varchar(100) NOT NULL,
  `supplier_id` bigint NOT NULL,
  `purchase_order_id` bigint DEFAULT NULL,
  `goods_receipt_id` bigint DEFAULT NULL,
  `invoice_date` date NOT NULL,
  `due_date` date DEFAULT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `subtotal` decimal(14,2) NOT NULL DEFAULT '0.00',
  `tax_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `discount_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `other_charges` decimal(12,2) NOT NULL DEFAULT '0.00',
  `total_amount` decimal(14,2) NOT NULL,
  `amount_paid` decimal(14,2) NOT NULL DEFAULT '0.00',
  `payment_status` enum('UNPAID','PARTIALLY_PAID','PAID','OVERDUE','CANCELLED') NOT NULL DEFAULT 'UNPAID',
  `invoice_document_url` varchar(500) DEFAULT NULL,
  `notes` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`supplier_invoice_id`),
  UNIQUE KEY `uq_supplier_invoice` (`supplier_id`,`invoice_number`),
  KEY `fk_supplier_invoice_po` (`purchase_order_id`),
  KEY `fk_supplier_invoice_grn` (`goods_receipt_id`),
  KEY `idx_supplier_invoice_supplier` (`supplier_id`),
  KEY `idx_supplier_invoice_date` (`invoice_date`),
  KEY `idx_supplier_invoice_due_date` (`due_date`),
  KEY `idx_supplier_invoice_status` (`payment_status`),
  CONSTRAINT `fk_supplier_invoice_grn` FOREIGN KEY (`goods_receipt_id`) REFERENCES `goods_receipts` (`goods_receipt_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_supplier_invoice_po` FOREIGN KEY (`purchase_order_id`) REFERENCES `purchase_orders` (`purchase_order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_supplier_invoice_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_supplier_invoice_amounts` CHECK (((`subtotal` >= 0) and (`tax_amount` >= 0) and (`discount_amount` >= 0) and (`other_charges` >= 0) and (`total_amount` >= 0) and (`amount_paid` >= 0) and (`amount_paid` <= `total_amount`))),
  CONSTRAINT `chk_supplier_invoice_due_date` CHECK (((`due_date` is null) or (`due_date` >= `invoice_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `supplier_payments`
--

DROP TABLE IF EXISTS `supplier_payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_payments` (
  `supplier_payment_id` bigint NOT NULL AUTO_INCREMENT,
  `payment_reference` varchar(60) NOT NULL,
  `supplier_invoice_id` bigint NOT NULL,
  `supplier_id` bigint NOT NULL,
  `processed_by` bigint NOT NULL,
  `payment_date` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `payment_amount` decimal(14,2) NOT NULL,
  `payment_method` enum('BANK_TRANSFER','UPI','CHEQUE','CASH','OTHER') NOT NULL,
  `transaction_reference` varchar(150) DEFAULT NULL,
  `payment_status` enum('PENDING','PROCESSING','SUCCESSFUL','FAILED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `bank_reference` varchar(150) DEFAULT NULL,
  `notes` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`supplier_payment_id`),
  UNIQUE KEY `payment_reference` (`payment_reference`),
  KEY `fk_supplier_payments_user` (`processed_by`),
  KEY `idx_supplier_payments_invoice` (`supplier_invoice_id`),
  KEY `idx_supplier_payments_supplier` (`supplier_id`),
  KEY `idx_supplier_payments_date` (`payment_date`),
  KEY `idx_supplier_payments_status` (`payment_status`),
  CONSTRAINT `fk_supplier_payments_invoice` FOREIGN KEY (`supplier_invoice_id`) REFERENCES `supplier_invoices` (`supplier_invoice_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_supplier_payments_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_supplier_payments_user` FOREIGN KEY (`processed_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_supplier_payment_amount` CHECK ((`payment_amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `supplier_performance`
--

DROP TABLE IF EXISTS `supplier_performance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_performance` (
  `performance_id` bigint NOT NULL AUTO_INCREMENT,
  `supplier_id` bigint NOT NULL,
  `evaluation_period_start` date NOT NULL,
  `evaluation_period_end` date NOT NULL,
  `total_purchase_orders` int unsigned NOT NULL DEFAULT '0',
  `completed_purchase_orders` int unsigned NOT NULL DEFAULT '0',
  `on_time_deliveries` int unsigned NOT NULL DEFAULT '0',
  `late_deliveries` int unsigned NOT NULL DEFAULT '0',
  `total_units_received` decimal(14,3) NOT NULL DEFAULT '0.000',
  `total_units_accepted` decimal(14,3) NOT NULL DEFAULT '0.000',
  `total_units_rejected` decimal(14,3) NOT NULL DEFAULT '0.000',
  `average_delivery_delay_days` decimal(8,2) DEFAULT NULL,
  `quality_score` decimal(5,2) DEFAULT NULL,
  `delivery_score` decimal(5,2) DEFAULT NULL,
  `overall_score` decimal(5,2) DEFAULT NULL,
  `evaluation_notes` text,
  `evaluated_by` bigint DEFAULT NULL,
  `evaluated_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`performance_id`),
  UNIQUE KEY `uq_supplier_evaluation_period` (`supplier_id`,`evaluation_period_start`,`evaluation_period_end`),
  KEY `fk_supplier_performance_user` (`evaluated_by`),
  KEY `idx_supplier_performance_supplier` (`supplier_id`),
  KEY `idx_supplier_performance_period` (`evaluation_period_start`,`evaluation_period_end`),
  KEY `idx_supplier_performance_score` (`overall_score`),
  CONSTRAINT `fk_supplier_performance_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_supplier_performance_user` FOREIGN KEY (`evaluated_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_supplier_evaluation_dates` CHECK ((`evaluation_period_end` >= `evaluation_period_start`)),
  CONSTRAINT `chk_supplier_performance_quantities` CHECK (((`completed_purchase_orders` <= `total_purchase_orders`) and ((`on_time_deliveries` + `late_deliveries`) <= `completed_purchase_orders`) and (`total_units_received` >= 0) and (`total_units_accepted` >= 0) and (`total_units_rejected` >= 0) and ((`total_units_accepted` + `total_units_rejected`) <= `total_units_received`))),
  CONSTRAINT `chk_supplier_performance_scores` CHECK ((((`quality_score` is null) or (`quality_score` between 0 and 100)) and ((`delivery_score` is null) or (`delivery_score` between 0 and 100)) and ((`overall_score` is null) or (`overall_score` between 0 and 100)) and ((`average_delivery_delay_days` is null) or (`average_delivery_delay_days` >= 0))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `supplier_price_history`
--

DROP TABLE IF EXISTS `supplier_price_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_price_history` (
  `price_history_id` bigint NOT NULL AUTO_INCREMENT,
  `supplier_product_id` bigint NOT NULL,
  `previous_price` decimal(12,2) DEFAULT NULL,
  `new_price` decimal(12,2) NOT NULL,
  `effective_from` datetime NOT NULL,
  `effective_until` datetime DEFAULT NULL,
  `changed_by` bigint NOT NULL,
  `change_reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`price_history_id`),
  KEY `idx_supplier_price_history_product` (`supplier_product_id`),
  KEY `idx_supplier_price_history_effective` (`effective_from`),
  KEY `idx_supplier_price_history_user` (`changed_by`),
  CONSTRAINT `fk_supplier_price_history_product` FOREIGN KEY (`supplier_product_id`) REFERENCES `supplier_products` (`supplier_product_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_supplier_price_history_user` FOREIGN KEY (`changed_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_supplier_price_history_dates` CHECK (((`effective_until` is null) or (`effective_until` > `effective_from`))),
  CONSTRAINT `chk_supplier_price_history_prices` CHECK (((`new_price` >= 0) and ((`previous_price` is null) or (`previous_price` >= 0))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `supplier_products`
--

DROP TABLE IF EXISTS `supplier_products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_products` (
  `supplier_product_id` bigint NOT NULL AUTO_INCREMENT,
  `supplier_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `supplier_sku` varchar(100) DEFAULT NULL,
  `purchase_price` decimal(12,2) NOT NULL,
  `minimum_order_quantity` decimal(12,3) NOT NULL DEFAULT '1.000',
  `lead_time_days` smallint unsigned DEFAULT '0',
  `is_preferred` tinyint(1) NOT NULL DEFAULT '0',
  `supply_status` enum('ACTIVE','INACTIVE','DISCONTINUED') NOT NULL DEFAULT 'ACTIVE',
  `last_purchase_at` datetime DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`supplier_product_id`),
  UNIQUE KEY `uq_supplier_variant` (`supplier_id`,`variant_id`),
  KEY `idx_supplier_products_supplier` (`supplier_id`),
  KEY `idx_supplier_products_variant` (`variant_id`),
  KEY `idx_supplier_products_status` (`supply_status`),
  CONSTRAINT `fk_supplier_products_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_supplier_products_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_supplier_minimum_quantity` CHECK ((`minimum_order_quantity` > 0)),
  CONSTRAINT `chk_supplier_purchase_price` CHECK ((`purchase_price` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `suppliers`
--

DROP TABLE IF EXISTS `suppliers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `suppliers` (
  `supplier_id` bigint NOT NULL AUTO_INCREMENT,
  `supplier_code` varchar(30) NOT NULL,
  `legal_name` varchar(200) NOT NULL,
  `display_name` varchar(150) DEFAULT NULL,
  `supplier_type` enum('MANUFACTURER','DISTRIBUTOR','WHOLESALER','OTHER') NOT NULL,
  `gstin` varchar(15) DEFAULT NULL,
  `pan_number` varchar(10) DEFAULT NULL,
  `contact_person` varchar(120) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `phone` varchar(15) NOT NULL,
  `alternate_phone` varchar(15) DEFAULT NULL,
  `address_line1` varchar(255) DEFAULT NULL,
  `address_line2` varchar(255) DEFAULT NULL,
  `city` varchar(100) DEFAULT NULL,
  `district` varchar(100) DEFAULT NULL,
  `state` varchar(100) DEFAULT NULL,
  `country` varchar(100) DEFAULT 'India',
  `postal_code` varchar(10) DEFAULT NULL,
  `payment_terms_days` smallint unsigned DEFAULT '0',
  `supplier_status` enum('ACTIVE','INACTIVE','ON_HOLD') NOT NULL DEFAULT 'ACTIVE',
  `notes` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`supplier_id`),
  UNIQUE KEY `supplier_code` (`supplier_code`),
  UNIQUE KEY `gstin` (`gstin`),
  UNIQUE KEY `pan_number` (`pan_number`),
  KEY `idx_supplier_name` (`legal_name`),
  KEY `idx_supplier_status` (`supplier_status`),
  KEY `idx_supplier_type` (`supplier_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_assignments`
--

DROP TABLE IF EXISTS `support_assignments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_assignments` (
  `support_assignment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `support_ticket_id` bigint unsigned NOT NULL,
  `assigned_to` bigint NOT NULL,
  `assigned_by` bigint DEFAULT NULL,
  `assignment_status` enum('ASSIGNED','ACCEPTED','IN_PROGRESS','COMPLETED','REASSIGNED','CANCELLED') NOT NULL DEFAULT 'ASSIGNED',
  `assignment_notes` varchar(1000) DEFAULT NULL,
  `assigned_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `accepted_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_assignment_id`),
  KEY `idx_support_assignment_ticket` (`support_ticket_id`),
  KEY `idx_support_assignment_agent` (`assigned_to`),
  KEY `idx_support_assignment_status` (`assignment_status`),
  KEY `idx_support_assignment_date` (`assigned_at`),
  KEY `fk_support_assignment_assigner` (`assigned_by`),
  CONSTRAINT `fk_support_assignment_agent` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_support_assignment_assigner` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_support_assignment_ticket` FOREIGN KEY (`support_ticket_id`) REFERENCES `support_tickets` (`support_ticket_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_attachments`
--

DROP TABLE IF EXISTS `support_attachments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_attachments` (
  `support_attachment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `support_ticket_id` bigint unsigned NOT NULL,
  `support_message_id` bigint unsigned DEFAULT NULL,
  `uploaded_by` bigint DEFAULT NULL,
  `attachment_type` enum('IMAGE','VIDEO','PDF','DOCUMENT','OTHER') NOT NULL,
  `original_file_name` varchar(255) NOT NULL,
  `storage_object_key` varchar(1000) NOT NULL,
  `mime_type` varchar(150) NOT NULL,
  `file_size_bytes` bigint unsigned NOT NULL,
  `attachment_description` varchar(500) DEFAULT NULL,
  `uploaded_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_attachment_id`),
  KEY `idx_support_attachment_ticket` (`support_ticket_id`),
  KEY `idx_support_attachment_message` (`support_message_id`),
  KEY `idx_support_attachment_uploader` (`uploaded_by`),
  CONSTRAINT `fk_support_attachment_message` FOREIGN KEY (`support_message_id`) REFERENCES `support_messages` (`support_message_id`),
  CONSTRAINT `fk_support_attachment_ticket` FOREIGN KEY (`support_ticket_id`) REFERENCES `support_tickets` (`support_ticket_id`),
  CONSTRAINT `fk_support_attachment_uploader` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_support_attachment_size` CHECK ((`file_size_bytes` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_audit_logs`
--

DROP TABLE IF EXISTS `support_audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_audit_logs` (
  `support_audit_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `support_ticket_id` bigint unsigned DEFAULT NULL,
  `performed_by` bigint DEFAULT NULL,
  `action_type` enum('TICKET_CREATED','TICKET_UPDATED','TICKET_ASSIGNED','TICKET_REASSIGNED','STATUS_CHANGED','PRIORITY_CHANGED','MESSAGE_SENT','ATTACHMENT_UPLOADED','TICKET_ESCALATED','INTERNAL_NOTE_ADDED','TICKET_RESOLVED','TICKET_CLOSED','TICKET_REOPENED','OTHER') NOT NULL,
  `action_description` varchar(1000) DEFAULT NULL,
  `entity_type` varchar(100) DEFAULT NULL,
  `entity_id` bigint unsigned DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` varchar(500) DEFAULT NULL,
  `old_values` json DEFAULT NULL,
  `new_values` json DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_audit_log_id`),
  KEY `idx_support_audit_ticket` (`support_ticket_id`),
  KEY `idx_support_audit_user` (`performed_by`),
  KEY `idx_support_audit_action` (`action_type`),
  KEY `idx_support_audit_entity` (`entity_type`,`entity_id`),
  KEY `idx_support_audit_date` (`created_at`),
  CONSTRAINT `fk_support_audit_ticket` FOREIGN KEY (`support_ticket_id`) REFERENCES `support_tickets` (`support_ticket_id`),
  CONSTRAINT `fk_support_audit_user` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_categories`
--

DROP TABLE IF EXISTS `support_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_categories` (
  `support_category_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `category_name` varchar(150) NOT NULL,
  `category_code` varchar(60) NOT NULL,
  `category_description` varchar(1000) DEFAULT NULL,
  `parent_category_id` bigint unsigned DEFAULT NULL,
  `default_priority` enum('LOW','MEDIUM','HIGH','URGENT') NOT NULL DEFAULT 'MEDIUM',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_category_id`),
  UNIQUE KEY `uq_support_category_name` (`category_name`),
  UNIQUE KEY `uq_support_category_code` (`category_code`),
  KEY `idx_support_category_parent` (`parent_category_id`),
  KEY `idx_support_category_status` (`is_active`),
  CONSTRAINT `fk_support_category_parent` FOREIGN KEY (`parent_category_id`) REFERENCES `support_categories` (`support_category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_escalations`
--

DROP TABLE IF EXISTS `support_escalations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_escalations` (
  `support_escalation_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `support_ticket_id` bigint unsigned NOT NULL,
  `escalated_by` bigint DEFAULT NULL,
  `escalated_to` bigint NOT NULL,
  `escalation_level` tinyint unsigned NOT NULL DEFAULT '1',
  `escalation_reason` varchar(1000) NOT NULL,
  `escalation_status` enum('PENDING','ACCEPTED','IN_PROGRESS','RESOLVED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `escalated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `acknowledged_at` datetime DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL,
  `resolution_notes` varchar(2000) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_escalation_id`),
  KEY `idx_support_escalation_ticket` (`support_ticket_id`),
  KEY `idx_support_escalation_recipient` (`escalated_to`),
  KEY `idx_support_escalation_status` (`escalation_status`),
  KEY `idx_support_escalation_date` (`escalated_at`),
  KEY `fk_support_escalation_by` (`escalated_by`),
  CONSTRAINT `fk_support_escalation_by` FOREIGN KEY (`escalated_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_support_escalation_ticket` FOREIGN KEY (`support_ticket_id`) REFERENCES `support_tickets` (`support_ticket_id`),
  CONSTRAINT `fk_support_escalation_to` FOREIGN KEY (`escalated_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_support_escalation_level` CHECK ((`escalation_level` between 1 and 5))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_internal_notes`
--

DROP TABLE IF EXISTS `support_internal_notes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_internal_notes` (
  `support_internal_note_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `support_ticket_id` bigint unsigned NOT NULL,
  `created_by` bigint NOT NULL,
  `note_type` enum('GENERAL','INVESTIGATION','FOLLOW_UP','MANAGEMENT','RESOLUTION') NOT NULL DEFAULT 'GENERAL',
  `note_content` text NOT NULL,
  `is_important` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_internal_note_id`),
  KEY `idx_support_internal_note_ticket` (`support_ticket_id`),
  KEY `idx_support_internal_note_creator` (`created_by`),
  KEY `idx_support_internal_note_type` (`note_type`),
  KEY `idx_support_internal_note_date` (`created_at`),
  CONSTRAINT `fk_support_internal_note_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_support_internal_note_ticket` FOREIGN KEY (`support_ticket_id`) REFERENCES `support_tickets` (`support_ticket_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_messages`
--

DROP TABLE IF EXISTS `support_messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_messages` (
  `support_message_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `support_ticket_id` bigint unsigned NOT NULL,
  `sender_user_id` bigint DEFAULT NULL,
  `sender_type` enum('CUSTOMER','SUPPORT_AGENT','ADMIN','SYSTEM') NOT NULL,
  `message_type` enum('TEXT','STATUS_UPDATE','SYSTEM_NOTIFICATION') NOT NULL DEFAULT 'TEXT',
  `message_content` text NOT NULL,
  `is_internal` tinyint(1) NOT NULL DEFAULT '0',
  `is_read` tinyint(1) NOT NULL DEFAULT '0',
  `read_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_message_id`),
  KEY `idx_support_message_ticket` (`support_ticket_id`),
  KEY `idx_support_message_sender` (`sender_user_id`),
  KEY `idx_support_message_created` (`created_at`),
  KEY `idx_support_message_read` (`is_read`),
  CONSTRAINT `fk_support_message_sender` FOREIGN KEY (`sender_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_support_message_ticket` FOREIGN KEY (`support_ticket_id`) REFERENCES `support_tickets` (`support_ticket_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_priorities`
--

DROP TABLE IF EXISTS `support_priorities`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_priorities` (
  `support_priority_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `priority_name` varchar(50) NOT NULL,
  `priority_code` varchar(30) NOT NULL,
  `priority_description` varchar(500) DEFAULT NULL,
  `priority_level` tinyint unsigned NOT NULL,
  `first_response_time_minutes` int unsigned NOT NULL,
  `resolution_time_minutes` int unsigned NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_priority_id`),
  UNIQUE KEY `uq_support_priority_name` (`priority_name`),
  UNIQUE KEY `uq_support_priority_code` (`priority_code`),
  UNIQUE KEY `uq_support_priority_level` (`priority_level`),
  KEY `idx_support_priority_status` (`is_active`),
  CONSTRAINT `chk_support_priority_level` CHECK ((`priority_level` between 1 and 4)),
  CONSTRAINT `chk_support_priority_resolution` CHECK ((`resolution_time_minutes` >= `first_response_time_minutes`)),
  CONSTRAINT `chk_support_priority_response` CHECK ((`first_response_time_minutes` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_satisfaction_surveys`
--

DROP TABLE IF EXISTS `support_satisfaction_surveys`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_satisfaction_surveys` (
  `support_survey_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `support_ticket_id` bigint unsigned NOT NULL,
  `user_id` bigint NOT NULL,
  `overall_rating` tinyint unsigned NOT NULL,
  `agent_satisfaction_rating` tinyint unsigned DEFAULT NULL,
  `resolution_satisfaction_rating` tinyint unsigned DEFAULT NULL,
  `response_time_rating` tinyint unsigned DEFAULT NULL,
  `customer_feedback` text,
  `would_recommend` tinyint(1) DEFAULT NULL,
  `survey_status` enum('SUBMITTED','REVIEWED','FLAGGED') NOT NULL DEFAULT 'SUBMITTED',
  `submitted_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_by` bigint DEFAULT NULL,
  `reviewed_at` datetime DEFAULT NULL,
  PRIMARY KEY (`support_survey_id`),
  UNIQUE KEY `uq_support_survey_ticket` (`support_ticket_id`),
  KEY `idx_support_survey_user` (`user_id`),
  KEY `idx_support_survey_rating` (`overall_rating`),
  KEY `idx_support_survey_status` (`survey_status`),
  KEY `fk_support_survey_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_support_survey_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_support_survey_ticket` FOREIGN KEY (`support_ticket_id`) REFERENCES `support_tickets` (`support_ticket_id`),
  CONSTRAINT `fk_support_survey_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_support_survey_ratings` CHECK (((`overall_rating` between 1 and 5) and ((`agent_satisfaction_rating` is null) or (`agent_satisfaction_rating` between 1 and 5)) and ((`resolution_satisfaction_rating` is null) or (`resolution_satisfaction_rating` between 1 and 5)) and ((`response_time_rating` is null) or (`response_time_rating` between 1 and 5))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_sla_policies`
--

DROP TABLE IF EXISTS `support_sla_policies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_sla_policies` (
  `support_sla_policy_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `policy_name` varchar(150) NOT NULL,
  `priority_code` enum('LOW','MEDIUM','HIGH','URGENT') NOT NULL,
  `first_response_time_minutes` int unsigned NOT NULL,
  `resolution_time_minutes` int unsigned NOT NULL,
  `escalation_after_minutes` int unsigned DEFAULT NULL,
  `business_hours_only` tinyint(1) NOT NULL DEFAULT '1',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `effective_from` datetime NOT NULL,
  `effective_until` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_sla_policy_id`),
  UNIQUE KEY `uq_support_sla_policy_priority` (`policy_name`,`priority_code`,`effective_from`),
  KEY `idx_support_sla_priority` (`priority_code`),
  KEY `idx_support_sla_status` (`is_active`),
  CONSTRAINT `chk_support_sla_dates` CHECK (((`effective_until` is null) or (`effective_until` >= `effective_from`))),
  CONSTRAINT `chk_support_sla_escalation` CHECK (((`escalation_after_minutes` is null) or (`escalation_after_minutes` > 0))),
  CONSTRAINT `chk_support_sla_resolution` CHECK ((`resolution_time_minutes` >= `first_response_time_minutes`)),
  CONSTRAINT `chk_support_sla_response` CHECK ((`first_response_time_minutes` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_status_history`
--

DROP TABLE IF EXISTS `support_status_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_status_history` (
  `support_status_history_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `support_ticket_id` bigint unsigned NOT NULL,
  `previous_status` enum('OPEN','ASSIGNED','IN_PROGRESS','WAITING_FOR_CUSTOMER','WAITING_FOR_INTERNAL_TEAM','RESOLVED','CLOSED','REOPENED','CANCELLED') DEFAULT NULL,
  `new_status` enum('OPEN','ASSIGNED','IN_PROGRESS','WAITING_FOR_CUSTOMER','WAITING_FOR_INTERNAL_TEAM','RESOLVED','CLOSED','REOPENED','CANCELLED') NOT NULL,
  `changed_by` bigint DEFAULT NULL,
  `change_reason` varchar(1000) DEFAULT NULL,
  `changed_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_status_history_id`),
  KEY `idx_support_status_ticket` (`support_ticket_id`),
  KEY `idx_support_status_new` (`new_status`),
  KEY `idx_support_status_changed` (`changed_at`),
  KEY `fk_support_status_user` (`changed_by`),
  CONSTRAINT `fk_support_status_ticket` FOREIGN KEY (`support_ticket_id`) REFERENCES `support_tickets` (`support_ticket_id`),
  CONSTRAINT `fk_support_status_user` FOREIGN KEY (`changed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `support_tickets`
--

DROP TABLE IF EXISTS `support_tickets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_tickets` (
  `support_ticket_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `ticket_number` varchar(60) NOT NULL,
  `user_id` bigint NOT NULL,
  `support_category_id` bigint unsigned NOT NULL,
  `order_id` bigint DEFAULT NULL,
  `membership_id` bigint unsigned DEFAULT NULL,
  `ticket_subject` varchar(255) NOT NULL,
  `ticket_description` text NOT NULL,
  `ticket_status` enum('OPEN','ASSIGNED','IN_PROGRESS','WAITING_FOR_CUSTOMER','WAITING_FOR_INTERNAL_TEAM','RESOLVED','CLOSED','REOPENED','CANCELLED') NOT NULL DEFAULT 'OPEN',
  `ticket_priority` enum('LOW','MEDIUM','HIGH','URGENT') NOT NULL DEFAULT 'MEDIUM',
  `source` enum('WEBSITE','MOBILE_APP','PHONE','EMAIL','WHATSAPP','ADMIN_PANEL') NOT NULL DEFAULT 'WEBSITE',
  `customer_email` varchar(255) DEFAULT NULL,
  `customer_phone` varchar(20) DEFAULT NULL,
  `first_response_at` datetime DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL,
  `closed_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`support_ticket_id`),
  UNIQUE KEY `uq_support_ticket_number` (`ticket_number`),
  KEY `idx_support_ticket_user` (`user_id`),
  KEY `idx_support_ticket_category` (`support_category_id`),
  KEY `idx_support_ticket_order` (`order_id`),
  KEY `idx_support_ticket_membership` (`membership_id`),
  KEY `idx_support_ticket_status` (`ticket_status`),
  KEY `idx_support_ticket_priority` (`ticket_priority`),
  KEY `idx_support_ticket_created` (`created_at`),
  CONSTRAINT `fk_support_ticket_category` FOREIGN KEY (`support_category_id`) REFERENCES `support_categories` (`support_category_id`),
  CONSTRAINT `fk_support_ticket_membership` FOREIGN KEY (`membership_id`) REFERENCES `customer_memberships` (`membership_id`),
  CONSTRAINT `fk_support_ticket_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_support_ticket_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tax_categories`
--

DROP TABLE IF EXISTS `tax_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tax_categories` (
  `tax_category_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tax_category_code` varchar(50) NOT NULL,
  `tax_category_name` varchar(150) NOT NULL,
  `tax_type` enum('GST','CESS','CUSTOM','OTHER') NOT NULL,
  `tax_description` varchar(500) DEFAULT NULL,
  `is_compound_tax` tinyint(1) NOT NULL DEFAULT '0',
  `is_system_category` tinyint(1) NOT NULL DEFAULT '0',
  `category_status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`tax_category_id`),
  UNIQUE KEY `uq_tax_category_code` (`tax_category_code`),
  KEY `idx_tax_category_type` (`tax_type`),
  KEY `idx_tax_category_status` (`category_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tax_rates`
--

DROP TABLE IF EXISTS `tax_rates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tax_rates` (
  `tax_rate_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tax_category_id` bigint unsigned NOT NULL,
  `tax_rate_name` varchar(100) NOT NULL,
  `tax_percentage` decimal(7,4) NOT NULL,
  `component_type` enum('CGST','SGST','IGST','CESS','OTHER') NOT NULL DEFAULT 'OTHER',
  `state_code` varchar(10) DEFAULT NULL,
  `effective_from` date NOT NULL,
  `effective_to` date DEFAULT NULL,
  `rate_status` enum('ACTIVE','INACTIVE','EXPIRED') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`tax_rate_id`),
  KEY `idx_tax_rate_category` (`tax_category_id`),
  KEY `idx_tax_rate_effective_dates` (`effective_from`,`effective_to`),
  KEY `idx_tax_rate_status` (`rate_status`),
  CONSTRAINT `fk_tax_rate_category` FOREIGN KEY (`tax_category_id`) REFERENCES `tax_categories` (`tax_category_id`),
  CONSTRAINT `chk_tax_effective_dates` CHECK (((`effective_to` is null) or (`effective_to` >= `effective_from`))),
  CONSTRAINT `chk_tax_percentage` CHECK (((`tax_percentage` >= 0) and (`tax_percentage` <= 100)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `third_party_security_assessment_logs`
--

DROP TABLE IF EXISTS `third_party_security_assessment_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `third_party_security_assessment_logs` (
  `assessment_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `third_party_assessment_id` bigint unsigned NOT NULL,
  `activity_type` enum('ASSESSMENT_CREATED','ASSESSMENT_STARTED','EVIDENCE_SUBMITTED','ASSESSMENT_REVIEWED','ASSESSMENT_APPROVED','CONDITIONALLY_APPROVED','ASSESSMENT_REJECTED','RISK_LEVEL_CHANGED','REASSESSMENT_STARTED','ASSESSMENT_EXPIRED','ASSESSMENT_RENEWED','OTHER') NOT NULL,
  `previous_status` enum('PENDING','IN_PROGRESS','APPROVED','CONDITIONALLY_APPROVED','REJECTED','EXPIRED') DEFAULT NULL,
  `new_status` enum('PENDING','IN_PROGRESS','APPROVED','CONDITIONALLY_APPROVED','REJECTED','EXPIRED') DEFAULT NULL,
  `previous_risk_level` enum('LOW','MEDIUM','HIGH','CRITICAL') DEFAULT NULL,
  `new_risk_level` enum('LOW','MEDIUM','HIGH','CRITICAL') DEFAULT NULL,
  `activity_description` text,
  `performed_by` bigint DEFAULT NULL,
  `activity_timestamp` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`assessment_log_id`),
  KEY `idx_third_party_log_assessment` (`third_party_assessment_id`),
  KEY `idx_third_party_log_activity` (`activity_type`),
  KEY `idx_third_party_log_performer` (`performed_by`),
  KEY `idx_third_party_log_timestamp` (`activity_timestamp`),
  CONSTRAINT `fk_third_party_log_assessment` FOREIGN KEY (`third_party_assessment_id`) REFERENCES `third_party_security_assessments` (`third_party_assessment_id`),
  CONSTRAINT `fk_third_party_log_performer` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `third_party_security_assessments`
--

DROP TABLE IF EXISTS `third_party_security_assessments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `third_party_security_assessments` (
  `third_party_assessment_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `assessment_reference` varchar(100) NOT NULL,
  `third_party_name` varchar(255) NOT NULL,
  `third_party_type` enum('SUPPLIER','PAYMENT_GATEWAY','CLOUD_PROVIDER','DELIVERY_PARTNER','SOFTWARE_VENDOR','SERVICE_PROVIDER','OTHER') NOT NULL,
  `assessment_scope` text,
  `data_access_level` enum('NO_DATA_ACCESS','LIMITED_DATA_ACCESS','CUSTOMER_DATA_ACCESS','SENSITIVE_DATA_ACCESS','SYSTEM_ADMIN_ACCESS') NOT NULL DEFAULT 'NO_DATA_ACCESS',
  `security_risk_level` enum('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  `assessment_status` enum('PENDING','IN_PROGRESS','APPROVED','CONDITIONALLY_APPROVED','REJECTED','EXPIRED') NOT NULL DEFAULT 'PENDING',
  `security_findings` text,
  `mitigation_requirements` text,
  `assessed_by` bigint DEFAULT NULL,
  `reviewed_by` bigint DEFAULT NULL,
  `approved_by` bigint DEFAULT NULL,
  `assessment_date` date DEFAULT NULL,
  `next_review_date` date DEFAULT NULL,
  `assessment_expiry_date` date DEFAULT NULL,
  `evidence_storage_reference` varchar(1000) DEFAULT NULL,
  `internal_notes` text,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`third_party_assessment_id`),
  UNIQUE KEY `uq_third_party_assessment_reference` (`assessment_reference`),
  KEY `idx_third_party_name` (`third_party_name`),
  KEY `idx_third_party_type` (`third_party_type`),
  KEY `idx_third_party_risk` (`security_risk_level`),
  KEY `idx_third_party_status` (`assessment_status`),
  KEY `idx_third_party_assessment_date` (`assessment_date`),
  KEY `idx_third_party_assessor` (`assessed_by`),
  KEY `fk_third_party_reviewed_by` (`reviewed_by`),
  KEY `fk_third_party_approved_by` (`approved_by`),
  CONSTRAINT `fk_third_party_approved_by` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_third_party_assessed_by` FOREIGN KEY (`assessed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_third_party_reviewed_by` FOREIGN KEY (`reviewed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_third_party_expiry_date` CHECK (((`assessment_expiry_date` is null) or (`assessment_date` is null) or (`assessment_expiry_date` >= `assessment_date`))),
  CONSTRAINT `chk_third_party_review_dates` CHECK (((`next_review_date` is null) or (`assessment_date` is null) or (`next_review_date` >= `assessment_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_activity_logs`
--

DROP TABLE IF EXISTS `user_activity_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_activity_logs` (
  `activity_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `activity_type` varchar(100) NOT NULL,
  `activity_description` varchar(500) DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` varchar(500) DEFAULT NULL,
  `entity_type` varchar(100) DEFAULT NULL,
  `entity_id` varchar(100) DEFAULT NULL,
  `metadata` json DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`activity_id`),
  KEY `idx_activity_user` (`user_id`),
  KEY `idx_activity_type` (`activity_type`),
  KEY `idx_activity_created` (`created_at`),
  CONSTRAINT `fk_user_activity_logs_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=59 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_consents`
--

DROP TABLE IF EXISTS `user_consents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_consents` (
  `consent_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `consent_type` enum('TERMS_AND_CONDITIONS','PRIVACY_POLICY','MARKETING_EMAIL','MARKETING_SMS','MARKETING_WHATSAPP','DATA_PROCESSING') NOT NULL,
  `consent_version` varchar(30) NOT NULL,
  `is_accepted` tinyint(1) NOT NULL,
  `consented_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `withdrawn_at` datetime DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`consent_id`),
  UNIQUE KEY `uq_user_consent_version` (`user_id`,`consent_type`,`consent_version`),
  KEY `idx_user_consents_user` (`user_id`),
  KEY `idx_user_consents_type` (`consent_type`),
  CONSTRAINT `fk_user_consents_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_devices`
--

DROP TABLE IF EXISTS `user_devices`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_devices` (
  `user_device_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `device_identifier_hash` varchar(128) NOT NULL,
  `device_name` varchar(150) DEFAULT NULL,
  `device_type` enum('MOBILE','TABLET','DESKTOP','LAPTOP','OTHER') NOT NULL,
  `operating_system` varchar(100) DEFAULT NULL,
  `browser_name` varchar(100) DEFAULT NULL,
  `device_token_hash` varchar(128) DEFAULT NULL,
  `is_trusted` tinyint(1) NOT NULL DEFAULT '0',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `first_registered_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_accessed_at` datetime DEFAULT NULL,
  `trusted_at` datetime DEFAULT NULL,
  `revoked_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_device_id`),
  UNIQUE KEY `uq_user_device_identifier` (`user_id`,`device_identifier_hash`),
  KEY `idx_user_device_user` (`user_id`),
  KEY `idx_user_device_trusted` (`is_trusted`),
  KEY `idx_user_device_active` (`is_active`),
  KEY `idx_user_device_last_accessed` (`last_accessed_at`),
  CONSTRAINT `fk_user_device_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_user_device_revoked` CHECK (((`revoked_at` is null) or (`is_active` = false))),
  CONSTRAINT `chk_user_device_trusted` CHECK (((`is_trusted` = false) or (`trusted_at` is not null)))
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_login_history`
--

DROP TABLE IF EXISTS `user_login_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_login_history` (
  `login_history_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `login_identifier_hash` varchar(128) DEFAULT NULL,
  `authentication_method` enum('PASSWORD','OTP','GOOGLE','OTHER') NOT NULL,
  `login_source` enum('WEBSITE','MOBILE_APP','ADMIN_PANEL','API') NOT NULL,
  `login_status` enum('SUCCESS','FAILED','BLOCKED') NOT NULL,
  `failure_reason` varchar(255) DEFAULT NULL,
  `ip_address_hash` varchar(128) DEFAULT NULL,
  `device_type` varchar(50) DEFAULT NULL,
  `browser_name` varchar(100) DEFAULT NULL,
  `operating_system` varchar(100) DEFAULT NULL,
  `user_agent` varchar(500) DEFAULT NULL,
  `login_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `logout_at` datetime(3) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`login_history_id`),
  KEY `idx_login_history_user` (`user_id`),
  KEY `idx_login_history_status` (`login_status`),
  KEY `idx_login_history_timestamp` (`login_at`),
  KEY `idx_login_history_ip` (`ip_address_hash`),
  KEY `idx_login_history_identifier` (`login_identifier_hash`),
  CONSTRAINT `fk_login_history_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_login_history_logout` CHECK (((`logout_at` is null) or (`logout_at` >= `login_at`)))
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_otps`
--

DROP TABLE IF EXISTS `user_otps`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_otps` (
  `otp_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `mobile_number` varchar(15) NOT NULL,
  `otp_hash` varchar(255) NOT NULL,
  `purpose` enum('REGISTRATION','LOGIN','PASSWORD_RESET','MOBILE_VERIFICATION') NOT NULL,
  `expires_at` datetime NOT NULL,
  `verified_at` datetime DEFAULT NULL,
  `attempts` smallint unsigned NOT NULL DEFAULT '0',
  `is_used` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`otp_id`),
  KEY `fk_user_otps_user` (`user_id`),
  KEY `idx_user_otps_mobile` (`mobile_number`),
  KEY `idx_user_otps_expiry` (`expires_at`),
  CONSTRAINT `fk_user_otps_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_roles`
--

DROP TABLE IF EXISTS `user_roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_roles` (
  `user_role_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `role_id` bigint NOT NULL,
  `assigned_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `assigned_by` bigint DEFAULT NULL,
  PRIMARY KEY (`user_role_id`),
  UNIQUE KEY `uq_user_role` (`user_id`,`role_id`),
  KEY `fk_user_roles_assigned_by` (`assigned_by`),
  KEY `idx_user_roles_role_id` (`role_id`),
  CONSTRAINT `fk_user_roles_assigned_by` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_user_roles_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`),
  CONSTRAINT `fk_user_roles_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_security_settings`
--

DROP TABLE IF EXISTS `user_security_settings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_security_settings` (
  `user_security_setting_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `two_factor_enabled` tinyint(1) NOT NULL DEFAULT '0',
  `login_notifications_enabled` tinyint(1) NOT NULL DEFAULT '1',
  `security_alerts_enabled` tinyint(1) NOT NULL DEFAULT '1',
  `trusted_device_enabled` tinyint(1) NOT NULL DEFAULT '0',
  `password_change_required` tinyint(1) NOT NULL DEFAULT '0',
  `last_password_changed_at` datetime DEFAULT NULL,
  `last_security_review_at` datetime DEFAULT NULL,
  `account_security_level` enum('STANDARD','ENHANCED','HIGH') NOT NULL DEFAULT 'STANDARD',
  `settings_updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_security_setting_id`),
  UNIQUE KEY `uq_user_security_settings` (`user_id`),
  KEY `idx_user_security_level` (`account_security_level`),
  KEY `idx_two_factor_status` (`two_factor_enabled`),
  CONSTRAINT `fk_user_security_settings_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_sessions`
--

DROP TABLE IF EXISTS `user_sessions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_sessions` (
  `session_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `session_token_hash` varchar(255) NOT NULL,
  `device_name` varchar(150) DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `expires_at` datetime NOT NULL,
  `last_activity_at` datetime DEFAULT NULL,
  `revoked_at` datetime DEFAULT NULL,
  PRIMARY KEY (`session_id`),
  UNIQUE KEY `session_token_hash` (`session_token_hash`),
  KEY `idx_user_sessions_user` (`user_id`),
  KEY `idx_user_sessions_expiry` (`expires_at`),
  CONSTRAINT `fk_user_sessions_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `full_name` varchar(150) NOT NULL,
  `email` varchar(150) DEFAULT NULL,
  `mobile_number` varchar(15) NOT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  `account_status` enum('ACTIVE','INACTIVE','BLOCKED','PENDING_VERIFICATION') NOT NULL DEFAULT 'PENDING_VERIFICATION',
  `email_verified` tinyint(1) NOT NULL DEFAULT '0',
  `mobile_verified` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `mobile_number` (`mobile_number`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `wallet_transactions`
--

DROP TABLE IF EXISTS `wallet_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wallet_transactions` (
  `wallet_transaction_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `wallet_id` bigint unsigned NOT NULL,
  `transaction_reference` varchar(100) NOT NULL,
  `transaction_type` enum('CREDIT','DEBIT','REFUND','REVERSAL','ADJUSTMENT','EXPIRY','BLOCK','UNBLOCK') NOT NULL,
  `transaction_status` enum('PENDING','COMPLETED','FAILED','REVERSED') NOT NULL DEFAULT 'PENDING',
  `transaction_amount` decimal(12,2) NOT NULL,
  `balance_before` decimal(12,2) NOT NULL,
  `balance_after` decimal(12,2) NOT NULL,
  `currency_code` char(3) NOT NULL DEFAULT 'INR',
  `reference_type` varchar(50) DEFAULT NULL,
  `reference_id` bigint DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `idempotency_key` varchar(150) NOT NULL,
  `processed_by` bigint DEFAULT NULL,
  `transaction_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`wallet_transaction_id`),
  UNIQUE KEY `uq_wallet_transaction_reference` (`transaction_reference`),
  UNIQUE KEY `uq_wallet_transaction_idempotency` (`idempotency_key`),
  KEY `idx_wallet_transaction_wallet` (`wallet_id`),
  KEY `idx_wallet_transaction_type` (`transaction_type`),
  KEY `idx_wallet_transaction_status` (`transaction_status`),
  KEY `idx_wallet_transaction_date` (`transaction_at`),
  KEY `idx_wallet_transaction_reference` (`reference_type`,`reference_id`),
  KEY `fk_wallet_transaction_processor` (`processed_by`),
  CONSTRAINT `fk_wallet_transaction_processor` FOREIGN KEY (`processed_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_wallet_transaction_wallet` FOREIGN KEY (`wallet_id`) REFERENCES `customer_wallets` (`wallet_id`),
  CONSTRAINT `chk_wallet_transaction_amount` CHECK (((`transaction_amount` > 0) and (`balance_before` >= 0) and (`balance_after` >= 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `warehouse_locations`
--

DROP TABLE IF EXISTS `warehouse_locations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `warehouse_locations` (
  `location_id` bigint NOT NULL AUTO_INCREMENT,
  `warehouse_id` bigint NOT NULL,
  `parent_location_id` bigint DEFAULT NULL,
  `location_code` varchar(50) NOT NULL,
  `location_name` varchar(120) NOT NULL,
  `location_type` enum('ZONE','AISLE','RACK','SHELF','BIN','FLOOR') NOT NULL,
  `maximum_capacity` decimal(12,3) DEFAULT NULL,
  `capacity_unit` enum('PIECE','BOX','KILOGRAM','LITRE','CUBIC_METRE') DEFAULT NULL,
  `location_status` enum('ACTIVE','INACTIVE','BLOCKED') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`location_id`),
  UNIQUE KEY `uq_warehouse_location_code` (`warehouse_id`,`location_code`),
  KEY `idx_warehouse_locations_parent` (`parent_location_id`),
  KEY `idx_warehouse_locations_type` (`location_type`),
  KEY `idx_warehouse_locations_status` (`location_status`),
  CONSTRAINT `fk_warehouse_locations_parent` FOREIGN KEY (`parent_location_id`) REFERENCES `warehouse_locations` (`location_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_warehouse_locations_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_location_capacity` CHECK (((`maximum_capacity` is null) or (`maximum_capacity` > 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `warehouses`
--

DROP TABLE IF EXISTS `warehouses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `warehouses` (
  `warehouse_id` bigint NOT NULL AUTO_INCREMENT,
  `warehouse_code` varchar(30) NOT NULL,
  `warehouse_name` varchar(150) NOT NULL,
  `warehouse_type` enum('CENTRAL','REGIONAL','DISTRIBUTION','FULFILMENT') NOT NULL DEFAULT 'CENTRAL',
  `manager_user_id` bigint DEFAULT NULL,
  `contact_person` varchar(120) DEFAULT NULL,
  `contact_phone` varchar(15) DEFAULT NULL,
  `contact_email` varchar(150) DEFAULT NULL,
  `address_line1` varchar(255) NOT NULL,
  `address_line2` varchar(255) DEFAULT NULL,
  `city` varchar(100) NOT NULL,
  `district` varchar(100) DEFAULT NULL,
  `state` varchar(100) NOT NULL,
  `country` varchar(100) NOT NULL DEFAULT 'India',
  `postal_code` varchar(10) DEFAULT NULL,
  `warehouse_status` enum('ACTIVE','INACTIVE','UNDER_MAINTENANCE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`warehouse_id`),
  UNIQUE KEY `warehouse_code` (`warehouse_code`),
  KEY `fk_warehouse_manager` (`manager_user_id`),
  KEY `idx_warehouse_city` (`city`),
  KEY `idx_warehouse_state` (`state`),
  KEY `idx_warehouse_status` (`warehouse_status`),
  KEY `idx_warehouse_type` (`warehouse_type`),
  CONSTRAINT `fk_warehouse_manager` FOREIGN KEY (`manager_user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `whatsapp_logs`
--

DROP TABLE IF EXISTS `whatsapp_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `whatsapp_logs` (
  `whatsapp_log_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `notification_id` bigint unsigned DEFAULT NULL,
  `notification_recipient_id` bigint unsigned DEFAULT NULL,
  `recipient_mobile` varchar(20) NOT NULL,
  `whatsapp_template_name` varchar(150) DEFAULT NULL,
  `whatsapp_template_language` varchar(10) DEFAULT NULL,
  `message_type` enum('TRANSACTIONAL','PROMOTIONAL','SECURITY','SERVICE_UPDATE') NOT NULL,
  `provider_name` varchar(100) DEFAULT NULL,
  `provider_message_id` varchar(255) DEFAULT NULL,
  `whatsapp_status` enum('QUEUED','SENT','DELIVERED','READ','FAILED','REJECTED') NOT NULL DEFAULT 'QUEUED',
  `error_code` varchar(100) DEFAULT NULL,
  `error_message` varchar(500) DEFAULT NULL,
  `sent_at` datetime DEFAULT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `read_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`whatsapp_log_id`),
  KEY `idx_whatsapp_log_notification` (`notification_id`),
  KEY `idx_whatsapp_log_recipient` (`notification_recipient_id`),
  KEY `idx_whatsapp_log_mobile` (`recipient_mobile`),
  KEY `idx_whatsapp_log_status` (`whatsapp_status`),
  KEY `idx_whatsapp_log_provider_message` (`provider_message_id`),
  KEY `idx_whatsapp_log_created` (`created_at`),
  CONSTRAINT `fk_whatsapp_log_notification` FOREIGN KEY (`notification_id`) REFERENCES `notifications` (`notification_id`),
  CONSTRAINT `fk_whatsapp_log_recipient` FOREIGN KEY (`notification_recipient_id`) REFERENCES `notification_recipients` (`notification_recipient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping routines for database 'golden_life_db'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-29 16:25:19
