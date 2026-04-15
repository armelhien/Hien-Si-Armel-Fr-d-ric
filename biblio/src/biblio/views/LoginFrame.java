/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.views;
import biblio.dao.UtilisateurDao;
import biblio.models.Utilisateur;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
                 
/**
 * FENETRE DE CONNEXION
 * ──────────────────────────────────────────
 * Rôle : première fenêtre que l'utilisateur voit.
 * Elle demande login + mot de passe, vérifie
 * avec la base de données, puis ouvre le menu principal.
 */
public class LoginFrame extends JFrame{
    
    // 1. ATTRIBUTS — les composants de la fenêtre   
    private JTextField txtLogin;
    private JPasswordField txtPassword;
    private JButton btnConnecter;
    private JLabel lbErreur;
    
    // 2. CONSTRUCTEUR — point d'entrée
public LoginFrame(){
    initUI();
    //Touche entrer declenche aussi la connexion
        txtPassword.getRootPane().setDefaultButton(btnConnecter);
}    
    // 3. CONSTRUCTION DE L'INTERFACE

    private void initUI() {
        
        // --- Paramètres de la fenêtre ---
        setTitle("Bibliothèque - Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //L'application s'arrête complètement
        setSize(420, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        
        //Panel principal
        JPanel mainPanel= new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        // ZONE HAUTE (NORTH) — bandeau bleu avec titre
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(26, 115, 232));
        topPanel.setPreferredSize(new Dimension(420,180));
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        
        //Icon
        JLabel lbIcon = new JLabel("📚");
        lbIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        lbIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        //Titre
        JLabel lbTitre = new JLabel("Bibliothèque");
        lbTitre.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lbTitre.setForeground(Color.WHITE);
        lbTitre.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        //Sous-titre
        JLabel lbSousTitre = new JLabel("Système de Gestion");
        lbSousTitre.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lbSousTitre.setForeground(new Color(255, 255, 255, 180));
        lbSousTitre.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        //Ajout des élément dans le panel top
        topPanel.add(Box.createVerticalGlue());
        topPanel.add(lbIcon);
        topPanel.add(Box.createVerticalStrut(8));
        topPanel.add(lbTitre);
        topPanel.add(Box.createVerticalStrut(4));
        topPanel.add(lbSousTitre);
        topPanel.add(Box.createVerticalGlue());
        
        //LIne blanche du bas 
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        //Label login
        JLabel lbLogin = new JLabel("Identifiant");
        lbLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbLogin.setForeground(new Color(45, 52, 54));
        
        //Champ Login
        txtLogin = new JTextField();
        txtLogin.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        
        //Label Mot de passe
        JLabel lbMdp = new JLabel("Mot de passe");
        lbMdp.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbMdp.setForeground(new Color(45, 52, 54));
        
        //Champ mot de passe
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        //Bouton afficher/masquer mot de passe
        JButton btnOeil = new JButton("👁");
        btnOeil.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        btnOeil.setBackground(Color.WHITE);
        btnOeil.setForeground(new Color(100, 100, 100));
        btnOeil.setFocusPainted(false);
        btnOeil.setBorderPainted(false);
        btnOeil.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnOeil.setToolTipText("Afficher/Masquer le mot de passe");

        // Panel mot de passe = champ + bouton œil côte à côte
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setBackground(Color.WHITE);
        passwordPanel.setBorder(txtPassword.getBorder()); // ← copie la bordure du champ
        passwordPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtPassword.setBorder(null); // ← enlève la bordure du champ (elle est sur le panel)
        passwordPanel.add(txtPassword, BorderLayout.CENTER);
        passwordPanel.add(btnOeil, BorderLayout.EAST);
        
        // Action toggle
        btnOeil.addActionListener(e -> {
        if (txtPassword.getEchoChar() == (char) 0) {
        txtPassword.setEchoChar('●');
        btnOeil.setText("👁");
        } else {
        txtPassword.setEchoChar((char) 0);
        btnOeil.setText("🙈");
           }
        });
        
        
        //Message Erreur
        lbErreur = new JLabel(" ");
        lbErreur.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbErreur.setForeground(new Color(214, 48, 49));
        lbTitre.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        //Bouton Connexion
        btnConnecter = new JButton("Se connecter");
        btnConnecter.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConnecter.setBackground(new Color(26, 115, 232));
        btnConnecter.setForeground(Color.WHITE);
        btnConnecter.setFocusPainted(false);
        btnConnecter.setBorderPainted(false);
        btnConnecter.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConnecter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnConnecter.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnConnecter.addMouseListener(new MouseAdapter(){
            @Override
            public void mouseEntered(MouseEvent e){
                btnConnecter.setBackground(new Color(21, 96, 189));
            }
            @Override
            public void mouseExited(MouseEvent e){
                btnConnecter.setBackground(new Color(26, 115, 232));
            }
        });
        
        //Clique sur le bouton connexion
        btnConnecter.addActionListener(e -> handleLogin());
       
        //Assemblage du formPanel
        formPanel.add(lbLogin);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(txtLogin);
        formPanel.add(Box.createVerticalStrut(16));
        formPanel.add(lbMdp);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(passwordPanel);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(lbErreur);        
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(btnConnecter);
        
        //Assemblage final
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel);            
   }
    //Methode qui gère la logique de connexion
    private void handleLogin() {
            String login = txtLogin.getText().trim();
            String mdp = new String(txtPassword.getPassword());
            // Validation : champs vides ?
            if(login.isEmpty() || mdp.isEmpty()){
                lbErreur.setText("Veuillez remplir tous les champs");
                return;
            }
            //Tentative d'authentification
            Utilisateur u = UtilisateurDao.authentifier(login, mdp);
            if(u != null){
                dispose();
                new MainFrame(u).setVisible(true);
            }else{
                lbErreur.setText("Identifiant ou mot de passe incorrect");
                txtPassword.setText("");
            }      
      } 
    
}