package com.example.restaurant.domain.repository;

import java.util.List;

public interface CrudRepository<T> {
    List<T> findAll();

    void add(T item);

    void update(T item);

    void delete(int id);
}
