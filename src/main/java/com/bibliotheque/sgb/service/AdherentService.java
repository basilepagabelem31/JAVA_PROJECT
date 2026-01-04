package com.bibliotheque.sgb.service;

import com.bibliotheque.sgb.model.Adherent;
import com.bibliotheque.sgb.repository.AdherentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AdherentService {

    @Autowired
    private AdherentRepository adherentRepository;

    public List<Adherent> listerTous() {
        return adherentRepository.findAll();
    }

    public Adherent sauvegarder(Adherent adherent) {
        return adherentRepository.save(adherent);
    }

    public Adherent trouverParId(Long id) {
        return adherentRepository.findById(id).orElse(null);
    }

    public void supprimer(Long id) {
        adherentRepository.deleteById(id);
    }
}