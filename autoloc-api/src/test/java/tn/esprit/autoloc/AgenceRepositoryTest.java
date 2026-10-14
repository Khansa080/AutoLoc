package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.fail;
import org.springframework.stereotype.Repository;
@SpringBootTest
class AgenceRepositoryTest {

    @Autowired
    private AgenceRepositoryMock basicAgenceRepository;

    @Autowired
    private IAgenceRepository fullAgenceRepository;

    @Autowired
    private IAgenceService agenceService;

    // ---------- Ajout ----------

    private void addAgence(CrudRepository<Agence, Long> repository) {
        // Valeur unique pour eviter les doublons d'immatriculation
        int stamp = Math.abs((int) System.currentTimeMillis());

        Agence agence = Agence.builder()
                .nom("Agence ariana")
                .ville("Tunis")
                .adresse("Rue Hedi")
                .telephone("71585874")
                .build();

        Vehicule v1 = Vehicule.builder()
                .immatriculation("7854TU" + stamp)
                .marque("Isuzu").modele("DMax")
                .categorie(CategorieVehicule.SUV)
                .tarifJournalier(new BigDecimal("100.00"))
                .statut(StatutVehicule.MAINTENANCE)
                .build();
        Vehicule v2 = Vehicule.builder()
                .immatriculation("7855TU" + stamp)
                .marque("Toyota").modele("Yaris")
                .categorie(CategorieVehicule.UTILITAIRE)
                .tarifJournalier(new BigDecimal("80.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .build();

        // Cote proprietaire (Vehicule) + cote inverse (Agence)
        v1.setAgence(agence);
        v2.setAgence(agence);
        agence.getVehicules().add(v1);
        agence.getVehicules().add(v2);

        repository.save(agence);
    }

    @Test
    void basicAddAgence() {
        addAgence(basicAgenceRepository);
    }

    @Test
    void fullAddAgence() {
        addAgence(fullAgenceRepository);
    }

    // ---------- Chargement simple ----------

    private void loadAgence(String typeDepot, CrudRepository<Agence, Long> repository) {
        StringBuilder sb = new StringBuilder("\nDepot utilise : " + typeDepot + "\n");
        for (Agence a : repository.findAll()) {
            sb.append("Agence id=").append(a.getIdAgence())
              .append(" | nom=").append(a.getNom())
              .append(" | nb vehicules=").append(a.getVehicules().size()).append("\n");
            for (Vehicule v : a.getVehicules()) {
                sb.append("   - vehicule id=").append(v.getIdVehicule())
                  .append(" | immat=").append(v.getImmatriculation()).append("\n");
            }
        }
        fail(sb.toString()); // echec volontaire pour afficher le resultat
    }

    @Test
    void basicLoadAgence() {
        loadAgence("basicAgenceRepository (CrudRepository)", basicAgenceRepository);
    }

    @Test
    void fullLoadAgence() {
        loadAgence("fullAgenceRepository (JpaRepository)", fullAgenceRepository);
    }

    // ---------- Tri ----------

    @Test
    void loadSortedAgences() {
        Sort sort = Sort.by(Sort.Direction.DESC, "idAgence");
        StringBuilder sb = new StringBuilder("\nAgences triees par id decroissant :\n");
        for (Agence a : fullAgenceRepository.findAll(sort)) {
            sb.append("Agence id=").append(a.getIdAgence())
              .append(" | nom=").append(a.getNom())
              .append(" | ville=").append(a.getVille()).append("\n");
        }
        fail(sb.toString());
    }

    // ---------- Pagination (code volontairement duplique) ----------

    @Test
    void loadPagedAgences() {
        Sort sort = Sort.by(Sort.Direction.DESC, "idAgence");
        Pageable pageable = PageRequest.of(0, 2, sort);
        Page<Agence> page = fullAgenceRepository.findAll(pageable);

        StringBuilder sb = new StringBuilder("\nAgences paginees (lot de 2) :\n");
        sb.append("Nombre total de pages : ").append(page.getTotalPages()).append("\n");
        sb.append("Page en cours : ").append(page.getNumber()).append("\n");
        for (Agence a : page.getContent()) {
            sb.append("Agence id=").append(a.getIdAgence())
              .append(" | nom=").append(a.getNom())
              .append(" | ville=").append(a.getVille()).append("\n");
        }
        fail(sb.toString());
    }
    @Test
    void createAgence() {
        Agence agence = Agence.builder()
                .nom("Agence Lac").ville("Tunis")
                .adresse("Les Berges du Lac").telephone("71000111")
                .build();
        Agence saved = agenceService.create(agence);
        org.junit.jupiter.api.Assertions.assertNotNull(saved.getIdAgence());
    }

}
@Repository
interface AgenceRepositoryMock extends CrudRepository<Agence, Long> {
}




