package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private IReservationRepository repository;

    private ReservationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReservationServiceImpl(repository);
    }

    private Reservation valid() {
        return Reservation.builder().dateDebut(LocalDate.of(2026, 7, 1)).dateFin(LocalDate.of(2026, 7, 5))
                .statut(StatutReservation.EN_ATTENTE).client(Client.builder().idClient(1L).build())
                .vehicule(Vehicule.builder().idVehicule(1L).build()).build();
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
        Reservation e = valid();
        e.setDateDebut(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingDateFin() {
        Reservation e = valid();
        e.setDateFin(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsEndBeforeStart() {
        Reservation e = valid();
        e.setDateFin(LocalDate.of(2026, 6, 1));

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingStatut() {
        Reservation e = valid();
        e.setStatut(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingClient() {
        Reservation e = valid();
        e.setClient(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingVehicule() {
        Reservation e = valid();
        e.setVehicule(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkAcceptsSameDayReservation() {
        Reservation e = valid();
        e.setDateFin(e.getDateDebut());

        assertTrue(service.check(e, true));
    }

    // ---------- create ----------

    @Test
    void createSavesValidEntity() {
        Reservation e = valid();
        when(repository.save(e)).thenReturn(e);

        assertSame(e, service.create(e));
        verify(repository).save(e);
    }

    @Test
    void createRejectsEntityWithId() {
        Reservation e = valid();
        e.setIdReservation(5L);

        assertThrows(IllegalArgumentException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsInvalidEntity() {
        Reservation e = valid();
        e.setDateDebut(null);

        assertThrows(BusinessException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    // ---------- find ----------

    @Test
    void findByIdReturnsEntity() {
        Reservation e = valid();
        when(repository.findById(1L)).thenReturn(Optional.of(e));

        assertSame(e, service.findById(1L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        assertEquals("Reservation introuvable : 99", ex.getMessage());
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Reservation> all = List.of(valid(), valid());
        when(repository.findAll()).thenReturn(all);

        assertEquals(2, service.findAll().size());
    }

    // ---------- update ----------

    @Test
    void updateCopiesFieldsOnExistingEntity() {
        Reservation existing = valid();
        existing.setIdReservation(1L);
        Reservation source = Reservation.builder().dateDebut(LocalDate.of(2026, 8, 1)).dateFin(LocalDate.of(2026, 8, 10))
                .statut(StatutReservation.CONFIRMEE).client(Client.builder().idClient(2L).build())
                .vehicule(Vehicule.builder().idVehicule(3L).build()).contrat(Contrat.builder().idContrat(4L).build()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Reservation result = service.update(1L, source);

        assertSame(existing, result);
        assertEquals(LocalDate.of(2026, 8, 1), existing.getDateDebut());
        assertEquals(LocalDate.of(2026, 8, 10), existing.getDateFin());
        assertEquals(StatutReservation.CONFIRMEE, existing.getStatut());
        assertEquals(2L, existing.getClient().getIdClient());
        assertEquals(3L, existing.getVehicule().getIdVehicule());
        assertEquals(4L, existing.getContrat().getIdContrat());
    }

    @Test
    void updateRejectsInvalidEntity() {
        Reservation existing = valid();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        Reservation e = valid();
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
