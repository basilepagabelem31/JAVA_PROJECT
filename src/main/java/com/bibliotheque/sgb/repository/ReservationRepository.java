package com.bibliotheque.sgb.repository;

import com.bibliotheque.sgb.model.Adherent;
import com.bibliotheque.sgb.model.Reservation;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
	
	List<Reservation> findByAdherent(Adherent adherent);

}