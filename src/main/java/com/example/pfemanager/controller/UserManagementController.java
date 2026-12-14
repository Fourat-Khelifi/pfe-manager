package com.example.pfemanager.controller;

import com.example.pfemanager.dto.CreationEnseignantDto;
import com.example.pfemanager.dto.ModificationCapaciteDto;
import com.example.pfemanager.dto.UserCreateDto;
import com.example.pfemanager.service.UserService;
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

@Controller
public class UserManagementController {

    private final UserService userService;

    public UserManagementController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/admin")
    public String userManagement() {
        return "gestion-utilisateurs";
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
