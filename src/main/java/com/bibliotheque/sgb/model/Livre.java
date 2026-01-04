package com.bibliotheque.sgb.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "livres")
public class Livre {

    @Id
    private String isbn; // -ISBN: String pk

    private String titre; // +titre: String
    
    private String nomAuteur; // Permet l'écriture libre du nom de l'auteur

    @Temporal(TemporalType.DATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date annee_publication; // +année_publication: Date

    private int nombreExemplaires; // +nombreExemplaire: int (Logique de stock)

    // Relations pour les emprunts et réservations (Cascade pour éviter erreurs 500)
    @OneToMany(mappedBy = "livre", cascade = CascadeType.ALL)
    private List<Emprunt> emprunts;

    @OneToMany(mappedBy = "livre", cascade = CascadeType.ALL)
    private List<Reservation> reservations;

    public Livre() {}

    // Getters et Setters
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getNomAuteur() { return nomAuteur; }
    public void setNomAuteur(String nomAuteur) { this.nomAuteur = nomAuteur; }

    public Date getAnnee_publication() { return annee_publication; }
    public void setAnnee_publication(Date annee_publication) { this.annee_publication = annee_publication; }

    public int getNombreExemplaires() { return nombreExemplaires; }
    public void setNombreExemplaires(int nombreExemplaires) { this.nombreExemplaires = nombreExemplaires; }

    public List<Emprunt> getEmprunts() { return emprunts; }
    public void setEmprunts(List<Emprunt> emprunts) { this.emprunts = emprunts; }

    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }
}