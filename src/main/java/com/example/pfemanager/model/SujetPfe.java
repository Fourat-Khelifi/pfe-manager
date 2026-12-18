package com.example.pfemanager.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "sujets_pfe")
@Getter
@NoArgsConstructor
public class SujetPfe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Setter
    private String titre;

    @Column(nullable = false, length = 5000)
    @Setter
    private String description;

    @Column(nullable = false, length = 2000)
    @Setter
    private String technologies;

    @Column(nullable = false)
    @Setter
    private String entrepriseAccueil;

    @Column
    @Setter
    private String encadrantProfessionnel;

    @ManyToOne
    @JoinColumn(name = "enseignant_id")
    @Setter
    private Enseignant enseignant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutSujetPfe statut;

    @OneToMany(mappedBy = "sujet", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ParticipantPfe> participants = new ArrayList<>();

    public void addParticipant(Etudiant etudiant, RoleParticipantPfe role, boolean confirme) {
        ParticipantPfe participant = new ParticipantPfe(null, this, etudiant, role, confirme);
        participants.add(participant);
        this.statut = StatutSujetPfe.DEPOSE;
        if (role == RoleParticipantPfe.BINOME) {
            this.statut = StatutSujetPfe.EN_ATTENTE_CONFIRMATION;
        }
    }

    public void confirmerBinome() {
        for (ParticipantPfe participant : participants) {
            if (participant.getRole() == RoleParticipantPfe.BINOME) {
                participant.confirmer();
            }
        }
        this.statut = StatutSujetPfe.DEPOSE;
    }

    public void valider() {
        this.statut = StatutSujetPfe.VALIDE;
    }

    public void encadrer(Enseignant enseignant) {
        this.enseignant = enseignant;
        this.statut = StatutSujetPfe.ENCADRE;
    }

    public void annulerEncadrement() {
        this.enseignant = null;
        this.statut = StatutSujetPfe.VALIDE;
    }

    public void planifierSoutenance() {
        this.statut = StatutSujetPfe.SOUTENANCE_PLANIFIEE;
    }

    public void marquerSoutenu() {
        this.statut = StatutSujetPfe.SOUTENU;
    }
}
