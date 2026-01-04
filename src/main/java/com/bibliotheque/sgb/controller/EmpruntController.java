package com.bibliotheque.sgb.controller;

import com.bibliotheque.sgb.model.Emprunt;
import com.bibliotheque.sgb.repository.EmpruntRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/emprunts") // Toutes les URLs ici commencent par /emprunts
public class EmpruntController {

    @Autowired
    private EmpruntRepository empruntRepository;

    @PostMapping("/enregistrer") // URL finale : /emprunts/enregistrer
    public String enregistrerEmprunt(Emprunt emprunt) {
        empruntRepository.save(emprunt);
        return "redirect:/emprunts/liste"; // Redirige vers une page de liste après succès
    }
}