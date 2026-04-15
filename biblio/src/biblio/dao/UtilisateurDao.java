package biblio.dao;

import biblio.models.Utilisateur;
import biblio.models.TypeAdherent;
import biblio.utils.DataBaseConnection;
import biblio.utils.PasswordUtils;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UTILISATEUR DAO
 * Adapté au modèle existant : role = String, table "role"
 */
public class UtilisateurDao {

    /**
     * Vérifie le login et mot de passe.
     * Retourne l'utilisateur si trouvé, null sinon.
     * @param login
     * @param mdp
     * @return 
     */
    public static Utilisateur authentifier(String login, String mdp) {
        String mdpH = PasswordUtils.hash(mdp);
        String sql = "SELECT u.*, r.nom_role FROM utilisateurs u " +
                     "JOIN role r ON u.id_role = r.id_role " +
                     "WHERE u.login = ? AND u.mot_de_passe = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, login);
            ps.setString(2, mdpH);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Utilisateur u = new Utilisateur();
                u.setId(rs.getInt("id"));
                u.setNomUtilisateur(rs.getString("nom_utilisateur"));
                u.setPrenomUtilisateur(rs.getString("prenom_utilisateur"));
                u.setLogin(rs.getString("login"));
                u.setRole(rs.getString("nom_role"));
                return u;
            }
        } catch (SQLException e) {
            System.err.println("Erreur authentification : " + e.getMessage());
        }
        return null;
    }

    /**
     * Retourne tous les utilisateurs.
     * @return 
     */
    public static List<Utilisateur> getAll() {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT u.*, r.nom_role FROM utilisateurs u " +
                     "JOIN role r ON u.id_role = r.id_role " +
                     "ORDER BY u.nom_utilisateur";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Utilisateur u = new Utilisateur();
                u.setId(rs.getInt("id"));
                u.setNomUtilisateur(rs.getString("nom_utilisateur"));
                u.setPrenomUtilisateur(rs.getString("prenom_utilisateur"));
                u.setLogin(rs.getString("login"));
                u.setRole(rs.getString("nom_role"));
                liste.add(u);
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAll utilisateurs : " + e.getMessage());
        }
        return liste;
    }

    /**
     * Ajoute un nouvel utilisateur.
     * idRole : l'id du rôle sélectionné dans le JComboBox.
     * @param u
     * @param idRole
     * @return 
     */
    public static boolean ajouter(Utilisateur u, int idRole) {
        String sql = "INSERT INTO utilisateurs (id_role, nom_utilisateur, prenom_utilisateur, login, mot_de_passe) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idRole);
            ps.setString(2, u.getNomUtilisateur());
            ps.setString(3, u.getPrenomUtilisateur());
            ps.setString(4, u.getLogin());
            ps.setString(5, PasswordUtils.hash(u.getMotDePasse()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur ajouter utilisateur : " + e.getMessage());
            return false;
        }
    }

    /**
     * Supprime un utilisateur par son id.
     * @param id
     * @return 
     */
    public static boolean supprimer(int id) {
        String sql = "DELETE FROM utilisateurs WHERE id = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur supprimer utilisateur : " + e.getMessage());
            return false;
        }
    }

    /**
     * Change le mot de passe d'un utilisateur.
     * Vérifie l'ancien MDP avant de changer.
     * Retourne true si succès, false si ancien MDP incorrect.
     * @param id
     * @param ancienMdp
     * @param nouveauMdp
     * @return 
     */
    public static boolean changerMotDePasse(int id, String ancienMdp, String nouveauMdp) {
        String sqlVerif = "SELECT id FROM utilisateurs WHERE id = ? AND mot_de_passe = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sqlVerif);
            ps.setInt(1, id);
            ps.setString(2, PasswordUtils.hash(ancienMdp));
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return false; // Ancien MDP incorrect

            String sqlUpdate = "UPDATE utilisateurs SET mot_de_passe = ? WHERE id = ?";
            PreparedStatement ps2 = con.prepareStatement(sqlUpdate);
            ps2.setString(1, PasswordUtils.hash(nouveauMdp));
            ps2.setInt(2, id);
            return ps2.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur changerMotDePasse : " + e.getMessage());
            return false;
        }
    }

    /**
     * Retourne tous les rôles pour le JComboBox.
     * Chaque élément = [idRole, nomRole]
     * @return 
     */
    public static List<String[]> getAllRoles() {
        List<String[]> roles = new ArrayList<>();
        String sql = "SELECT id_role, nom_role FROM role ORDER BY nom_role";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                roles.add(new String[]{
                    String.valueOf(rs.getInt("id_role")),
                    rs.getString("nom_role")
                });
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAllRoles : " + e.getMessage());
        }
        return roles;
    }

    /**
     * Modifie les paramètres d'un type d'adhérent.
     * @param t
     * @return 
     */
    public static boolean modifierTypeAdherent(TypeAdherent t) {
        String sql = "UPDATE types_adherent SET max_emprunts = ?, duree_pret = ? WHERE id = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, t.getMaxEmprunts());
            ps.setInt(2, t.getDureePret());
            ps.setInt(3, t.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur modifierTypeAdherent : " + e.getMessage());
            return false;
        }
    }
}