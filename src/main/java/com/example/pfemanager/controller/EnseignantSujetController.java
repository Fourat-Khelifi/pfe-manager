package com.example.pfemanager.controller;

import com.example.pfemanager.service.SujetPfeService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EnseignantSujetController {

    private final SujetPfeService sujetPfeService;

    public EnseignantSujetController(SujetPfeService sujetPfeService) {
        this.sujetPfeService = sujetPfeService;
    }

    @GetMapping({"/enseignant", "/enseignant/sujets"})
    public String sujets(Authentication authentication, Model model) {
        model.addAttribute("sujetsDisponibles", sujetPfeService.findSujetsDisponibles());
        model.addAttribute("sujetsEncadres", sujetPfeService.findSujetsEncadres(authentication.getName()));
        model.addAttribute("desistementPossible", sujetPfeService.desistementPossible());
        return "sujets-enseignant";
    }

    @PostMapping("/enseignant/sujets/{id}/encadrer")
    public String encadrer(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (sujetPfeService.encadrerSujet(id, authentication.getName())) {
            redirectAttributes.addFlashAttribute("message", "Vous encadrez maintenant ce sujet.");
        } else {
            redirectAttributes.addFlashAttribute(
                    "erreur", "Ce sujet n'est plus disponible ou votre quota est atteint.");
        }
        return "redirect:/enseignant/sujets";
    }

    @PostMapping("/enseignant/sujets/{id}/desister")
    public String seDesister(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (sujetPfeService.seDesister(id, authentication.getName())) {
            redirectAttributes.addFlashAttribute("message", "Vous vous êtes désisté de ce sujet.");
        } else {
            redirectAttributes.addFlashAttribute(
                    "erreur", "Le désistement est impossible ou la date limite est dépassée.");
        }
        return "redirect:/enseignant/sujets";
    }
}
