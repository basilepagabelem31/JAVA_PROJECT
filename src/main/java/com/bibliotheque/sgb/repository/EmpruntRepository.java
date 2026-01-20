package com.bibliotheque.sgb.repository;

import com.bibliotheque.sgb.model.Emprunt;
import com.bibliotheque.sgb.model.Adherent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {
    
    // Cette ligne permet à Spring de générer automatiquement la requête SQL
    // pour filtrer les emprunts par adhérent.
    List<Emprunt> findByAdherent(Adherent adherent);
    boolean existsByLivreIsbn(String isbn);
    int countByAdherentAndDateRetourEffectiveIsNull(Adherent adherent);


    
}