package com.example.pfemanager.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "teachers")
@NoArgsConstructor
@Getter
@Setter
public class Enseignant extends User {

    private String nom;

    private String prenom;

    private Integer nombreMaximumPfe;

    @Override
    protected Role profileRole() {
        return Role.ENSEIGNANT;
    }
}
