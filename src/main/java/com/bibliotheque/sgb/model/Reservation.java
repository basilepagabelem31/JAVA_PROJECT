package com.bibliotheque.sgb.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.DATE)
    private Date dateReservation;

    private String statut; // Ex: "Active", "Annulée", "Terminée"

    @ManyToOne
    @JoinColumn(name = "num_adherent")
    private Adherent adherent;

    @ManyToOne
    @JoinColumn(name = "isbn_livre")
    private Livre livre;

    @ManyToOne
    @JoinColumn(name = "matricule_bibliothecaire")
    private Bibliothecaire bibliothecaire;

    public Reservation() {}

    // Getters et Setters compacts
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Date getDateReservation() { return dateReservation; }
    public void setDateReservation(Date dateReservation) { this.dateReservation = dateReservation; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }
    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }
    public Bibliothecaire getBibliothecaire() { return bibliothecaire; }
    public void setBibliothecaire(Bibliothecaire bibliothecaire) { this.bibliothecaire = bibliothecaire; }
}