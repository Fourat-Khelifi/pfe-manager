package com.example.pfemanager.controller;

import com.example.pfemanager.dto.ChargeEnseignantDto;
import com.example.pfemanager.dto.CreationSoutenanceDto;
import com.example.pfemanager.dto.CreationEnseignantDto;
import com.example.pfemanager.dto.MentionStatistiqueDto;
import com.example.pfemanager.dto.ModificationCapaciteDto;
import com.example.pfemanager.dto.SaisieResultatDto;
import com.example.pfemanager.dto.SujetPfeListeDto;
import com.example.pfemanager.dto.UserCreateDto;
import com.example.pfemanager.model.MentionPfe;
import com.example.pfemanager.model.StatutSujetPfe;
import com.example.pfemanager.service.SujetPfeService;
import com.example.pfemanager.service.UserService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import org.springframework.security.core.Authentication;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserManagementController {

    private final UserService userService;
    private final SujetPfeService sujetPfeService;

    public UserManagementController(UserService userService, SujetPfeService sujetPfeService) {
        this.userService = userService;
        this.sujetPfeService = sujetPfeService;
    }

    @GetMapping("/admin")
        public String userManagement(Model model) {
        List<SujetPfeListeDto> sujets = sujetPfeService.findTousLesSujets();
        var enseignants = userService.findAllEnseignants();
        List<SujetPfeListeDto> resultats = sujets.stream()
            .filter(sujet -> sujet.note() != null)
            .toList();

        model.addAttribute("nombreDeposes", countByStatus(sujets, StatutSujetPfe.DEPOSE));
        model.addAttribute("nombreValides", countByStatus(sujets, StatutSujetPfe.VALIDE));
        model.addAttribute("nombreEncadres", countByStatus(sujets, StatutSujetPfe.ENCADRE));
        model.addAttribute("nombreSansEncadrant", sujets.stream()
            .filter(sujet -> sujet.encadrantId() == null)
            .count());

        List<ChargeEnseignantDto> charges = enseignants.stream()
            .map(enseignant -> new ChargeEnseignantDto(
                enseignant.prenom() + " " + enseignant.nom(),
                sujets.stream()
                    .filter(sujet -> enseignant.id().equals(sujet.encadrantId()))
                    .count(),
                enseignant.nombreMaximumPfe()))
            .toList();
        model.addAttribute("chargesEnseignants", charges);

        List<SujetPfeListeDto> soutenancesPlanifiees = sujets.stream()
            .filter(sujet -> sujet.dateSoutenance() != null)
            .toList();
        List<SujetPfeListeDto> soutenancesNonPlanifiees = sujets.stream()
            .filter(sujet -> sujet.encadrantId() != null && sujet.dateSoutenance() == null)
            .toList();
        model.addAttribute("soutenancesPlanifiees", soutenancesPlanifiees);
        model.addAttribute("soutenancesNonPlanifiees", soutenancesNonPlanifiees);

        BigDecimal moyenne = null;
        if (!resultats.isEmpty()) {
            BigDecimal total = resultats.stream()
                .map(SujetPfeListeDto::note)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            moyenne = total.divide(BigDecimal.valueOf(resultats.size()), 2, RoundingMode.HALF_UP);
        }
        model.addAttribute("resultats", resultats);
        model.addAttribute("moyenneNotes", moyenne);
        model.addAttribute("mentions", Arrays.stream(MentionPfe.values())
            .map(mention -> new MentionStatistiqueDto(
                mention,
                resultats.stream().filter(sujet -> sujet.mention() == mention).count()))
            .toList());
        return "gestion-utilisateurs";
    }

        private long countByStatus(List<SujetPfeListeDto> sujets, StatutSujetPfe statut) {
        return sujets.stream().filter(sujet -> sujet.statut() == statut).count();
        }

    @GetMapping("/admin/sujets")
    public String subjectWorkflow(Model model) {
        model.addAttribute("sujets", sujetPfeService.findTousLesSujets());
        model.addAttribute("enseignants", userService.findAllEnseignants());
        return "gestion-sujets-pfe";
    }

    @PostMapping("/admin/sujets/{id}/valider")
    public String validerSujet(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (sujetPfeService.validerSujet(id, authentication.getName())) {
            redirectAttributes.addFlashAttribute("message", "Sujet validé.");
        } else {
            redirectAttributes.addFlashAttribute("erreur", "Le sujet ne peut pas être validé.");
        }
        return "redirect:/admin/sujets";
    }

    @PostMapping("/admin/sujets/{id}/planifier")
    public String planifierSoutenance(
            @PathVariable Long id,
            @Valid @ModelAttribute("soutenance") CreationSoutenanceDto soutenance,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("erreur", "Complétez correctement les informations de soutenance.");
            return "redirect:/admin/sujets";
        }
        if (sujetPfeService.creerSoutenance(id, soutenance, authentication.getName())) {
            redirectAttributes.addFlashAttribute("message", "Soutenance planifiée.");
        } else {
            redirectAttributes.addFlashAttribute("erreur", "Conflit de jury, de salle ou de créneau.");
        }
        return "redirect:/admin/sujets";
    }

    @PostMapping("/admin/sujets/{id}/resultat")
    public String enregistrerResultat(
            @PathVariable Long id,
            @Valid @ModelAttribute("resultat") SaisieResultatDto resultat,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("erreur", "La note doit être comprise entre 0 et 20.");
            return "redirect:/admin/sujets";
        }
        if (sujetPfeService.enregistrerResultat(id, resultat, authentication.getName())) {
            redirectAttributes.addFlashAttribute("message", "Résultat enregistré. Le PFE est soutenu.");
        } else {
            redirectAttributes.addFlashAttribute("erreur", "Le résultat ne peut pas être enregistré.");
        }
        return "redirect:/admin/sujets";
    }

    @GetMapping("/admin/etudiants")
    public String studentList(Model model) {
        model.addAttribute("etudiants", userService.findAllEtudiants());
        return "liste-etudiants";
    }

    @GetMapping("/admin/enseignants")
    public String teacherList(Model model) {
        model.addAttribute("enseignants", userService.findAllEnseignants());
        model.addAttribute("capaciteForm", new ModificationCapaciteDto(null));
        return "liste-enseignants";
    }

    @PostMapping("/admin/enseignants/{id}/capacite")
    public String updateTeacherCapacity(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            @Valid @ModelAttribute("capaciteForm") ModificationCapaciteDto modificationCapaciteDto,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("enseignants", userService.findAllEnseignants());
            return "liste-enseignants";
        }

        try {
            userService.updateNombreMaximumPfe(id, modificationCapaciteDto.nombreMaximumPfe());
        } catch (EntityNotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        }
        return "redirect:/admin/enseignants?capacityUpdated";
    }

    @GetMapping("/admin/enseignants/nouveau")
    public String newTeacher(Model model) {
        model.addAttribute("enseignant", new CreationEnseignantDto("", "", "", "", 0));
        return "creer-enseignant";
    }

    @PostMapping("/admin/enseignants")
    public String createTeacher(
            @Valid @ModelAttribute("enseignant") CreationEnseignantDto creationEnseignantDto,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "creer-enseignant";
        }

        try {
            userService.createEnseignant(creationEnseignantDto);
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("duplicate", exception.getMessage());
            return "creer-enseignant";
        }
        return "redirect:/admin?teacherCreated";
    }

    @GetMapping("/admin/administrateurs/nouveau")
    public String newAdministrator(Model model) {
        model.addAttribute("admin", new UserCreateDto("", ""));
        return "creer-administrateur";
    }

    @PostMapping("/admin/administrateurs")
    public String createAdministrator(
            @Valid @ModelAttribute("admin") UserCreateDto userCreateDto,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "creer-administrateur";
        }

        try {
            userService.createAdmin(userCreateDto);
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("duplicate", exception.getMessage());
            return "creer-administrateur";
        }
        return "redirect:/admin?adminCreated";
    }
}
