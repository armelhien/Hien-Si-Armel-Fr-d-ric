package biblio.dao;

import biblio.models.Adherent;
import biblio.models.Emprunt;
import biblio.models.Livre;
import biblio.models.TypeAdherent;
import biblio.utils.DataBaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * EMPRUNT DAO
 * Toutes les opérations base de données pour les emprunts.
 * Gère les contraintes : limite, retards, disponibilité.
 */
public class EmpruntDao {

    // ── SQL DE BASE avec JOIN adhérent + livre ────────────────────────────────
    private static final String SQL_SELECT =
        "SELECT e.*, " +
        "a.code_adherent, a.nom, a.prenom, a.adresse, a.status as statut_adherent, " +
        "ta.id as type_id, ta.libelle, ta.max_emprunts, ta.duree_pret, " +
        "l.code_isbn, l.titre, l.auteur, l.domaine, l.editeur, l.date_edition, l.nb_exemplaires " +
        "FROM emprunts e " +
        "JOIN adherents a ON e.adherent_id = a.id " +
        "JOIN types_adherent ta ON a.type_id = ta.id " +
        "JOIN livres l ON e.livre_id = l.id ";

    // ── RÉSULTATS ─────────────────────────────────────────────────────────────

    /**
     * Retourne tous les emprunts triés par date décroissante.
     */
    public static List<Emprunt> getAll() {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = SQL_SELECT + "ORDER BY e.date_emprunt DESC";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                emprunts.add(mapper(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAll emprunts : " + e.getMessage());
        }
        return emprunts;
    }

    /**
     * Retourne uniquement les emprunts EN_COURS et EN_RETARD.
     * @return 
     */
    public static List<Emprunt> getActifs() {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = SQL_SELECT + "WHERE e.status IN ('EN_COURS','EN_RETARD') ORDER BY e.date_retour_prevue ASC";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                emprunts.add(mapper(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getActifs emprunts : " + e.getMessage());
        }
        return emprunts;
    }

    /**
     * Retourne les emprunts d'un adhérent spécifique.
     * @param adherentId
     * @return 
     */
    public static List<Emprunt> getByAdherent(int adherentId) {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = SQL_SELECT + "WHERE e.adherent_id = ? ORDER BY e.date_emprunt DESC";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, adherentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                emprunts.add(mapper(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getByAdherent : " + e.getMessage());
        }
        return emprunts;
    }

    /**
     * Retourne les retardataires (EN_RETARD).
     * @return 
     */
    public static List<Emprunt> getRetardataires() {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = SQL_SELECT + "WHERE e.status = 'EN_RETARD' ORDER BY e.date_retour_prevue ASC";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                emprunts.add(mapper(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getRetardataires : " + e.getMessage());
        }
        return emprunts;
    }

    // ── STATISTIQUES PAR ADHÉRENT ─────────────────────────────────────────────

    /**
     * Retourne les stats d'un adhérent : [total, en_cours, en_retard]
     * @param adherentId
     * @return 
     */
    public static int[] getStatsAdherent(int adherentId) {
        int[] stats = {0, 0, 0}; // [total, en_cours, en_retard]
        String sql = "SELECT " +
                     "COUNT(*) as total, " +
                     "SUM(CASE WHEN status = 'EN_COURS' THEN 1 ELSE 0 END) as en_cours, " +
                     "SUM(CASE WHEN status = 'EN_RETARD' THEN 1 ELSE 0 END) as en_retard " +
                     "FROM emprunts WHERE adherent_id = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, adherentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                stats[0] = rs.getInt("total");
                stats[1] = rs.getInt("en_cours");
                stats[2] = rs.getInt("en_retard");
            }
        } catch (SQLException e) {
            System.err.println("Erreur getStatsAdherent : " + e.getMessage());
        }
        return stats;
    }

    // ── VÉRIFICATIONS AVANT EMPRUNT ───────────────────────────────────────────

    /**
     * Vérifie si un adhérent peut emprunter.
     * Retourne null si OK, sinon retourne le message d'erreur.
     * @param adherentId
     * @return 
     */
    public static String verifierDroitEmprunt(int adherentId) {
        try {
            Connection con = DataBaseConnection.getConnection();

            // 1. Vérifier que l'adhérent est ACTIF
            String sqlStatut = "SELECT a.status, ta.max_emprunts " +
                               "FROM adherents a JOIN types_adherent ta ON a.type_id = ta.id " +
                               "WHERE a.id = ?";
            PreparedStatement ps = con.prepareStatement(sqlStatut);
            ps.setInt(1, adherentId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return "Adhérent introuvable.";

            String statut = rs.getString("status");
            int maxEmprunts = rs.getInt("max_emprunts");

            if ("INACTIF".equalsIgnoreCase(statut)) {
                return "Cet adhérent est INACTIF. Il ne peut pas emprunter.";
            }

            // 2. Vérifier s'il a des retards
            String sqlRetard = "SELECT COUNT(*) FROM emprunts WHERE adherent_id = ? AND status = 'EN_RETARD'";
            PreparedStatement ps2 = con.prepareStatement(sqlRetard);
            ps2.setInt(1, adherentId);
            ResultSet rs2 = ps2.executeQuery();
            rs2.next();
            if (rs2.getInt(1) > 0) {
                return "Cet adhérent a des emprunts EN RETARD. Il doit régulariser sa situation.";
            }

            // 3. Vérifier la limite d'emprunts
            String sqlLimite = "SELECT COUNT(*) FROM emprunts WHERE adherent_id = ? AND status IN ('EN_COURS','EN_RETARD')";
            PreparedStatement ps3 = con.prepareStatement(sqlLimite);
            ps3.setInt(1, adherentId);
            ResultSet rs3 = ps3.executeQuery();
            rs3.next();
            int nbEnCours = rs3.getInt(1);

            if (nbEnCours >= maxEmprunts) {
                return "Limite atteinte : cet adhérent a déjà " + nbEnCours + "/" + maxEmprunts + " emprunts en cours.";
            }

        } catch (SQLException e) {
            System.err.println("Erreur verifierDroitEmprunt : " + e.getMessage());
            return "Erreur lors de la vérification.";
        }
        return null; // null = OK, peut emprunter
    }

    // ── OPÉRATIONS CRUD ───────────────────────────────────────────────────────

    /**
     * Crée un nouvel emprunt après vérifications.
     * Retourne null si succès, sinon le message d'erreur.
     * @param adherentId
     * @param livreId
     * @return 
     */
    public static String emprunter(int adherentId, int livreId) {
        try {
            Connection con = DataBaseConnection.getConnection();

            // Vérifier droit emprunt
            String erreur = verifierDroitEmprunt(adherentId);
            if (erreur != null) return erreur;

            // Vérifier disponibilité du livre
            String sqlDispo = "SELECT nb_exemplaires, " +
                              "(nb_exemplaires - (SELECT COUNT(*) FROM emprunts WHERE livre_id = ? AND status IN ('EN_COURS','EN_RETARD'))) as dispo " +
                              "FROM livres WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sqlDispo);
            ps.setInt(1, livreId);
            ps.setInt(2, livreId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next() || rs.getInt("dispo") <= 0) {
                return "Ce livre n'est pas disponible actuellement.";
            }

            // Récupérer la durée de prêt du type de l'adhérent
            String sqlDuree = "SELECT ta.duree_pret FROM adherents a " +
                              "JOIN types_adherent ta ON a.type_id = ta.id WHERE a.id = ?";
            PreparedStatement ps2 = con.prepareStatement(sqlDuree);
            ps2.setInt(1, adherentId);
            ResultSet rs2 = ps2.executeQuery();
            rs2.next();
            int dureePret = rs2.getInt("duree_pret");

            // Calculer les dates
            Date dateEmprunt = Date.valueOf(LocalDate.now());
            Date dateRetourPrevue = Date.valueOf(LocalDate.now().plusDays(dureePret));

            // Insérer l'emprunt
            String sqlInsert = "INSERT INTO emprunts (adherent_id, livre_id, date_emprunt, date_retour_prevue, status) " +
                               "VALUES (?, ?, ?, ?, 'EN_COURS')";
            PreparedStatement ps3 = con.prepareStatement(sqlInsert);
            ps3.setInt(1, adherentId);
            ps3.setInt(2, livreId);
            ps3.setDate(3, dateEmprunt);
            ps3.setDate(4, dateRetourPrevue);
            ps3.executeUpdate();

            return null; // succès

        } catch (SQLException e) {
            System.err.println("Erreur emprunter : " + e.getMessage());
            return "Erreur lors de l'enregistrement de l'emprunt.";
        }
    }

    /**
     * Enregistre le retour d'un livre.
     * Met le status à RENDU et enregistre la date de retour.
     * @param empruntId
     * @return 
     */
    public static boolean retourner(int empruntId) {
        String sql = "UPDATE emprunts SET date_retour = ?, status = 'RENDU' WHERE id = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, Date.valueOf(LocalDate.now()));
            ps.setInt(2, empruntId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur retourner : " + e.getMessage());
            return false;
        }
    }

    /**
     * Vérifie et met à jour les retards au démarrage.
     * Passe à EN_RETARD tous les emprunts EN_COURS dont date_retour_prevue < aujourd'hui.
     */
    public static void verifierRetards() {
        String sql = "UPDATE emprunts SET status = 'EN_RETARD' " +
                     "WHERE status = 'EN_COURS' AND date_retour_prevue < ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, Date.valueOf(LocalDate.now()));
            int nb = ps.executeUpdate();
            if (nb > 0) {
                System.out.println(nb + " emprunt(s) passé(s) EN_RETARD.");
            }
        } catch (SQLException e) {
            System.err.println("Erreur verifierRetards : " + e.getMessage());
        }
    }

    // ── MAPPER ────────────────────────────────────────────────────────────────

    private static Emprunt mapper(ResultSet rs) throws SQLException {
        // Type adhérent
        TypeAdherent type = new TypeAdherent();
        type.setId(rs.getInt("type_id"));
        type.setLibelle(rs.getString("libelle"));
        type.setMaxEmprunts(rs.getInt("max_emprunts"));
        type.setDureePret(rs.getInt("duree_pret"));

        // Adhérent
        Adherent a = new Adherent();
        a.setId(rs.getInt("adherent_id"));
        a.setCodeAdherent(rs.getString("code_adherent"));
        a.setNom(rs.getString("nom"));
        a.setPrenom(rs.getString("prenom"));
        a.setAdresse(rs.getString("adresse"));
        a.setStatus(rs.getString("statut_adherent"));
        a.setType(type);

        // Livre
        Livre l = new Livre();
        l.setId(rs.getInt("livre_id"));
        l.setCodeIsbn(rs.getString("code_isbn"));
        l.setTitre(rs.getString("titre"));
        l.setAuteur(rs.getString("auteur"));
        l.setEditeur(rs.getString("editeur"));
        l.setNbExemplaires(rs.getInt("nb_exemplaires"));

        // Emprunt
        Emprunt e = new Emprunt();
        e.setId(rs.getInt("id"));
        e.setAdherentId(rs.getInt("adherent_id"));
        e.setLivreId(rs.getInt("livre_id"));
        e.setDateEmprunt(rs.getDate("date_emprunt"));
        e.setDateRetourPrevue(rs.getDate("date_retour_prevue"));
        e.setDateRetour(rs.getDate("date_retour"));
        e.setStatus(Emprunt.Status.valueOf(rs.getString("status")));
        e.setAdherent(a);
        e.setLivre(l);
        return e;
    }
}