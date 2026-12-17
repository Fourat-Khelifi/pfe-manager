package com.example.pfemanager.repository;

import com.example.pfemanager.model.SujetPfe;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SujetPfeRepository extends JpaRepository<SujetPfe, Long> {

    List<SujetPfe> findDistinctByParticipantsEtudiantEmailOrderByIdDesc(String email);
}
