package com.pfm.dao;

import com.pfm.model.Owned;
import java.util.List;
import java.util.Optional;

/** Shared read and delete logic. Subclasses supply the table and the row mapping. */
public abstract class BaseDao<T extends Owned> implements GenericDao<T> {
    protected final Database db;
    private final String table;
    private final String order;

    protected BaseDao(Database db, String table, String order) {
        this.db = db;
        this.table = table;
        this.order = order;
    }

    protected abstract RowMapper<T> mapper();

    @Override
    public List<T> findAll(int userId) {
        return db.query("SELECT * FROM " + table + " WHERE user_id=? ORDER BY " + order, mapper(), userId);
    }

    @Override
    public Optional<T> findById(int id, int userId) {
        return db.queryOne("SELECT * FROM " + table + " WHERE id=? AND user_id=?", mapper(), id, userId);
    }

    @Override
    public boolean delete(int id, int userId) {
        return db.update("DELETE FROM " + table + " WHERE id=? AND user_id=?", id, userId) == 1;
    }
}
