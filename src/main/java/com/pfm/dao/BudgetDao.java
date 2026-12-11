package com.pfm.dao;

import com.pfm.model.Budget;
import com.pfm.model.Category;
import java.time.LocalDate;

public class BudgetDao extends BaseDao<Budget> {
    public BudgetDao(Database db) {
        super(db, "budgets", "end_date DESC, id DESC");
    }

    @Override
    protected RowMapper<Budget> mapper() {
        return r -> new Budget(r.getInt("id"), r.getInt("user_id"),
                Category.valueOf(r.getString("category")), r.getLong("limit_paise"),
                LocalDate.parse(r.getString("start_date")), LocalDate.parse(r.getString("end_date")));
    }

    @Override
    public void insert(Budget b) {
        db.update("INSERT INTO budgets(user_id,category,limit_paise,start_date,end_date) VALUES(?,?,?,?,?)",
                b.userId(), b.category().name(), b.limitPaise(), b.start().toString(), b.end().toString());
    }

    @Override
    public boolean update(Budget b) {
        return db.update("UPDATE budgets SET category=?,limit_paise=?,start_date=?,end_date=? "
                        + "WHERE id=? AND user_id=?",
                b.category().name(), b.limitPaise(), b.start().toString(), b.end().toString(),
                b.id(), b.userId()) == 1;
    }
}
