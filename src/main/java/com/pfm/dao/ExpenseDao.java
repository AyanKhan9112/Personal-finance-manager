package com.pfm.dao;

import com.pfm.model.Category;
import com.pfm.model.Expense;
import com.pfm.model.PaymentMethod;
import java.time.LocalDate;

public class ExpenseDao extends BaseDao<Expense> {
    public ExpenseDao(Database db) {
        super(db, "expenses", "spent_on DESC, id DESC");
    }

    @Override
    protected RowMapper<Expense> mapper() {
        return r -> new Expense(r.getInt("id"), r.getInt("user_id"), r.getString("title"),
                r.getLong("paise"), Category.valueOf(r.getString("category")),
                PaymentMethod.valueOf(r.getString("method")),
                LocalDate.parse(r.getString("spent_on")), r.getString("notes"));
    }

    @Override
    public void insert(Expense e) {
        db.update("INSERT INTO expenses(user_id,title,paise,category,method,spent_on,notes) "
                        + "VALUES(?,?,?,?,?,?,?)",
                e.userId(), e.title(), e.paise(), e.category().name(), e.method().name(),
                e.date().toString(), e.notes());
    }

    @Override
    public boolean update(Expense e) {
        return db.update("UPDATE expenses SET title=?,paise=?,category=?,method=?,spent_on=?,notes=? "
                        + "WHERE id=? AND user_id=?",
                e.title(), e.paise(), e.category().name(), e.method().name(), e.date().toString(),
                e.notes(), e.id(), e.userId()) == 1;
    }
}
