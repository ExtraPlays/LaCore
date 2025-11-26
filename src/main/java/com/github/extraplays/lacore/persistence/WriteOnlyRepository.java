package com.github.extraplays.lacore.persistence;

public interface WriteOnlyRepository<T, ID> {
    /**
     * Salva ou atualiza a entidade.
     * @return entidade persistida (pode conter ID gerado, timestamps, etc).
     */
    T save(T entity);

    boolean delete(ID id);
}
