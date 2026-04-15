-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1:3306
-- Généré le : mer. 11 mars 2026 à 22:33
-- Version du serveur : 9.1.0
-- Version de PHP : 8.3.14

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `biblio`
--

-- --------------------------------------------------------

--
-- Structure de la table `adherents`
--

DROP TABLE IF EXISTS `adherents`;
CREATE TABLE IF NOT EXISTS `adherents` (
  `id` int NOT NULL AUTO_INCREMENT,
  `code_adherent` varchar(30) NOT NULL,
  `nom` varchar(100) NOT NULL,
  `prenom` varchar(100) NOT NULL,
  `adresse` varchar(255) DEFAULT NULL,
  `type_id` int DEFAULT NULL,
  `status` enum('ACTIF','INACTIF') DEFAULT 'ACTIF',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code_adherent` (`code_adherent`),
  KEY `type_id` (`type_id`)
) ENGINE=MyISAM AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `adherents`
--

INSERT INTO `adherents` (`id`, `code_adherent`, `nom`, `prenom`, `adresse`, `type_id`, `status`) VALUES
(2, 'ETD-01', 'Hien', 'Sié Armel Frédéric', 'Secteur 20', 1, 'ACTIF'),
(3, 'ENS-01', 'Traoré', 'Salif', 'Secteur 1', 2, 'ACTIF');

-- --------------------------------------------------------

--
-- Structure de la table `emprunts`
--

DROP TABLE IF EXISTS `emprunts`;
CREATE TABLE IF NOT EXISTS `emprunts` (
  `id` int NOT NULL AUTO_INCREMENT,
  `adherent_id` int DEFAULT NULL,
  `livre_id` int DEFAULT NULL,
  `date_emprunt` date NOT NULL,
  `date_retour_prevue` date NOT NULL,
  `date_retour` date DEFAULT NULL,
  `status` enum('EN_COURS','RENDU','EN_RETARD') DEFAULT 'EN_COURS',
  PRIMARY KEY (`id`),
  KEY `adherent_id` (`adherent_id`),
  KEY `livre_id` (`livre_id`)
) ENGINE=MyISAM AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `emprunts`
--

INSERT INTO `emprunts` (`id`, `adherent_id`, `livre_id`, `date_emprunt`, `date_retour_prevue`, `date_retour`, `status`) VALUES
(1, 2, 4, '2026-03-09', '2026-03-16', NULL, 'EN_COURS'),
(2, 2, 3, '2026-03-09', '2026-03-16', '2026-03-09', 'RENDU');

-- --------------------------------------------------------

--
-- Structure de la table `livres`
--

DROP TABLE IF EXISTS `livres`;
CREATE TABLE IF NOT EXISTS `livres` (
  `id` int NOT NULL AUTO_INCREMENT,
  `code_isbn` varchar(50) NOT NULL,
  `titre` varchar(255) NOT NULL,
  `domaine` enum('Scientifique','Litteraire') NOT NULL,
  `auteur` varchar(150) DEFAULT NULL,
  `editeur` varchar(150) DEFAULT NULL,
  `date_edition` date DEFAULT NULL,
  `nb_exemplaires` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code_isbn`)
) ENGINE=MyISAM AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `livres`
--

INSERT INTO `livres` (`id`, `code_isbn`, `titre`, `domaine`, `auteur`, `editeur`, `date_edition`, `nb_exemplaires`) VALUES
(3, '2-91591-11-1', 'Les sept douleurs', 'Litteraire', 'William Combary', 'les presses africaine', '2020-01-01', 5),
(4, '978-2-266-13108-7', 'Les bouts de bois de Dieu', 'Litteraire', 'Ousmane Sambene', 'CPI', '1960-01-01', 2);

-- --------------------------------------------------------

--
-- Structure de la table `role`
--

DROP TABLE IF EXISTS `role`;
CREATE TABLE IF NOT EXISTS `role` (
  `id_role` int NOT NULL AUTO_INCREMENT,
  `nom_role` varchar(50) NOT NULL,
  `desciption` text,
  PRIMARY KEY (`id_role`)
) ENGINE=MyISAM AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `role`
--

INSERT INTO `role` (`id_role`, `nom_role`, `desciption`) VALUES
(1, 'Admin', 'Accès total au système'),
(2, 'Bibliothecaire', 'Gestion quotidien des emprunts et membres');

-- --------------------------------------------------------

--
-- Structure de la table `types_adherent`
--

DROP TABLE IF EXISTS `types_adherent`;
CREATE TABLE IF NOT EXISTS `types_adherent` (
  `id` int NOT NULL AUTO_INCREMENT,
  `libelle` varchar(50) NOT NULL,
  `max_emprunts` int NOT NULL,
  `duree_pret` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `types_adherent`
--

INSERT INTO `types_adherent` (`id`, `libelle`, `max_emprunts`, `duree_pret`) VALUES
(1, 'Etudiant', 2, 7),
(2, 'Enseignant', 3, 21),
(3, 'Visiteur', 1, 7);

-- --------------------------------------------------------

--
-- Structure de la table `utilisateurs`
--

DROP TABLE IF EXISTS `utilisateurs`;
CREATE TABLE IF NOT EXISTS `utilisateurs` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_role` int DEFAULT NULL,
  `nom_utilisateur` varchar(50) NOT NULL,
  `prenom_utilisateur` varchar(255) DEFAULT 'super',
  `login` varchar(100) DEFAULT 'admin',
  `mot_de_passe` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `nom_utilisateur` (`nom_utilisateur`),
  KEY `fk_role` (`id_role`)
) ENGINE=MyISAM AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `utilisateurs`
--

INSERT INTO `utilisateurs` (`id`, `id_role`, `nom_utilisateur`, `prenom_utilisateur`, `login`, `mot_de_passe`) VALUES
(1, 1, 'admin', 'super', 'admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918'),
(2, 2, 'Hien', 'Armel', 'hien', '9e77efec0676269d818bacef8fc19ec6fc3d03fef38428a0e58b9f640d02a99a');
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
