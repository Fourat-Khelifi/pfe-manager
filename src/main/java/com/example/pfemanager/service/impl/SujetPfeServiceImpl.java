package com.example.pfemanager.service.impl;

import com.example.pfemanager.dto.CreationSoutenanceDto;
import com.example.pfemanager.dto.DepotSujetPfeDto;
import com.example.pfemanager.dto.SaisieResultatDto;
import com.example.pfemanager.dto.SujetPfeListeDto;
import com.example.pfemanager.model.Etudiant;
import com.example.pfemanager.model.Enseignant;
import com.example.pfemanager.model.NiveauEtude;
import com.example.pfemanager.model.ParticipantPfe;
import com.example.pfemanager.model.RoleParticipantPfe;
import com.example.pfemanager.model.StatutSujetPfe;
import com.example.pfemanager.model.SujetPfe;
import com.example.pfemanager.model.SoutenancePfe;
import com.example.pfemanager.repository.AdminRepository;
import com.example.pfemanager.repository.EtudiantRepository;
import com.example.pfemanager.repository.EnseignantRepository;
import com.example.pfemanager.repository.ParticipantPfeRepository;
import com.example.pfemanager.repository.SoutenancePfeRepository;
import com.example.pfemanager.repository.SujetPfeRepository;
import com.example.pfemanager.service.SujetPfeService;
import java.util.List;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SujetPfeServiceImpl implements SujetPfeService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final SujetPfeRepository sujetPfeRepository;
    private final ParticipantPfeRepository participantPfeRepository;
    private final AdminRepository adminRepository;
    private final SoutenancePfeRepository soutenancePfeRepository;
    private final LocalDate dateLimiteDesistement;

    public SujetPfeServiceImpl(
            EtudiantRepository etudiantRepository,
            EnseignantRepository enseignantRepository,
            SujetPfeRepository sujetPfeRepository,
            ParticipantPfeRepository participantPfeRepository,
            AdminRepository adminRepository,
            SoutenancePfeRepository soutenancePfeRepository,
            @Value("${pfe.date-limite-desistement}") LocalDate dateLimiteDesistement) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.sujetPfeRepository = sujetPfeRepository;
        this.participantPfeRepository = participantPfeRepository;
        this.adminRepository = adminRepository;
        this.soutenancePfeRepository = soutenancePfeRepository;
        this.dateLimiteDesistement = dateLimiteDesistement;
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

    @Override
    @Transactional(readOnly = true)
    public List<SujetPfeListeDto> findSujetsDisponibles() {
        return sujetPfeRepository
                .findByStatutAndEnseignantIsNullOrderByIdDesc(StatutSujetPfe.VALIDE)
                .stream()
                .map(this::toListeDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SujetPfeListeDto> findSujetsEncadres(String emailEnseignant) {
        return sujetPfeRepository.findByEnseignant_EmailOrderByIdDesc(emailEnseignant)
                .stream()
                .map(this::toListeDto)
                .toList();
    }

    @Override
    @Transactional
    public boolean encadrerSujet(Long sujetId, String emailEnseignant) {
        var enseignantResult = enseignantRepository.findByEmailForUpdate(emailEnseignant);
        if (enseignantResult.isEmpty()) {
            return false;
        }
        Enseignant enseignant = enseignantResult.get();
        if (enseignant.getNombreMaximumPfe() == null
                || sujetPfeRepository.countByEnseignant_Id(enseignant.getId())
                        >= enseignant.getNombreMaximumPfe()) {
            return false;
        }

        var sujetResult = sujetPfeRepository.findByIdForUpdate(sujetId);
        if (sujetResult.isEmpty()) {
            return false;
        }
        SujetPfe sujet = sujetResult.get();
        if (sujet.getStatut() != StatutSujetPfe.VALIDE || sujet.getEnseignant() != null) {
            return false;
        }

        sujet.encadrer(enseignant);
        return true;
    }

    @Override
    @Transactional
    public boolean seDesister(Long sujetId, String emailEnseignant) {
        if (!desistementPossible()) {
            return false;
        }
        var sujetResult = sujetPfeRepository.findByIdForUpdate(sujetId);
        if (sujetResult.isEmpty()) {
            return false;
        }
        SujetPfe sujet = sujetResult.get();
        if (sujet.getEnseignant() == null
                || !sujet.getEnseignant().getEmail().equals(emailEnseignant)) {
            return false;
        }

        sujet.annulerEncadrement();
        return true;
    }

    @Override
    @Transactional
    public boolean validerSujet(Long sujetId, String emailAdministrateur) {
        if (!isAdmin(emailAdministrateur)) {
            return false;
        }
        var sujetResult = sujetPfeRepository.findByIdForUpdate(sujetId);
        if (sujetResult.isEmpty()) {
            return false;
        }
        SujetPfe sujet = sujetResult.get();
        if (sujet.getStatut() != StatutSujetPfe.DEPOSE) {
            return false;
        }
        sujet.valider();
        return true;
    }

    @Override
    @Transactional
    public boolean creerSoutenance(Long sujetId, CreationSoutenanceDto dto, String emailAdministrateur) {
        if (!isAdmin(emailAdministrateur)) {
            return false;
        }
        var sujetResult = sujetPfeRepository.findByIdForUpdate(sujetId);
        if (sujetResult.isEmpty()) {
            return false;
        }
        SujetPfe sujet = sujetResult.get();
        if (sujet.getStatut() != StatutSujetPfe.ENCADRE || sujet.getEnseignant() == null) {
            return false;
        }

        var rapporteurResult = enseignantRepository.findById(dto.rapporteurId());
        var presidentResult = enseignantRepository.findById(dto.presidentId());
        if (rapporteurResult.isEmpty() || presidentResult.isEmpty()) {
            return false;
        }

        Enseignant encadrant = sujet.getEnseignant();
        Enseignant rapporteur = rapporteurResult.get();
        Enseignant president = presidentResult.get();
        Enseignant membre = null;
        if (dto.membreId() != null) {
            var membreResult = enseignantRepository.findById(dto.membreId());
            if (membreResult.isEmpty()) {
                return false;
            }
            membre = membreResult.get();
        }

        java.util.Set<Long> juryIds = new java.util.HashSet<>();
        juryIds.add(encadrant.getId());
        juryIds.add(rapporteur.getId());
        juryIds.add(president.getId());
        if (membre != null) {
            juryIds.add(membre.getId());
        }
        if (juryIds.size() != (membre == null ? 3 : 4)) {
            return false;
        }

        String salle = dto.salle().trim();
        if (salle.isBlank()) {
            return false;
        }
        if (soutenancePfeRepository.existsByDateAndHeureAndSalleIgnoreCase(dto.date(), dto.heure(), salle)) {
            return false;
        }

        for (SoutenancePfe soutenance : soutenancePfeRepository.findByDateAndHeure(dto.date(), dto.heure())) {
            if (soutenance.getEncadrant().getId().equals(encadrant.getId())
                    || soutenance.getRapporteur().getId().equals(encadrant.getId())
                    || soutenance.getPresident().getId().equals(encadrant.getId())
                    || (soutenance.getMembre() != null && soutenance.getMembre().getId().equals(encadrant.getId()))
                    || soutenance.getEncadrant().getId().equals(rapporteur.getId())
                    || soutenance.getRapporteur().getId().equals(rapporteur.getId())
                    || soutenance.getPresident().getId().equals(rapporteur.getId())
                    || (soutenance.getMembre() != null && soutenance.getMembre().getId().equals(rapporteur.getId()))
                    || soutenance.getEncadrant().getId().equals(president.getId())
                    || soutenance.getRapporteur().getId().equals(president.getId())
                    || soutenance.getPresident().getId().equals(president.getId())
                    || (soutenance.getMembre() != null && soutenance.getMembre().getId().equals(president.getId()))
                    || (membre != null && (soutenance.getEncadrant().getId().equals(membre.getId())
                            || soutenance.getRapporteur().getId().equals(membre.getId())
                            || soutenance.getPresident().getId().equals(membre.getId())
                            || (soutenance.getMembre() != null && soutenance.getMembre().getId().equals(membre.getId()))))) {
                return false;
            }
        }

        SoutenancePfe soutenance = new SoutenancePfe();
        soutenance.setSujet(sujet);
        soutenance.setDate(dto.date());
        soutenance.setHeure(dto.heure());
        soutenance.setSalle(salle);
        soutenance.setEncadrant(encadrant);
        soutenance.setRapporteur(rapporteur);
        soutenance.setPresident(president);
        soutenance.setMembre(membre);
        soutenancePfeRepository.save(soutenance);
        sujet.planifierSoutenance();
        return true;
    }

    @Override
    @Transactional
    public boolean enregistrerResultat(Long sujetId, SaisieResultatDto dto, String emailAdministrateur) {
        if (!isAdmin(emailAdministrateur)) {
            return false;
        }
        var sujetResult = sujetPfeRepository.findByIdForUpdate(sujetId);
        if (sujetResult.isEmpty()) {
            return false;
        }
        SujetPfe sujet = sujetResult.get();
        if (sujet.getStatut() != StatutSujetPfe.SOUTENANCE_PLANIFIEE) {
            return false;
        }
        var soutenanceResult = soutenancePfeRepository.findBySujet_Id(sujetId);
        if (soutenanceResult.isEmpty()) {
            return false;
        }

        SoutenancePfe soutenance = soutenanceResult.get();
        soutenance.setNote(dto.note());
        soutenance.setMention(dto.mention());
        soutenance.setRemarques(dto.remarques().trim());
        sujet.marquerSoutenu();
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SujetPfeListeDto> findTousLesSujets() {
        return sujetPfeRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::toListeDto)
                .toList();
    }

    @Override
    public boolean desistementPossible() {
        return !LocalDate.now(ZoneId.of("Europe/Paris")).isAfter(dateLimiteDesistement);
    }

    private boolean isAdmin(String emailAdministrateur) {
        return adminRepository.findByEmail(emailAdministrateur).isPresent();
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
        SoutenancePfe soutenance = soutenancePfeRepository.findBySujet_Id(sujet.getId()).orElse(null);

        return new SujetPfeListeDto(
                sujet.getId(),
                sujet.getTitre(),
                sujet.getDescription(),
                sujet.getTechnologies(),
                sujet.getEntrepriseAccueil(),
                sujet.getEncadrantProfessionnel(),
                porteur,
                binome,
                sujet.getStatut(),
                formatTeacherName(sujet.getEnseignant()),
                sujet.getEnseignant() == null ? null : sujet.getEnseignant().getId(),
                soutenance == null ? null : soutenance.getDate(),
                soutenance == null ? null : soutenance.getHeure(),
                soutenance == null ? null : soutenance.getSalle(),
                soutenance == null ? null : formatTeacherName(soutenance.getRapporteur()),
                soutenance == null ? null : soutenance.getRapporteur().getId(),
                soutenance == null ? null : formatTeacherName(soutenance.getPresident()),
                soutenance == null ? null : soutenance.getPresident().getId(),
                soutenance == null ? null : formatTeacherName(soutenance.getMembre()),
                soutenance == null || soutenance.getMembre() == null ? null : soutenance.getMembre().getId(),
                soutenance == null ? null : soutenance.getNote(),
                soutenance == null ? null : soutenance.getMention(),
                soutenance == null ? null : soutenance.getRemarques());
    }

    private String formatTeacherName(Enseignant enseignant) {
        if (enseignant == null) {
            return null;
        }
        return (enseignant.getPrenom() == null ? "" : enseignant.getPrenom())
                + " " + (enseignant.getNom() == null ? "" : enseignant.getNom());
    }

    private String formatStudentName(Etudiant etudiant) {
        return (etudiant.getPrenom() == null ? "" : etudiant.getPrenom())
                + " " + (etudiant.getNom() == null ? "" : etudiant.getNom());
    }

    private boolean isEngineeringLevel(NiveauEtude niveau) {
        return niveau == NiveauEtude.INGENIEUR || niveau == NiveauEtude.TERMINALE_INGENIEUR;
    }
}
