package com.example.pfemanager.service;

import com.example.pfemanager.dto.UserCreateDto;
import com.example.pfemanager.dto.UserResponseDto;
import com.example.pfemanager.dto.CreationEnseignantDto;
import com.example.pfemanager.dto.EnseignantListeDto;
import com.example.pfemanager.dto.EtudiantListeDto;
import com.example.pfemanager.dto.InscriptionEtudiantDto;
import java.util.List;

public interface UserService {

    UserResponseDto createEtudiant(InscriptionEtudiantDto inscriptionEtudiantDto);

    UserResponseDto createEnseignant(CreationEnseignantDto creationEnseignantDto);

    UserResponseDto createAdmin(UserCreateDto userCreateDto);

    List<EtudiantListeDto> findAllEtudiants();

    List<EnseignantListeDto> findAllEnseignants();

    void updateNombreMaximumPfe(Long enseignantId, int nombreMaximumPfe);
}
