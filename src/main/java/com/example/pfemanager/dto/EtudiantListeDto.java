package com.example.pfemanager.dto;

import com.example.pfemanager.model.NiveauEtude;
import com.example.pfemanager.model.Specialite;

public record EtudiantListeDto(
        Long id, String email, String nom, String prenom, NiveauEtude niveau, Specialite specialite, String matricule) {
}
