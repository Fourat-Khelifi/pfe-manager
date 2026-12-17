package com.example.pfemanager.service.impl;

import com.example.pfemanager.dto.DepotSujetPfeDto;
import com.example.pfemanager.dto.SujetPfeListeDto;
import com.example.pfemanager.model.Etudiant;
import com.example.pfemanager.model.NiveauEtude;
import com.example.pfemanager.model.ParticipantPfe;
import com.example.pfemanager.model.RoleParticipantPfe;
import com.example.pfemanager.model.StatutSujetPfe;
import com.example.pfemanager.model.SujetPfe;
import com.example.pfemanager.repository.EtudiantRepository;
import com.example.pfemanager.repository.ParticipantPfeRepository;
import com.example.pfemanager.repository.SujetPfeRepository;
import com.example.pfemanager.service.SujetPfeService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SujetPfeServiceImpl implements SujetPfeService {

    private final EtudiantRepository etudiantRepository;
    private final SujetPfeRepository sujetPfeRepository;
    private final ParticipantPfeRepository participantPfeRepository;

    public SujetPfeServiceImpl(
            EtudiantRepository etudiantRepository,
            SujetPfeRepository sujetPfeRepository,
            ParticipantPfeRepository participantPfeRepository) {
        this.etudiantRepository = etudiantRepository;
        this.sujetPfeRepository = sujetPfeRepository;
        this.participantPfeRepository = participantPfeRepository;
    }

    @Override
    @Transactional
    public boolean deposerSujet(String emailPorteur, DepotSujetPfeDto depotSujetPfeDto) {
        var porteurResult = etudiantRepository.findByEmail(emailPorteur);
        if (porteurResult.isEmpty()) {
            return false;
        }
        Etudiant porteur = porteurResult.get();

        if (porteur.getNiveau() == null || !isAvailable(porteur)) {
            return false;
        }
        Etudiant binome = null;
        if (porteur.getNiveau() == NiveauEtude.LICENCE) {
            if (depotSujetPfeDto.matriculeBinome() == null || depotSujetPfeDto.matriculeBinome().isBlank()) {
                return false;
            }
            var binomeResult = etudiantRepository.findByMatricule(depotSujetPfeDto.matriculeBinome());
            if (binomeResult.isEmpty()) {
                return false;
            }
            binome = binomeResult.get();
            if (binome.getId().equals(porteur.getId())) {
                return false;
            }
            if (binome.getNiveau() != NiveauEtude.LICENCE) {
                return false;
            }
            if (!isAvailable(binome)) {
                return false;
            }
        } else if (isEngineeringLevel(porteur.getNiveau())) {
            if (depotSujetPfeDto.matriculeBinome() != null && !depotSujetPfeDto.matriculeBinome().isBlank()) {
                return false;
            }
        } else {
            return false;
        }

        SujetPfe sujet = new SujetPfe();
        sujet.setTitre(depotSujetPfeDto.titre());
        sujet.setDescription(depotSujetPfeDto.description());
        sujet.setTechnologies(depotSujetPfeDto.technologies());
        sujet.setEntrepriseAccueil(depotSujetPfeDto.entrepriseAccueil());
        sujet.setEncadrantProfessionnel(depotSujetPfeDto.encadrantProfessionnel());
        sujet.addParticipant(porteur, RoleParticipantPfe.PORTEUR, true);
        if (binome != null) {
            sujet.addParticipant(binome, RoleParticipantPfe.BINOME, false);
        }
        sujetPfeRepository.save(sujet);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SujetPfeListeDto> findSujetsByEtudiant(String emailEtudiant) {
        return sujetPfeRepository.findDistinctByParticipantsEtudiantEmailOrderByIdDesc(emailEtudiant)
                .stream()
                .map(this::toListeDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SujetPfeListeDto> findConfirmationsEnAttente(String emailBinome) {
        return participantPfeRepository.findPendingConfirmations(emailBinome, RoleParticipantPfe.BINOME)
                .stream()
                .map(ParticipantPfe::getSujet)
                .map(this::toListeDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NiveauEtude findNiveauEtude(String emailEtudiant) {
        return etudiantRepository.findByEmail(emailEtudiant)
                .map(Etudiant::getNiveau)
                .orElse(null);
    }

    @Override
    @Transactional
    public boolean confirmerBinome(Long sujetId, String emailBinome) {
        var participantResult = participantPfeRepository
                .findBySujet_IdAndEtudiant_EmailAndRole(sujetId, emailBinome, RoleParticipantPfe.BINOME);
        if (participantResult.isEmpty()) {
            return false;
        }
        ParticipantPfe participant = participantResult.get();
        if (participant.isConfirme()) {
            return false;
        }
        participant.getSujet().confirmerBinome();
        return true;
    }

    private boolean isAvailable(Etudiant etudiant) {
        return !participantPfeRepository.existsByEtudiant_Id(etudiant.getId());
    }

    private SujetPfeListeDto toListeDto(SujetPfe sujet) {
        String porteur = sujet.getParticipants().stream()
                .filter(participant -> participant.getRole() == RoleParticipantPfe.PORTEUR)
                .map(ParticipantPfe::getEtudiant)
                .map(this::formatStudentName)
                .findFirst()
                .orElse("");
        String binome = sujet.getParticipants().stream()
                .filter(participant -> participant.getRole() == RoleParticipantPfe.BINOME)
                .map(ParticipantPfe::getEtudiant)
                .map(this::formatStudentName)
                .findFirst()
                .orElse(null);

        return new SujetPfeListeDto(
                sujet.getId(),
                sujet.getTitre(),
                sujet.getDescription(),
                sujet.getTechnologies(),
                sujet.getEntrepriseAccueil(),
                sujet.getEncadrantProfessionnel(),
                porteur,
                binome,
                sujet.getStatut());
    }

    private String formatStudentName(Etudiant etudiant) {
        return (etudiant.getPrenom() == null ? "" : etudiant.getPrenom())
                + " " + (etudiant.getNom() == null ? "" : etudiant.getNom());
    }

    private boolean isEngineeringLevel(NiveauEtude niveau) {
        return niveau == NiveauEtude.INGENIEUR || niveau == NiveauEtude.TERMINALE_INGENIEUR;
    }
}
