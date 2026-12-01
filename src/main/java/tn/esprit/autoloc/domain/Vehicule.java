package tn.esprit.autoloc.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SuppressWarnings("java:S107") // POJO JPA : @AllArgsConstructor genere un constructeur avec plus de 7 parametres
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVehicule;

    @Column(nullable = false, unique = true, length = 20)
    private String immatriculation;

    @Column(nullable = false, length = 50)
    private String marque;

    @Column(nullable = false, length = 50)
    private String modele;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategorieVehicule categorie;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifJournalier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutVehicule statut;

    // Un vehicule peut exister sans agence : nullable
    @ManyToOne(optional = true)
    @JoinColumn(name = "id_agence", nullable = true)
    @JsonIgnoreProperties("vehicules")
    private Agence agence;

    // LAZY + suppression du vehicule => suppression de ses reservations
    @OneToMany(mappedBy = "vehicule", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Reservation> reservations = new ArrayList<>();

    @OneToMany(mappedBy = "vehicule", fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Maintenance> maintenances = new ArrayList<>();

    // Proprietaire de la table de jointure ; pas de cascade
    @ManyToMany(mappedBy = "vehicules", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Equipement> equipements = new ArrayList<>();
}
