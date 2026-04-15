package biblio.models;

/**
 * MODELE ADHERENT
 * Représente un adhérent de la bibliothèque.
 * Correspond à la table "adherents" en base de données.
 */
public class Adherent {

    private int id;
    private String codeAdherent;   // Ex: ETU-001 (UNIQUE)
    private String nom;
    private String prenom;
    private String adresse;
    private TypeAdherent type;     // Relation avec types_adherents (type_id)
    private String status;         // ENUM : 'ACTIF' ou 'INACTIF'

    public Adherent() {
    }

    public Adherent(int id, String codeAdherent, String nom, String prenom,
                    String adresse, TypeAdherent type, String status) {
        this.id = id;
        this.codeAdherent = codeAdherent;
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.type = type;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodeAdherent() { return codeAdherent; }
    public void setCodeAdherent(String codeAdherent) { this.codeAdherent = codeAdherent; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public TypeAdherent getType() { return type; }
    public void setType(TypeAdherent type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // ── MÉTHODES UTILITAIRES ──────────────────────────────────────────────────

    /** Retourne "Nom Prénom"
     * @return  */
    public String getNomComplet() {
        return nom + " " + prenom;
    }

    /** Retourne true si le statut est ACTIF
     * @return  */
    public boolean estActif() {
        return "ACTIF".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return nom + " " + prenom + " [" + codeAdherent + "]";
    }
}