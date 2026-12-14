package com.example.pfemanager.controller;

import com.example.pfemanager.dto.InscriptionEtudiantDto;
import com.example.pfemanager.service.DuplicateUserException;
import com.example.pfemanager.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class AuthentificationController {

    private final UserService userService;

    public AuthentificationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signup(@ModelAttribute("user") InscriptionEtudiantDto userCreateDto) {
        return "signup";
    }

    @PostMapping("/signup")
    public String registerStudent(
            @Valid @ModelAttribute("user") InscriptionEtudiantDto userCreateDto,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "signup";
        }

        try {
            userService.createEtudiant(userCreateDto);
        } catch (DuplicateUserException exception) {
            bindingResult.rejectValue(exception.getField(), "duplicate", exception.getMessage());
            return "signup";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/")
    @ResponseBody
    public String home(Authentication authentication) {
        return "Connecté en tant que " + authentication.getName();
    }

    @GetMapping("/etudiant")
    @ResponseBody
    public String etudiant() {
        return "Espace étudiant";
    }

    @GetMapping("/enseignant")
    @ResponseBody
    public String enseignant() {
        return "Espace enseignant";
    }
}
