/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.models;
import java.sql.Date;
/**
 * MODELE LIVRE
 * Représente un livre dans la bibliothèque.
 * Correspond exactement à la table "livres" en base de données.
 */

public class Livre {
    
    public enum Domaine {
        Scientifique, Litteraire
    }

    // Attributs correspondant aux colonnes BDD
    private int id;
    private String codeIsbn;
    private String titre;
    private Domaine domaine;    
    private String auteur;
    private String editeur;     
    private Date dateEdition;   
    private int nbExemplaires;  
    private int nbDisponibles;  

    public Livre() {
    }

    public Livre(int id, String codeIsbn, String titre, Domaine domaine, String auteur, String editeur, Date dateEdition, int nbExemplaires) {
        this.id = id;
        this.codeIsbn = codeIsbn;
        this.titre = titre;
        this.domaine = domaine;
        this.auteur = auteur;
        this.editeur = editeur;
        this.dateEdition = dateEdition;
        this.nbExemplaires = nbExemplaires;
        this.nbDisponibles = nbExemplaires; // Par défaut, tout est dispo à la création
    }
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodeIsbn() {
        return codeIsbn;
    }

    public void setCodeIsbn(String codeIsbn) {
        this.codeIsbn = codeIsbn;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public Domaine getDomaine() {
        return domaine;
    }

    public void setDomaine(Domaine domaine) {
        this.domaine = domaine;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public String getEditeur() {
        return editeur;
    }

    public void setEditeur(String editeur) {
        this.editeur = editeur;
    }

    public Date getDateEdition() {
        return dateEdition;
    }

    public void setDateEdition(Date dateEdition) {
        this.dateEdition = dateEdition;
    }

    public int getNbExemplaires() {
        return nbExemplaires;
    }

    public void setNbExemplaires(int nbExemplaires) {
        this.nbExemplaires = nbExemplaires;
    }

    public int getNbDisponibles() {
        return nbDisponibles;
    }

    public void setNbDisponibles(int nbDisponibles) {
        this.nbDisponibles = nbDisponibles;
    }

    // Méthode utilitaire
    public boolean estDisponible() {
        return nbDisponibles > 0;
    }

    @Override
    public String toString() {
        return titre + " (" + auteur + ")";
    }
}