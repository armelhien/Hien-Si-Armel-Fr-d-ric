package biblio.models;

/**
 * MODELE TYPE ADHERENT
 * Représente un type d'adhérent (Etudiant, Enseignant, Visiteur...)
 * Correspond à la table "types_adherents" en base de données.
 */
public class TypeAdherent {

    private int id;
    private String libelle;       // Ex: "Etudiant", "Enseignant", "Visiteur"
    private int maxEmprunts;      // Nombre max de livres empruntables
    private int dureePret;        // Durée du prêt en jours

    public TypeAdherent() {
    }

    public TypeAdherent(int id, String libelle, int maxEmprunts, int dureePret) {
        this.id = id;
        this.libelle = libelle;
        this.maxEmprunts = maxEmprunts;
        this.dureePret = dureePret;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public int getMaxEmprunts() { return maxEmprunts; }
    public void setMaxEmprunts(int maxEmprunts) { this.maxEmprunts = maxEmprunts; }

    public int getDureePret() { return dureePret; }
    public void setDureePret(int dureePret) { this.dureePret = dureePret; }

    @Override
    public String toString() {
        // Affiché dans le JComboBox
        return libelle + " (max: " + maxEmprunts + " livres, " + dureePret + " jours)";
    }
}