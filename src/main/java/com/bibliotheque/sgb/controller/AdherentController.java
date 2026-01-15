package com.bibliotheque.sgb.controller;

import com.bibliotheque.sgb.model.Adherent;
import com.bibliotheque.sgb.model.Bibliothecaire;
import com.bibliotheque.sgb.model.Emprunt;
import com.bibliotheque.sgb.model.Reservation;
import com.bibliotheque.sgb.repository.BibliothecaireRepository;
import com.bibliotheque.sgb.model.Livre;
import com.bibliotheque.sgb.service.AdherentService;
import com.bibliotheque.sgb.service.EmpruntService;
import com.bibliotheque.sgb.service.LivreService;
import com.bibliotheque.sgb.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Date ;

@Controller
@RequestMapping("/adherent")
public class AdherentController {

    @Autowired
    private LivreService livreService;

    @Autowired
    private EmpruntService empruntService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private AdherentService adherentService;
    
    @Autowired
    private BibliothecaireRepository bibliothecaireRepository;

    // =========================
    // DASHBOARD ADHÉRENT
    // =========================
    @GetMapping("/home")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Adherent adherent = adherentService.trouverParEmail(userDetails.getUsername());
        if (adherent == null) return "redirect:/login?error=true";

        List<Emprunt> emprunts = empruntService.listerParAdherent(adherent);
        List<Reservation> reservations = reservationService.listerParAdherent(adherent);

        long empruntsEnCours = emprunts.stream().filter(e -> e.getDateRetourEffective() == null).count();

        model.addAttribute("adherent", adherent);
        model.addAttribute("emprunts", emprunts);
        model.addAttribute("empruntsEnCours", empruntsEnCours);
        model.addAttribute("reservations", reservations);
        model.addAttribute("reservationsActives", reservations.size());
        model.addAttribute("totalHistorique", emprunts.size());

        return "adherent/home";
    }

    // =========================
    // CATALOGUE
    // =========================
    @GetMapping("/catalogue")
    public String catalogue(@RequestParam(required = false) String search, Model model) {
        List<Livre> livres;
        if (search != null && !search.isEmpty()) {
            livres = livreService.chercherParTitre(search);
        } else {
            livres = livreService.listerTous();
        }
        model.addAttribute("livres", livres);
        model.addAttribute("search", search);
        return "adherent/catalogue";
    }

    // =========================
    // FORMULAIRE NOUVEL ADHÉRENT
    // =========================
    @GetMapping("/nouvel")
    public String formulaireNouvelAdherent(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        Adherent adherent = new Adherent();

        // Date d'inscription automatique
        adherent.setDateInscription(LocalDate.now());

        // Récupérer le bibliothécaire connecté
        Bibliothecaire bibliothecaireConnecte = bibliothecaireRepository
                .findById(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Bibliothécaire non trouvé !"));



        if (bibliothecaireConnecte == null) {
            // Rediriger si jamais aucun bibliothécaire n'est trouvé
            return "redirect:/login?error=true";
        }

        model.addAttribute("adherent", adherent);
        model.addAttribute("bibliothecaireConnecte", bibliothecaireConnecte);

        return "adherent/formulaire"; // le nom de ton template HTML
    }


    // =========================
    // ENREGISTRER UN ADHÉRENT
    // =========================
    @PostMapping("/enregistrer")
    public String enregistrerAdherent(@ModelAttribute Adherent adherent, HttpSession session) {

        // Forcer la date d'inscription
    	adherent.setDateInscription(LocalDate.now());

        // Forcer le bibliothécaire connecté
        Bibliothecaire bibliothecaire = (Bibliothecaire) session.getAttribute("bibliothecaireConnecte");
        adherent.setBibliothecaire(bibliothecaire);

        // Sauvegarder l'adhérent
        adherentService.sauvegarder(adherent);

        return "redirect:/adherent/home?success";
    }

    // =========================
    // EMPRUNTER UN LIVRE
    // =========================
    @GetMapping("/emprunter/{isbn}")
    public String emprunter(@PathVariable String isbn, @AuthenticationPrincipal UserDetails userDetails) {
        Adherent adherent = adherentService.trouverParEmail(userDetails.getUsername());
        if (adherent == null) return "redirect:/login?error=true";

        try {
            empruntService.emprunterLivre(isbn, adherent);
            return "redirect:/adherent/emprunts?success";
        } catch (RuntimeException e) {
            return "redirect:/adherent/catalogue?error=" + e.getMessage();
        }
    }

    // =========================
    // MES EMPRUNTS
    // =========================
    @GetMapping("/emprunts")
    public String mesEmprunts(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Adherent adherent = adherentService.trouverParEmail(userDetails.getUsername());
        if (adherent == null) return "redirect:/login?error=true";

        List<Emprunt> emprunts = empruntService.listerParAdherent(adherent);
        model.addAttribute("emprunts", emprunts);
        return "adherent/emprunts";
    }

    // =========================
    // RETOURNER UN LIVRE
    // =========================
    @GetMapping("/retour/{id}")
    public String retourLivre(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        Adherent adherent = adherentService.trouverParEmail(userDetails.getUsername());
        if (adherent == null) return "redirect:/login?error=true";

        empruntService.retournerLivre(id, adherent);
        return "redirect:/adherent/emprunts?retourSuccess";
    }

    // =========================
    // RÉSERVER UN LIVRE
    // =========================
    @GetMapping("/reserver/{isbn}")
    public String reserver(@PathVariable String isbn, @AuthenticationPrincipal UserDetails userDetails) {
        Adherent adherent = adherentService.trouverParEmail(userDetails.getUsername());
        if (adherent == null) return "redirect:/login?error=true";

        reservationService.reserverLivre(isbn, adherent);
        return "redirect:/adherent/reservations?success";
    }

    @GetMapping("/reservations/annuler/{id}")
    public String annulerReservation(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        Adherent adherent = adherentService.trouverParEmail(userDetails.getUsername());
        if (adherent == null) return "redirect:/login?error=true";

        try {
            reservationService.annulerReservation(id);
            return "redirect:/adherent/reservations?cancelSuccess";
        } catch (Exception e) {
            return "redirect:/adherent/reservations?error=" + e.getMessage();
        }
    }

    // =========================
    // MES RÉSERVATIONS
    // =========================
    @GetMapping("/reservations")
    public String mesReservations(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Adherent adherent = adherentService.trouverParEmail(userDetails.getUsername());
        if (adherent == null) return "redirect:/login?error=true";

        List<Reservation> reservations = reservationService.listerParAdherent(adherent);
        model.addAttribute("reservations", reservations);
        return "adherent/reservations";
    }

    // =========================
    // PROFIL ADHÉRENT
    // =========================
    @GetMapping("/profil")
    public String profil(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Adherent adherent = adherentService.trouverParEmail(userDetails.getUsername());
        if (adherent == null) return "redirect:/login?error=true";

        model.addAttribute("adherent", adherent);
        return "adherent/profil";
    }
    
    
    
    @GetMapping("/liste")
    public String listeAdherents(Model model, 
                                @RequestParam(name = "keyword", required = false) String keyword,
                                @RequestParam(name = "page", defaultValue = "1") int page) {
        
        Page<Adherent> pageAdherents = adherentService.listerPagine(keyword, page);
        
        model.addAttribute("adherents", pageAdherents.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageAdherents.getTotalPages());
        model.addAttribute("totalItems", pageAdherents.getTotalElements());
        model.addAttribute("keyword", keyword);
        
        return "adherent/liste-membres"; // Nom du fichier HTML
    }

    @PostMapping("/profil/modifier")
    public String modifierProfil(@ModelAttribute Adherent adherentForm, @AuthenticationPrincipal UserDetails userDetails) {
        Adherent adherent = adherentService.trouverParEmail(userDetails.getUsername());
        if (adherent == null) return "redirect:/login?error=true";

        // Mise à jour des champs modifiables
        adherent.setNom(adherentForm.getNom());
        adherent.setPrenom(adherentForm.getPrenom());
        adherent.setEmail(adherentForm.getEmail());
        adherent.setPassword(adherentForm.getPassword());
        adherent.setAdresse(adherentForm.getAdresse());

        adherentService.sauvegarder(adherent);
        return "redirect:/adherent/profil?success";
    }
    
    
    

   
  
}
