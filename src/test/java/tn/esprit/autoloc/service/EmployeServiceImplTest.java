package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeServiceImplTest {

    @Mock
    private IEmployeRepository repository;

    private EmployeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new EmployeServiceImpl(repository);
    }

    private Employe valid() {
        return Employe.builder().nom("Gharbi").prenom("Ahmed").role(RoleEmploye.AGENT).build();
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
        Employe e = valid();
        e.setNom(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingPrenom() {
        Employe e = valid();
        e.setPrenom("");

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingRole() {
        Employe e = valid();
        e.setRole(null);

        assertFalse(service.check(e, true));
    }

    // ---------- create ----------

    @Test
    void createSavesValidEntity() {
        Employe e = valid();
        when(repository.save(e)).thenReturn(e);

        assertSame(e, service.create(e));
        verify(repository).save(e);
    }

    @Test
    void createRejectsEntityWithId() {
        Employe e = valid();
        e.setIdEmploye(5L);

        assertThrows(IllegalArgumentException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsInvalidEntity() {
        Employe e = valid();
        e.setNom(null);

        assertThrows(BusinessException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    // ---------- find ----------

    @Test
    void findByIdReturnsEntity() {
        Employe e = valid();
        when(repository.findById(1L)).thenReturn(Optional.of(e));

        assertSame(e, service.findById(1L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        assertEquals("Employe introuvable : 99", ex.getMessage());
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Employe> all = List.of(valid(), valid());
        when(repository.findAll()).thenReturn(all);

        assertEquals(2, service.findAll().size());
    }

    // ---------- update ----------

    @Test
    void updateCopiesFieldsOnExistingEntity() {
        Employe existing = valid();
        existing.setIdEmploye(1L);
        Employe source = Employe.builder().nom("Saidi").prenom("Mona").role(RoleEmploye.MANAGER)
                .agence(Agence.builder().idAgence(2L).build()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Employe result = service.update(1L, source);

        assertSame(existing, result);
        assertEquals("Saidi", existing.getNom());
        assertEquals("Mona", existing.getPrenom());
        assertEquals(RoleEmploye.MANAGER, existing.getRole());
        assertNotNull(existing.getAgence());
        assertEquals(2L, existing.getAgence().getIdAgence());
    }

    @Test
    void updateRejectsInvalidEntity() {
        Employe existing = valid();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        Employe e = valid();
        e.setNom(null);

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
