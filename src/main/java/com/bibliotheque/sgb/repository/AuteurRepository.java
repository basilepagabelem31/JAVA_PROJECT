package com.bibliotheque.sgb.repository;

import com.bibliotheque.sgb.model.Auteur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuteurRepository extends JpaRepository<Auteur, String> {
    // String car l'identifiant de l'auteur est un String dans ton modèle
}