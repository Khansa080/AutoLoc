package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceImplTest {

    @Mock
    private IMaintenanceRepository repository;

    private MaintenanceServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MaintenanceServiceImpl(repository);
    }

    private Maintenance valid() {
        return Maintenance.builder().dateDebut(LocalDate.of(2026, 5, 1)).dateFin(LocalDate.of(2026, 5, 3))
                .description("Vidange").vehicule(Vehicule.builder().idVehicule(1L).build()).build();
    }

    // ---------- check ----------

    @Test
    void checkAcceptsValidEntity() {
        assertTrue(service.check(valid(), true));
    }

    @Test
    void checkRejectsNull() {
        assertFalse(service.check(null, true));
    }

    @Test
    void checkRejectsMissingDateDebut() {
        Maintenance e = valid();
        e.setDateDebut(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsEndBeforeStart() {
        Maintenance e = valid();
        e.setDateFin(LocalDate.of(2026, 4, 1));

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingVehicule() {
        Maintenance e = valid();
        e.setVehicule(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkAcceptsMissingDateFin() {
        Maintenance e = valid();
        e.setDateFin(null);

        assertTrue(service.check(e, true));
    }

    // ---------- create ----------

    @Test
    void createSavesValidEntity() {
        Maintenance e = valid();
        when(repository.save(e)).thenReturn(e);

        assertSame(e, service.create(e));
        verify(repository).save(e);
    }

    @Test
    void createRejectsEntityWithId() {
        Maintenance e = valid();
        e.setIdMaintenance(5L);

        assertThrows(IllegalArgumentException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsInvalidEntity() {
        Maintenance e = valid();
        e.setDateDebut(null);

        assertThrows(BusinessException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    // ---------- find ----------

    @Test
    void findByIdReturnsEntity() {
        Maintenance e = valid();
        when(repository.findById(1L)).thenReturn(Optional.of(e));

        assertSame(e, service.findById(1L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        assertEquals("Maintenance introuvable : 99", ex.getMessage());
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Maintenance> all = List.of(valid(), valid());
        when(repository.findAll()).thenReturn(all);

        assertEquals(2, service.findAll().size());
    }

    // ---------- update ----------

    @Test
    void updateCopiesFieldsOnExistingEntity() {
        Maintenance existing = valid();
        existing.setIdMaintenance(1L);
        Maintenance source = Maintenance.builder().dateDebut(LocalDate.of(2026, 6, 1)).dateFin(null)
                .description("Pneus").vehicule(Vehicule.builder().idVehicule(2L).build()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Maintenance result = service.update(1L, source);

        assertSame(existing, result);
        assertEquals(LocalDate.of(2026, 6, 1), existing.getDateDebut());
        assertNull(existing.getDateFin());
        assertEquals("Pneus", existing.getDescription());
        assertEquals(2L, existing.getVehicule().getIdVehicule());
    }

    @Test
    void updateRejectsInvalidEntity() {
        Maintenance existing = valid();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        Maintenance e = valid();
        e.setDateDebut(null);

        assertThrows(BusinessException.class, () -> service.update(1L, e));
        verify(repository, never()).save(any());
    }

    // ---------- delete ----------

    @Test
    void deleteByIdDeletesWhenEntityExists() {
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
}
