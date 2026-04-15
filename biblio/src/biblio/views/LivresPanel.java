/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.views;

import biblio.dao.LivreDao;
import biblio.models.Livre;
import biblio.utils.IconeUtils;
import biblio.utils.ExportExcel;

import java.awt.*;
import java.sql.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * PANEL GESTION DES LIVRES
 * Affiche la liste des livres avec recherche,
 * ajout, modification et suppression.
 * Adapté au modèle Livre (id, codeIsbn, titre, domaine, auteur, editeur, dateEdition, nbExemplaires)
 */
public class LivresPanel extends JPanel {

    // ── ATTRIBUTS ────────────────────────────────────────────────────────────
    private JTable tableLivres;
    private DefaultTableModel tableModel;
    private JTextField txtRecherche;

    // ── CONSTRUCTEUR ─────────────────────────────────────────────────────────
    public LivresPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));
        setBorder(new EmptyBorder(30, 30, 30, 30));
        initUI();
    }

    // ── CONSTRUCTION DE L'INTERFACE ──────────────────────────────────────────
    private void initUI() {

        // ── HEADER : titre + bouton ajouter ──
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel lbTitre = new JLabel("Gestion des Livres");
        lbTitre.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lbTitre.setForeground(new Color(26, 41, 64));

        JButton btnAjouter = new JButton("Ajouter un livre");
        btnAjouter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAjouter.setBackground(new Color(26, 115, 232));
        btnAjouter.setForeground(Color.WHITE);
        btnAjouter.setFocusPainted(false);
        btnAjouter.setBorderPainted(false);
        btnAjouter.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAjouter.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnAjouter.setIcon(IconeUtils.charger("add.png", 18));
        btnAjouter.addActionListener(e -> ouvrirFormulaire(null));

        headerPanel.add(lbTitre, BorderLayout.WEST);
        headerPanel.add(btnAjouter, BorderLayout.EAST);

        // ── BARRE DE RECHERCHE ──
        JPanel recherchePanel = new JPanel(new BorderLayout());
        recherchePanel.setOpaque(false);
        recherchePanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        txtRecherche = new JTextField();
        txtRecherche.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtRecherche.putClientProperty("JTextField.placeholderText",
                "🔍  Rechercher par titre, auteur ou ISBN...");
        txtRecherche.setPreferredSize(new Dimension(350, 38));

        // Recherche en temps réel à chaque frappe
        txtRecherche.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                chargerLivres(txtRecherche.getText().trim());
            }
        });
        recherchePanel.add(txtRecherche, BorderLayout.WEST);

        // ── TABLEAU ──
        // Colonnes : ID caché | ISBN | Titre | Auteur | Domaine | Éditeur | Date Édition | Dispo
        String[] colonnes = {"ID", "ISBN", "Titre", "Auteur", "Domaine", "Éditeur", "Date Édition", "Disponibles"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableLivres = new JTable(tableModel);
        tableLivres.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableLivres.setRowHeight(40);
        tableLivres.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableLivres.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableLivres.getTableHeader().setBackground(new Color(26, 41, 64));
        tableLivres.getTableHeader().setForeground(Color.WHITE);

        // Cache la colonne ID (index 0)
        tableLivres.getColumnModel().getColumn(0).setMinWidth(0);
        tableLivres.getColumnModel().getColumn(0).setMaxWidth(0);
        tableLivres.getColumnModel().getColumn(0).setPreferredWidth(0);

        JScrollPane scrollPane = new JScrollPane(tableLivres);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        // ── BOUTONS ACTIONS ──
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionsPanel.setOpaque(false);

        JButton btnModifier = new JButton("Modifier");
        btnModifier.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnModifier.setBackground(new Color(251, 188, 4));
        btnModifier.setForeground(Color.WHITE);
        btnModifier.setFocusPainted(false);
        btnModifier.setBorderPainted(false);
        btnModifier.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnModifier.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnModifier.setIcon(IconeUtils.charger("edit.png", 16));

        JButton btnSupprimer = new JButton("Supprimer");
        btnSupprimer.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSupprimer.setBackground(new Color(234, 67, 53));
        btnSupprimer.setForeground(Color.WHITE);
        btnSupprimer.setFocusPainted(false);
        btnSupprimer.setBorderPainted(false);
        btnSupprimer.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSupprimer.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnSupprimer.setIcon(IconeUtils.charger("delete.png", 16));

        JButton btnExporter = new JButton("Exporter Excel");
        btnExporter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExporter.setBackground(new Color(52, 168, 83));
        btnExporter.setForeground(Color.WHITE);
        btnExporter.setFocusPainted(false);
        btnExporter.setBorderPainted(false);
        btnExporter.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExporter.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnExporter.setIcon(IconeUtils.charger("excel.png", 16));
        
        btnModifier.addActionListener(e -> modifierLivre());
        btnSupprimer.addActionListener(e -> supprimerLivre());
        // Colonnes à exporter : 1=ISBN, 2=Titre, 3=Auteur, 4=Domaine, 5=Éditeur, 6=Date, 7=Disponibles
        btnExporter.addActionListener(e -> ExportExcel.exporter(tableModel, "Liste des Livres",
        new int[]{1, 2, 3, 4, 5, 6, 7}, this));

        actionsPanel.add(btnModifier);
        actionsPanel.add(btnSupprimer);
        actionsPanel.add(btnExporter);

        // ── PANEL CENTRAL ──
        JPanel centrePanel = new JPanel(new BorderLayout());
        centrePanel.setOpaque(false);
        centrePanel.add(recherchePanel, BorderLayout.NORTH);
        centrePanel.add(scrollPane, BorderLayout.CENTER);
        centrePanel.add(actionsPanel, BorderLayout.SOUTH);

        // ── ASSEMBLAGE FINAL ──
        add(headerPanel, BorderLayout.NORTH);
        add(centrePanel, BorderLayout.CENTER);

        // Chargement initial
        chargerLivres("");
    }

    // ── MÉTHODES LOGIQUE ─────────────────────────────────────────────────────

    /**
     * Charge les livres dans le tableau.
     * motCle vide → tous les livres | motCle renseigné → filtrage.
     */
    private void chargerLivres(String motCle) {
        tableModel.setRowCount(0); // Vide le tableau

        List<Livre> livres = motCle.isEmpty()
                ? LivreDao.getAll()
                : LivreDao.rechercher(motCle);

        if (livres.isEmpty() && !motCle.isEmpty()) {
            tableModel.addRow(new Object[]{
                0, "", "Aucun résultat pour : \"" + motCle + "\"", "", "", "", "", ""
            });
        } else {
            for (Livre l : livres) {
                tableModel.addRow(new Object[]{
                    l.getId(),
                    l.getCodeIsbn(),
                    l.getTitre(),
                    l.getAuteur(),
                    l.getDomaine(),          // Enum Domaine (Scientifique / Littéraire)
                    l.getEditeur(),
                    l.getDateEdition() != null ? l.getDateEdition().toLocalDate().getYear() : "",      // java.sql.Date
                    l.getNbDisponibles() + " / " + l.getNbExemplaires()
                });
            }
        }
    }

    /**
     * Récupère l'objet Livre correspondant à la ligne sélectionnée.
     * Retourne null si aucune sélection.
     */
    private Livre getLivreSelectionne() {
        int ligne = tableLivres.getSelectedRow();
        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un livre.",
                    "Aucune sélection", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        // On relit les données depuis le tableau pour reconstruire l'objet
        int id = (int) tableModel.getValueAt(ligne, 0);
        String isbn = (String) tableModel.getValueAt(ligne, 1);
        String titre = (String) tableModel.getValueAt(ligne, 2);
        String auteur = (String) tableModel.getValueAt(ligne, 3);
        Livre.Domaine domaine = (Livre.Domaine) tableModel.getValueAt(ligne, 4);
        String editeur = (String) tableModel.getValueAt(ligne, 5);
        Date dateEdition = null;
        Object valDate = tableModel.getValueAt(ligne, 6);
        if(valDate instanceof Integer){
            dateEdition = Date.valueOf((Integer) valDate + "-01-01");
        }else if(valDate instanceof Date) {
            dateEdition = (Date) valDate;
        }

        // Extraction nbExemplaires depuis la cellule "dispo / total" ex: "3 / 5"
        String dispoStr = (String) tableModel.getValueAt(ligne, 7);
        int nbExemplaires = 1;
        try {
            nbExemplaires = Integer.parseInt(dispoStr.split("/")[1].trim());
        } catch (Exception ignored) {}

        Livre l = new Livre();
        l.setId(id);
        l.setCodeIsbn(isbn);
        l.setTitre(titre);
        l.setAuteur(auteur);
        l.setDomaine(domaine);
        l.setEditeur(editeur);
        l.setDateEdition(dateEdition);
        l.setNbExemplaires(nbExemplaires);
        return l;
    }

    /**
     * Ouvre le formulaire d'ajout (livre == null) ou de modification (livre != null).
     */
    private void ouvrirFormulaire(Livre livre) {
        JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                livre == null ? "Ajouter un livre" : "Modifier un livre",
                true);
        dialog.setSize(460, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);

        // ── CHAMPS DU FORMULAIRE ──
        JTextField txtIsbn = new JTextField(livre != null ? livre.getCodeIsbn() : "");
        JTextField txtTitre = new JTextField(livre != null ? livre.getTitre() : "");
        JTextField txtAuteur = new JTextField(livre != null ? livre.getAuteur() : "");
        JTextField txtEditeur = new JTextField(livre != null ? livre.getEditeur() : "");

        // Date sous forme texte (format YYYY)
        JTextField txtDate = new JTextField(
        livre != null && livre.getDateEdition() != null
                ? String.valueOf(livre.getDateEdition().toLocalDate().getYear())
                : "");
        txtDate.putClientProperty("JTextField.placeholderText", "ex: 2026");
        
        // Nombre d'exemplaires
        JTextField txtNbExemplaires = new JTextField(
                livre != null ? String.valueOf(livre.getNbExemplaires()) : "1");

        // ComboBox pour le Domaine (enum)
        JComboBox<Livre.Domaine> cbDomaine = new JComboBox<>(Livre.Domaine.values());
        if (livre != null && livre.getDomaine() != null) {
            cbDomaine.setSelectedItem(livre.getDomaine());
        }
        cbDomaine.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbDomaine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Ajout des champs
        panel.add(creerChamp("Code ISBN", txtIsbn));
        panel.add(creerChamp("Titre *", txtTitre));
        panel.add(creerChamp("Auteur *", txtAuteur));
        panel.add(creerChamp("Éditeur", txtEditeur));
        panel.add(creerChampCombo("Domaine *", cbDomaine));
        panel.add(creerChamp("Annéz d'édition", txtDate));
        panel.add(creerChamp("Nombre d'exemplaires *", txtNbExemplaires));

        // ── BOUTON ENREGISTRER ──
        JButton btnEnregistrer = new JButton(livre == null ? "Ajouter" : "Modifier");
        btnEnregistrer.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEnregistrer.setBackground(new Color(26, 115, 232));
        btnEnregistrer.setForeground(Color.WHITE);
        btnEnregistrer.setFocusPainted(false);
        btnEnregistrer.setBorderPainted(false);
        btnEnregistrer.setAlignmentX(CENTER_ALIGNMENT);
        btnEnregistrer.setBorder(new EmptyBorder(10, 30, 10, 30));

        btnEnregistrer.addActionListener(e -> {
            // ── VALIDATION ──
            if (txtTitre.getText().trim().isEmpty() || txtAuteur.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Le Titre et l'Auteur sont obligatoires !",
                        "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int nbEx;
            try {
                nbEx = Integer.parseInt(txtNbExemplaires.getText().trim());
                if (nbEx < 1) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Le nombre d'exemplaires doit être un entier ≥ 1.",
                        "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
                return;
            }

           Date dateEdition = null;
            if (!txtDate.getText().trim().isEmpty()) {
                try {
                    int annee = Integer.parseInt(txtDate.getText().trim());
                    if (annee < 1000 || annee > 9999) throw new NumberFormatException();
                     dateEdition = Date.valueOf(annee + "-01-01"); // stocke le 1er janvier de l'année
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog,
                    "Année invalide. Entrez une année sur 4 chiffres (ex: 2026).",
                     "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
                return;
              }
            }

            // ── CONSTRUCTION DE L'OBJET LIVRE ──
            Livre l = livre != null ? livre : new Livre();
            l.setCodeIsbn(txtIsbn.getText().trim());
            l.setTitre(txtTitre.getText().trim());
            l.setAuteur(txtAuteur.getText().trim());
            l.setEditeur(txtEditeur.getText().trim());
            l.setDomaine((Livre.Domaine) cbDomaine.getSelectedItem());
            l.setDateEdition(dateEdition);
            l.setNbExemplaires(nbEx);

            // ── APPEL DAO ──
            boolean succes = (livre == null) ? LivreDao.ajouter(l) : LivreDao.modifier(l);
            if (succes) {
                JOptionPane.showMessageDialog(dialog,
                        livre == null ? "Livre ajouté avec succès !" : "Livre modifié avec succès !",
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                chargerLivres("");
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "Une erreur est survenue. Vérifiez que l'ISBN n'est pas déjà utilisé.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(Box.createVerticalStrut(20));
        panel.add(btnEnregistrer);

        dialog.add(new JScrollPane(panel));
        dialog.setVisible(true);
    }

    /** Ouvre le formulaire avec le livre sélectionné. */
    private void modifierLivre() {
        Livre l = getLivreSelectionne();
        if (l != null) ouvrirFormulaire(l);
    }

    /** Supprime le livre sélectionné après confirmation. */
    private void supprimerLivre() {
        Livre l = getLivreSelectionne();
        if (l == null) return;

        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer le livre \"" + l.getTitre() + "\" ?\n"
                + "Cette action est irréversible.",
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choix == JOptionPane.YES_OPTION) {
            if (LivreDao.supprimer(l.getId())) {
                JOptionPane.showMessageDialog(this,
                        "Livre supprimé avec succès !",
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Impossible de supprimer ce livre.\n"
                        + "Il est peut-être encore associé à des emprunts.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
            chargerLivres("");
        }
    }

    // ── MÉTHODES UTILITAIRES UI ──────────────────────────────────────────────

    /**
     * Crée un groupe label + JTextField pour le formulaire.
     */
    private JPanel creerChamp(String label, JTextField champ) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel lb = new JLabel(label);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lb.setForeground(new Color(45, 52, 54));

        champ.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        panel.add(lb);
        panel.add(Box.createVerticalStrut(4));
        panel.add(champ);
        return panel;
    }

    /**
     * Crée un groupe label + JComboBox pour le formulaire (utilisé pour Domaine).
     */
    private JPanel creerChampCombo(String label, JComboBox<?> combo) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel lb = new JLabel(label);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lb.setForeground(new Color(45, 52, 54));

        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        panel.add(lb);
        panel.add(Box.createVerticalStrut(4));
        panel.add(combo);
        return panel;
    }
}