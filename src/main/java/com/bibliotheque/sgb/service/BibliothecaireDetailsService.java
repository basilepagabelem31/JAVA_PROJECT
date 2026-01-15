package com.bibliotheque.sgb.service;

import com.bibliotheque.sgb.model.Adherent;
import com.bibliotheque.sgb.model.Bibliothecaire;
import com.bibliotheque.sgb.repository.AdherentRepository;
import com.bibliotheque.sgb.repository.BibliothecaireRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class BibliothecaireDetailsService implements UserDetailsService {

    @Autowired
    private BibliothecaireRepository bibliothecaireRepository;

    @Autowired
    private AdherentRepository adherentRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier)
            throws UsernameNotFoundException {

        // 🔹 1. Bibliothécaire → login par matricule
        var biblioOpt = bibliothecaireRepository.findById(identifier);
        if (biblioOpt.isPresent()) {
            Bibliothecaire b = biblioOpt.get();
            return new User(
                    b.getMatricule(),
                    b.getMotDePasse(), // 🔐 hashé en base
                    Collections.singletonList(
                            new SimpleGrantedAuthority("ROLE_BIBLIOTHECAIRE")
                    )
            );
        }

        // 🔹 2. Adhérent → login par email
        var adherentOpt = adherentRepository.findByEmail(identifier);
        if (adherentOpt.isPresent()) {
            Adherent a = adherentOpt.get();
            return new User(
                    a.getEmail(),
                    a.getPassword(), // 🔐 hashé en base
                    Collections.singletonList(
                            new SimpleGrantedAuthority("ROLE_ADHERENT")
                    )
            );
        }

        // 🔹 3. Aucun utilisateur trouvé
        throw new UsernameNotFoundException(
                "Identifiant (matricule ou email) non trouvé : " + identifier
        );
    }
}
