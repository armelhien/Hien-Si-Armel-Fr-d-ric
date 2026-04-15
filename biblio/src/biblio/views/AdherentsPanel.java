package biblio.views;

import biblio.dao.AdherentDao;
import biblio.models.Adherent;
import biblio.models.TypeAdherent;
import biblio.utils.IconeUtils;
import biblio.utils.ExportExcel;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * PANEL GESTION DES ADHÉRENTS
 * Affiche la liste des adhérents avec recherche,
 * ajout, modification, suppression et activation/désactivation.
 */
public class AdherentsPanel extends JPanel {

    // ── ATTRIBUTS ────────────────────────────────────────────────────────────
    private JTable tableAdherents;
    private DefaultTableModel tableModel;
    private JTextField txtRecherche;

    // ── CONSTRUCTEUR ─────────────────────────────────────────────────────────
    public AdherentsPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));
        setBorder(new EmptyBorder(30, 30, 30, 30));
        initUI();
    }

    // ── CONSTRUCTION DE L'INTERFACE ──────────────────────────────────────────
    private void initUI() {

        // ── HEADER ──
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel lbTitre = new JLabel("Gestion des Adhérents");
        lbTitre.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lbTitre.setForeground(new Color(26, 41, 64));

        JButton btnAjouter = new JButton("Ajouter un adhérent");
        btnAjouter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAjouter.setBackground(new Color(52, 168, 83));
        btnAjouter.setForeground(Color.WHITE);
        btnAjouter.setFocusPainted(false);
        btnAjouter.setBorderPainted(false);
        btnAjouter.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAjouter.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnAjouter.setIcon(IconeUtils.charger("person.png", 18));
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
                "🔍  Rechercher par nom, prénom ou code adhérent...");
        txtRecherche.setPreferredSize(new Dimension(380, 38));

        txtRecherche.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                chargerAdherents(txtRecherche.getText().trim());
            }
        });
        recherchePanel.add(txtRecherche, BorderLayout.WEST);

        // ── TABLEAU ──
        // Colonnes : ID caché | Code | Nom | Prénom | Type | Adresse | Statut
        String[] colonnes = {"ID", "Code", "Nom", "Prénom", "Type", "Adresse", "Statut"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableAdherents = new JTable(tableModel);
        tableAdherents.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableAdherents.setRowHeight(40);
        tableAdherents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableAdherents.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableAdherents.getTableHeader().setBackground(new Color(26, 41, 64));
        tableAdherents.getTableHeader().setForeground(Color.WHITE);

        // Cache la colonne ID
        tableAdherents.getColumnModel().getColumn(0).setMinWidth(0);
        tableAdherents.getColumnModel().getColumn(0).setMaxWidth(0);
        tableAdherents.getColumnModel().getColumn(0).setPreferredWidth(0);

        JScrollPane scrollPane = new JScrollPane(tableAdherents);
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

        JButton btnToggleStatut = new JButton("Désactiver / Réactiver");
        btnToggleStatut.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnToggleStatut.setBackground(new Color(26, 41, 64));
        btnToggleStatut.setForeground(Color.WHITE);
        btnToggleStatut.setFocusPainted(false);
        btnToggleStatut.setBorderPainted(false);
        btnToggleStatut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnToggleStatut.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnToggleStatut.setIcon(IconeUtils.charger("lock_24dp.png", 16));
        
        JButton btnExporter = new JButton("Exporter Excel");
        btnExporter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExporter.setBackground(new Color(52, 168, 83));
        btnExporter.setForeground(Color.WHITE);
        btnExporter.setFocusPainted(false);
        btnExporter.setBorderPainted(false);
        btnExporter.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExporter.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnExporter.setIcon(IconeUtils.charger("excel.png", 16));

        btnModifier.addActionListener(e -> modifierAdherent());
        btnSupprimer.addActionListener(e -> supprimerAdherent());
        btnToggleStatut.addActionListener(e -> toggleStatutAdherent());
        // Colonnes : 1=Code, 2=Nom, 3=Prénom, 4=Type, 5=Adresse, 6=Statut
        btnExporter.addActionListener(e -> ExportExcel.exporter(tableModel, "Liste des Adhérents",
        new int[]{1, 2, 3, 4, 5, 6}, this));

        actionsPanel.add(btnModifier);
        actionsPanel.add(btnSupprimer);
        actionsPanel.add(btnExporter);
        actionsPanel.add(btnToggleStatut);

        // ── PANEL CENTRAL ──
        JPanel centrePanel = new JPanel(new BorderLayout());
        centrePanel.setOpaque(false);
        centrePanel.add(recherchePanel, BorderLayout.NORTH);
        centrePanel.add(scrollPane, BorderLayout.CENTER);
        centrePanel.add(actionsPanel, BorderLayout.SOUTH);

        // ── ASSEMBLAGE FINAL ──
        add(headerPanel, BorderLayout.NORTH);
        add(centrePanel, BorderLayout.CENTER);

        chargerAdherents("");
    }

    // ── MÉTHODES LOGIQUE ─────────────────────────────────────────────────────

    /**
     * Charge les adhérents dans le tableau.
     */
    private void chargerAdherents(String motCle) {
        tableModel.setRowCount(0);

        List<Adherent> adherents = motCle.isEmpty()
                ? AdherentDao.getAll()
                : AdherentDao.rechercher(motCle);

        if (adherents.isEmpty() && !motCle.isEmpty()) {
            tableModel.addRow(new Object[]{
                0, "", "Aucun résultat pour : \"" + motCle + "\"", "", "", "", ""
            });
        } else {
            for (Adherent a : adherents) {
                tableModel.addRow(new Object[]{
                    a.getId(),
                    a.getCodeAdherent(),
                    a.getNom(),
                    a.getPrenom(),
                    a.getType() != null ? a.getType().getLibelle() : "",
                    a.getAdresse(),
                    a.getStatus()
                });
            }
        }
    }

    /**
     * Retourne l'adhérent sélectionné dans le tableau.
     */
    private Adherent getAdherentSelectionne() {
        int ligne = tableAdherents.getSelectedRow();
        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un adhérent.",
                    "Aucune sélection", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        Adherent a = new Adherent();
        a.setId((int) tableModel.getValueAt(ligne, 0));
        a.setCodeAdherent((String) tableModel.getValueAt(ligne, 1));
        a.setNom((String) tableModel.getValueAt(ligne, 2));
        a.setPrenom((String) tableModel.getValueAt(ligne, 3));
        // Type : on crée un TypeAdherent avec juste le libelle pour affichage
        TypeAdherent type = new TypeAdherent();
        type.setLibelle((String) tableModel.getValueAt(ligne, 4));
        a.setType(type);
        a.setAdresse((String) tableModel.getValueAt(ligne, 5));
        a.setStatus((String) tableModel.getValueAt(ligne, 6));
        return a;
    }

    /**
     * Ouvre le formulaire d'ajout (adherent == null) ou modification.
     */
    private void ouvrirFormulaire(Adherent adherent) {
        JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                adherent == null ? "Ajouter un adhérent" : "Modifier un adhérent",
                true);
        dialog.setSize(460, 460);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);

        // ── CHAMPS ──
        JTextField txtCode = new JTextField(adherent != null ? adherent.getCodeAdherent() : "");
        JTextField txtNom = new JTextField(adherent != null ? adherent.getNom() : "");
        JTextField txtPrenom = new JTextField(adherent != null ? adherent.getPrenom() : "");
        JTextField txtAdresse = new JTextField(adherent != null ? adherent.getAdresse() : "");

        // JComboBox pour le type — chargé depuis la BDD
        List<TypeAdherent> types = AdherentDao.getAllTypes();
        JComboBox<TypeAdherent> cbType = new JComboBox<>(types.toArray(new TypeAdherent[0]));
        cbType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Pré-sélectionner le type actuel si modification
        if (adherent != null && adherent.getType() != null) {
            for (TypeAdherent t : types) {
                if (t.getLibelle().equalsIgnoreCase(adherent.getType().getLibelle())) {
                    cbType.setSelectedItem(t);
                    break;
                }
            }
        }

        panel.add(creerChamp("Code adhérent *", txtCode));
        panel.add(creerChamp("Nom *", txtNom));
        panel.add(creerChamp("Prénom *", txtPrenom));
        panel.add(creerChampCombo("Type *", cbType));
        panel.add(creerChamp("Adresse", txtAdresse));

        // ── BOUTON ENREGISTRER ──
        JButton btnEnregistrer = new JButton(adherent == null ? "Ajouter" : "Modifier");
        btnEnregistrer.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEnregistrer.setBackground(new Color(52, 168, 83));
        btnEnregistrer.setForeground(Color.WHITE);
        btnEnregistrer.setFocusPainted(false);
        btnEnregistrer.setBorderPainted(false);
        btnEnregistrer.setAlignmentX(CENTER_ALIGNMENT);
        btnEnregistrer.setBorder(new EmptyBorder(10, 30, 10, 30));

        btnEnregistrer.addActionListener(e -> {
            // ── VALIDATION ──
            if (txtCode.getText().trim().isEmpty() || txtNom.getText().trim().isEmpty()
                    || txtPrenom.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Le Code, le Nom et le Prénom sont obligatoires !",
                        "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (cbType.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(dialog,
                        "Veuillez sélectionner un type d'adhérent !",
                        "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ── CONSTRUCTION DE L'OBJET ──
            Adherent a = adherent != null ? adherent : new Adherent();
            a.setCodeAdherent(txtCode.getText().trim());
            a.setNom(txtNom.getText().trim());
            a.setPrenom(txtPrenom.getText().trim());
            a.setAdresse(txtAdresse.getText().trim());
            a.setType((TypeAdherent) cbType.getSelectedItem());
            if (adherent == null) a.setStatus("ACTIF");

            // ── APPEL DAO ──
            boolean succes = (adherent == null)
                    ? AdherentDao.ajouter(a)
                    : AdherentDao.modifier(a);

            if (succes) {
                JOptionPane.showMessageDialog(dialog,
                        adherent == null ? "Adhérent ajouté avec succès !" : "Adhérent modifié avec succès !",
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                chargerAdherents("");
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "Une erreur est survenue. Vérifiez que le code n'est pas déjà utilisé.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(Box.createVerticalStrut(20));
        panel.add(btnEnregistrer);

        dialog.add(new JScrollPane(panel));
        dialog.setVisible(true);
    }

    /** Ouvre le formulaire avec l'adhérent sélectionné. */
    private void modifierAdherent() {
        Adherent a = getAdherentSelectionne();
        if (a != null) ouvrirFormulaire(a);
    }

    /** Supprime l'adhérent sélectionné après confirmation. */
    private void supprimerAdherent() {
        Adherent a = getAdherentSelectionne();
        if (a == null) return;

        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer l'adhérent \"" + a.getNomComplet() + "\" ?\n"
                + "Cette action est irréversible.",
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choix == JOptionPane.YES_OPTION) {
            if (AdherentDao.supprimer(a.getId())) {
                JOptionPane.showMessageDialog(this,
                        "Adhérent supprimé avec succès !",
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Impossible de supprimer cet adhérent.\n"
                        + "Il a peut-être des emprunts associés.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
            chargerAdherents("");
        }
    }

    /**
     * Bascule le statut ACTIF ↔ INACTIF de l'adhérent sélectionné.
     */
    private void toggleStatutAdherent() {
        Adherent a = getAdherentSelectionne();
        if (a == null) return;

        boolean estActif = "ACTIF".equalsIgnoreCase(a.getStatus());
        String nouveauStatut = estActif ? "INACTIF" : "ACTIF";
        String action = estActif ? "Désactiver" : "Réactiver";

        int choix = JOptionPane.showConfirmDialog(this,
                action + " l'adhérent \"" + a.getNomComplet() + "\" ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choix == JOptionPane.YES_OPTION) {
            a.setStatus(nouveauStatut);
            if (AdherentDao.modifier(a)) {
                chargerAdherents("");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Une erreur est survenue.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── MÉTHODES UTILITAIRES UI ──────────────────────────────────────────────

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