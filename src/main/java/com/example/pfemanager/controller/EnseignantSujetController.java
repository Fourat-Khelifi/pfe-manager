package com.example.pfemanager.controller;

import com.example.pfemanager.dto.EnseignantListeDto;
import com.example.pfemanager.dto.SujetPfeListeDto;
import com.example.pfemanager.service.SujetPfeService;
import com.example.pfemanager.service.UserService;
import java.util.List;
import java.util.Objects;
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
        private final UserService userService;

        public EnseignantSujetController(SujetPfeService sujetPfeService, UserService userService) {
        this.sujetPfeService = sujetPfeService;
        this.userService = userService;
    }

    @GetMapping({"/enseignant", "/enseignant/sujets"})
    public String sujets(Authentication authentication, Model model) {
        String emailEnseignant = authentication.getName();
        List<SujetPfeListeDto> sujetsEncadres = sujetPfeService.findSujetsEncadres(emailEnseignant);
        EnseignantListeDto enseignant = userService.findAllEnseignants().stream()
            .filter(item -> item.email().equals(emailEnseignant))
            .findFirst()
            .orElse(null);

        model.addAttribute("sujetsDisponibles", sujetPfeService.findSujetsDisponibles());
        model.addAttribute("sujetsEncadres", sujetsEncadres);
        model.addAttribute("nombrePfeEncadres", sujetsEncadres.size());
        model.addAttribute("placesRestantes", enseignant == null || enseignant.nombreMaximumPfe() == null
            ? null
            : Math.max(0, enseignant.nombreMaximumPfe() - sujetsEncadres.size()));
        model.addAttribute("enseignantId", enseignant == null ? null : enseignant.id());
        model.addAttribute("soutenancesJury", sujetPfeService.findTousLesSujets().stream()
            .filter(sujet -> sujet.dateSoutenance() != null && enseignant != null
                && (Objects.equals(sujet.encadrantId(), enseignant.id())
                    || Objects.equals(sujet.rapporteurId(), enseignant.id())
                    || Objects.equals(sujet.presidentId(), enseignant.id())
                    || Objects.equals(sujet.membreJuryId(), enseignant.id())))
            .toList());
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
