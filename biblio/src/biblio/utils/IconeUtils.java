/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.utils;

import java.awt.*;
import javax.swing.ImageIcon;

/**
 * UTILITAIRE ICONES
 * Centralise le chargement des icônes PNG.
 * Utilisable depuis n'importe quelle classe du projet.
 */
public class IconeUtils {

    /**
     * Charge une icône depuis resources/icons/
     * avec une taille personnalisée.
     * @param nomFichier
     * @param taille
     * @return 
     */
    public static ImageIcon charger(String nomFichier, int taille) {
        try {
            java.net.URL url = IconeUtils.class
                    .getResource("/ressources/icons/" + nomFichier);
            if (url != null) {
                Image img = new ImageIcon(url).getImage()
                        .getScaledInstance(taille, taille, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }
        } catch (Exception e) {
            System.err.println("Icône non trouvée : " + nomFichier);
        }
        return null;
    }

    /**
     * Taille par défaut = 20px.
     * @param nomFichier
     * @return 
     */
    public static ImageIcon charger(String nomFichier) {
        return charger(nomFichier, 20);
    }
}