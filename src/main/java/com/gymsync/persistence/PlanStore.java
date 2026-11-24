package com.gymsync.persistence;

import com.gymsync.domain.Ids;
import com.gymsync.domain.MembershipPlan;

import java.util.ArrayList;
import java.util.List;

/**
 * addition (§11.1): reads and snapshot-saves table membership_plans for PlanCatalog.
 */
public class PlanStore {

    private final Database db;

    public PlanStore(Database db) {
        this.db = db;
    }

    public List<MembershipPlan> loadAll() {
        List<MembershipPlan> plans = new ArrayList<>();
        db.transaction(c -> Database.forEach(c, "SELECT * FROM membership_plans ORDER BY id", rs -> {
            plans.add(new MembershipPlan(rs.getInt("id"), rs.getString("plan_name"),
                    rs.getInt("duration_months"), rs.getDouble("price")));
            Ids.seed("membership_plans", rs.getInt("id"));
        }));
        return plans;
    }

    public void saveAll(List<MembershipPlan> plans) {
        db.transaction(c -> {
            Database.clear(c, "membership_plans");
            for (MembershipPlan p : plans) {
                Database.insert(c, "membership_plans", p.getPlanId(), p.getPlanName(), p.getDurationMonths(), p.getPrice());
            }
        });
    }
}
