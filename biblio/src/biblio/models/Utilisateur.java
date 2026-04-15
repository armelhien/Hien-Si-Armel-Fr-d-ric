/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.models;

/**
 *
 * @author SYST
 */
public class Utilisateur {
    private int id;
    private String nomUtilisateur;
    private String prenomUtilisateur;
    private String login;
    private String motDePasse; // Le Hash
    private String role;

    public Utilisateur(){}

     public Utilisateur(int id, String nomUtilisateur, String prenomUtilisateur, String login,
             String motDePasse, String role) {
        this.id = id;
        this.nomUtilisateur = nomUtilisateur;
        this.prenomUtilisateur = prenomUtilisateur;
        this.login = login;
        this.motDePasse = motDePasse;
        this.role = role;
    }
     
      public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    public String getPrenomUtilisateur() {
        return prenomUtilisateur;
    }

    public void setPrenomUtilisateur(String prenomUtilisateur) {
        this.prenomUtilisateur = prenomUtilisateur;
    }
    
    public String getLogin() {
        return login;
    }
    
    public void setLogin(String login){
        this.login = login;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
   
    public String getNomComplet(){
        return prenomUtilisateur + " " + nomUtilisateur;
    }
}
