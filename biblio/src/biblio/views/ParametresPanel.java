package biblio.views;

import biblio.dao.AdherentDao;
import biblio.dao.UtilisateurDao;
import biblio.models.TypeAdherent;
import biblio.models.Utilisateur;
import biblio.utils.IconeUtils;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * PANEL PARAMÈTRES
 * 4 onglets :
 * 1. Changer mot de passe
 * 2. Types d'adhérents (modifier max_emprunts et duree_pret)
 * 3. Informations bibliothèque
 * 4. Gestion des comptes utilisateurs
 */
public class ParametresPanel extends JPanel {

    private final Utilisateur utilisateurConnecte;

    // ── CONSTRUCTEUR ─────────────────────────────────────────────────────────
    public ParametresPanel(Utilisateur utilisateurConnecte) {
        this.utilisateurConnecte = utilisateurConnecte;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));
        setBorder(new EmptyBorder(30, 30, 30, 30));
        initUI();
    }

    // ── INTERFACE ────────────────────────────────────────────────────────────
    private void initUI() {
        JLabel lbTitre = new JLabel("Paramètres");
        lbTitre.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lbTitre.setForeground(new Color(26, 41, 64));
        lbTitre.setBorder(new EmptyBorder(0, 0, 20, 0));

        JTabbedPane onglets = new JTabbedPane();
        onglets.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        onglets.setBackground(Color.WHITE);

        onglets.addTab("  Mot de passe",        IconeUtils.charger("password.png", 18), creerOngletMotDePasse());
        onglets.addTab("  Types adhérents",     IconeUtils.charger("settings.png", 18), creerOngletTypes());
        onglets.addTab("  Comptes utilisateurs",IconeUtils.charger("person_add.png", 18), creerOngletUtilisateurs());

        add(lbTitre, BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
    }

    // ── ONGLET 1 : MOT DE PASSE ──────────────────────────────────────────────
    private JPanel creerOngletMotDePasse() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        panel.setBackground(Color.WHITE);

        JLabel lbTitre = new JLabel("Changer mon mot de passe");
        lbTitre.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbTitre.setForeground(new Color(26, 41, 64));
        lbTitre.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lbTitre);
        panel.add(Box.createVerticalStrut(20));

        JPasswordField txtAncien  = new JPasswordField();
        JPasswordField txtNouveau = new JPasswordField();
        JPasswordField txtConfirm = new JPasswordField();

        panel.add(creerChampPassword("Mot de passe actuel",               txtAncien));
        panel.add(creerChampPassword("Nouveau mot de passe",              txtNouveau));
        panel.add(creerChampPassword("Confirmer le nouveau mot de passe", txtConfirm));

        JButton btnChanger = creerBouton("Changer le mot de passe", new Color(26, 115, 232));
        btnChanger.setAlignmentX(LEFT_ALIGNMENT);

        btnChanger.addActionListener(e -> {
            String ancien  = new String(txtAncien.getPassword());
            String nouveau = new String(txtNouveau.getPassword());
            String confirm = new String(txtConfirm.getPassword());

            if (ancien.isEmpty() || nouveau.isEmpty() || confirm.isEmpty()) {
                erreur("Tous les champs sont obligatoires."); return;
            }
            if (!nouveau.equals(confirm)) {
                erreur("Le nouveau mot de passe et la confirmation ne correspondent pas."); return;
            }
            if (nouveau.length() < 6) {
                erreur("Le mot de passe doit contenir au moins 6 caractères."); return;
            }

            if (UtilisateurDao.changerMotDePasse(utilisateurConnecte.getId(), ancien, nouveau)) {
                succes("Mot de passe changé avec succès !");
                txtAncien.setText(""); txtNouveau.setText(""); txtConfirm.setText("");
            } else {
                erreur("Mot de passe actuel incorrect.");
            }
        });

        panel.add(Box.createVerticalStrut(20));
        panel.add(btnChanger);
        return panel;
    }

    // ── ONGLET 2 : TYPES ADHÉRENTS ───────────────────────────────────────────
    private JPanel creerOngletTypes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);

        JLabel lbTitre = new JLabel("Paramètres des types d'adhérents");
        lbTitre.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbTitre.setForeground(new Color(26, 41, 64));
        lbTitre.setBorder(new EmptyBorder(0, 0, 15, 0));

        String[] colonnes = {"ID", "Type", "Max Emprunts", "Durée Prêt (jours)"};
        DefaultTableModel model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 2 || col == 3; // Seulement ces deux colonnes
            }
        };

        List<TypeAdherent> types = AdherentDao.getAllTypes();
        for (TypeAdherent t : types) {
            model.addRow(new Object[]{t.getId(), t.getLibelle(), t.getMaxEmprunts(), t.getDureePret()});
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(40);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(26, 41, 64));
        table.getTableHeader().setForeground(Color.WHITE);

        // Cache colonne ID
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scroll.setPreferredSize(new Dimension(0, 150));

        JLabel lbInfo = new JLabel("💡 Double-cliquez sur Max Emprunts ou Durée Prêt pour modifier.");
        lbInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lbInfo.setForeground(new Color(100, 100, 100));
        lbInfo.setBorder(new EmptyBorder(8, 0, 8, 0));

        JButton btnSave = creerBouton("Sauvegarder les modifications", new Color(52, 168, 83));
        btnSave.addActionListener(e -> {
            if (table.isEditing()) table.getCellEditor().stopCellEditing();
            boolean ok = true;
            for (int i = 0; i < model.getRowCount(); i++) {
                try {
                    int id  = (int) model.getValueAt(i, 0);
                    String lib = (String) model.getValueAt(i, 1);
                    int max  = Integer.parseInt(model.getValueAt(i, 2).toString());
                    int dur  = Integer.parseInt(model.getValueAt(i, 3).toString());
                    if (max < 1 || dur < 1) { erreur("Les valeurs doivent être ≥ 1."); return; }
                    if (!UtilisateurDao.modifierTypeAdherent(new TypeAdherent(id, lib, max, dur))) ok = false;
                } catch (NumberFormatException ex) {
                    erreur("Veuillez entrer des nombres valides."); return;
                }
            }
            if (ok) succes("Types d'adhérents mis à jour !"); else erreur("Erreur lors de la sauvegarde.");
        });

        JPanel sud = new JPanel(new BorderLayout());
        sud.setOpaque(false);
        sud.add(lbInfo, BorderLayout.NORTH);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setOpaque(false);
        btnPanel.add(btnSave);
        sud.add(btnPanel, BorderLayout.CENTER);

        panel.add(lbTitre, BorderLayout.NORTH);
        panel.add(scroll,  BorderLayout.CENTER);
        panel.add(sud,     BorderLayout.SOUTH);
        return panel;
    }
   
    // ── ONGLET 3 : GESTION DES COMPTES ───────────────────────────────────────
    private JPanel creerOngletUtilisateurs() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);

        JLabel lbTitre = new JLabel("Gestion des comptes utilisateurs");
        lbTitre.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbTitre.setForeground(new Color(26, 41, 64));
        lbTitre.setBorder(new EmptyBorder(0, 0, 15, 0));

        String[] colonnes = {"ID", "Nom", "Prénom", "Login", "Rôle"};
        DefaultTableModel tableModel = new DefaultTableModel(colonnes, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tableUsers = new JTable(tableModel);
        tableUsers.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableUsers.setRowHeight(40);
        tableUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableUsers.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableUsers.getTableHeader().setBackground(new Color(26, 41, 64));
        tableUsers.getTableHeader().setForeground(Color.WHITE);

        tableUsers.getColumnModel().getColumn(0).setMinWidth(0);
        tableUsers.getColumnModel().getColumn(0).setMaxWidth(0);
        tableUsers.getColumnModel().getColumn(0).setPreferredWidth(0);

        JScrollPane scroll = new JScrollPane(tableUsers);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        chargerUtilisateurs(tableModel);

        // Boutons
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionsPanel.setOpaque(false);

        JButton btnAjouter   = creerBouton("Ajouter",    new Color(26, 115, 232));
        JButton btnSupprimer = creerBouton("Supprimer",  new Color(234, 67, 53));

        btnAjouter.addActionListener(e -> ouvrirFormulaireUtilisateur(tableModel));

        btnSupprimer.addActionListener(e -> {
            int ligne = tableUsers.getSelectedRow();
            if (ligne == -1) { avertir("Veuillez sélectionner un utilisateur."); return; }

            int id = (int) tableModel.getValueAt(ligne, 0);
            if (id == utilisateurConnecte.getId()) {
                erreur("Vous ne pouvez pas supprimer votre propre compte."); return;
            }

            String login = (String) tableModel.getValueAt(ligne, 3);
            int choix = JOptionPane.showConfirmDialog(this,
                    "Supprimer l'utilisateur \"" + login + "\" ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (choix == JOptionPane.YES_OPTION) {
                if (UtilisateurDao.supprimer(id)) { succes("Utilisateur supprimé !"); chargerUtilisateurs(tableModel); }
                else erreur("Une erreur est survenue.");
            }
        });

        actionsPanel.add(btnAjouter);
        actionsPanel.add(btnSupprimer);

        panel.add(lbTitre,       BorderLayout.NORTH);
        panel.add(scroll,        BorderLayout.CENTER);
        panel.add(actionsPanel,  BorderLayout.SOUTH);
        return panel;
    }

    // ── FORMULAIRE AJOUT UTILISATEUR ─────────────────────────────────────────
    private void ouvrirFormulaireUtilisateur(DefaultTableModel tableModel) {
        JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Ajouter un utilisateur", true);
        dialog.setSize(420, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);

        JTextField     txtNom    = new JTextField();
        JTextField     txtPrenom = new JTextField();
        JTextField     txtLogin  = new JTextField();
        JPasswordField txtMdp    = new JPasswordField();

        // Charger les rôles depuis la BDD : [idRole, nomRole]
        List<String[]> roles = UtilisateurDao.getAllRoles();
        String[] nomsRoles = roles.stream().map(r -> r[1]).toArray(String[]::new);
        JComboBox<String> cbRole = new JComboBox<>(nomsRoles);
        cbRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        panel.add(creerChamp("Nom *",          txtNom));
        panel.add(creerChamp("Prénom",         txtPrenom));
        panel.add(creerChamp("Login *",        txtLogin));
        panel.add(creerChampPassword("Mot de passe *", txtMdp));
        panel.add(creerChampCombo("Rôle *",    cbRole));

        JButton btnAjouter = creerBouton("Ajouter", new Color(26, 115, 232));
        btnAjouter.setAlignmentX(CENTER_ALIGNMENT);

        btnAjouter.addActionListener(e -> {
            if (txtNom.getText().trim().isEmpty() || txtLogin.getText().trim().isEmpty()
                    || txtMdp.getPassword().length == 0) {
                JOptionPane.showMessageDialog(dialog,
                        "Nom, Login et Mot de passe sont obligatoires.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Récupérer l'idRole correspondant au rôle sélectionné
            int selectedIndex = cbRole.getSelectedIndex();
            int idRole = Integer.parseInt(roles.get(selectedIndex)[0]);

            Utilisateur u = new Utilisateur();
            u.setNomUtilisateur(txtNom.getText().trim());
            u.setPrenomUtilisateur(txtPrenom.getText().trim());
            u.setLogin(txtLogin.getText().trim());
            u.setMotDePasse(new String(txtMdp.getPassword()));

            if (UtilisateurDao.ajouter(u, idRole)) {
                JOptionPane.showMessageDialog(dialog, "Utilisateur ajouté avec succès !",
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                chargerUtilisateurs(tableModel);
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "Erreur. Le login est peut-être déjà utilisé.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(Box.createVerticalStrut(15));
        panel.add(btnAjouter);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    // ── UTILITAIRES ──────────────────────────────────────────────────────────

    private void chargerUtilisateurs(DefaultTableModel model) {
        model.setRowCount(0);
        for (Utilisateur u : UtilisateurDao.getAll()) {
            model.addRow(new Object[]{
                u.getId(), u.getNomUtilisateur(),
                u.getPrenomUtilisateur(), u.getLogin(), u.getRole()
            });
        }
    }

    private void succes(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Succès", JOptionPane.INFORMATION_MESSAGE);
    }

    private void erreur(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void avertir(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Attention", JOptionPane.WARNING_MESSAGE);
    }

    private JButton creerBouton(String texte, Color couleur) {
        JButton btn = new JButton(texte);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(couleur);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        return btn;
    }

    private JPanel creerChamp(String label, JTextField champ) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));
        JLabel lb = new JLabel(label);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lb.setForeground(new Color(45, 52, 54));
        champ.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(lb); p.add(Box.createVerticalStrut(4)); p.add(champ);
        return p;
    }

    private JPanel creerChampPassword(String label, JPasswordField champ) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));
        JLabel lb = new JLabel(label);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lb.setForeground(new Color(45, 52, 54));
        champ.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(lb); p.add(Box.createVerticalStrut(4)); p.add(champ);
        return p;
    }

    private JPanel creerChampCombo(String label, JComboBox<?> combo) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));
        JLabel lb = new JLabel(label);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lb.setForeground(new Color(45, 52, 54));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(lb); p.add(Box.createVerticalStrut(4)); p.add(combo);
        return p;
    }
}