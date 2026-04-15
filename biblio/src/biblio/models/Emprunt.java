package biblio.models;

import java.sql.Date;

/**
 * MODELE EMPRUNT
 * Représente un emprunt dans la bibliothèque.
 * Correspond à la table "emprunts" en base de données.
 */
public class Emprunt {

    public enum Status {
        EN_COURS, RENDU, EN_RETARD
    }

    private int id;
    private int adherentId;
    private int livreId;
    private Date dateEmprunt;
    private Date dateRetourPrevue;
    private Date dateRetour;        // NULL si pas encore rendu
    private Status status;

    // Objets liés (chargés via JOIN)
    private Adherent adherent;
    private Livre livre;

    public Emprunt() {
    }

    public Emprunt(int adherentId, int livreId, Date dateEmprunt, Date dateRetourPrevue) {
        this.adherentId = adherentId;
        this.livreId = livreId;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
        this.status = Status.EN_COURS;
    }

    // ── GETTERS / SETTERS ─────────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAdherentId() { return adherentId; }
    public void setAdherentId(int adherentId) { this.adherentId = adherentId; }

    public int getLivreId() { return livreId; }
    public void setLivreId(int livreId) { this.livreId = livreId; }

    public Date getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(Date dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public Date getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(Date dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }

    public Date getDateRetour() { return dateRetour; }
    public void setDateRetour(Date dateRetour) { this.dateRetour = dateRetour; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }

    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }

    // ── MÉTHODES UTILITAIRES ──────────────────────────────────────────────────

    public boolean estEnRetard() {
        return status == Status.EN_RETARD;
    }

    public boolean estRendu() {
        return status == Status.RENDU;
    }

    public boolean estEnCours() {
        return status == Status.EN_COURS;
    }
}