package com.pfm.dao;

import com.pfm.exception.NotFoundException;
import com.pfm.model.Contribution;
import com.pfm.model.Goal;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;

public class GoalDao extends BaseDao<Goal> {
    public GoalDao(Database db) {
        super(db, "goals", "deadline, id");
    }

    @Override
    protected RowMapper<Goal> mapper() {
        return r -> new Goal(r.getInt("id"), r.getInt("user_id"), r.getString("title"),
                r.getLong("target_paise"), r.getLong("saved_paise"),
                LocalDate.parse(r.getString("deadline")));
    }

    @Override
    public void insert(Goal g) {
        db.update("INSERT INTO goals(user_id,title,target_paise,saved_paise,deadline) VALUES(?,?,?,?,?)",
                g.userId(), g.title(), g.targetPaise(), g.savedPaise(), g.deadline().toString());
    }

    @Override
    public boolean update(Goal g) {
        // saved_paise changes only through contributions
        return db.update("UPDATE goals SET title=?,target_paise=?,deadline=? WHERE id=? AND user_id=?",
                g.title(), g.targetPaise(), g.deadline().toString(), g.id(), g.userId()) == 1;
    }

    /** Adds to the total and records the history row in one transaction. */
    public void contribute(int goalId, int userId, long paise, LocalDate date) {
        db.inTransaction(connection -> {
            try (PreparedStatement add = Database.prepare(connection,
                    "UPDATE goals SET saved_paise = saved_paise + ? WHERE id=? AND user_id=?",
                    paise, goalId, userId)) {
                if (add.executeUpdate() != 1) {
                    throw new NotFoundException("Goal");
                }
            }
            try (PreparedStatement history = Database.prepare(connection,
                    "INSERT INTO contributions(goal_id,paise,added_on) VALUES(?,?,?)",
                    goalId, paise, date.toString())) {
                history.executeUpdate();
            }
        });
    }

    public List<Contribution> history(int goalId, int userId) {
        return db.query("SELECT c.* FROM contributions c JOIN goals g ON g.id = c.goal_id "
                        + "WHERE g.id=? AND g.user_id=? ORDER BY c.id DESC",
                r -> new Contribution(r.getInt("id"), r.getInt("goal_id"), r.getLong("paise"),
                        LocalDate.parse(r.getString("added_on"))),
                goalId, userId);
    }
}
