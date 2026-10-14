package tn.esprit.autoloc.service;

public interface IGenericService<T, ID> extends IReadOnlyService<T, ID> {

    boolean check(T entity, boolean isNew);

    T create(T entity);

    T update(ID id, T entity);

    void deleteById(ID id);
}
