/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.dao;
import biblio.models.Livre;
import biblio.utils.DataBaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * LIVRE DAO
 * Toutes les opérations base de données pour les livres.
 * CRUD = Create, Read, Update, Delete
 */
public class LivreDao {
    
    /**
     * Retourne tous les livres de la base de données.
     * @return 
     */
    public static List<Livre> getAll(){
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT l.*, " +
                     "(l.nb_exemplaires - (SELECT COUNT(*) FROM emprunts e WHERE e.livre_id = l.id AND e.date_retour IS NULL)) AS nb_dispo " +
                     "FROM livres l ORDER BY l.titre";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement st = con.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while(rs.next()){
                livres.add(mapperLivre(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAll livres : " + e.getMessage());
        }
        return livres;   
    } 
    
    /**
     * Ajoute un nouveau livre dans la base de données.
     * Retourne true si succès, false si échec.
     * @param l
     * @return 
     */
   public static boolean ajouter(Livre l){
        String sql = "INSERT INTO livres(code_isbn, titre, domaine, auteur, editeur, date_edition, nb_exemplaires) " +
                     "VALUES(?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, l.getCodeIsbn());
            ps.setString(2, l.getTitre());
            ps.setString(3, l.getDomaine().name()); // Enum vers String
            ps.setString(4, l.getAuteur());
            ps.setString(5, l.getEditeur());
            ps.setDate(6, l.getDateEdition());      // Date SQL
            ps.setInt(7, l.getNbExemplaires());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur ajouter livre ! " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Modifie un livre existant.
     * Retourne true si succès, false si échec.
     * @param l
     * @return 
     */
     public static boolean modifier(Livre l){
        String sql = "UPDATE livres SET code_isbn=?, titre=?, domaine=?, auteur=?, editeur=?, date_edition=?, nb_exemplaires=? " +
                     "WHERE id=?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, l.getCodeIsbn());
            ps.setString(2, l.getTitre());
            ps.setString(3, l.getDomaine().name());
            ps.setString(4, l.getAuteur());
            ps.setString(5, l.getEditeur());
            ps.setDate(6, l.getDateEdition());
            ps.setInt(7, l.getNbExemplaires());
            ps.setInt(8, l.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur modifier livre ! " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Supprime un livre par son id.
     * Retourne true si succès, false si échec.
     * @param idLivre
     * @return 
     */
    public static boolean supprimer(int idLivre){
        String sql = "DELETE FROM livres WHERE id=?";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idLivre);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Souvent une erreur de clé étrangère (livre déjà emprunté)
            System.err.println("Erreur supprimer livre ! (Peut-être déjà emprunté) " + e.getMessage());
            return false;
        }
    }
           
    /**
     * Recherche des livres par titre ou auteur.
     * @param motCle
     * @return 
     */
    public static List<Livre> rechercher(String motCle){
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT l.*, " +
                     "(l.nb_exemplaires - (SELECT COUNT(*) FROM emprunts e WHERE e.livre_id = l.id AND e.date_retour IS NULL)) AS nb_dispo " +
                     "FROM livres l WHERE l.titre LIKE ? OR l.auteur LIKE ? OR l.code_isbn LIKE ? ORDER BY l.titre";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            String recherche = "%" + motCle + "%";
            ps.setString(1, recherche);
            ps.setString(2, recherche);
            ps.setString(3, recherche);
            ResultSet rs = ps.executeQuery();
             while(rs.next()){
                livres.add(mapperLivre(rs));
             }   
        } catch (SQLException e) {
            System.err.println("Erreur rechercher livre ! " + e.getMessage());
        }
        return livres;
    }
    
     // Méthode utilitaire pour éviter la duplication de code
    private static Livre mapperLivre(ResultSet rs) throws SQLException {
        Livre l = new Livre();
        l.setId(rs.getInt("id"));
        l.setCodeIsbn(rs.getString("code_isbn"));
        l.setTitre(rs.getString("titre"));
        l.setDomaine(Livre.Domaine.valueOf(rs.getString("domaine"))); // String vers Enum
        l.setAuteur(rs.getString("auteur"));
        l.setEditeur(rs.getString("editeur"));
        l.setDateEdition(rs.getDate("date_edition"));
        l.setNbExemplaires(rs.getInt("nb_exemplaires"));
        l.setNbDisponibles(rs.getInt("nb_dispo")); // Récupère le champ calculé
        return l;
    }
}

