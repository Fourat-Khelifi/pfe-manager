package com.example.pfemanager.repository;

import com.example.pfemanager.model.Enseignant;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    Optional<Enseignant> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select enseignant from Enseignant enseignant where enseignant.email = :email")
    Optional<Enseignant> findByEmailForUpdate(@Param("email") String email);
}
