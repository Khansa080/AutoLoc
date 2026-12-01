package tn.esprit.autoloc.service;

/** Interface complete : lecture + ecriture + suppression. */
public interface IGenericService<T, I> extends IReadService<T, I>, IWriteService<T, I>, IDeleteService<I> {
}
