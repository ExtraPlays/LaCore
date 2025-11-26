package com.github.extraplays.lacore.persistence;

public interface Repository<T, ID> extends ReadOnlyRepository<T, ID>, WriteOnlyRepository<T, ID> {}
