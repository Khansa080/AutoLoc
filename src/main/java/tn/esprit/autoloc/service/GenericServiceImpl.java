package tn.esprit.autoloc.service;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

import java.util.List;

public abstract class GenericServiceImpl<T, I> implements IGenericService<T, I> {

    protected final JpaRepository<T, I> repository;

    protected GenericServiceImpl(JpaRepository<T, I> repository) {
        this.repository = repository;
    }

    /** Nom de l'entite (pour les messages d'erreur). */
    protected abstract String getEntityName();

    /** Valeur de l'identifiant d'une entite. */
    protected abstract I getId(T entity);

    /** Copie les champs de source vers target (entite existante). */
    protected abstract void setFields(T source, T target);

    /** Verification par defaut : a redefinir dans chaque service. */
    @Override
    public boolean check(T entity, boolean isNew) {
        return entity != null;
    }

    @Override
    public T create(T entity) {
        if (getId(entity) != null) {
            throw new IllegalArgumentException("L'identifiant doit etre vide lors de la creation : " + getEntityName());
        }
        if (!check(entity, true)) {
            throw new BusinessException(getEntityName() + " invalide");
        }
        return repository.save(entity);
    }

    @Override
    public T findById(I id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName() + " introuvable : " + id));
    }

    @Override
    public List<T> findAll() {
        return repository.findAll();
    }

    @Override
    public T update(I id, T entity) {
        T existing = findById(id);
        if (!check(entity, false)) {
            throw new BusinessException(getEntityName() + " invalide");
        }
        setFields(entity, existing);
        return repository.save(existing);
    }

    @Override
    public void deleteById(I id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(getEntityName() + " introuvable : " + id);
        }
        repository.deleteById(id);
    }
}
