package com.bibliotheque.sgb.service;

import com.bibliotheque.sgb.model.Emprunt;
import com.bibliotheque.sgb.model.Livre;
import com.bibliotheque.sgb.repository.EmpruntRepository;
import com.bibliotheque.sgb.repository.LivreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EmpruntService {

    @Autowired
    private EmpruntRepository empruntRepository;

    @Autowired
    private LivreRepository livreRepository;

    @Transactional
    public void enregistrerEmprunt(Emprunt emprunt) {
        // 1. Récupérer le livre concerné
        Livre livre = livreRepository.findById(emprunt.getLivre().getIsbn()).orElse(null);

        if (livre != null) {
            // 2. Vérifier si le stock est suffisant
            if (livre.getNombreExemplaires() > 0) {
                // 3. Diminuer le stock de 1
                livre.setNombreExemplaires(livre.getNombreExemplaires() - 1);
                livreRepository.save(livre);

                // 4. Enregistrer l'emprunt
                empruntRepository.save(emprunt);
            } else {
                throw new RuntimeException("Plus d'exemplaires disponibles pour ce livre !");
            }
        }
    }

    public List<Emprunt> listerTous() {
        return empruntRepository.findAll();
    }

    @Transactional
    public void supprimer(Long id) {
        // Optionnel : On pourrait rendre l'exemplaire au stock ici lors de la suppression
        empruntRepository.deleteById(id);
    }
}