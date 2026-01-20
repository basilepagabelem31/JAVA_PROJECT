package com.bibliotheque.sgb.controller;

import com.bibliotheque.sgb.model.*;
import com.bibliotheque.sgb.repository.BibliothecaireRepository;
import com.bibliotheque.sgb.service.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @Autowired
    private BibliothecaireRepository bibliothecaireRepository;

    // =========================
    // DASHBOARD BIBLIOTHÉCAIRE
    // =========================
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalLivres", livreService.listerTous().size());
        model.addAttribute("totalAuteurs", auteurService.listerTous().size());
        model.addAttribute("totalAdherents", adherentService.listerTous().size());
        model.addAttribute("totalEmprunts", empruntService.listerTous().size());
        return "dashboard";
    }

    // =========================
    // GESTION DES ADHÉRENTS (Paginée)
    // =========================
    @GetMapping("/adherents")
    public String listeAdherents(Model model, 
                                @RequestParam(name = "keyword", required = false) String keyword,
                                @RequestParam(name = "page", defaultValue = "1") int page) {
        
        Page<Adherent> pageAdherents = adherentService.listerPagine(keyword, page);
        
        model.addAttribute("adherents", pageAdherents.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageAdherents.getTotalPages());
        model.addAttribute("totalItems", pageAdherents.getTotalElements());
        model.addAttribute("keyword", keyword);
        
        return "adherents"; 
    }
    
    
    
    


    
    

    @GetMapping("/adherents/nouveau")
    public String formulaireAdherent(Model model) {
        model.addAttribute("adherent", new Adherent());
        return "formulaire-adherent";
    }

    @PostMapping("/adherents/enregistrer")
    public String enregistrerAdherent(@ModelAttribute Adherent adherent, 
                                     @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            Bibliothecaire biblio = bibliothecaireRepository.findById(userDetails.getUsername()).orElse(null);
            adherent.setBibliothecaire(biblio);
            System.out.println(">>> Liaison avec : " + (biblio != null ? biblio.getMatricule() : "NULL"));
        }
        adherentService.sauvegarder(adherent);
        return "redirect:/adherents?success";
    }

    @GetMapping("/adherents/supprimer/{id}")
    public String supprimerAdherent(@PathVariable Integer id) {
        adherentService.supprimer(id);
        return "redirect:/adherents?deleted";
    }
    
    
 // AFFICHAGE DU FORMULAIRE DE MODIFICATION
    @GetMapping("/adherents/modifier/{id}")
    public String modifierForm(@PathVariable Integer id, Model model) {
        Adherent adherent = adherentService.trouverParId(id);
        if (adherent == null) {
            return "redirect:/adherents?error=notfound";
        }
        model.addAttribute("adherent", adherent);
        // Assure-toi que le fichier est bien dans templates/bibliothecaire/modifier-adherent.html
        return "modifier-adherent"; 
    }

    // TRAITEMENT DE LA MODIFICATION
    @PostMapping("/adherents/modifier")
    public String modifierAdherent(@ModelAttribute Adherent adherentForm, 
                                   @AuthenticationPrincipal UserDetails userDetails) {
        
        Adherent adherentExistant = adherentService.trouverParId(adherentForm.getNumAdherent());
        
        if (adherentExistant == null) {
            return "redirect:/adherents?error=notfound";
        }

        // Mise à jour des données de base
        adherentExistant.setNom(adherentForm.getNom());
        adherentExistant.setPrenom(adherentForm.getPrenom());
        adherentExistant.setAdresse(adherentForm.getAdresse());
        adherentExistant.setEmail(adherentForm.getEmail());

        // Gestion du mot de passe : on ne le change que si l'utilisateur en a saisi un nouveau
        if (adherentForm.getPassword() != null && !adherentForm.getPassword().trim().isEmpty()) {
            // Le service s'occupera du hachage
            adherentExistant.setPassword(adherentForm.getPassword());
        }

        // On préserve le bibliothécaire référent (important !)
        if (userDetails != null && adherentExistant.getBibliothecaire() == null) {
            Bibliothecaire biblio = bibliothecaireRepository.findById(userDetails.getUsername()).orElse(null);
            adherentExistant.setBibliothecaire(biblio);
        }

        adherentService.sauvegarder(adherentExistant);
        return "redirect:/adherents?success=modifie";
    }

    // =========================
    // CATALOGUE & LIVRES
    // =========================
    @GetMapping("/catalogue")
    public String catalogue(@RequestParam(required = false) String search, Model model) {
        List<Livre> livres = (search != null && !search.isEmpty()) 
                ? livreService.chercherParTitre(search) 
                : livreService.listerTous();
        
        model.addAttribute("livres", livres);
        model.addAttribute("search", search);
        return "catalogue";
    }

 // AFFICHAGE FORMULAIRE AJOUT
    @GetMapping("/livres/nouveau")
    public String nouveauLivre(Model model) {
        model.addAttribute("livre", new Livre());
        model.addAttribute("auteurs", auteurService.listerTous()); // Liste pour le select
        return "formulaire-livre";
    }

 // Dans BibliothequeController.java

    @GetMapping("/livres/modifier") 
    public String modifierLivre(@RequestParam("isbn") String isbn, Model model) {
        Livre livreExistant = livreService.trouverParIsbn(isbn);
        
        if (livreExistant == null) {
            return "redirect:/catalogue?error=notfound";
        }
        
        model.addAttribute("livre", livreExistant);
        model.addAttribute("auteurs", auteurService.listerTous()); 
        return "formulaire-livre"; 
    }
    
    
    
   
    
    
    
    // ENREGISTREMENT (Fonctionne pour Ajout ET Modification)
    @PostMapping("/livres/enregistrer")
    public String enregistrerLivre(@ModelAttribute Livre livre) {
        livreService.sauvegarder(livre);
        return "redirect:/catalogue?success";
    }

    @GetMapping("/livres/supprimer/{isbn}")
    public String supprimerLivre(@PathVariable String isbn) {
        try {
            livreService.supprimer(isbn);
            return "redirect:/catalogue?deleted";
        } catch (RuntimeException e) {
            return "redirect:/catalogue?error=emprunt";
        }
    }


    // =========================
    // EMPRUNTS
    // =========================
    @GetMapping("/emprunts")
    public String listeEmprunts(Model model) {
        model.addAttribute("emprunts", empruntService.listerTous());
        return "emprunts";
    }

    @GetMapping("/emprunts/nouveau")
    public String nouveauEmprunt(Model model) {
        model.addAttribute("emprunt", new Emprunt());
        model.addAttribute("adherents", adherentService.listerTous());
        model.addAttribute("livres", livreService.listerTous());
        return "formulaire-emprunt";
    }

    @PostMapping("/emprunts/valider")
    public String validerEmprunt(@ModelAttribute Emprunt emprunt) {
        try {
            empruntService.enregistrerEmprunt(emprunt);
            return "redirect:/emprunts?success";
        } catch (RuntimeException e) {
            return "redirect:/emprunts?error=" + e.getMessage();
        }
    }

    @GetMapping("/emprunts/retour/{id}")
    public String retourLivre(@PathVariable Long id) {
        empruntService.retournerLivre(id);
        return "redirect:/emprunts?retourSuccess";
    }


    
    
 // =========================
 // GESTION DES AUTEURS
 // =========================

    @GetMapping("/auteurs")
    public String listeAuteurs(Model model, @RequestParam(name = "page", defaultValue = "1") int page) {
        Page<Auteur> pageAuteurs = auteurService.listerPagine(page);
        
        model.addAttribute("auteurs", pageAuteurs.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageAuteurs.getTotalPages());
        model.addAttribute("totalItems", pageAuteurs.getTotalElements());
        
        return "auteurs";
    }

 @GetMapping("/auteurs/nouveau")
 public String nouvelAuteur(Model model) {
     model.addAttribute("auteur", new Auteur());
     return "formulaire-auteur";
 }

 @GetMapping("/auteurs/modifier/{id}")
 public String modifierAuteur(@PathVariable("id") String id, Model model) {
     // On utilise la méthode du service qui est plus fiable
     Auteur auteur = auteurService.trouverParId(id); 
     
     if (auteur == null) {
         System.out.println(">>> ERREUR : Auteur avec ID " + id + " non trouvé.");
         return "redirect:/auteurs?error=notfound";
     }
     
     System.out.println(">>> MODIFICATION de l'auteur : " + auteur.getNom());
     model.addAttribute("auteur", auteur);
     return "formulaire-auteur";    // utilise le même formulaire d'ajout
 }

 @PostMapping("/auteurs/enregistrer")
 public String enregistrerAuteur(@ModelAttribute Auteur auteur) {
     auteurService.sauvegarder(auteur);
     return "redirect:/auteurs?success";
 }

 @GetMapping("/auteurs/supprimer/{id}")
 public String supprimerAuteur(@PathVariable String id) {
     auteurService.supprimer(id);
     return "redirect:/auteurs?deleted";
 }
    
}