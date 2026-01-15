package com.bibliotheque.sgb.service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
    
    
 // Dans AuteurService.java
    public Auteur trouverParId(String id) {
        return auteurRepository.findById(id).orElse(null);
    }
    
    
    
 // ... dans la classe AuteurService
    public Page<Auteur> listerPagine(int pageNum) {
        // 10 est le nombre d'éléments par page
        Pageable pageable = PageRequest.of(pageNum - 1, 10);
        return auteurRepository.findAll(pageable);
    }
}



