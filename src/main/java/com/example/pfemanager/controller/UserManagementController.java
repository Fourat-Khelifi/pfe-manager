package com.example.pfemanager.controller;

import com.example.pfemanager.dto.CreationSoutenanceDto;
import com.example.pfemanager.dto.CreationEnseignantDto;
import com.example.pfemanager.dto.ModificationCapaciteDto;
import com.example.pfemanager.dto.SaisieResultatDto;
import com.example.pfemanager.dto.UserCreateDto;
import com.example.pfemanager.service.SujetPfeService;
import com.example.pfemanager.service.UserService;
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
    public String userManagement() {
        return "gestion-utilisateurs";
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
