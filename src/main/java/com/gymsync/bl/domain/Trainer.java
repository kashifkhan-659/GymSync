package com.gymsync.bl.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * A trainer. Creator of TrainingPlan and Feedback; Information Expert for capacity (BR-15).
 * UC-05 (1a), UC-06, UC-07, UC-08, UC-10, UC-12.
 */
public class Trainer extends User {

    public static final String ROLE = "TRAINER";
    public static final String ACTIVE = "ACTIVE";
    public static final String ON_LEAVE = "ON_LEAVE";
    public static final String INACTIVE = "INACTIVE";
    public static final int DEFAULT_MAX_MEMBERS = 25;

    private String specialty;
    private int maxMembers;
    private String status;
    private final List<TrainerAssignment> assignments = new ArrayList<>();
    private final List<TrainingPlan> createdPlans = new ArrayList<>();
    private final List<Feedback> givenFeedback = new ArrayList<>();

    public Trainer(String name, String email, String phone, String password,
                   String specialty, int maxMembers, String status) {
        super(name, email, phone, password);
        this.specialty = specialty;
        this.maxMembers = maxMembers;
        this.status = status;
    }

    // addition (§11.4): restore constructor, used only by stores
    public Trainer(int userId, String name, String email, String phone, String passwordHash, String photoPath,
                   String specialty, int maxMembers, String status) {
        super(userId, name, email, phone, passwordHash, photoPath);
        this.specialty = specialty;
        this.maxMembers = maxMembers;
        this.status = status;
    }

    // addition (§11.4): used by restore constructors of TrainingPlan and Feedback
    void attach(TrainingPlan plan) {
        createdPlans.add(plan);
    }

    void attach(Feedback feedback) {
        givenFeedback.add(feedback);
    }

    @Override
    public String getRole() {
        return ROLE;
    }

    /** BR-17: a trainer may check in only while ACTIVE. */
    @Override
    public boolean canCheckIn() {
        return ACTIVE.equals(status);
    }

    public List<Member> getAssignedMembers() {
        return assignments.stream()
                .filter(TrainerAssignment::isActive)
                .map(TrainerAssignment::getMember)
                .distinct()
                .toList();
    }

    public Member findAssignedMember(int memberId) {
        return getAssignedMembers().stream()
                .filter(m -> m.getUserId() == memberId)
                .findFirst()
                .orElse(null);
    }

    /** BR-15: member count = active assignments. */
    public int getMemberCount() {
        return getAssignedMembers().size();
    }

    public boolean hasCapacity() {
        return getMemberCount() < maxMembers;
    }

    /** BR-19: this trainer's most recent finished plan of the same type, or null. */
    public TrainingPlan getTemplate(String planType) {
        for (int i = createdPlans.size() - 1; i >= 0; i--) {
            TrainingPlan plan = createdPlans.get(i);
            if (plan.getPlanType().equals(planType) && !TrainingPlan.DRAFT.equals(plan.getStatus())) {
                return plan;
            }
        }
        return null;
    }

    public void addAssignment(TrainerAssignment assignment) {
        assignments.add(assignment);
    }

    public TrainingPlan createPlan(Member member, String planType) {
        TrainingPlan plan = new TrainingPlan(member, planType);
        createdPlans.add(plan);
        return plan;
    }

    public Feedback createFeedback(Member member, String topic, String feedbackType) {
        Feedback feedback = new Feedback(member, topic, feedbackType);
        givenFeedback.add(feedback);
        return feedback;
    }

    // addition (§11.4): getters for display and persistence
    public String getSpecialty() {
        return specialty;
    }

    public int getMaxMembers() {
        return maxMembers;
    }

    public String getStatus() {
        return status;
    }

    public List<TrainingPlan> getCreatedPlans() {
        return List.copyOf(createdPlans);
    }

    public List<Feedback> getGivenFeedback() {
        return List.copyOf(givenFeedback);
    }
}
