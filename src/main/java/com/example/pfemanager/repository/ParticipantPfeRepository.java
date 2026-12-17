package com.example.pfemanager.repository;

import com.example.pfemanager.model.ParticipantPfe;
import com.example.pfemanager.model.RoleParticipantPfe;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParticipantPfeRepository extends JpaRepository<ParticipantPfe, Long> {

    boolean existsByEtudiant_Id(Long etudiantId);

    @Query("""
            select participant
            from ParticipantPfe participant
            join fetch participant.sujet
            where participant.etudiant.email = :email
              and participant.role = :role
              and participant.confirme = false
            order by participant.id
            """)
    List<ParticipantPfe> findPendingConfirmations(
            @Param("email") String email,
            @Param("role") RoleParticipantPfe role);

    Optional<ParticipantPfe> findBySujet_IdAndEtudiant_EmailAndRole(
            Long sujetId, String email, RoleParticipantPfe role);
}
