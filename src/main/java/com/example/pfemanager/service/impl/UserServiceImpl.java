package com.example.pfemanager.service.impl;

import com.example.pfemanager.dto.UserCreateDto;
import com.example.pfemanager.dto.UserResponseDto;
import com.example.pfemanager.dto.CreationEnseignantDto;
import com.example.pfemanager.dto.EnseignantListeDto;
import com.example.pfemanager.dto.EtudiantListeDto;
import com.example.pfemanager.dto.InscriptionEtudiantDto;
import com.example.pfemanager.model.Admin;
import com.example.pfemanager.model.Enseignant;
import com.example.pfemanager.model.Etudiant;
import com.example.pfemanager.model.User;
import com.example.pfemanager.repository.AdminRepository;
import com.example.pfemanager.repository.EnseignantRepository;
import com.example.pfemanager.repository.EtudiantRepository;
import com.example.pfemanager.repository.UserRepository;
import com.example.pfemanager.service.UserService;
import com.example.pfemanager.service.DuplicateUserException;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            EtudiantRepository etudiantRepository,
            EnseignantRepository enseignantRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponseDto createEtudiant(InscriptionEtudiantDto inscriptionEtudiantDto) {
        if (etudiantRepository.existsByMatricule(inscriptionEtudiantDto.matricule())) {
            throw new DuplicateUserException("matricule", "Un étudiant avec ce matricule existe déjà.");
        }

        Etudiant etudiant = new Etudiant();
        initialize(etudiant, inscriptionEtudiantDto.email(), inscriptionEtudiantDto.password());
        etudiant.setNom(inscriptionEtudiantDto.nom());
        etudiant.setPrenom(inscriptionEtudiantDto.prenom());
        etudiant.setNiveau(inscriptionEtudiantDto.niveau());
        etudiant.setSpecialite(inscriptionEtudiantDto.specialite());
        etudiant.setMatricule(inscriptionEtudiantDto.matricule());
        return toResponse(etudiantRepository.save(etudiant));
    }

    @Override
    @Transactional
    public UserResponseDto createEnseignant(CreationEnseignantDto creationEnseignantDto) {
        Enseignant enseignant = new Enseignant();
        initialize(enseignant, creationEnseignantDto.email(), creationEnseignantDto.password());
        enseignant.setNom(creationEnseignantDto.nom());
        enseignant.setPrenom(creationEnseignantDto.prenom());
        enseignant.setNombreMaximumPfe(creationEnseignantDto.nombreMaximumPfe());
        return toResponse(enseignantRepository.save(enseignant));
    }

    @Override
    @Transactional
    public UserResponseDto createAdmin(UserCreateDto userCreateDto) {
        Admin admin = new Admin();
        initialize(admin, userCreateDto.email(), userCreateDto.password());
        return toResponse(adminRepository.save(admin));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtudiantListeDto> findAllEtudiants() {
        return etudiantRepository.findAll().stream()
                .map(etudiant -> new EtudiantListeDto(
                        etudiant.getId(),
                        etudiant.getEmail(),
                        etudiant.getNom(),
                        etudiant.getPrenom(),
                        etudiant.getNiveau(),
                        etudiant.getSpecialite(),
                        etudiant.getMatricule()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnseignantListeDto> findAllEnseignants() {
        return enseignantRepository.findAll().stream()
                .map(enseignant -> new EnseignantListeDto(
                        enseignant.getId(),
                        enseignant.getEmail(),
                        enseignant.getNom(),
                        enseignant.getPrenom(),
                        enseignant.getNombreMaximumPfe()))
                .toList();
    }

    @Override
    @Transactional
    public void updateNombreMaximumPfe(Long enseignantId, int nombreMaximumPfe) {
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new EntityNotFoundException("Enseignant introuvable."));
        enseignant.setNombreMaximumPfe(nombreMaximumPfe);
    }

    private <T extends User> T initialize(T user, String email, String rawPassword) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateUserException("email", "Un utilisateur avec cet email existe déjà.");
        }
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        return user;
    }

    private UserResponseDto toResponse(User user) {
        return new UserResponseDto(user.getId(), user.getEmail(), user.getRole());
    }
}
