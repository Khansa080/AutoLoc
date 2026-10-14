package tn.esprit.autoloc.service;

import java.util.List;

/** Operations de lecture seule (utilise notamment par le service des paiements). */
public interface IReadOnlyService<T, ID> {

    T findById(ID id);

    List<T> findAll();
}
