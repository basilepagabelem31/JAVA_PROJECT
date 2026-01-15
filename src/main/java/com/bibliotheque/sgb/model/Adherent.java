package com.bibliotheque.sgb.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.List;
import java.time.LocalDate;
import java.util.ArrayList;

@Entity
@Table(name = "adherents")
public class Adherent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer numAdherent;

    private String nom;
    private String prenom;
    private String adresse;

    @Column(unique = true, nullable = false)
    private String email; 

    @Column(nullable = false)
    private String password;

    // Correction : Suppression de @Temporal (incompatible avec LocalDate)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateInscription;

    // Correction : Précision du mapping pour la clé étrangère
    @ManyToOne
    @JoinColumn(name = "matricule_bibliothecaire", referencedColumnName = "matricule")
    private Bibliothecaire bibliothecaire;

    @OneToMany(mappedBy = "adherent", cascade = CascadeType.ALL)
    private List<Emprunt> emprunts = new ArrayList<>();

    @OneToMany(mappedBy = "adherent", cascade = CascadeType.ALL)
    private List<Reservation> reservations = new ArrayList<>();

    public Adherent() {}

    public Adherent(String nom, String prenom, String adresse, String email, String password, LocalDate dateInscription, Bibliothecaire bibliothecaire) {
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.email = email;
        this.password = password;
        this.dateInscription = dateInscription;
        this.bibliothecaire = bibliothecaire;
    }

    // --- Getters et Setters ---
    public Integer getNumAdherent() { return numAdherent; }
    public void setNumAdherent(Integer numAdherent) { this.numAdherent = numAdherent; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { this.dateInscription = dateInscription; }

    public Bibliothecaire getBibliothecaire() { return bibliothecaire; }
    public void setBibliothecaire(Bibliothecaire bibliothecaire) { this.bibliothecaire = bibliothecaire; }

    public List<Emprunt> getEmprunts() { return emprunts; }
    public void setEmprunts(List<Emprunt> emprunts) { this.emprunts = emprunts; }

    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }
}