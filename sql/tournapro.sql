-- =====================================================================
-- TournaPro : création de la base MySQL/MariaDB et données de démonstration.
--
-- ATTENTION : ce script SUPPRIME les tables existantes (réinitialisation).
-- Exécution (depuis la racine du projet) :
--   mysql -u root --default-character-set=utf8mb4 < sql/tournapro.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS tournapro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Utilisateur dédié à l'application (utilisé par hibernate.cfg.xml et JDBC)
CREATE USER IF NOT EXISTS 'tournapro'@'localhost' IDENTIFIED BY 'tournapro';
CREATE USER IF NOT EXISTS 'tournapro'@'127.0.0.1' IDENTIFIED BY 'tournapro';
GRANT ALL PRIVILEGES ON tournapro.* TO 'tournapro'@'localhost';
GRANT ALL PRIVILEGES ON tournapro.* TO 'tournapro'@'127.0.0.1';
FLUSH PRIVILEGES;

USE tournapro;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS matchs, inscriptions, membres_equipe, equipes, joueurs, participants, tournois;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- STRUCTURE
-- Héritage Participant -> Joueur / Equipe : une table par niveau (JOINED).
-- Les colonnes id des sous-tables sont aussi des clés étrangères vers participants.id.
-- ---------------------------------------------------------------------

CREATE TABLE participants (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    code             VARCHAR(30)  NOT NULL UNIQUE,   -- licence (LIC-88412) ou code équipe (EQ-101)
    nom              VARCHAR(100) NOT NULL,
    sport            VARCHAR(30)  NOT NULL,
    date_inscription DATE         NOT NULL
) ENGINE=InnoDB;

CREATE TABLE joueurs (
    id            BIGINT PRIMARY KEY,
    prenom        VARCHAR(100) NOT NULL,
    courriel      VARCHAR(150),
    telephone     VARCHAR(30),
    club          VARCHAR(150),
    date_naissance DATE,
    CONSTRAINT fk_joueur_participant FOREIGN KEY (id) REFERENCES participants(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE equipes (
    id           BIGINT PRIMARY KEY,
    club         VARCHAR(150),
    capitaine_id BIGINT NULL,
    CONSTRAINT fk_equipe_participant FOREIGN KEY (id) REFERENCES participants(id) ON DELETE CASCADE,
    CONSTRAINT fk_equipe_capitaine FOREIGN KEY (capitaine_id) REFERENCES joueurs(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Relation many-to-many : effectif d'une équipe
CREATE TABLE membres_equipe (
    equipe_id BIGINT NOT NULL,
    joueur_id BIGINT NOT NULL,
    PRIMARY KEY (equipe_id, joueur_id),
    CONSTRAINT fk_membre_equipe FOREIGN KEY (equipe_id) REFERENCES equipes(id) ON DELETE CASCADE,
    CONSTRAINT fk_membre_joueur FOREIGN KEY (joueur_id) REFERENCES joueurs(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE tournois (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    code               VARCHAR(20)  NOT NULL UNIQUE,  -- ex. TRN-2026-01
    nom                VARCHAR(150) NOT NULL,
    description        TEXT,
    sport              VARCHAR(30)  NOT NULL,
    format             VARCHAR(30)  NOT NULL,
    type_participation VARCHAR(20)  NOT NULL,
    date_debut         DATE         NOT NULL,
    date_fin           DATE         NOT NULL,
    capacite_max       INT          NOT NULL,
    lieu               VARCHAR(150),
    statut             VARCHAR(20)  NOT NULL,
    CONSTRAINT chk_tournoi_dates CHECK (date_fin > date_debut),
    CONSTRAINT chk_tournoi_capacite CHECK (capacite_max >= 2)
) ENGINE=InnoDB;

-- Inscriptions : un participant ne peut être inscrit qu'une fois au même tournoi
CREATE TABLE inscriptions (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    tournoi_id       BIGINT NOT NULL,
    participant_id   BIGINT NOT NULL,
    date_inscription DATE   NOT NULL,
    UNIQUE KEY uk_inscription (tournoi_id, participant_id),
    CONSTRAINT fk_inscription_tournoi FOREIGN KEY (tournoi_id) REFERENCES tournois(id) ON DELETE CASCADE,
    CONSTRAINT fk_inscription_participant FOREIGN KEY (participant_id) REFERENCES participants(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Matchs : participant2 et participant1 peuvent être vides (en attente du tour précédent)
CREATE TABLE matchs (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    code            VARCHAR(20) NOT NULL UNIQUE,   -- ex. M-412
    tournoi_id      BIGINT      NOT NULL,
    tour            INT         NOT NULL,
    position        INT         NOT NULL,
    participant1_id BIGINT NULL,
    participant2_id BIGINT NULL,
    score1          INT         NOT NULL DEFAULT 0,
    score2          INT         NOT NULL DEFAULT 0,
    statut          VARCHAR(20) NOT NULL,
    date_heure      DATETIME NULL,
    terrain         VARCHAR(100),
    CONSTRAINT chk_match_score1 CHECK (score1 BETWEEN 0 AND 999),
    CONSTRAINT chk_match_score2 CHECK (score2 BETWEEN 0 AND 999),
    CONSTRAINT fk_match_tournoi FOREIGN KEY (tournoi_id) REFERENCES tournois(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_participant1 FOREIGN KEY (participant1_id) REFERENCES participants(id) ON DELETE SET NULL,
    CONSTRAINT fk_match_participant2 FOREIGN KEY (participant2_id) REFERENCES participants(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- DONNÉES DE DÉMONSTRATION (cohérentes avec les écrans Stitch)
-- Les classements ne sont PAS stockés : ils sont calculés à partir des matchs validés.
-- ---------------------------------------------------------------------

-- Joueurs (participants 1 à 20)
INSERT INTO participants (id, code, nom, sport, date_inscription) VALUES
 (1,  'LIC-88412', 'Moreau',     'TENNIS',      '2025-09-02'),
 (2,  'LIC-88419', 'Petit',      'BADMINTON',   '2025-09-05'),
 (3,  'LIC-88504', 'Bernard',    'TENNIS',      '2025-09-10'),
 (4,  'LIC-88621', 'Mercier',    'FUTSAL',      '2025-09-15'),
 (5,  'LIC-88702', 'Garnier',    'BADMINTON',   '2025-09-20'),
 (6,  'LIC-88730', 'Fabre',      'TENNIS',      '2025-09-22'),
 (7,  'LIC-88755', 'Duval',      'TENNIS',      '2025-10-01'),
 (8,  'LIC-88760', 'Vasseur',    'TENNIS',      '2025-10-03'),
 (9,  'LIC-88770', 'Laurent',    'TENNIS',      '2025-10-05'),
 (10, 'LIC-88801', 'Girard',     'FUTSAL',      '2025-10-10'),
 (11, 'LIC-88802', 'Bouzid',     'BASKET_3X3',  '2025-10-12'),
 (12, 'LIC-88803', 'Fontaine',   'BASKET_3X3',  '2025-10-14'),
 (13, 'LIC-88804', 'Chevalier',  'FUTSAL',      '2025-10-15'),
 (14, 'LIC-88805', 'Benali',     'FUTSAL',      '2025-10-18'),
 (15, 'LIC-88806', 'Lefebvre',   'FUTSAL',      '2025-10-20'),
 (16, 'LIC-88807', 'Roux',       'FUTSAL',      '2025-10-21'),
 (17, 'LIC-88808', 'Mallet',     'FUTSAL',      '2025-10-25'),
 (18, 'LIC-88809', 'Haddad',     'FUTSAL',      '2025-10-27'),
 (19, 'LIC-88811', 'Martin',     'TENNIS',      '2025-11-02'),
 (20, 'LIC-88812', 'Rey',        'TENNIS',      '2025-11-03');

INSERT INTO joueurs (id, prenom, courriel, telephone, club, date_naissance) VALUES
 (1,  'Lucas',     'l.moreau@poly-lyon.fr',        '06 12 34 56 78', 'AS Polytechnique Lyon',  '1999-03-12'),
 (2,  'Camille',   'c.petit@ucb-badminton.fr',     '06 23 45 67 89', 'UCB Badminton Club',     '2001-07-21'),
 (3,  'Théo',      't.bernard@insa-lyon.fr',       '06 34 56 78 90', 'INSA Tennis',            '2000-01-08'),
 (4,  'Hugo',      'h.mercier@insa-lyon.fr',       '06 45 67 89 01', 'INSA Lyon Futsal',       '1998-11-30'),
 (5,  'Manon',     'm.garnier@univ-lyon1.fr',      '06 56 78 90 12', 'Lyon 1 Badminton',       '2002-05-14'),
 (6,  'Romain',    'r.fabre@univ-lyon1.fr',        '06 67 89 01 23', 'Lyon 1 Tennis',          '2000-09-03'),
 (7,  'Antoine',   'a.duval@insa-lyon.fr',         '06 78 90 12 34', 'INSA Tennis',            '2001-02-17'),
 (8,  'Sarah',     's.vasseur@univ-lyon2.fr',      '06 89 01 23 45', 'Université Lyon 2',      '2000-12-09'),
 (9,  'Pierre',    'p.laurent@univ-lyon3.fr',      '06 90 12 34 56', 'Université Lyon 3',      '1999-06-25'),
 (10, 'Nathan',    'n.girard@polytech-nantes.fr',  '06 01 23 45 67', 'Polytech Nantes',        '2001-04-04'),
 (11, 'Yanis',     'y.bouzid@stade-toulousain.fr', '06 11 22 33 44', 'Stade Toulousain U',     '2000-08-19'),
 (12, 'Claire',    'c.fontaine@u-bordeaux.fr',     '06 22 33 44 55', 'Université de Bordeaux', '2002-10-27'),
 (13, 'Antoine',   'a.chevalier@insa-lyon.fr',     '06 33 44 55 66', 'INSA Lyon Futsal',       '2001-01-11'),
 (14, 'Mehdi',     'm.benali@insa-lyon.fr',        '06 44 55 66 77', 'INSA Lyon Futsal',       '2000-03-22'),
 (15, 'Thomas',    't.lefebvre@centrale-supelec.fr','06 55 66 77 88','CentraleSupélec',        '1999-12-02'),
 (16, 'Julien',    'j.roux@centrale-supelec.fr',   '06 66 77 88 99', 'CentraleSupélec',        '2001-06-06'),
 (17, 'Adrien',    'a.mallet@grenoble-inp.fr',     '06 77 88 99 00', 'Grenoble INP',           '2000-05-30'),
 (18, 'Karim',     'k.haddad@grenoble-inp.fr',     '06 88 99 00 11', 'Grenoble INP',           '2001-09-15'),
 (19, 'Léa',       'l.martin@poly-lyon.fr',        '06 99 00 11 22', 'AS Polytechnique Lyon',  '2002-04-18'),
 (20, 'Hugo',      'h.rey@ucb-tennis.fr',          '06 10 20 30 40', 'UCB Tennis Club',        '2000-11-11');

-- Équipes (participants 101 à 106)
INSERT INTO participants (id, code, nom, sport, date_inscription) VALUES
 (101, 'EQ-101', 'INSA Lyon Futsal',          'FUTSAL',     '2025-09-15'),
 (102, 'EQ-104', 'Polytech Nantes FC',        'FUTSAL',     '2025-10-10'),
 (103, 'EQ-106', 'CentraleSupélec Futsal',    'FUTSAL',     '2025-10-20'),
 (104, 'EQ-109', 'Grenoble INP United',       'FUTSAL',     '2025-10-25'),
 (105, 'EQ-120', 'Stade Toulousain U 3×3',    'BASKET_3X3', '2025-10-12'),
 (106, 'EQ-121', 'Bordeaux Université Basket','BASKET_3X3', '2025-10-14');

INSERT INTO equipes (id, club, capitaine_id) VALUES
 (101, 'INSA Lyon',         4),
 (102, 'Polytech Nantes',   10),
 (103, 'CentraleSupélec',   15),
 (104, 'Grenoble INP',      17),
 (105, 'Stade Toulousain',  11),
 (106, 'Université de Bordeaux', 12);

INSERT INTO membres_equipe (equipe_id, joueur_id) VALUES
 (101, 4), (101, 13), (101, 14),
 (102, 10),
 (103, 15), (103, 16),
 (104, 17), (104, 18),
 (105, 11),
 (106, 12);

-- Tournois
INSERT INTO tournois (id, code, nom, description, sport, format, type_participation, date_debut, date_fin, capacite_max, lieu, statut) VALUES
 (1, 'TRN-2026-01', 'Open Universitaire de Tennis',
     'Tableau à élimination directe ouvert aux licenciés universitaires.',
     'TENNIS', 'ELIMINATION_DIRECTE', 'INDIVIDUEL', '2026-12-15', '2026-12-30', 8,
     'Complexe Lyon Gerland', 'EN_COURS'),
 (2, 'TRN-2026-02', 'Coupe Nationale Futsal',
     'Championnat à toutes rencontres entre équipes universitaires.',
     'FUTSAL', 'CHAMPIONNAT', 'EQUIPE', '2026-12-01', '2026-12-20', 4,
     'Halle B', 'EN_COURS'),
 (3, 'TRN-2026-03', 'Ligue Régionale Basket 3×3',
     'Poules de basket 3×3 : inscriptions ouvertes.',
     'BASKET_3X3', 'CHAMPIONNAT', 'EQUIPE', '2026-12-26', '2027-01-10', 16,
     'Gymnase Nord', 'INSCRIPTIONS'),
 (4, 'TRN-2025-19', 'Critérium d''Automne Tennis',
     'Finale disputée, édition archivée.',
     'TENNIS', 'ELIMINATION_DIRECTE', 'INDIVIDUEL', '2025-11-01', '2025-11-18', 2,
     'Court Central', 'TERMINE');

-- Inscriptions
INSERT INTO inscriptions (tournoi_id, participant_id, date_inscription) VALUES
 (1, 1, '2026-11-20'), (1, 3, '2026-11-20'), (1, 6, '2026-11-21'), (1, 7, '2026-11-21'),
 (1, 8, '2026-11-22'), (1, 9, '2026-11-22'), (1, 19, '2026-11-25'), (1, 20, '2026-11-25'),
 (2, 101, '2025-11-20'), (2, 102, '2025-11-20'), (2, 103, '2025-11-21'), (2, 104, '2025-11-21'),
 (3, 105, '2025-12-18'), (3, 106, '2025-12-18'),
 (4, 1, '2025-10-20'), (4, 3, '2025-10-20');

-- Matchs
-- Tennis (élimination directe, quarts de finale) : scores en sets gagnés
INSERT INTO matchs (code, tournoi_id, tour, position, participant1_id, participant2_id, score1, score2, statut, date_heure, terrain) VALUES
 ('M-411', 1, 1, 1, 1, 6, 2, 0, 'VALIDE',     '2026-12-15 10:30:00', 'Court A'),
 ('M-413', 1, 1, 2, 3, 7, 0, 0, 'PROGRAMME',  '2027-01-04 15:15:00', 'Court Central'),
 ('M-415', 1, 1, 3, 8, 9, 0, 0, 'PROGRAMME',  '2027-01-04 16:30:00', 'Court 2'),
 ('M-416', 1, 1, 4, 19, 20, 0, 0, 'PROGRAMME', '2027-01-04 17:30:00', 'Terrain 4');

-- Futsal (championnat : 4 équipes, 6 rencontres)
INSERT INTO matchs (code, tournoi_id, tour, position, participant1_id, participant2_id, score1, score2, statut, date_heure, terrain) VALUES
 ('M-405', 2, 1, 1, 101, 102, 3, 1, 'VALIDE',     '2026-12-10 14:00:00', 'Halle A'),
 ('M-406', 2, 1, 2, 103, 104, 2, 2, 'VALIDE',     '2026-12-10 16:00:00', 'Halle A'),
 ('M-407', 2, 1, 3, 101, 103, 5, 0, 'VALIDE',     '2026-12-12 14:00:00', 'Halle A'),
 ('M-408', 2, 1, 4, 102, 104, 1, 3, 'VALIDE',     '2026-12-12 16:00:00', 'Halle A'),
 ('M-412', 2, 1, 5, 101, 104, 4, 2, 'A_VALIDER',  '2027-01-03 12:00:00', 'Halle B'),
 ('M-409', 2, 1, 6, 102, 103, 0, 0, 'PROGRAMME',  '2027-01-03 14:00:00', 'Halle B');

-- Basket 3×3 (inscriptions ouvertes)
INSERT INTO matchs (code, tournoi_id, tour, position, participant1_id, participant2_id, score1, score2, statut, date_heure, terrain) VALUES
 ('M-414', 3, 1, 1, 105, 106, 0, 0, 'PROGRAMME', '2027-01-05 16:00:00', 'Gymnase Nord');

-- Tennis terminé (finale de l'édition archivée)
INSERT INTO matchs (code, tournoi_id, tour, position, participant1_id, participant2_id, score1, score2, statut, date_heure, terrain) VALUES
 ('M-300', 4, 1, 1, 1, 3, 2, 0, 'VALIDE', '2025-11-18 15:00:00', 'Court Central');
