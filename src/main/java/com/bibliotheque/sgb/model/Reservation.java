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
    @Column(name = "date_reservation", nullable = false)
    private Date dateReservation;

    @Column(length = 20)
    private String statut; // Ex: "Active", "Annulée", "Terminée"

    // ----- Relations -----
    @ManyToOne(fetch = FetchType.LAZY)  // Pour éviter les chargements inutiles
    @JoinColumn(name = "num_adherent", nullable = false)
    private Adherent adherent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "isbn_livre", nullable = false)
    private Livre livre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matricule_bibliothecaire")
    private Bibliothecaire bibliothecaire;

    // ----- Constructeurs -----
    public Reservation() {
        this.statut = "Active"; // Valeur par défaut
        this.dateReservation = new Date();
    }

    // ----- Getters et Setters -----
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

    // ----- toString() utile pour debug -----
    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", dateReservation=" + dateReservation +
                ", statut='" + statut + '\'' +
                ", adherent=" + (adherent != null ? adherent.getNumAdherent() : null) +
                ", livre=" + (livre != null ? livre.getIsbn() : null) +
                ", bibliothecaire=" + (bibliothecaire != null ? bibliothecaire.getMatricule() : null) +
                '}';
    }
}
