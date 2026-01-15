package com.bibliotheque.sgb.config;

import com.bibliotheque.sgb.model.Bibliothecaire;
import com.bibliotheque.sgb.repository.BibliothecaireRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class InitialiseurDonnees implements CommandLineRunner {

    @Autowired
    private BibliothecaireRepository repo;
    
    @Autowired
    private PasswordEncoder encoder;

    @Override
    public void run(String... args) throws Exception {
        System.out.println(">>> Tentative de création du compte Admin...");
        
        // On force la création sans condition pour le test
        Bibliothecaire admin = new Bibliothecaire();
        admin.setMatricule("ADMIN02");
        admin.setNom("Admin");
        admin.setPrenom("Système");
        admin.setMotDePasse(encoder.encode("admin123")); 
        
        repo.save(admin);
        
        System.out.println(">>> Commande de sauvegarde envoyée à MySQL !");
    }
    
}