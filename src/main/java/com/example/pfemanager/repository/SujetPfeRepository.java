package com.example.pfemanager.repository;

import com.example.pfemanager.model.SujetPfe;
import com.example.pfemanager.model.StatutSujetPfe;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SujetPfeRepository extends JpaRepository<SujetPfe, Long> {

    List<SujetPfe> findDistinctByParticipantsEtudiantEmailOrderByIdDesc(String email);

    List<SujetPfe> findByStatutAndEnseignantIsNullOrderByIdDesc(StatutSujetPfe statut);

    List<SujetPfe> findByEnseignant_EmailOrderByIdDesc(String email);

    List<SujetPfe> findAllByOrderByIdDesc();

    long countByEnseignant_Id(Long enseignantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select sujet from SujetPfe sujet where sujet.id = :id")
    Optional<SujetPfe> findByIdForUpdate(@Param("id") Long id);
}
