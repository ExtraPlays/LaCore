package com.github.extraplays.lacore.persistence;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface AsyncRepository<T, ID> {
    CompletableFuture<Optional<T>> findOne(ID id);
    CompletableFuture<List<T>> findAll();
    CompletableFuture<T> save(T entity);
    CompletableFuture<Boolean> delete(ID id);
}
