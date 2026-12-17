package com.example.pfemanager.repository;

import com.example.pfemanager.model.Etudiant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    boolean existsByMatricule(String matricule);

    Optional<Etudiant> findByEmail(String email);

    Optional<Etudiant> findByMatricule(String matricule);
}
