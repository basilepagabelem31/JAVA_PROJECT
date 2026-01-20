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
@Transactional
public class EmpruntService {

    @Autowired
    private EmpruntRepository empruntRepository;

    @Autowired
    private LivreRepository livreRepository;

    @Autowired
    private AdherentRepository adherentRepository;

    // ===============================
    // ENREGISTRER UN EMPRUNT
    // ===============================
    public void enregistrerEmprunt(Emprunt emprunt) {

        Adherent adherent = adherentRepository
                .findById(emprunt.getAdherent().getNumAdherent())
                .orElseThrow(() -> new RuntimeException("Adhérent introuvable"));

        // 🔒 LIMITE : 2 LIVRES MAX
        int empruntsActifs =
                empruntRepository.countByAdherentAndDateRetourEffectiveIsNull(adherent);

        if (empruntsActifs >= 2) {
            throw new RuntimeException("Un adhérent ne peut pas emprunter plus de 2 livres.");
        }

        Livre livre = livreRepository
                .findById(emprunt.getLivre().getIsbn())
                .orElseThrow(() -> new RuntimeException("Livre introuvable"));

        if (livre.getNombreExemplaires() <= 0) {
            throw new RuntimeException("Aucun exemplaire disponible");
        }

        // Stock
        livre.setNombreExemplaires(livre.getNombreExemplaires() - 1);
        livreRepository.save(livre);

        // Dates
        Date today = new Date();
        emprunt.setDateEmprunt(today);
        emprunt.setDateRetour(new Date(today.getTime() + 30L * 24 * 60 * 60 * 1000));
        emprunt.setDateRetourEffective(null);

        empruntRepository.save(emprunt);
    }

    // ===============================
    // RETOUR (BIBLIOTHÉCAIRE)
    // ===============================
    public void retournerLivre(Long id) {

        Emprunt emprunt = empruntRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emprunt introuvable"));

        if (emprunt.getDateRetourEffective() != null) {
            throw new RuntimeException("Livre déjà retourné");
        }

        emprunt.setDateRetourEffective(new Date());

        Livre livre = emprunt.getLivre();
        livre.setNombreExemplaires(livre.getNombreExemplaires() + 1);

        livreRepository.save(livre);
        empruntRepository.save(emprunt);
    }

    // ===============================
    // LISTES
    // ===============================
    public List<Emprunt> listerTous() {
        return empruntRepository.findAll();
    }
}
