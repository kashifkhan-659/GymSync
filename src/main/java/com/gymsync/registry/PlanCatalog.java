package com.gymsync.registry;

import com.gymsync.domain.MembershipPlan;
import com.gymsync.persistence.PlanStore;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure Fabrication: the membership plans on sale (BR-3). Creator of MembershipPlan. UC-01, UC-09, UC-11.
 */
public class PlanCatalog {

    private final List<MembershipPlan> plans = new ArrayList<>();
    private final PlanStore store;

    // addition (§11.3)
    public PlanCatalog(PlanStore store) {
        this.store = store;
    }

    // addition (§11.3)
    public void load() {
        plans.clear();
        plans.addAll(store.loadAll());
    }

    // addition (§11.3)
    public void save() {
        store.saveAll(plans);
    }

    public List<MembershipPlan> getPlans() {
        return List.copyOf(plans);
    }

    public MembershipPlan findPlan(int planId) {
        return plans.stream().filter(p -> p.getPlanId() == planId).findFirst().orElse(null);
    }

    public MembershipPlan addPlan(String planName, int durationMonths, double price) {
        MembershipPlan plan = new MembershipPlan(planName, durationMonths, price);
        plans.add(plan);
        return plan;
    }

    public void removePlan(int planId) {
        plans.removeIf(p -> p.getPlanId() == planId);
    }
}
