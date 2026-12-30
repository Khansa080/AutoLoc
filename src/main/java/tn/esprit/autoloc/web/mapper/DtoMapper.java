package tn.esprit.autoloc.web.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.*;

import java.util.List;

/**
 * Conversion DTO <-> entite pour la couche web.
 * Les entites JPA ne sortent jamais des controllers (regle Sonar java:S4684) et
 * le client ne peut plus ecraser des champs internes (mass assignment).
 * Les references (idAgence, idClient...) sont resolues via les services :
 * un identifiant inconnu donne un 404 (ResourceNotFoundException).
 */
@Component
@RequiredArgsConstructor
public class DtoMapper {

    private final IAgenceService agenceService;
    private final IVehiculeService vehiculeService;
    private final IClientService clientService;
    private final IContratService contratService;

    // ---------------- Agence ----------------

    public Agence toEntity(AgenceRequest r) {
        return Agence.builder()
                .nom(r.nom())
                .ville(r.ville())
                .adresse(r.adresse())
                .telephone(r.telephone())
                .build();
    }

    /** Variante pour PUT /agences/{id}/avec-employes : reprend la liste d'employes imbriques. */
    public Agence toEntityAvecEmployes(AgenceRequest r) {
        Agence agence = toEntity(r);
        if (r.employes() != null) {
            for (AgenceEmployeRequest e : r.employes()) {
                agence.getEmployes().add(Employe.builder()
                        .nom(e.nom())
                        .prenom(e.prenom())
                        .role(e.role())
                        .build());
            }
        }
        return agence;
    }

    public AgenceSummary toAgenceSummary(Agence a) {
        return new AgenceSummary(a.getIdAgence(), a.getNom(), a.getVille(),
                a.getAdresse(), a.getTelephone(), a.getEffectif());
    }

    public AgenceResponse toAgenceResponse(Agence a) {
        List<VehiculeSummary> vehicules = a.getVehicules().stream()
                .map(this::toVehiculeSummary)
                .toList();
        return new AgenceResponse(a.getIdAgence(), a.getNom(), a.getVille(),
                a.getAdresse(), a.getTelephone(), a.getEffectif(), vehicules);
    }

    // ---------------- Vehicule ----------------

    public Vehicule toEntity(VehiculeRequest r) {
        return Vehicule.builder()
                .immatriculation(r.immatriculation())
                .marque(r.marque())
                .modele(r.modele())
                .categorie(r.categorie())
                .tarifJournalier(r.tarifJournalier())
                .statut(r.statut())
                .agence(r.idAgence() == null ? null : agenceService.findById(r.idAgence()))
                .build();
    }

    public VehiculeSummary toVehiculeSummary(Vehicule v) {
        return new VehiculeSummary(v.getIdVehicule(), v.getImmatriculation(), v.getMarque(),
                v.getModele(), v.getCategorie(), v.getTarifJournalier(), v.getStatut(),
                toEquipementResponses(v.getEquipements()));
    }

    public VehiculeResponse toVehiculeResponse(Vehicule v) {
        return new VehiculeResponse(v.getIdVehicule(), v.getImmatriculation(), v.getMarque(),
                v.getModele(), v.getCategorie(), v.getTarifJournalier(), v.getStatut(),
                v.getAgence() == null ? null : toAgenceSummary(v.getAgence()),
                toEquipementResponses(v.getEquipements()));
    }

    // ---------------- Equipement ----------------

    public Equipement toEntity(EquipementRequest r) {
        return Equipement.builder().libelle(r.libelle()).build();
    }

    public EquipementResponse toEquipementResponse(Equipement e) {
        return new EquipementResponse(e.getIdEquipement(), e.getLibelle());
    }

    private List<EquipementResponse> toEquipementResponses(List<Equipement> equipements) {
        return equipements.stream().map(this::toEquipementResponse).toList();
    }

    // ---------------- Client ----------------

    public Client toEntity(ClientRequest r) {
        return Client.builder()
                .nom(r.nom())
                .prenom(r.prenom())
                .email(r.email())
                .telephone(r.telephone())
                .numPermis(r.numPermis())
                .dateInscription(r.dateInscription())
                .build();
    }

    public ClientResponse toClientResponse(Client c) {
        return new ClientResponse(c.getIdClient(), c.getNom(), c.getPrenom(), c.getEmail(),
                c.getTelephone(), c.getNumPermis(), c.getDateInscription());
    }

    // ---------------- Contrat / Paiement ----------------

    public Contrat toEntity(ContratRequest r) {
        return Contrat.builder()
                .dateSignature(r.dateSignature())
                .montantTotal(r.montantTotal())
                .valide(r.valide())
                .build();
    }

    public ContratResponse toContratResponse(Contrat c) {
        List<PaiementResponse> paiements = c.getPaiements().stream()
                .map(this::toPaiementResponse)
                .toList();
        Long idReservation = c.getReservation() == null ? null : c.getReservation().getIdReservation();
        return new ContratResponse(c.getIdContrat(), c.getDateSignature(), c.getMontantTotal(),
                c.isValide(), idReservation, paiements);
    }

    public PaiementResponse toPaiementResponse(Paiement p) {
        Long idContrat = p.getContrat() == null ? null : p.getContrat().getIdContrat();
        return new PaiementResponse(p.getIdPaiement(), p.getMontant(), p.getDatePaiement(),
                p.getModePaiement(), idContrat);
    }

    // ---------------- Employe ----------------

    public Employe toEntity(EmployeRequest r) {
        return Employe.builder()
                .nom(r.nom())
                .prenom(r.prenom())
                .role(r.role())
                .agence(r.idAgence() == null ? null : agenceService.findById(r.idAgence()))
                .build();
    }

    public EmployeResponse toEmployeResponse(Employe e) {
        Long idAgence = e.getAgence() == null ? null : e.getAgence().getIdAgence();
        return new EmployeResponse(e.getIdEmploye(), e.getNom(), e.getPrenom(), e.getRole(), idAgence);
    }

    // ---------------- Maintenance ----------------

    public Maintenance toEntity(MaintenanceRequest r) {
        return Maintenance.builder()
                .dateDebut(r.dateDebut())
                .dateFin(r.dateFin())
                .description(r.description())
                .vehicule(r.idVehicule() == null ? null : vehiculeService.findById(r.idVehicule()))
                .build();
    }

    public MaintenanceResponse toMaintenanceResponse(Maintenance m) {
        Long idVehicule = m.getVehicule() == null ? null : m.getVehicule().getIdVehicule();
        return new MaintenanceResponse(m.getIdMaintenance(), m.getDateDebut(), m.getDateFin(),
                m.getDescription(), idVehicule);
    }

    // ---------------- Reservation ----------------

    public Reservation toEntity(ReservationRequest r) {
        return Reservation.builder()
                .dateDebut(r.dateDebut())
                .dateFin(r.dateFin())
                .statut(r.statut())
                .client(r.idClient() == null ? null : clientService.findById(r.idClient()))
                .vehicule(r.idVehicule() == null ? null : vehiculeService.findById(r.idVehicule()))
                .contrat(r.idContrat() == null ? null : contratService.findById(r.idContrat()))
                .build();
    }

    public ReservationResponse toReservationResponse(Reservation r) {
        return new ReservationResponse(r.getIdReservation(), r.getDateDebut(), r.getDateFin(),
                r.getStatut(),
                r.getClient() == null ? null : r.getClient().getIdClient(),
                r.getVehicule() == null ? null : r.getVehicule().getIdVehicule(),
                r.getContrat() == null ? null : r.getContrat().getIdContrat());
    }
}
