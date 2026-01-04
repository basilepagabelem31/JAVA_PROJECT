package com.bibliotheque.sgb.controller;

import com.bibliotheque.sgb.model.*;
import com.bibliotheque.sgb.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BibliothequeController {

    @Autowired
    private LivreService livreService;
    
    @Autowired
    private EmpruntService empruntService;
    
    @Autowired
    private AdherentService adherentService;

    @Autowired
    private AuteurService auteurService;

    // --- ACCÈS & CONNEXION ---
    @GetMapping("/")
    public String index() { 
        return "index"; 
    }

    @GetMapping("/login")
    public String login() { 
        return "login"; 
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalLivres", livreService.listerTous().size());
        model.addAttribute("totalAdherents", adherentService.listerTous().size());
        model.addAttribute("totalEmprunts", empruntService.listerTous().size());
        return "dashboard";
    }

    // --- SECTION ADHÉRENTS ---
    @GetMapping("/adherents")
    public String listeAdherents(Model model) {
        model.addAttribute("adherents", adherentService.listerTous());
        return "adherents";
    }

    @GetMapping("/adherents/nouveau")
    public String formulaireAdherent(Model model) {
        model.addAttribute("adherent", new Adherent());
        return "formulaire-adherent";
    }

    @PostMapping("/adherents/enregistrer")
    public String enregistrerAdherent(@ModelAttribute("adherent") Adherent adherent) {
        adherentService.sauvegarder(adherent);
        return "redirect:/adherents?success";
    }

    // --- SECTION CATALOGUE & LIVRES ---
    @GetMapping("/catalogue")
    public String catalogue(@RequestParam(name = "search", required = false) String search, Model model) {
        if (search != null && !search.isEmpty()) {
            model.addAttribute("livres", livreService.chercherParTitre(search));
        } else {
            model.addAttribute("livres", livreService.listerTous());
        }
        return "catalogue";
    }

    @GetMapping("/livres/nouveau")
    public String nouveauLivre(Model model) {
        model.addAttribute("livre", new Livre());
        return "formulaire-livre";
    }

    @PostMapping("/livres/enregistrer")
    public String enregistrerLivre(@ModelAttribute("livre") Livre livre) {
        livreService.sauvegarder(livre);
        return "redirect:/catalogue?success";
    }

    // --- SECTION EMPRUNTS ---
    @GetMapping("/emprunts")
    public String listeEmprunts(Model model) {
        model.addAttribute("emprunts", empruntService.listerTous());
        return "emprunts";
    }

    // Route cruciale pour corriger l'erreur 404 du bouton "Nouveau Prêt"
    @GetMapping("/emprunts/nouveau")
    public String nouveauPretLibre(Model model) {
        model.addAttribute("tousLesAdherents", adherentService.listerTous());
        model.addAttribute("livres", livreService.listerTous());
        model.addAttribute("emprunt", new Emprunt());
        return "formulaire-emprunt";
    }

    // Route pour emprunter un livre spécifique depuis le catalogue
    @GetMapping("/emprunter/{isbn}")
    public String formulaireEmprunt(@PathVariable String isbn, Model model) {
        model.addAttribute("livreSelectionne", livreService.trouverParIsbn(isbn));
        model.addAttribute("tousLesAdherents", adherentService.listerTous());
        model.addAttribute("livres", livreService.listerTous());
        model.addAttribute("emprunt", new Emprunt());
        return "formulaire-emprunt";
    }

    @PostMapping("/emprunts/valider")
    public String validerEmprunt(@ModelAttribute("emprunt") Emprunt emprunt) {
        try {
            empruntService.enregistrerEmprunt(emprunt);
            return "redirect:/emprunts?success";
        } catch (RuntimeException e) {
            return "redirect:/catalogue?error=" + e.getMessage();
        }
    }

    @GetMapping("/emprunts/retour/{id}")
    public String validerRetour(@PathVariable Long id) {
        empruntService.supprimer(id);
        return "redirect:/emprunts?retourSuccess";
    }
}