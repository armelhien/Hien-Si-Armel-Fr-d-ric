package biblio.views;

import biblio.dao.AdherentDao;
import biblio.dao.EmpruntDao;
import biblio.dao.LivreDao;
import biblio.models.Adherent;
import biblio.models.Emprunt;
import biblio.models.Livre;
import biblio.utils.IconeUtils;
import biblio.utils.ExportExcel;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * PANEL GESTION DES EMPRUNTS
 * Affiche les emprunts, permet d'emprunter et de retourner un livre.
 * Gère toutes les contraintes du projet.
 */
public class EmpruntsPanel extends JPanel {

    // ── ATTRIBUTS ────────────────────────────────────────────────────────────
    private JTable tableEmprunts;
    private DefaultTableModel tableModel;
    private JTextField txtRecherche;
    private JComboBox<String> cbFiltreStatut;

    // ── CONSTRUCTEUR ─────────────────────────────────────────────────────────
    public EmpruntsPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));
        setBorder(new EmptyBorder(30, 30, 30, 30));

        // Vérifier les retards au chargement du panel
        EmpruntDao.verifierRetards();

        initUI();
    }

    // ── CONSTRUCTION DE L'INTERFACE ──────────────────────────────────────────
    private void initUI() {

        // ── HEADER ──
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel lbTitre = new JLabel("Gestion des Emprunts");
        lbTitre.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lbTitre.setForeground(new Color(26, 41, 64));

        JButton btnNouvelEmprunt = new JButton("Nouvel emprunt");
        btnNouvelEmprunt.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnNouvelEmprunt.setBackground(new Color(26, 115, 232));
        btnNouvelEmprunt.setForeground(Color.WHITE);
        btnNouvelEmprunt.setFocusPainted(false);
        btnNouvelEmprunt.setBorderPainted(false);
        btnNouvelEmprunt.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnNouvelEmprunt.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnNouvelEmprunt.setIcon(IconeUtils.charger("add.png", 18));
        btnNouvelEmprunt.addActionListener(e -> ouvrirFormulaireEmprunt());

        headerPanel.add(lbTitre, BorderLayout.WEST);
        headerPanel.add(btnNouvelEmprunt, BorderLayout.EAST);

        // ── BARRE FILTRE ──
        JPanel filtrePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtrePanel.setOpaque(false);
        filtrePanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel lbFiltre = new JLabel("Filtrer :");
        lbFiltre.setFont(new Font("Segoe UI", Font.BOLD, 13));

        cbFiltreStatut = new JComboBox<>(new String[]{"Tous", "EN_COURS", "EN_RETARD", "RENDU"});
        cbFiltreStatut.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbFiltreStatut.setPreferredSize(new Dimension(160, 35));
        cbFiltreStatut.addActionListener(e -> chargerEmprunts());

        filtrePanel.add(lbFiltre);
        filtrePanel.add(cbFiltreStatut);

        // ── TABLEAU ──
        // ID caché | Adhérent | Livre | Date Emprunt | Date Retour Prévue | Date Retour | Statut
        String[] colonnes = {"ID", "Adhérent", "Livre", "Date Emprunt", "Retour Prévu", "Date Retour", "Statut"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableEmprunts = new JTable(tableModel);
        tableEmprunts.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableEmprunts.setRowHeight(40);
        tableEmprunts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableEmprunts.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableEmprunts.getTableHeader().setBackground(new Color(26, 41, 64));
        tableEmprunts.getTableHeader().setForeground(Color.WHITE);

        // Cache colonne ID
        tableEmprunts.getColumnModel().getColumn(0).setMinWidth(0);
        tableEmprunts.getColumnModel().getColumn(0).setMaxWidth(0);
        tableEmprunts.getColumnModel().getColumn(0).setPreferredWidth(0);

        // Renderer pour colorier les lignes selon le statut
        tableEmprunts.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String statut = (String) tableModel.getValueAt(row, 6);
                    if ("EN_RETARD".equals(statut)) {
                        c.setBackground(new Color(255, 235, 235)); // rouge clair
                    } else if ("RENDU".equals(statut)) {
                        c.setBackground(new Color(235, 255, 235)); // vert clair
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableEmprunts);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        // ── BOUTONS ACTIONS ──
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionsPanel.setOpaque(false);

        JButton btnRetour = new JButton("Enregistrer le retour");
        btnRetour.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRetour.setBackground(new Color(52, 168, 83));
        btnRetour.setForeground(Color.WHITE);
        btnRetour.setFocusPainted(false);
        btnRetour.setBorderPainted(false);
        btnRetour.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRetour.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnRetour.setIcon(IconeUtils.charger("check.png", 16));

        JButton btnRetardataires = new JButton("Voir retardataires");
        btnRetardataires.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRetardataires.setBackground(new Color(234, 67, 53));
        btnRetardataires.setForeground(Color.WHITE);
        btnRetardataires.setFocusPainted(false);
        btnRetardataires.setBorderPainted(false);
        btnRetardataires.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRetardataires.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnRetardataires.setIcon(IconeUtils.charger("warning.png", 16));

        btnRetour.addActionListener(e -> enregistrerRetour());
        btnRetardataires.addActionListener(e -> {
            cbFiltreStatut.setSelectedItem("EN_RETARD");
            chargerEmprunts();
        });
        
         JButton btnExporter = new JButton("Exporter Excel");
        btnExporter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExporter.setBackground(new Color(52, 168, 83));
        btnExporter.setForeground(Color.WHITE);
        btnExporter.setFocusPainted(false);
        btnExporter.setBorderPainted(false);
        btnExporter.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExporter.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnExporter.setIcon(IconeUtils.charger("excel.png", 16));
        
        // Colonnes : 1=Adhérent, 2=Livre, 3=Date Emprunt, 4=Retour Prévu, 5=Date Retour, 6=Statut
        btnExporter.addActionListener(e -> ExportExcel.exporter(tableModel, "Liste des Emprunts",
        new int[]{1, 2, 3, 4, 5, 6}, this));

        actionsPanel.add(btnRetour);
        actionsPanel.add(btnRetardataires);
        actionsPanel.add(btnExporter);

        // ── PANEL CENTRAL ──
        JPanel centrePanel = new JPanel(new BorderLayout());
        centrePanel.setOpaque(false);
        centrePanel.add(filtrePanel, BorderLayout.NORTH);
        centrePanel.add(scrollPane, BorderLayout.CENTER);
        centrePanel.add(actionsPanel, BorderLayout.SOUTH);

        // ── ASSEMBLAGE FINAL ──
        add(headerPanel, BorderLayout.NORTH);
        add(centrePanel, BorderLayout.CENTER);

        chargerEmprunts();
    }

    // ── MÉTHODES LOGIQUE ─────────────────────────────────────────────────────

    /**
     * Charge les emprunts selon le filtre sélectionné.
     */
    private void chargerEmprunts() {
        tableModel.setRowCount(0);

        String filtre = (String) cbFiltreStatut.getSelectedItem();
        List<Emprunt> emprunts;

        if ("EN_RETARD".equals(filtre)) {
            emprunts = EmpruntDao.getRetardataires();
        } else if ("Tous".equals(filtre)) {
            emprunts = EmpruntDao.getAll();
        } else {
            // Filtre EN_COURS ou RENDU
            emprunts = EmpruntDao.getAll().stream()
                    .filter(e -> e.getStatus().name().equals(filtre))
                    .collect(java.util.stream.Collectors.toList());
        }

        if (emprunts.isEmpty()) {
            tableModel.addRow(new Object[]{0, "Aucun emprunt trouvé", "", "", "", "", ""});
        } else {
            for (Emprunt e : emprunts) {
                tableModel.addRow(new Object[]{
                    e.getId(),
                    e.getAdherent().getNomComplet() + " [" + e.getAdherent().getCodeAdherent() + "]",
                    e.getLivre().getTitre(),
                    e.getDateEmprunt(),
                    e.getDateRetourPrevue(),
                    e.getDateRetour() != null ? e.getDateRetour() : "-",
                    e.getStatus().name()
                });
            }
        }
    }

    /**
     * Ouvre le formulaire pour créer un nouvel emprunt.
     */
    private void ouvrirFormulaireEmprunt() {
        JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Nouvel emprunt", true);
        dialog.setSize(480, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);

        // JComboBox Adhérents (uniquement ACTIF)
        List<Adherent> adherents = AdherentDao.getAll().stream()
                .filter(Adherent::estActif)
                .collect(java.util.stream.Collectors.toList());
        JComboBox<Adherent> cbAdherent = new JComboBox<>(adherents.toArray(new Adherent[0]));
        cbAdherent.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbAdherent.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // JComboBox Livres (uniquement disponibles)
        List<Livre> livres = LivreDao.getAll().stream()
                .filter(l -> l.getNbDisponibles() > 0)
                .collect(java.util.stream.Collectors.toList());
        JComboBox<Livre> cbLivre = new JComboBox<>(livres.toArray(new Livre[0]));
        cbLivre.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbLivre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        panel.add(creerChampCombo("Adhérent *", cbAdherent));
        panel.add(creerChampCombo("Livre *", cbLivre));

        // Info : durée du prêt selon le type de l'adhérent sélectionné
        JLabel lbInfo = new JLabel(" ");
        lbInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lbInfo.setForeground(new Color(26, 115, 232));
        lbInfo.setAlignmentX(LEFT_ALIGNMENT);

        cbAdherent.addActionListener(e -> {
            Adherent a = (Adherent) cbAdherent.getSelectedItem();
            if (a != null && a.getType() != null) {
                lbInfo.setText("Durée du prêt : " + a.getType().getDureePret() + " jours"
                        + " | Max : " + a.getType().getMaxEmprunts() + " livres");
            }
        });
        // Déclencher au chargement
        if (!adherents.isEmpty()) cbAdherent.setSelectedIndex(0);

        panel.add(lbInfo);

        // Bouton Emprunter
        JButton btnEmprunter = new JButton("Enregistrer l'emprunt");
        btnEmprunter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEmprunter.setBackground(new Color(26, 115, 232));
        btnEmprunter.setForeground(Color.WHITE);
        btnEmprunter.setFocusPainted(false);
        btnEmprunter.setBorderPainted(false);
        btnEmprunter.setAlignmentX(CENTER_ALIGNMENT);
        btnEmprunter.setBorder(new EmptyBorder(10, 30, 10, 30));

        btnEmprunter.addActionListener(e -> {
            Adherent adherent = (Adherent) cbAdherent.getSelectedItem();
            Livre livre = (Livre) cbLivre.getSelectedItem();

            if (adherent == null || livre == null) {
                JOptionPane.showMessageDialog(dialog,
                        "Veuillez sélectionner un adhérent et un livre.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Appel DAO avec toutes les vérifications
            String erreur = EmpruntDao.emprunter(adherent.getId(), livre.getId());
            if (erreur == null) {
                JOptionPane.showMessageDialog(dialog,
                        "Emprunt enregistré avec succès !\n"
                        + "Livre : " + livre.getTitre() + "\n"
                        + "Adhérent : " + adherent.getNomComplet(),
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                chargerEmprunts();
            } else {
                JOptionPane.showMessageDialog(dialog,
                        erreur, "Emprunt impossible", JOptionPane.WARNING_MESSAGE);
            }
        });

        panel.add(Box.createVerticalStrut(20));
        panel.add(btnEmprunter);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    /**
     * Enregistre le retour du livre sélectionné.
     */
    private void enregistrerRetour() {
        int ligne = tableEmprunts.getSelectedRow();
        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un emprunt.",
                    "Aucune sélection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(ligne, 0);
        String statut = (String) tableModel.getValueAt(ligne, 6);
        String adherentNom = (String) tableModel.getValueAt(ligne, 1);
        String livreTitre = (String) tableModel.getValueAt(ligne, 2);

        if ("RENDU".equals(statut)) {
            JOptionPane.showMessageDialog(this,
                    "Ce livre a déjà été retourné.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int choix = JOptionPane.showConfirmDialog(this,
                "Confirmer le retour du livre ?\n"
                + "Adhérent : " + adherentNom + "\n"
                + "Livre : " + livreTitre,
                "Confirmation de retour",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choix == JOptionPane.YES_OPTION) {
            if (EmpruntDao.retourner(id)) {
                JOptionPane.showMessageDialog(this,
                        "Retour enregistré avec succès !",
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
                chargerEmprunts();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Une erreur est survenue.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── MÉTHODES UTILITAIRES UI ──────────────────────────────────────────────

    private JPanel creerChampCombo(String label, JComboBox<?> combo) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 12, 0));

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