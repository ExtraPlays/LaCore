package com.github.extraplays.lacore.persistence;

import java.util.List;
import java.util.Optional;

public interface ReadOnlyRepository<T, ID> {
    Optional<T> findOne(ID id);
    List<T> findAll();
}
