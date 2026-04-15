/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.utils;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author SYST
 */
public class DataBaseConnection {
    private static final String URL= "jdbc:mysql://localhost:3306/biblio";
    private static final String USER= "root";     
    private static final String PASSWORD= "";      
            
    private static Connection con = null;
    
    //Constructeur priver = personne ne peux faire"new DatabaseConnection()"
    private DataBaseConnection(){};
            
    public static Connection getConnection() {
        try {
            if(con == null || con.isClosed()){
                con = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connexion à la base de données reussie");
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur de connexion :" + e.getMessage());
            return null;
        }
        return con;
    }
            
     //Ferme proprement la connexion       
            
      public static void closeConnexion(){
          try {
              if(con !=null && !con.isClosed()){
              con.close();
              System.out.println("Connexion fermée.");
          }
          } catch (SQLException e) {
              System.out.println("Erreur fermeture: " +e.getMessage());
          }   
      }         
}
