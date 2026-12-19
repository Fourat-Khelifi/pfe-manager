package com.example.pfemanager.repository;

import com.example.pfemanager.model.SoutenancePfe;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SoutenancePfeRepository extends JpaRepository<SoutenancePfe, Long> {

    boolean existsByDateAndHeureAndSalleIgnoreCase(LocalDate date, LocalTime heure, String salle);

    List<SoutenancePfe> findByDateAndHeure(LocalDate date, LocalTime heure);

    Optional<SoutenancePfe> findBySujet_Id(Long sujetId);
}
