package com.example.pfemanager.service;

import com.example.pfemanager.dto.CreationSoutenanceDto;
import com.example.pfemanager.dto.DepotSujetPfeDto;
import com.example.pfemanager.dto.SaisieResultatDto;
import com.example.pfemanager.dto.SujetPfeListeDto;
import com.example.pfemanager.model.NiveauEtude;
import java.util.List;

public interface SujetPfeService {

    boolean deposerSujet(String emailPorteur, DepotSujetPfeDto depotSujetPfeDto);

    List<SujetPfeListeDto> findSujetsByEtudiant(String emailEtudiant);

    List<SujetPfeListeDto> findConfirmationsEnAttente(String emailBinome);

    NiveauEtude findNiveauEtude(String emailEtudiant);

    boolean confirmerBinome(Long sujetId, String emailBinome);

    List<SujetPfeListeDto> findSujetsDisponibles();

    List<SujetPfeListeDto> findSujetsEncadres(String emailEnseignant);

    boolean encadrerSujet(Long sujetId, String emailEnseignant);

    boolean seDesister(Long sujetId, String emailEnseignant);

    boolean validerSujet(Long sujetId, String emailAdministrateur);

    boolean creerSoutenance(Long sujetId, CreationSoutenanceDto dto, String emailAdministrateur);

    boolean enregistrerResultat(Long sujetId, SaisieResultatDto dto, String emailAdministrateur);

    List<SujetPfeListeDto> findTousLesSujets();

    boolean desistementPossible();
}
