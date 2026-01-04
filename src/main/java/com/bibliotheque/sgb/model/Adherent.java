package com.bibliotheque.sgb.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "adherents")
public class Adherent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long numAdherent; // +NumAdherent: int pk

    private String nom; // +nom: String
    private String prenom; // +prenom: String
    private String adresse; // +adresse: String

    @Temporal(TemporalType.DATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd") // Indispensable pour éviter l'erreur 400
    private Date dateInscription; // +DateInscription: Date

    // Relation conforme au diagramme : matricule est une FK
    @ManyToOne(cascade = CascadeType.PERSIST) 
    @JoinColumn(name = "matricule_bibliothecaire")
    private Bibliothecaire bibliothecaire;

    @OneToMany(mappedBy = "adherent", cascade = CascadeType.ALL)
    private List<Emprunt> emprunts = new ArrayList<>();

    @OneToMany(mappedBy = "adherent", cascade = CascadeType.ALL)
    private List<Reservation> reservations = new ArrayList<>();

    // Constructeur par défaut
    public Adherent() {}

    // Constructeur complet
    public Adherent(String nom, String prenom, String adresse, Date dateInscription, Bibliothecaire bibliothecaire) {
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.dateInscription = dateInscription;
        this.bibliothecaire = bibliothecaire;
    }

    // Getters et Setters
    public Long getNumAdherent() { return numAdherent; }
    public void setNumAdherent(Long numAdherent) { this.numAdherent = numAdherent; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public Date getDateInscription() { return dateInscription; }
    public void setDateInscription(Date dateInscription) { this.dateInscription = dateInscription; }

    public Bibliothecaire getBibliothecaire() { return bibliothecaire; }
    public void setBibliothecaire(Bibliothecaire bibliothecaire) { this.bibliothecaire = bibliothecaire; }

    public List<Emprunt> getEmprunts() { return emprunts; }
    public void setEmprunts(List<Emprunt> emprunts) { this.emprunts = emprunts; }

    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }
}