package com.bibliotheque.sgb.service;

import com.bibliotheque.sgb.model.Bibliothecaire;
import com.bibliotheque.sgb.repository.BibliothecaireRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BibliothecaireService {

    @Autowired
    private BibliothecaireRepository bibliothecaireRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Bibliothecaire> listerTous() {
        return bibliothecaireRepository.findAll();
    }

    /**
     * 🔐 Enregistrement bibliothécaire avec hachage intelligent
     */
    public Bibliothecaire sauvegarder(Bibliothecaire bibliothecaire) {
        
        // On récupère l'ancien bibliothécaire s'il existe (cas d'une modification)
        Optional<Bibliothecaire> existing = bibliothecaireRepository.findById(bibliothecaire.getMatricule());

        if (existing.isEmpty()) {
            // NOUVEAU : On encode le mot de passe obligatoirement
            bibliothecaire.setMotDePasse(passwordEncoder.encode(bibliothecaire.getMotDePasse()));
        } else {
            // MODIFICATION : 
            // On vérifie si le mot de passe envoyé est différent de celui en base
            // ou s'il n'est pas déjà haché (BCrypt commence par $2a$)
            if (!bibliothecaire.getMotDePasse().startsWith("$2a$")) {
                bibliothecaire.setMotDePasse(passwordEncoder.encode(bibliothecaire.getMotDePasse()));
            } else {
                // On garde l'ancien mot de passe haché tel quel
                bibliothecaire.setMotDePasse(existing.get().getMotDePasse());
            }
        }

        return bibliothecaireRepository.save(bibliothecaire);
    }

    public Bibliothecaire trouverParMatricule(String matricule) {
        return bibliothecaireRepository.findById(matricule).orElse(null);
    }
}
