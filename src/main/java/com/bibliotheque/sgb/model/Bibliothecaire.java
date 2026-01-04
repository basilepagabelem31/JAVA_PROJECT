package com.bibliotheque.sgb.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "bibliothecaires")
public class Bibliothecaire {

    @Id
    private String matricule; // -matricule: String pk

    private String nom; // +nom: String
    private String prenom; // +prenom: String
    private String motDePasse; // -motDePasse: String

    @OneToMany(mappedBy = "bibliothecaire")
    private List<Adherent> adherents = new ArrayList<>();

    // Nous avons supprimé la relation avec Emprunt ici 
    // car le champ 'bibliothecaire' n'existe plus dans la classe Emprunt.

    public Bibliothecaire() {}

    public Bibliothecaire(String matricule, String nom, String prenom, String motDePasse) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.motDePasse = motDePasse;
    }

    // Getters et Setters
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public List<Adherent> getAdherent() { return adherents; }
    public void setAdherent(List<Adherent> adherents) { this.adherents = adherents; }
}