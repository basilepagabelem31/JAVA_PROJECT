package com.bibliotheque.sgb.repository;

import com.bibliotheque.sgb.model.Livre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LivreRepository extends JpaRepository<Livre, String> {
    // Permet de chercher des livres dont le titre contient un mot-clé
    List<Livre> findByTitreContainingIgnoreCase(String motCle);
}