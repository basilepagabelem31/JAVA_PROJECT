package com.bibliotheque.sgb.service;

import com.bibliotheque.sgb.model.Adherent;
import com.bibliotheque.sgb.model.Emprunt;
import com.bibliotheque.sgb.model.Livre;
import com.bibliotheque.sgb.repository.AdherentRepository;
import com.bibliotheque.sgb.repository.EmpruntRepository;
import com.bibliotheque.sgb.repository.LivreRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class EmpruntService {

    @Autowired
    private EmpruntRepository empruntRepository;

    @Autowired
    private LivreRepository livreRepository;

    @Autowired
    private AdherentRepository adherentRepository;

    // ===============================
    // EMPRUNTER UN LIVRE
    // ===============================
    @Transactional
    public void emprunterLivre(String isbn, Adherent adherent) {

        Livre livre = livreRepository.findById(isbn)
                .orElseThrow(() -> new RuntimeException("Livre introuvable"));

        Adherent a = adherentRepository.findById(adherent.getNumAdherent())
                .orElseThrow(() -> new RuntimeException("Adhérent introuvable"));

        if (livre.getNombreExemplaires() <= 0) {
            throw new RuntimeException("Aucun exemplaire disponible");
        }

        // Mise à jour du stock
        livre.setNombreExemplaires(livre.getNombreExemplaires() - 1);
        livreRepository.save(livre);

        // Création de l’emprunt
        Emprunt emprunt = new Emprunt();
        emprunt.setLivre(livre);
        emprunt.setAdherent(a);

        Date today = new Date();
        emprunt.setDateEmprunt(today);

        // ⏳ RETOUR PRÉVU = aujourd’hui + 30 jours
        long thirtyDaysMillis = 30L * 24 * 60 * 60 * 1000;
        emprunt.setDateRetour(new Date(today.getTime() + thirtyDaysMillis));

        emprunt.setDateRetourEffective(null);

        empruntRepository.save(emprunt);
    }

    
    
    
    
    @Transactional
    public void enregistrerEmprunt(Emprunt emprunt) {

        Livre livre = livreRepository
                .findById(emprunt.getLivre().getIsbn())
                .orElseThrow(() -> new RuntimeException("Livre introuvable"));

        Adherent adherent = adherentRepository
                .findById(emprunt.getAdherent().getNumAdherent())
                .orElseThrow(() -> new RuntimeException("Adhérent introuvable"));

        if (livre.getNombreExemplaires() <= 0) {
            throw new RuntimeException("Aucun exemplaire disponible");
        }

        livre.setNombreExemplaires(livre.getNombreExemplaires() - 1);
        livreRepository.save(livre);

        emprunt.setDateEmprunt(new Date());
        empruntRepository.save(emprunt);
    }

    

    // ===============================
    // RETOURNER UN LIVRE (ADHERENT)
    // ===============================
    @Transactional
    public void retournerLivre(Long id, Adherent adherent) {

        Emprunt emprunt = empruntRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emprunt introuvable"));

        if (!emprunt.getAdherent().getNumAdherent().equals(adherent.getNumAdherent())) {
            throw new RuntimeException("Action interdite");
        }

        // Mettre la date du retour effective
        emprunt.setDateRetourEffective(new Date());

        // Le livre redevient disponible
        Livre livre = emprunt.getLivre();
        livre.setNombreExemplaires(livre.getNombreExemplaires() + 1);
        livreRepository.save(livre);

        empruntRepository.save(emprunt);
    }


    // ===============================
    // RETOUR (BIBLIOTHÉCAIRE)
    // ===============================
    @Transactional
    public void retournerLivre(Long id) {

        Emprunt emprunt = empruntRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emprunt introuvable"));

        emprunt.setDateRetourEffective(new Date());

        Livre livre = emprunt.getLivre();
        livre.setNombreExemplaires(livre.getNombreExemplaires() + 1);
        livreRepository.save(livre);

        empruntRepository.save(emprunt);
    }

    // ===============================
    // LISTES
    // ===============================
    public List<Emprunt> listerParAdherent(Adherent adherent) {
        return empruntRepository.findByAdherent(adherent);
    }

    public List<Emprunt> listerTous() {
        return empruntRepository.findAll();
    }
}
