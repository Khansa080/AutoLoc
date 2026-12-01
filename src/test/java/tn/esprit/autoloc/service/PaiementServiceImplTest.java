package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaiementServiceImplTest {

    @Mock
    private IPaiementRepository repository;

    private PaiementServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PaiementServiceImpl(repository);
    }

    @Test
    void findByIdReturnsPaiement() {
        Paiement p = new Paiement();
        when(repository.findById(1L)).thenReturn(Optional.of(p));

        assertSame(p, service.findById(1L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        assertEquals("Paiement introuvable : 99", ex.getMessage());
    }

    @Test
    void findAllReturnsRepositoryContent() {
        when(repository.findAll()).thenReturn(List.of(new Paiement(), new Paiement()));

        assertEquals(2, service.findAll().size());
    }
}
