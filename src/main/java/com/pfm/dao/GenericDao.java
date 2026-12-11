package com.pfm.dao;

import com.pfm.model.Owned;
import java.util.List;
import java.util.Optional;

/** CRUD contract for user owned records. Every operation is limited to the owner. */
public interface GenericDao<T extends Owned> {
    List<T> findAll(int userId);

    Optional<T> findById(int id, int userId);

    void insert(T item);

    boolean update(T item);

    boolean delete(int id, int userId);
}
