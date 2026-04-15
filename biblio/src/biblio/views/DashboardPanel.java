/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.views;
import biblio.dao.DashbordDao;
import biblio.models.Utilisateur;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
/**
  * TABLEAU DE BORD
 * Affiche les statistiques générales de la bibliothèque.
 */
public class DashboardPanel extends JPanel{
    //Attributs
    private final Utilisateur utilisateur;
    
    //COnstructeur
    public DashboardPanel(Utilisateur u){
        this.utilisateur = u;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));
        setBorder(new EmptyBorder(30, 30, 30, 30));
        initUI();
    }
    
    //Interface
    private void initUI(){
        
      //Titre de la page
      JLabel lbTitre = new JLabel("Tableau de bord");
      lbTitre.setFont(new Font("Segoe UI", Font.BOLD, 24));
      lbTitre.setForeground(new Color(26, 41, 64));
      lbTitre.setBorder(new EmptyBorder(0, 0, 25, 0));
        
      //Sous titre de bienvenue   
      JLabel lbBienvenue = new JLabel("Bienvenue," + utilisateur.getNomComplet() + " !");
      lbBienvenue.setFont(new Font("Segoe UI", Font.PLAIN, 14));
      lbBienvenue.setForeground(new Color(120, 120, 120)); 
        
       //Panel titre + bienvenue
       JPanel titrePanel = new JPanel();
       titrePanel.setOpaque(false);
       titrePanel.setLayout(new BoxLayout(titrePanel, BoxLayout.Y_AXIS));
       titrePanel.add(lbTitre);
       titrePanel.add(lbBienvenue);
       
       //Recuperation des chiffres depuis la base de données
       int nbLivres = DashbordDao.getNombreLivres();
       int nbMembres = DashbordDao.getNombreMembres();
       int nbEmprunts = DashbordDao.getNombreEmprunts();
       int nbRetards = DashbordDao.getNombreRetards();
       
       //Panel des 4 cartes
       JPanel cartesPanel = new JPanel(new GridLayout(1, 4, 20, 0));
       cartesPanel.setOpaque(false);
       cartesPanel.setBorder(new EmptyBorder(25, 0, 0, 0));
       cartesPanel.add(creerCarte("Livres", String.valueOf(nbLivres), new Color(26, 115, 232)));
       cartesPanel.add(creerCarte("Membres actifs", String.valueOf(nbMembres), new Color(52, 168, 83)));
       cartesPanel.add(creerCarte("Emprunts en cours", String.valueOf(nbEmprunts), new Color(251, 188, 4)));
       cartesPanel.add(creerCarte("En retards", String.valueOf(nbRetards), new Color(234, 67, 53)));
       
       //Assemblage final
        add(titrePanel, BorderLayout.NORTH);
        add(cartesPanel, BorderLayout.CENTER);    
    }
    
     // ── METHODES UTILITAIRES
     /**
     * Crée une carte statistique réutilisable.
     * Reçoit le titre, la valeur et la couleur.
     */
    private JPanel creerCarte(String titre, String valeur, Color couleur){
        JPanel carte = new JPanel();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBackground(Color.WHITE);
        carte.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
        new Color(220, 220, 220), 1, true), new EmptyBorder(25, 20, 25, 20)));
        
        //Valeur grand chiffre coloré
        JLabel lbValeur = new JLabel(valeur);
        lbValeur.setFont(new Font("Segoe UI", Font.BOLD, 42));
        lbValeur.setForeground(couleur);
        lbValeur.setAlignmentX(CENTER_ALIGNMENT);
        
        //Titre petit texte gris
        JLabel lbTitre = new JLabel(titre);
        lbTitre.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbTitre.setForeground(new Color(120, 120, 120));
        lbTitre.setAlignmentX(CENTER_ALIGNMENT);
        
        //Barre coloré en haut de la carrte
        JPanel barreTop = new JPanel();
        barreTop.setBackground(couleur);
        barreTop.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4));
        
        carte.add(barreTop);
        carte.add(Box.createVerticalStrut(15));
        carte.add(lbValeur);
        carte.add(Box.createVerticalStrut(8));
        carte.add(lbTitre);
        
        return carte;    
    }    
}
