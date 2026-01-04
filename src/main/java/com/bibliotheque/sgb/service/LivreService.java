package com.bibliotheque.sgb.service;

import com.bibliotheque.sgb.model.Livre;
import com.bibliotheque.sgb.repository.LivreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LivreService {
    @Autowired
    private LivreRepository livreRepository;

    public List<Livre> listerTous() {
        return livreRepository.findAll();
    }

    // Changé en "sauvegarder" pour correspondre au Controller
    public void sauvegarder(Livre livre) {
        livreRepository.save(livre);
    }

    // Changé en "supprimer" pour correspondre au Controller
    public void supprimer(String isbn) {
        livreRepository.deleteById(isbn);
    }

    public Livre trouverParIsbn(String isbn) {
        return livreRepository.findById(isbn).orElse(null);
    }

    public List<Livre> chercherParTitre(String motCle) {
        return livreRepository.findByTitreContainingIgnoreCase(motCle);
    }
}