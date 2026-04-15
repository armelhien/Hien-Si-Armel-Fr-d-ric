/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package biblio;
import biblio.views.LoginFrame;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
/**
 *
 * @author SYST
 */
public class biblio {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        //Activatin du design moderne FlatLaf
         System.setProperty("file.encoding", "UTF-8");
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            System.err.println("FlatFLaf non chargé : " +e.getMessage());
        }
        
        //Lancement de l'interface sur le thread Swing
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });  
    }  
}

