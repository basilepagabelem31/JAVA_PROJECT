package com.bibliotheque.sgb.service;

import com.bibliotheque.sgb.model.Adherent;
import com.bibliotheque.sgb.repository.AdherentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;

@Service
public class AdherentService {

    @Autowired
    private AdherentRepository adherentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ------------------ CRUD ------------------

    public List<Adherent> listerTous() {
        return adherentRepository.findAll();
    }

    /**
     * 🔐 Inscription d’un adhérent
     * - hash du mot de passe
     * - date d’inscription automatique
     */
    public Adherent sauvegarder(Adherent adherent) {
        // Cas d'une NOUVELLE inscription
        if (adherent.getNumAdherent() == null) {
            // Hachage uniquement à la création
            adherent.setPassword(passwordEncoder.encode(adherent.getPassword()));
            // Date fixée une seule fois à la création
            adherent.setDateInscription(LocalDate.now());
        } 
        // Si c'est une modification (id != null), on ne touche pas à la date 
        // et on ne ré-encode pas le mot de passe (déjà haché en base)

        return adherentRepository.save(adherent);
    }

    public Adherent trouverParId(Integer id) {
        return adherentRepository.findById(id).orElse(null);
    }

    public void supprimer(Integer id) {
        adherentRepository.deleteById(id);
    }

    // ------------------ Sécurité ------------------

    /**
     * Utilisée pour l'authentification (login par email)
     */
    public Adherent trouverParEmail(String email) {
        return adherentRepository.findByEmail(email).orElse(null);
    }

    /**
     * Vérifie si l’email existe déjà
     */
    public boolean existeParEmail(String email) {
        return adherentRepository.findByEmail(email).isPresent();
    }

    // ------------------ Pagination ------------------

    public Page<Adherent> listerPagine(String keyword, int pageNum) {
        Pageable pageable = PageRequest.of(
                pageNum - 1,
                10,
                Sort.by("nom").ascending()
        );

        if (keyword != null && !keyword.isEmpty()) {
            return adherentRepository
                    .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(
                            keyword, keyword, pageable
                    );
        }

        return adherentRepository.findAll(pageable);
    }
    
    
    public Adherent getById(Integer id) {
        return adherentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Adhérent introuvable"));
    }

    public void update(Adherent adherent) {
        adherentRepository.save(adherent);
    }

}
