package com.bibliotheque.sgb.model;

import jakarta.persistence.*;

@Entity
@Table(name = "exemplaires")
public class Exemplaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idExemplaire; // PK (int/Long selon diagramme)

    private int nombreExemplaire;

    @ManyToOne
    @JoinColumn(name = "isbn_livre")
    private Livre livre;

    public Exemplaire() {}

    public Exemplaire(int nombreExemplaire, Livre livre) {
        this.nombreExemplaire = nombreExemplaire;
        this.livre = livre;
    }

    // Getters et Setters compacts
    public Long getIdExemplaire() { return idExemplaire; }
    public void setIdExemplaire(Long idExemplaire) { this.idExemplaire = idExemplaire; }
    public int getNombreExemplaire() { return nombreExemplaire; }
    public void setNombreExemplaire(int nombreExemplaire) { this.nombreExemplaire = nombreExemplaire; }
    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }
}