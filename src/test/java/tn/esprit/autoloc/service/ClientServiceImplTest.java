package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private IClientRepository repository;

    private ClientServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ClientServiceImpl(repository);
    }

    private Client valid() {
        return Client.builder().nom("Ben Ali").prenom("Sami").email("sami@mail.tn").telephone("20123456")
                .numPermis("P-1234").dateInscription(LocalDate.of(2026, 1, 15)).build();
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
    void checkRejectsMissingNom() {
        Client e = valid();
        e.setNom(" ");

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingPrenom() {
        Client e = valid();
        e.setPrenom(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingEmail() {
        Client e = valid();
        e.setEmail("");

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingNumPermis() {
        Client e = valid();
        e.setNumPermis(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingDateInscription() {
        Client e = valid();
        e.setDateInscription(null);

        assertFalse(service.check(e, true));
    }

    // ---------- create ----------

    @Test
    void createSavesValidEntity() {
        Client e = valid();
        when(repository.save(e)).thenReturn(e);

        assertSame(e, service.create(e));
        verify(repository).save(e);
    }

    @Test
    void createRejectsEntityWithId() {
        Client e = valid();
        e.setIdClient(5L);

        assertThrows(IllegalArgumentException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsInvalidEntity() {
        Client e = valid();
        e.setNom(" ");

        assertThrows(BusinessException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    // ---------- find ----------

    @Test
    void findByIdReturnsEntity() {
        Client e = valid();
        when(repository.findById(1L)).thenReturn(Optional.of(e));

        assertSame(e, service.findById(1L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        assertEquals("Client introuvable : 99", ex.getMessage());
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Client> all = List.of(valid(), valid());
        when(repository.findAll()).thenReturn(all);

        assertEquals(2, service.findAll().size());
    }

    // ---------- update ----------

    @Test
    void updateCopiesFieldsOnExistingEntity() {
        Client existing = valid();
        existing.setIdClient(1L);
        Client source = Client.builder().nom("Trabelsi").prenom("Leila").email("leila@mail.tn").telephone("55111222")
                .numPermis("P-9999").dateInscription(LocalDate.of(2026, 3, 1)).build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Client result = service.update(1L, source);

        assertSame(existing, result);
        assertEquals("Trabelsi", existing.getNom());
        assertEquals("Leila", existing.getPrenom());
        assertEquals("leila@mail.tn", existing.getEmail());
        assertEquals("55111222", existing.getTelephone());
        assertEquals("P-9999", existing.getNumPermis());
        assertEquals(LocalDate.of(2026, 3, 1), existing.getDateInscription());
    }

    @Test
    void updateRejectsInvalidEntity() {
        Client existing = valid();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        Client e = valid();
        e.setNom(" ");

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
