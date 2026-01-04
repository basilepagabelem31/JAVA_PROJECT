package com.bibliotheque.sgb.repository;

import com.bibliotheque.sgb.model.Bibliothecaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BibliothecaireRepository extends JpaRepository<Bibliothecaire, String> {
    // On enlève findByLogin car le login est maintenant le matricule (Id)
}