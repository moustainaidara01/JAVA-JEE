-- =====================================================================
-- MicroBank Manager - Script de creation de la base de donnees (MySQL 8+)
-- =====================================================================
-- Utilisation :
--   mysql -u root -p < database.sql
-- =====================================================================

DROP DATABASE IF EXISTS microbank_db;
CREATE DATABASE microbank_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE microbank_db;

-- ---------------------------------------------------------------------
-- Table des utilisateurs (agents / administrateurs)
-- NB : les comptes de test (admin / agent) sont crees automatiquement
--      au premier demarrage de l'application (voir AppContextListener).
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(80)  NOT NULL,
    prenom         VARCHAR(80)  NOT NULL,
    login          VARCHAR(50)  NOT NULL UNIQUE,
    mot_de_passe   VARCHAR(255) NOT NULL,
    role           VARCHAR(20)  NOT NULL,
    statut         VARCHAR(20)  NOT NULL DEFAULT 'ACTIF'
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table des clients
-- ---------------------------------------------------------------------
CREATE TABLE clients (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom             VARCHAR(80)  NOT NULL,
    prenom          VARCHAR(80)  NOT NULL,
    date_naissance  DATE,
    telephone       VARCHAR(30)  NOT NULL,
    email           VARCHAR(120),
    adresse         VARCHAR(255),
    numero_piece    VARCHAR(50),
    date_creation   DATE         NOT NULL,
    statut          VARCHAR(20)  NOT NULL DEFAULT 'ACTIF'
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table des comptes (Client 1 -------- * Account)
-- ---------------------------------------------------------------------
CREATE TABLE accounts (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_compte   VARCHAR(30)    NOT NULL UNIQUE,
    type            VARCHAR(20)    NOT NULL,
    solde           DECIMAL(18,2)  NOT NULL DEFAULT 0,
    date_ouverture  DATE           NOT NULL,
    statut          VARCHAR(20)    NOT NULL DEFAULT 'ACTIF',
    client_id       BIGINT         NOT NULL,
    CONSTRAINT fk_account_client FOREIGN KEY (client_id) REFERENCES clients(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table des operations (Account 1 ------- * Operation, User 1 ---- * Operation)
-- ---------------------------------------------------------------------
CREATE TABLE operations (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference       VARCHAR(40)    NOT NULL UNIQUE,
    type            VARCHAR(20)    NOT NULL,
    montant         DECIMAL(18,2)  NOT NULL,
    date_operation  DATETIME       NOT NULL,
    description     VARCHAR(255),
    solde_apres     DECIMAL(18,2),
    compte_id       BIGINT         NOT NULL,
    user_id         BIGINT         NOT NULL,
    CONSTRAINT fk_operation_compte FOREIGN KEY (compte_id) REFERENCES accounts(id),
    CONSTRAINT fk_operation_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE INDEX idx_operations_compte ON operations(compte_id);
CREATE INDEX idx_operations_date ON operations(date_operation);
CREATE INDEX idx_clients_nom ON clients(nom, prenom);
CREATE INDEX idx_accounts_client ON accounts(client_id);

-- ---------------------------------------------------------------------
-- Donnees de demonstration (clients + comptes, sans operations)
-- Les operations de test peuvent ensuite etre saisies depuis l'application
-- une fois les comptes admin / agent crees automatiquement au demarrage.
-- ---------------------------------------------------------------------
INSERT INTO clients (nom, prenom, date_naissance, telephone, email, adresse, numero_piece, date_creation, statut) VALUES
('GAYE', 'Abdoulaye', '1985-03-12', '77 123 45 67', 'a.gaye@example.com', 'Dakar, Senegal', 'CNI-001', CURDATE(), 'ACTIF'),
('DIOP', 'Awa', '1990-07-25', '76 234 56 78', 'a.diop@example.com', 'Thies, Senegal', 'CNI-002', CURDATE(), 'ACTIF'),
('FALL', 'Moussa', '1978-11-02', '70 345 67 89', 'm.fall@example.com', 'Saint-Louis, Senegal', 'CNI-003', CURDATE(), 'ACTIF');

INSERT INTO accounts (numero_compte, type, solde, date_ouverture, statut, client_id) VALUES
('100001', 'COURANT', 150000.00, CURDATE(), 'ACTIF', 1),
('100002', 'EPARGNE', 500000.00, CURDATE(), 'ACTIF', 2),
('100003', 'COURANT', 75000.00, CURDATE(), 'ACTIF', 3);
