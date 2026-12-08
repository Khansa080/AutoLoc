package tn.esprit.autoloc.aspect;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.LogCapture;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.io.AgenceLoggerReporter;
import tn.esprit.autoloc.repository.AgenceEffectifDto;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Chapitres 12 & 13 : requete de l'effectif, rapport periodique et aspects, sur une base H2 en memoire. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:autoloc-it;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
@Transactional
class SchedulerAndAspectsIntegrationTest {

    @Autowired
    private IAgenceRepository agenceRepository;
    @Autowired
    private IEmployeRepository employeRepository;
    @Autowired
    private IAgenceService agenceService;

    private Agence coherente;
    private Agence incoherente;

    @BeforeEach
    void setUp() {
        coherente = agenceRepository.save(agence("Agence Lac", 1));
        incoherente = agenceRepository.save(agence("Agence Sfax", 3));
        employeRepository.save(employe("Gharbi", coherente));
        employeRepository.save(employe("Saidi", incoherente));
    }

    private static Agence agence(String nom, int effectif) {
        return Agence.builder().nom(nom).ville("Tunis").adresse("Rue Hedi").effectif(effectif).build();
    }

    private static Employe employe(String nom, Agence agence) {
        return Employe.builder().nom(nom).prenom("Test").role(RoleEmploye.AGENT).agence(agence).build();
    }

    // ---------- Chapitre 12 ----------

    @Test
    void findAllWithNbEmployesCountsEmployesOfEachAgence() {
        Agence sansEmploye = agenceRepository.save(agence("Agence Sousse", 0));

        Map<Long, AgenceEffectifDto> parId = agenceRepository.findAllWithNbEmployes().stream()
                .collect(Collectors.toMap(AgenceEffectifDto::idAgence, Function.identity()));

        assertEquals(new AgenceEffectifDto(coherente.getIdAgence(), "Agence Lac", 1, 1), parId.get(coherente.getIdAgence()));
        assertEquals(new AgenceEffectifDto(incoherente.getIdAgence(), "Agence Sfax", 3, 1), parId.get(incoherente.getIdAgence()));
        assertEquals(new AgenceEffectifDto(sansEmploye.getIdAgence(), "Agence Sousse", 0, 0), parId.get(sansEmploye.getIdAgence()));
    }

    @Test
    void controlerEffectifLogsHeaderAndOnlyIncoherentAgences() {
        try (LogCapture logs = LogCapture.of(AgenceLoggerReporter.class)) {
            agenceService.controlerEffectif();

            List<String> messages = logs.messages();
            assertTrue(messages.contains("Controle de l'effectif des agences"));
            assertTrue(messages.contains("\nIncoherence - Agence #" + incoherente.getIdAgence()
                    + " (Agence Sfax) : effectif = 3, nombre d'employes = 1"));
            assertFalse(messages.stream().anyMatch(m -> m.contains("Agence #" + coherente.getIdAgence() + " ")));
        }
    }

    // ---------- Chapitre 13 ----------

    @Test
    void repositoryLoggingTracesStartAndEndOfInheritedAndCustomMethods() {
        try (LogCapture logs = LogCapture.of(RepositoryLogging.class)) {
            agenceRepository.findAll();
            agenceRepository.findAllWithNbEmployes();

            List<String> messages = logs.messages();
            assertInOrder(messages, "Debut de IAgenceRepository.findAll()", "Fin de IAgenceRepository.findAll()");
            assertInOrder(messages, "Debut de IAgenceRepository.findAllWithNbEmployes()",
                    "Fin de IAgenceRepository.findAllWithNbEmployes()");
        }
    }

    @Test
    void repositoryLoggingTracesCallsMadeFromServices() {
        try (LogCapture logs = LogCapture.of(RepositoryLogging.class)) {
            agenceService.deleteById(coherente.getIdAgence());   // passe par existsById + deleteById
            List<String> messages = logs.messages();
            assertInOrder(messages, "Debut de IAgenceRepository.deleteById()", "Fin de IAgenceRepository.deleteById()");
        }
    }

    @Test
    void serviceExecutionTimeMeasuresServiceMethods() {
        assertTrue(AopUtils.isAopProxy(agenceService), "le service doit etre proxifie par Spring AOP");

        try (LogCapture logs = LogCapture.of(ServiceExecutionTime.class)) {
            agenceService.findAll();

            assertTrue(logs.messages().stream()
                            .anyMatch(m -> m.matches("Temps d'execution de AgenceServiceImpl\\.findAll\\(\\) : \\d+\\.\\d{3} ms")),
                    () -> "message de duree absent : " + logs.messages());
        }
    }

    private static void assertInOrder(List<String> messages, String premier, String second) {
        int i = messages.indexOf(premier);
        int j = messages.lastIndexOf(second);
        assertTrue(i >= 0, () -> "absent : " + premier + " dans " + messages);
        assertTrue(j > i, () -> "'" + second + "' doit suivre '" + premier + "' dans " + messages);
    }
}
