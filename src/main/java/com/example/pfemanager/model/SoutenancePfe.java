package com.example.pfemanager.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "soutenances_pfe")
@Getter
@Setter
@NoArgsConstructor
public class SoutenancePfe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sujet_id", nullable = false)
    private SujetPfe sujet;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime heure;

    @Column(nullable = false)
    private String salle;

    @ManyToOne(optional = false)
    @JoinColumn(name = "encadrant_id", nullable = false)
    private Enseignant encadrant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "rapporteur_id", nullable = false)
    private Enseignant rapporteur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "president_id", nullable = false)
    private Enseignant president;

    @ManyToOne
    @JoinColumn(name = "membre_id")
    private Enseignant membre;

    @Column
    private BigDecimal note;

    @Enumerated(EnumType.STRING)
    @Column
    private MentionPfe mention;

    @Column(length = 5000)
    private String remarques;
}
