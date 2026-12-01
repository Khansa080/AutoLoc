package tn.esprit.autoloc;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Chaque test est transactionnel : les donnees creees sont annulees a la fin (base propre). */
@Disabled("Ancien atelier (depot Agence) : desactive, necessite MySQL")
@SpringBootTest
@Transactional
class AgenceRepositoryTest {

    @Autowired
    private AgenceRepositoryMock basicAgenceRepository;

    @Autowired
    private IAgenceRepository fullAgenceRepository;

    @Autowired
    private IAgenceService agenceService;

    // ---------- Outils ----------

    private Agence newAgence(String nom, String ville) {
        return Agence.builder()
                .nom(nom)
                .ville(ville)
                .adresse("Rue Hedi")
                .telephone("71585874")
                .build();
    }

    /** Cree et enregistre une agence avec 2 vehicules ; retourne l'agence enregistree. */
    private Agence addAgence(CrudRepository<Agence, Long> repository) {
        // Valeur unique pour eviter les doublons d'immatriculation
        int stamp = Math.abs((int) System.currentTimeMillis());

        Agence agence = newAgence("Agence ariana", "Tunis");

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

        return repository.save(agence);
    }

    // ---------- Ajout ----------

    private void assertAddAgence(CrudRepository<Agence, Long> repository) {
        long avant = repository.count();

        Agence saved = addAgence(repository);

        assertNotNull(saved.getIdAgence());
        assertEquals(avant + 1, repository.count());
        assertEquals(2, saved.getVehicules().size());
        saved.getVehicules().forEach(v -> assertNotNull(v.getIdVehicule()));
    }

    @Test
    void basicAddAgence() {
        assertAddAgence(basicAgenceRepository);
    }

    @Test
    void fullAddAgence() {
        assertAddAgence(fullAgenceRepository);
    }

    // ---------- Chargement simple ----------

    private void assertLoadAgence(CrudRepository<Agence, Long> repository) {
        Agence saved = addAgence(repository);

        Agence loaded = null;
        for (Agence a : repository.findAll()) {
            if (saved.getIdAgence().equals(a.getIdAgence())) {
                loaded = a;
            }
        }

        assertNotNull(loaded, "l'agence enregistree doit etre retrouvee par findAll()");
        assertEquals("Agence ariana", loaded.getNom());
        assertEquals(2, loaded.getVehicules().size());
    }

    @Test
    void basicLoadAgence() {
        assertLoadAgence(basicAgenceRepository);
    }

    @Test
    void fullLoadAgence() {
        assertLoadAgence(fullAgenceRepository);
    }

    // ---------- Tri ----------

    @Test
    void loadSortedAgences() {
        fullAgenceRepository.save(newAgence("Agence A", "Tunis"));
        fullAgenceRepository.save(newAgence("Agence B", "Sfax"));

        Sort sort = Sort.by(Sort.Direction.DESC, "idAgence");
        List<Agence> agences = fullAgenceRepository.findAll(sort);

        assertTrue(agences.size() >= 2);
        for (int i = 1; i < agences.size(); i++) {
            assertTrue(agences.get(i - 1).getIdAgence() > agences.get(i).getIdAgence(),
                    "les agences doivent etre triees par id decroissant");
        }
    }

    // ---------- Pagination ----------

    @Test
    void loadPagedAgences() {
        fullAgenceRepository.save(newAgence("Agence A", "Tunis"));
        fullAgenceRepository.save(newAgence("Agence B", "Sfax"));
        fullAgenceRepository.save(newAgence("Agence C", "Sousse"));

        Sort sort = Sort.by(Sort.Direction.DESC, "idAgence");
        Pageable pageable = PageRequest.of(0, 2, sort);
        Page<Agence> page = fullAgenceRepository.findAll(pageable);

        assertEquals(0, page.getNumber());
        assertEquals(2, page.getContent().size());
        assertTrue(page.getTotalPages() >= 2);
        assertTrue(page.getContent().get(0).getIdAgence() > page.getContent().get(1).getIdAgence());
    }

    // ---------- Service ----------

    @Test
    void createAgence() {
        Agence agence = newAgence("Agence Lac", "Tunis");
        agence.setAdresse("Les Berges du Lac");
        agence.setTelephone("71000111");

        Agence saved = agenceService.create(agence);

        assertNotNull(saved.getIdAgence());
        assertEquals("Agence Lac", saved.getNom());
    }

}

@Repository
interface AgenceRepositoryMock extends CrudRepository<Agence, Long> {
}
