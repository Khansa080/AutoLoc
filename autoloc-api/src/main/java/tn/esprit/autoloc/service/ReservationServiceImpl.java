package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.repository.IReservationRepository;

@Service
public class ReservationServiceImpl extends GenericServiceImpl<Reservation, Long> implements IReservationService {

    public ReservationServiceImpl(IReservationRepository repository) {
        super(repository);
    }

    @Override
    protected String getEntityName() {
        return "Reservation";
    }

    @Override
    protected Long getId(Reservation entity) {
        return entity.getIdReservation();
    }

    @Override
    protected void setFields(Reservation source, Reservation target) {
        target.setDateDebut(source.getDateDebut());
        target.setDateFin(source.getDateFin());
        target.setStatut(source.getStatut());
        target.setClient(source.getClient());
        target.setVehicule(source.getVehicule());
        target.setContrat(source.getContrat());
    }

    @Override
    public boolean check(Reservation e, boolean isNew) {
        return e != null
                && e.getDateDebut() != null
                && e.getDateFin() != null
                && !e.getDateFin().isBefore(e.getDateDebut())
                && e.getStatut() != null
                && e.getClient() != null
                && e.getVehicule() != null;
    }
}
