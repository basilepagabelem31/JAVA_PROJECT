package com.bibliotheque.sgb.service;

import com.bibliotheque.sgb.model.Auteur;
import com.bibliotheque.sgb.repository.AuteurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AuteurService {
    @Autowired
    private AuteurRepository auteurRepository;

    public List<Auteur> listerTous() {
        return auteurRepository.findAll();
    }

    public void sauvegarder(Auteur auteur) {
        auteurRepository.save(auteur);
    }

    public void supprimer(String id) {
        auteurRepository.deleteById(id);
    }
}