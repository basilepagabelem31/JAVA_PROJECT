package com.bibliotheque.sgb.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

@Entity
@Table(name = "emprunts")
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEmprunt;

    @Temporal(TemporalType.DATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date dateEmprunt;

    @Temporal(TemporalType.DATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date dateRetour;

    @ManyToOne
    @JoinColumn(name = "num_adherent")
    private Adherent adherent;

    @ManyToOne
    @JoinColumn(name = "isbn_livre")
    private Livre livre;

    // Constructeurs
    public Emprunt() {}

    public Emprunt(Date dateEmprunt, Date dateRetour, Adherent adherent, Livre livre) {
        this.dateEmprunt = dateEmprunt;
        this.dateRetour = dateRetour;
        this.adherent = adherent;
        this.livre = livre;
    }

    // Getters et Setters
    public Long getIdEmprunt() { return idEmprunt; }
    public void setIdEmprunt(Long idEmprunt) { this.idEmprunt = idEmprunt; }

    public Date getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(Date dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public Date getDateRetour() { return dateRetour; }
    public void setDateRetour(Date dateRetour) { this.dateRetour = dateRetour; }

    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }

    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }
}