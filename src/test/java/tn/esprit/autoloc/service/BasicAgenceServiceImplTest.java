package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.LogCapture;
import tn.esprit.autoloc.io.AgenceLoggerReporter;
import tn.esprit.autoloc.repository.AgenceEffectifDto;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BasicAgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;

    private BasicAgenceServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BasicAgenceServiceImpl(repository);
    }

    private Agence valid() {
        return Agence.builder().nom("Agence Lac").ville("Tunis").adresse("Berges du Lac").telephone("71000111").build();
    }

    @Test
    void checkAcceptsValidAgence() {
        assertTrue(service.check(valid(), true));
    }

    @Test
    void checkRejectsNullAndMissingFields() {
        assertFalse(service.check(null, true));

        Agence sansNom = valid();
        sansNom.setNom(" ");
        assertFalse(service.check(sansNom, true));

        Agence sansVille = valid();
        sansVille.setVille(null);
        assertFalse(service.check(sansVille, true));

        Agence sansAdresse = valid();
        sansAdresse.setAdresse("");
        assertFalse(service.check(sansAdresse, true));
    }

    @Test
    void createSavesValidAgence() {
        Agence a = valid();
        when(repository.save(a)).thenReturn(a);

        assertSame(a, service.create(a));
        verify(repository).save(a);
    }

    @Test
    void createRejectsAgenceWithId() {
        Agence a = valid();
        a.setIdAgence(3L);

        assertThrows(IllegalArgumentException.class, () -> service.create(a));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsInvalidAgence() {
        Agence a = valid();
        a.setNom(null);

        assertThrows(BusinessException.class, () -> service.create(a));
        verify(repository, never()).save(any());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        assertEquals("Agence introuvable : 99", ex.getMessage());
    }

    @Test
    void findAllReturnsRepositoryContent() {
        when(repository.findAll()).thenReturn(List.of(valid(), valid()));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void updateCopiesFields() {
        Agence existing = valid();
        existing.setIdAgence(1L);
        Agence source = Agence.builder().nom("Agence Sfax").ville("Sfax").adresse("Route Gabes").telephone("74000222").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Agence result = service.update(1L, source);

        assertSame(existing, result);
        assertEquals("Agence Sfax", result.getNom());
        assertEquals("Sfax", result.getVille());
        assertEquals("Route Gabes", result.getAdresse());
        assertEquals("74000222", result.getTelephone());
    }

    @Test
    void updateRejectsInvalidAgence() {
        when(repository.findById(1L)).thenReturn(Optional.of(valid()));
        Agence bad = valid();
        bad.setVille(null);

        assertThrows(BusinessException.class, () -> service.update(1L, bad));
        verify(repository, never()).save(any());
    }

    @Test
    void deleteByIdDeletesWhenExists() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteByIdThrowsWhenMissing() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void hasVehiculesReflectsVehiculeList() {
        Agence vide = valid();
        Agence pleine = valid();
        pleine.getVehicules().add(new Vehicule());
        when(repository.findById(1L)).thenReturn(Optional.of(vide));
        when(repository.findById(2L)).thenReturn(Optional.of(pleine));

        assertFalse(service.hasVehicules(1L));
        assertTrue(service.hasVehicules(2L));
    }

    @Test
    void controlerEffectifReportsIncoherentAgences() {
        when(repository.findAllWithNbEmployes()).thenReturn(List.of(
                new AgenceEffectifDto(1L, "Agence Lac", 1, 0),
                new AgenceEffectifDto(2L, "Agence Sfax", 2, 2)));

        try (LogCapture logs = LogCapture.of(AgenceLoggerReporter.class)) {
            service.controlerEffectif();

            assertEquals(List.of(
                    "Controle de l'effectif des agences",
                    "\nIncoherence - Agence #1 (Agence Lac) : effectif = 1, nombre d'employes = 0"),
                    logs.messages());
        }
    }
}
