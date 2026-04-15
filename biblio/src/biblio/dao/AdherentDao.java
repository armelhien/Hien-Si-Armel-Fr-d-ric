package biblio.dao;

import biblio.models.Adherent;
import biblio.models.TypeAdherent;
import biblio.utils.DataBaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ADHERENT DAO
 * Toutes les opérations base de données pour les adhérents.
 * Fait un JOIN avec types_adherents pour récupérer le type complet.
 */
public class AdherentDao {

    // ── SQL DE BASE avec JOIN ─────────────────────────────────────────────────
    private static final String SQL_SELECT =
        "SELECT a.*, t.id as type_id, t.libelle, t.max_emprunts, t.duree_pret " +
        "FROM adherents a " +
        "LEFT JOIN types_adherent t ON a.type_id = t.id ";

    /**
     * Retourne tous les adhérents triés par nom.
     * @return 
     */
    public static List<Adherent> getAll() {
        List<Adherent> adherents = new ArrayList<>();
        String sql = SQL_SELECT + "ORDER BY a.nom";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                adherents.add(mapper(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAll adhérents : " + e.getMessage());
        }
        return adherents;
    }

    /**
     * Recherche des adhérents par nom, prénom ou code.
     * @param motCle
     * @return 
     */
    public static List<Adherent> rechercher(String motCle) {
        List<Adherent> adherents = new ArrayList<>();
        String sql = SQL_SELECT +
                "WHERE a.nom LIKE ? OR a.prenom LIKE ? OR a.code_adherent LIKE ? " +
                "ORDER BY a.nom";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            String mc = "%" + motCle + "%";
            ps.setString(1, mc);
            ps.setString(2, mc);
            ps.setString(3, mc);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                adherents.add(mapper(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur rechercher adhérents : " + e.getMessage());
        }
        return adherents;
    }

    /**
     * Ajoute un nouvel adhérent.
     * @param a
     * @return 
     */
    public static boolean ajouter(Adherent a) {
        String sql = "INSERT INTO adherents (code_adherent, nom, prenom, adresse, type_id, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, a.getCodeAdherent());
            ps.setString(2, a.getNom());
            ps.setString(3, a.getPrenom());
            ps.setString(4, a.getAdresse());
            ps.setInt(5, a.getType().getId());
            ps.setString(6, "ACTIF"); // Par défaut ACTIF à la création
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur ajouter adhérent : " + e.getMessage());
            return false;
        }
    }

    /**
     * Modifie un adhérent existant.
     * @param a
     * @return 
     */
    public static boolean modifier(Adherent a) {
        String sql = "UPDATE adherents SET code_adherent=?, nom=?, prenom=?, adresse=?, type_id=?, status=? " +
                     "WHERE id=?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, a.getCodeAdherent());
            ps.setString(2, a.getNom());
            ps.setString(3, a.getPrenom());
            ps.setString(4, a.getAdresse());
            ps.setInt(5, a.getType().getId());
            ps.setString(6, a.getStatus());
            ps.setInt(7, a.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur modifier adhérent : " + e.getMessage());
            return false;
        }
    }

    /**
     * Supprime un adhérent par son id.
     * @param id
     * @return 
     */
    public static boolean supprimer(int id) {
        String sql = "DELETE FROM adherents WHERE id=?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur supprimer adhérent : (Peut-être des emprunts associés) " + e.getMessage());
            return false;
        }
    }

    /**
     * Retourne tous les types d'adhérents (pour le JComboBox).
     * @return 
     */
    public static List<TypeAdherent> getAllTypes() {
        List<TypeAdherent> types = new ArrayList<>();
        String sql = "SELECT * FROM types_adherent ORDER BY libelle";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TypeAdherent t = new TypeAdherent();
                t.setId(rs.getInt("id"));
                t.setLibelle(rs.getString("libelle"));
                t.setMaxEmprunts(rs.getInt("max_emprunts"));
                t.setDureePret(rs.getInt("duree_pret"));
                types.add(t);
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAllTypes : " + e.getMessage());
        }
        return types;
    }

    // ── MAPPER ────────────────────────────────────────────────────────────────

    private static Adherent mapper(ResultSet rs) throws SQLException {
        // Mapper le type
        TypeAdherent type = new TypeAdherent();
        type.setId(rs.getInt("type_id"));
        type.setLibelle(rs.getString("libelle"));
        type.setMaxEmprunts(rs.getInt("max_emprunts"));
        type.setDureePret(rs.getInt("duree_pret"));

        // Mapper l'adhérent
        Adherent a = new Adherent();
        a.setId(rs.getInt("id"));
        a.setCodeAdherent(rs.getString("code_adherent"));
        a.setNom(rs.getString("nom"));
        a.setPrenom(rs.getString("prenom"));
        a.setAdresse(rs.getString("adresse"));
        a.setType(type);
        a.setStatus(rs.getString("status"));
        return a;
    }
}