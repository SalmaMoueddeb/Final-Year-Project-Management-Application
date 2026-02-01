/* =====================================================
   RESET DATABASE
   ===================================================== */
DROP DATABASE IF EXISTS pfe_mang;
CREATE DATABASE pfe_mang
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
USE pfe_mang;

/* =====================================================
   TABLE: ETUDIANT
   ===================================================== */
CREATE TABLE ETUDIANT (
                          idEtudiant INT AUTO_INCREMENT PRIMARY KEY,
                          nom VARCHAR(50) NOT NULL,
                          prenom VARCHAR(50) NOT NULL,
                          email VARCHAR(100) NOT NULL UNIQUE,
                          classe VARCHAR(50) NOT NULL,
                          dateInscription TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

/* =====================================================
   TABLE: ENCADREUR
   ===================================================== */
CREATE TABLE ENCADREUR (
                           idEncadreur INT AUTO_INCREMENT PRIMARY KEY,
                           nom VARCHAR(50) NOT NULL,
                           prenom VARCHAR(50) NOT NULL,
                           grade VARCHAR(50) NOT NULL,
                           email VARCHAR(100) NOT NULL UNIQUE,
                           dateCreation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

/* =====================================================
   TABLE: PFE
   ===================================================== */
CREATE TABLE PFE (
                     idPFE INT AUTO_INCREMENT PRIMARY KEY,
                     titre VARCHAR(200) NOT NULL,
                     description TEXT,
                     etat ENUM('En cours', 'Validé', 'Soutenu', 'Refusé') DEFAULT 'En cours',
                     dateSoutenance DATE,
                     idEtudiant INT NOT NULL UNIQUE,
                     dateCreation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                     CONSTRAINT fk_pfe_etudiant
                         FOREIGN KEY (idEtudiant)
                             REFERENCES ETUDIANT(idEtudiant)
                             ON DELETE CASCADE
) ENGINE=InnoDB;

/* =====================================================
   TABLE: PFE_ENCADREUR (MULTI ENC)
   ===================================================== */
CREATE TABLE PFE_ENCADREUR (
                               idPFE INT NOT NULL,
                               idEncadreur INT NOT NULL,
                               typeEncadrement ENUM('Principal', 'Co-Encadreur') NOT NULL DEFAULT 'Principal',
                               dateAffectation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                               PRIMARY KEY (idPFE, idEncadreur),

                               CONSTRAINT fk_pe_pfe
                                   FOREIGN KEY (idPFE)
                                       REFERENCES PFE(idPFE)
                                       ON DELETE CASCADE,

                               CONSTRAINT fk_pe_enc
                                   FOREIGN KEY (idEncadreur)
                                       REFERENCES ENCADREUR(idEncadreur)
                                       ON DELETE CASCADE
) ENGINE=InnoDB;

/* =====================================================
   TABLE: SOUTENANCE
   ===================================================== */
CREATE TABLE SOUTENANCE (
                            idSoutenance INT AUTO_INCREMENT PRIMARY KEY,
                            date DATE NOT NULL,
                            salle VARCHAR(50) NOT NULL,
                            note DECIMAL(4,2) CHECK (note BETWEEN 0 AND 20),
                            idPFE INT NOT NULL UNIQUE,
                            dateCreation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT fk_soutenance_pfe
                                FOREIGN KEY (idPFE)
                                    REFERENCES PFE(idPFE)
                                    ON DELETE CASCADE
) ENGINE=InnoDB;

/* =====================================================
   INDEXES
   ===================================================== */
CREATE INDEX idx_pfe_etat ON PFE(etat);
CREATE INDEX idx_etudiant_nom ON ETUDIANT(nom, prenom);
CREATE INDEX idx_encadreur_nom ON ENCADREUR(nom, prenom);


/* =====================================================
   VIEW: vue_consultation_pfe
   ===================================================== */
DROP VIEW IF EXISTS vue_consultation_pfe;

CREATE VIEW vue_consultation_pfe AS
SELECT
    p.idPFE,
    p.titre,
    p.etat,
    CONCAT(e.nom,' ',e.prenom) AS etudiant,
    e.classe,
    GROUP_CONCAT(
            CONCAT(enc.nom,' ',enc.prenom,' (',pe.typeEncadrement ,')')
                ORDER BY pe.typeEncadrement
            SEPARATOR ', '
    ) AS encadreurs,
    s.date AS date_soutenance,
    s.salle,
    s.note
FROM PFE p
         JOIN ETUDIANT e ON p.idEtudiant = e.idEtudiant
         LEFT JOIN PFE_ENCADREUR pe ON p.idPFE = pe.idPFE
         LEFT JOIN ENCADREUR enc ON pe.idEncadreur = enc.idEncadreur
         LEFT JOIN SOUTENANCE s ON p.idPFE = s.idPFE
GROUP BY p.idPFE;

/* =====================================================
   VIEW: vue_consultation_encadreurs
   ===================================================== */
DROP VIEW IF EXISTS vue_consultation_encadreurs;

CREATE VIEW vue_consultation_encadreurs AS
SELECT
    enc.idEncadreur,
    CONCAT(enc.nom,' ',enc.prenom) AS encadreur,
    enc.grade,
    enc.email,
    COUNT(DISTINCT pe.idPFE) AS nombre_pfe
FROM ENCADREUR enc
         LEFT JOIN PFE_ENCADREUR pe ON enc.idEncadreur = pe.idEncadreur
GROUP BY enc.idEncadreur;

/* =====================================================
   FINAL CHECK
   ===================================================== */
SHOW FULL TABLES;
