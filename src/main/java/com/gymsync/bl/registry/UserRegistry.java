package com.gymsync.bl.registry;

import com.gymsync.bl.domain.Admin;
import com.gymsync.bl.domain.Exercise;
import com.gymsync.bl.domain.Food;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Payment;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.User;
import com.gymsync.db.UserStore;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;

/**
 * Pure Fabrication: holds every user. Typed lists next to {@code users} mean no casts are needed.
 * UC-01, UC-08 to UC-12, login.
 */
public class UserRegistry {

    private final List<User> users = new ArrayList<>();
    // addition (§11.3): typed lists
    private final List<Member> members = new ArrayList<>();
    private final List<Trainer> trainers = new ArrayList<>();
    private final List<Admin> admins = new ArrayList<>();

    private final UserStore store;
    private final IntFunction<MembershipPlan> findPlan;
    private final IntFunction<Exercise> findExercise;
    private final IntFunction<Food> findFood;

    // addition (§11.3): store + lookups into the catalogs loaded before it (architecture §6 start-up order)
    public UserRegistry(UserStore store, IntFunction<MembershipPlan> findPlan, IntFunction<Exercise> findExercise,
                        IntFunction<Food> findFood) {
        this.store = store;
        this.findPlan = findPlan;
        this.findExercise = findExercise;
        this.findFood = findFood;
    }

    // addition (§11.3)
    public void load() {
        UserStore.Loaded loaded = store.loadAll(findPlan, findExercise, findFood);
        users.clear();
        members.clear();
        trainers.clear();
        admins.clear();
        loaded.members().forEach(this::add);
        loaded.trainers().forEach(this::addTrainer);
        loaded.admins().forEach(this::addAdmin);
    }

    // addition (§11.3)
    public void save() {
        store.saveAll(members, trainers, admins);
    }

    public boolean isEmailOrPhoneUsed(String email, String phone) {
        return users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email) || u.getPhone().equals(phone));
    }

    public Member createMember(String name, String email, String phone, LocalDate dateOfBirth, String password) {
        Member member = new Member(name, email, phone, dateOfBirth, password);
        add(member);
        return member;
    }

    public User findUser(int userId) {
        return users.stream().filter(u -> u.getUserId() == userId).findFirst().orElse(null);
    }

    /** addition (§11.3): matches ID, email, phone or full name exactly, else the first partial name match. */
    public Member findMember(String keyword) {
        String k = keyword.trim();
        return members.stream()
                .filter(m -> String.valueOf(m.getUserId()).equals(k) || m.getEmail().equalsIgnoreCase(k)
                        || m.getPhone().equals(k) || m.getName().equalsIgnoreCase(k))
                .findFirst()
                .orElseGet(() -> searchMembers(k).stream().findFirst().orElse(null));
    }

    /** ID, or part of the name, email or phone. A blank keyword lists everyone. */
    public List<Member> searchMembers(String keyword) {
        String k = keyword.trim().toLowerCase();
        return members.stream()
                .filter(m -> k.isEmpty() || String.valueOf(m.getUserId()).equals(k)
                        || m.getName().toLowerCase().contains(k) || m.getEmail().toLowerCase().contains(k)
                        || m.getPhone().contains(k))
                .toList();
    }

    public List<Member> getAllMembers() {
        return List.copyOf(members);
    }

    public Trainer findTrainer(int trainerId) {
        return trainers.stream().filter(t -> t.getUserId() == trainerId).findFirst().orElse(null);
    }

    public List<Trainer> getActiveTrainers() {
        return trainers.stream().filter(t -> Trainer.ACTIVE.equals(t.getStatus())).toList();
    }

    public Membership findMembership(int membershipId) {
        return members.stream()
                .flatMap(m -> m.getMemberships().stream())
                .filter(ms -> ms.getMembershipId() == membershipId)
                .findFirst()
                .orElse(null);
    }

    /** All payments (any status) dated within the range, inclusive. */
    public List<Payment> getPayments(LocalDate startDate, LocalDate endDate) {
        return members.stream()
                .flatMap(m -> m.getMemberships().stream())
                .flatMap(ms -> ms.getPaymentHistory().stream())
                .filter(p -> !p.getPaymentDate().isBefore(startDate) && !p.getPaymentDate().isAfter(endDate))
                .toList();
    }

    // ---- addition (§11.3) ----

    public Member findMemberById(int memberId) {
        return members.stream().filter(m -> m.getUserId() == memberId).findFirst().orElse(null);
    }

    public Admin findAdmin(int adminId) {
        return admins.stream().filter(a -> a.getUserId() == adminId).findFirst().orElse(null);
    }

    public User findByEmail(String email) {
        return users.stream().filter(u -> u.getEmail().equalsIgnoreCase(Objects.toString(email, "").trim()))
                .findFirst().orElse(null);
    }

    /** Every trainer, any status (UC-11 trainer workload, filters). */
    public List<Trainer> getAllTrainers() {
        return List.copyOf(trainers);
    }

    /** UC-12 2a: any person by ID, or part of the name, email or phone. */
    public List<User> searchUsers(String keyword) {
        String k = keyword.trim().toLowerCase();
        return users.stream()
                .filter(u -> k.isEmpty() || String.valueOf(u.getUserId()).equals(k) || u.getName().toLowerCase().contains(k)
                        || u.getEmail().toLowerCase().contains(k) || u.getPhone().contains(k))
                .toList();
    }

    public void addTrainer(Trainer trainer) {
        trainers.add(trainer);
        users.add(trainer);
    }

    public void addAdmin(Admin admin) {
        admins.add(admin);
        users.add(admin);
    }

    private void add(Member member) {
        members.add(member);
        users.add(member);
    }
}
