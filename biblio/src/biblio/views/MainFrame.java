/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.views;

import javax.swing.JFrame;
import biblio.models.Utilisateur;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import biblio.utils.IconeUtils;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
/**
* FENETRE PRINCIPALE
 * ──────────────────────────────────────────
 * Rôle : tableau de bord après connexion.
 * Structure : TopBar + SideBar + ContentPanel
 */
public final class MainFrame extends JFrame{
   
    //Attributs
    private final Utilisateur utilisateurConnecte;
    private JPanel contentPanel;
    private JButton btnMenuActif;
    
    // Couleurs — définies une fois, utilisées partout
    private final Color SIDEBAR_COLOR = new Color(26, 41, 64);
    private final Color MENU_ACTIF = new Color(26, 115, 232);
    private final Color FONT_CONTENU = new Color(240, 242, 245);
    
public MainFrame(Utilisateur u){
    this.utilisateurConnecte = u;
    initUI();
    afficherPanel(new DashboardPanel(utilisateurConnecte)); 
}    
    
    //Interface
 private void initUI(){
     
     //Paramètre de la fenêtre
     setTitle("Bibliothèque -Gestion");
     setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
     setSize(1100, 680);
     setLocationRelativeTo(null);
     setMinimumSize(new Dimension(900, 600));               //Empêche de reduire la fen^rtre
     
     //Top bar
     JPanel topBar = new JPanel(new BorderLayout());
     topBar.setBackground(Color.WHITE);
     topBar.setPreferredSize(new Dimension(0, 60));
     topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));
     ImageIcon iconeLogo = IconeUtils.charger("menu_book.png", 28);
     JLabel lbLogo = new JLabel("Bibliothèque");
     lbLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
     lbLogo.setForeground(new Color(26, 41, 64));
     if(iconeLogo != null) lbLogo.setIcon(iconeLogo);
     lbLogo.setBorder(new EmptyBorder(0, 15, 0, 0)); // Petite marge à gauche
     
     ImageIcon iconeUser = IconeUtils.charger("account_circle.png", 28);    
     JLabel lbUser = new JLabel(" " + utilisateurConnecte.getNomComplet() + "(" + utilisateurConnecte.getRole() +")");
     lbUser.setFont(new Font("Segoe UI", Font.PLAIN, 15));
     lbUser.setForeground(new Color(100, 100, 100));
     if(iconeUser != null) lbUser.setIcon(iconeUser);
     lbUser.setBorder(new EmptyBorder(0, 0, 0, 15)); // Petite marge à droite
     
     topBar.add(lbLogo, BorderLayout.WEST);
     topBar.add(lbUser, BorderLayout.EAST);
     
     //SIDEBAR
     JPanel sideBar = new JPanel();
     sideBar.setBackground(SIDEBAR_COLOR);
     sideBar.setPreferredSize(new Dimension(220, 0));
     sideBar.setLayout(new BoxLayout(sideBar, BoxLayout.Y_AXIS));
     sideBar.setBorder(new EmptyBorder(20, 0, 20, 0));
     
      //Creation des boutons
     JButton btnDashboard   = creerBoutonMenu("Tableau de bord", "dashboard.png");
     JButton btnLivres      = creerBoutonMenu("Livres", "menu_book.png");
     JButton btnMembres     = creerBoutonMenu("Adhérents", "person.png");
     JButton btnEmprunts    = creerBoutonMenu("Emprunts", "swap_hori.png");
     JButton btnParametres  = creerBoutonMenu("Paramètres", "settings.png");
     JButton btnDeconnexion = creerBoutonMenu("Déconnexion", "logout.png");
     
     //Action de chaque boutons
     btnDashboard.addActionListener(e -> {
         setActif(btnDashboard);
         afficherPanel(new DashboardPanel(utilisateurConnecte)); 
     });
      btnLivres.addActionListener(e -> {
         setActif(btnLivres);
         afficherPanel(new LivresPanel()); 
     });
       btnMembres.addActionListener(e -> {
         setActif(btnMembres);
         afficherPanel(new AdherentsPanel()); 
     });
        btnEmprunts.addActionListener(e -> {
         setActif(btnEmprunts);
         afficherPanel(new EmpruntsPanel());  
     });
         btnParametres.addActionListener(e -> {
           if("Bibliothecaire".equalsIgnoreCase(utilisateurConnecte.getRole())){
                 JOptionPane.showMessageDialog(this, "Accès refusé. Vous n'avez pas les droits pour "
                         + "accéder aux paramètres.","Accès refusé", JOptionPane.WARNING_MESSAGE);
                 return;
             }  
             
         setActif(btnParametres);
         afficherPanel(new ParametresPanel(utilisateurConnecte));  
     });
     btnDeconnexion.addActionListener(e -> deconnecter());
     
    //Activer Dashboard par defaut
     setActif(btnDashboard);
     
     //Assemblage sidebar
     sideBar.add(Box.createVerticalStrut(5)); // espace de 5px
     sideBar.add(btnDashboard);
     sideBar.add(Box.createVerticalStrut(5));
     sideBar.add(btnLivres);
     sideBar.add(Box.createVerticalStrut(5));
     sideBar.add(btnMembres);
     sideBar.add(Box.createVerticalStrut(5));
     sideBar.add(btnEmprunts);
     sideBar.add(Box.createVerticalStrut(5));
     sideBar.add(Box.createVerticalGlue());
     sideBar.add(Box.createVerticalStrut(5));
     sideBar.add(btnParametres);
     sideBar.add(Box.createVerticalStrut(5));
     sideBar.add(btnDeconnexion);
     
     
     //CONTENT PANEL
     contentPanel = new JPanel(new BorderLayout());
     contentPanel.setBackground(FONT_CONTENU);
      
     //Assemblage fianl
     add(topBar, BorderLayout.NORTH);
     add(sideBar, BorderLayout.WEST);
     add(contentPanel, BorderLayout.CENTER); 
     
     }
    
       
    

     // ── METHODES UTILITAIRES
     /**
     * Crée un bouton menu réutilisable.
     * Appelée pour chaque bouton de la sidebar.
     */
      
 private JButton creerBoutonMenu(String texte, String nomIcone){
     JButton btn = new JButton(texte);
     btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
     btn.setForeground(Color.WHITE);
     btn.setBackground(SIDEBAR_COLOR);
     btn.setFocusPainted(false);
     btn.setBorderPainted(false);
     btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
     btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
     btn.setHorizontalAlignment(SwingConstants.LEFT);
     btn.setBorder(new EmptyBorder(0, 20, 0, 0));
     btn.setIconTextGap(10);      //Espace entre icône et texte
     
     //Charger et applique l'icone
     ImageIcon icone = IconeUtils.charger(nomIcone);
     if(icone != null) btn.setIcon(icone);
     
     //Effer hover
     btn.addMouseListener(new MouseAdapter() {
         @Override
         public void mouseEntered(MouseEvent e){
             if(btn != btnMenuActif)
                 btnMenuActif.setBackground(new Color(45, 62, 89));
             }
         public void mouseExited(java.awt.event.MouseAdapter e){
             if(btn != btnMenuActif)
                 btnMenuActif.setBackground(new Color(45, 62, 89));
             }
         @Override
         public void mouseExited(MouseEvent e){
             if(btn != btnMenuActif)
                 btnMenuActif.setBackground(SIDEBAR_COLOR);
         }
       });
        return btn;    
 }
 
     /**
     * Colorie le bouton actif en bleu.
     * Remet l'ancien bouton en couleur normale.
     */
     private void setActif(JButton btn){
         if(btnMenuActif != null)
             btnMenuActif.setBackground(SIDEBAR_COLOR);
         btnMenuActif = btn;
         btnMenuActif.setBackground(MENU_ACTIF);   
     }
     
     /**
     * Remplace le contenu principal.
     * C'est le coeur de la navigation.
     * @param panel
     */
     public void afficherPanel(JPanel panel){
         contentPanel.removeAll();
         contentPanel.add(panel, BorderLayout.CENTER);
         contentPanel.revalidate();
         contentPanel.repaint();
     }
 
     /**
     * Déconnecte et retourne au login.
     */
     private void  deconnecter(){
         int choix = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment vous déconnecter?",
                 "Déconnexion", JOptionPane.YES_NO_OPTION);
         if(choix == JOptionPane.YES_OPTION){
             dispose();
             new LoginFrame().setVisible(true);
         }
     }
}
