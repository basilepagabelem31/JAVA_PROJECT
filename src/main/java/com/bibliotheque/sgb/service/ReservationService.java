package com.bibliotheque.sgb.service;

import com.bibliotheque.sgb.model.Adherent;
import com.bibliotheque.sgb.model.Livre;
import com.bibliotheque.sgb.model.Reservation;
import com.bibliotheque.sgb.repository.LivreRepository;
import com.bibliotheque.sgb.repository.ReservationRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private LivreRepository livreRepository;

    // =========================
    // RÉSERVER UN LIVRE
    // =========================
    public void reserverLivre(String isbn, Adherent adherent) {

        Livre livre = livreRepository.findById(isbn).orElse(null);

        if (livre == null) {
            throw new RuntimeException("Livre introuvable");
        }

        // 🔒 Interdiction si disponible
        if (livre.getNombreExemplaires() > 0) {
            throw new RuntimeException("Livre disponible : réservation interdite");
        }

        Reservation reservation = new Reservation();
        reservation.setLivre(livre);
        reservation.setAdherent(adherent);
        reservation.setDateReservation(new Date());
        reservation.setStatut("EN_ATTENTE");

        reservationRepository.save(reservation);
    }

    // =========================
    // ANNULER UNE RÉSERVATION (Nouveau)
    // =========================
    public void annulerReservation(Long id) {
        // On vérifie si elle existe avant de supprimer pour éviter une erreur SQL
        if (reservationRepository.existsById(id)) {
            reservationRepository.deleteById(id);
        } else {
            throw new RuntimeException("Réservation introuvable ou déjà annulée.");
        }
    }

    // =========================
    // RÉSERVATIONS PAR ADHÉRENT
    // =========================
    public List<Reservation> listerParAdherent(Adherent adherent) {
        return reservationRepository.findByAdherent(adherent);
    }

    // =========================
    // (BIBLIOTHÉCAIRE)
    // =========================
    public List<Reservation> listerToutes() {
        return reservationRepository.findAll();
    }
}