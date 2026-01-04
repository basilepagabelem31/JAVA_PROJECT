package com.bibliotheque.sgb.service;

import com.bibliotheque.sgb.model.Bibliothecaire;
import com.bibliotheque.sgb.repository.BibliothecaireRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class BibliothecaireDetailsService implements UserDetailsService {

    @Autowired
    private BibliothecaireRepository bibliothecaireRepository;

    @Override
    public UserDetails loadUserByUsername(String matricule) throws UsernameNotFoundException {
        // 1. On cherche le bibliothécaire par son matricule (qui sert de login)
        Bibliothecaire biblio = bibliothecaireRepository.findById(matricule)
                .orElseThrow(() -> new UsernameNotFoundException("Matricule non trouvé : " + matricule));

        // 2. On retourne l'utilisateur avec le matricule et le mot de passe corrigés
        // Attention aux majuscules : getMotDePasse (avec D et P majuscules)
        return new User(biblio.getMatricule(), biblio.getMotDePasse(), new ArrayList<>());
    }
}