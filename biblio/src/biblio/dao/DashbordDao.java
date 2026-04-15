/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.dao;
import biblio.utils.DataBaseConnection;
import java.sql.*;
/**
 *
 * @author SYST
 */
public class DashbordDao {
    //Compte le nombre total de livres
    public static int getNombreLivres(){
        String sql = "SELECT COUNT(*) FROM livres";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement st = con.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            if(rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur getNombreLivres : " + e.getMessage());
        }
        return 0;   
    }
    
     // Compte le nombre de membres actifs
     public static int getNombreMembres(){
        String sql = "SELECT COUNT(*) FROM adherents WHERE status = 'ACTIF'";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement st = con.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            if(rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur getNombreAdherents : " + e.getMessage());
        }
        return 0;   
    }
     
     // Compte les emprunts en cours
      public static int getNombreEmprunts(){
        String sql = "SELECT COUNT(*) FROM emprunts WHERE status = 'EN_COURS'";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement st = con.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            if(rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur getNombreEmprunts : " + e.getMessage());
        }
        return 0;          
    }
      
      // Compte les emprunts en retard
         public static int getNombreRetards(){
        String sql = "SELECT COUNT(*) FROM emprunts WHERE status = 'EN_COURS' "
                + "AND date_retour_prevue < CURDATE()";
        try {
            Connection con = DataBaseConnection.getConnection();
            PreparedStatement st = con.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            if(rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur getNombreRetards : " + e.getMessage());
        }
        return 0;  
  }
}
