package com.example.pfemanager.controller;

import com.example.pfemanager.dto.DepotSujetPfeDto;
import com.example.pfemanager.service.SujetPfeService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SujetPfeController {

    private final SujetPfeService sujetPfeService;

    public SujetPfeController(SujetPfeService sujetPfeService) {
        this.sujetPfeService = sujetPfeService;
    }

    @GetMapping("/etudiant")
    public String espaceEtudiant(Authentication authentication, Model model) {
        model.addAttribute("sujets", sujetPfeService.findSujetsByEtudiant(authentication.getName()));
        return "espace-etudiant";
    }

    @GetMapping("/etudiant/sujets/nouveau")
    public String nouveauSujet(Authentication authentication, Model model) {
        addPartnerFieldVisibility(authentication, model);
        model.addAttribute("sujet", new DepotSujetPfeDto("", "", "", "", null, null));
        return "depot-sujet";
    }

    @PostMapping("/etudiant/sujets")
    public String deposerSujet(
            @Valid @ModelAttribute("sujet") DepotSujetPfeDto depotSujetPfeDto,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {
        if (bindingResult.hasErrors()) {
            addPartnerFieldVisibility(authentication, model);
            return "depot-sujet";
        }

        if (!sujetPfeService.deposerSujet(authentication.getName(), depotSujetPfeDto)) {
            addPartnerFieldVisibility(authentication, model);
            model.addAttribute("erreurDepot", "Vérifiez les informations de dépôt et la disponibilité des étudiants.");
            return "depot-sujet";
        }
        return "redirect:/etudiant/sujets?depose";
    }

    private void addPartnerFieldVisibility(Authentication authentication, Model model) {
        model.addAttribute("requiresPartner",
                sujetPfeService.findNiveauEtude(authentication.getName())
                        == com.example.pfemanager.model.NiveauEtude.LICENCE);
    }

    @GetMapping("/etudiant/sujets")
    public String mesSujets(Authentication authentication, Model model) {
        model.addAttribute("sujets", sujetPfeService.findSujetsByEtudiant(authentication.getName()));
        return "mes-sujets";
    }

    @GetMapping("/etudiant/sujets/confirmations")
    public String confirmations(Authentication authentication, Model model) {
        model.addAttribute(
                "sujets", sujetPfeService.findConfirmationsEnAttente(authentication.getName()));
        return "confirmations-binome";
    }

    @PostMapping("/etudiant/sujets/{id}/confirmer")
    public String confirmerBinome(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (sujetPfeService.confirmerBinome(id, authentication.getName())) {
            redirectAttributes.addFlashAttribute("confirmationReussie", true);
        } else {
            redirectAttributes.addFlashAttribute("erreur", "Cette invitation ne peut pas être confirmée.");
        }
        return "redirect:/etudiant/sujets/confirmations";
    }
}
