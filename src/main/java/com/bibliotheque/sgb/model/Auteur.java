package com.bibliotheque.sgb.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "auteurs")
public class Auteur {

    @Id
    private String identifiant; // PK selon ton diagramme

    private String nom;
    private String nationalite;

    // Nous supprimons le mappedBy="auteurs" car la propriété 'auteurs' 
    // a été remplacée par 'nomAuteur' dans la classe Livre.
    @Transient // Cette annotation dit à Hibernate d'ignorer ce champ pour l'instant
    private List<Livre> livres;

    public Auteur() {}

    public Auteur(String identifiant, String nom, String nationalite) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.nationalite = nationalite;
    }

    // Getters et Setters
    public String getIdentifiant() { return identifiant; }
    public void setIdentifiant(String identifiant) { this.identifiant = identifiant; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getNationalite() { return nationalite; }
    public void setNationalite(String nationalite) { this.nationalite = nationalite; }
}