package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.io.RapportFactory;
import tn.esprit.autoloc.repository.IAgenceRepository;

@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long>
        implements IAgenceService, IAgenceSimulationService, IAgenceEmployeService {

    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;
    private final RapportFactory rapportFactory;

    public AgenceServiceImpl(IAgenceRepository repository,
                             IVehiculeService vehiculeService,
                             IEmployeService employeService,
                             RapportFactory rapportFactory) {
        super(repository);
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
        this.rapportFactory = rapportFactory;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence entity) {
        return entity.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
    }

    @Override
    public boolean check(Agence e, boolean isNew) {
        return e != null
                && Utils.isNotEmpty(e.getNom())
                && Utils.isNotEmpty(e.getVille())
                && Utils.isNotEmpty(e.getAdresse());
    }

    @Override
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }

    // ---------- Chapitre 8 : simulation ----------

    @Override
    public String simuler(Long idAgence, int nbJours, VehiculeOffre offre) {
        Agence agence = findById(idAgence);
        double total = 0;
        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbJours, offre);
        }
        String entete = "Agence #" + agence.getIdAgence()
                + " - " + agence.getNom()
                + " - Tel : " + agence.getTelephone()
                + "\nSimulation : " + nbJours + " jour(s), offre " + offre;
        return rapportFactory.creer().generer(entete, total);
    }

    // ---------- Chapitre 9 : agence + employes ----------

    @Override
    // @Transactional   // <-- A decommenter a l'etape 17 pour corriger l'incoherence
    public Agence updateAvecEmployes(Long idAgence, Agence agence) {
        Agence updated = update(idAgence, agence);                 // 1. mise a jour de l'agence
        for (Employe employe : agence.getEmployes()) {
            updated.addEmploye(employe);                           // symetrie agence <-> employe
            employeService.create(employe);                        // 2. insertion via le service des employes
        }
        updated.setEffectif(agence.getEmployes().size());          // 3. mise a jour de l'effectif
        return repository.save(updated);
    }
}
