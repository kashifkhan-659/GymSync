package com.gymsync.bl.controller;

import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.TrainerAssignment;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.UserRegistry;
import com.gymsync.bl.service.INotificationService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * GRASP Controller for UC-08 Assign Trainer to Member (SD uc08a, uc08b).
 */
public class TrainerAssignmentController {

    private Member member;
    private Trainer trainer;
    private FitnessGoal goal;
    private Trainer currentTrainer;
    private final Map<Integer, Boolean> presentToday = new HashMap<>();
    private List<Trainer> alternatives = List.of();
    private boolean substitute;
    private String reason;

    private final UserRegistry users;
    private final AttendanceRegistry attendance;
    private final INotificationService notifier;

    public TrainerAssignmentController(UserRegistry users, AttendanceRegistry attendance, INotificationService notifier) {
        this.users = users;
        this.attendance = attendance;
        this.notifier = notifier;
    }

    // SD UC-08 steps 1-2 (uc08a)
    public Member searchMember(String keyword) {
        Member m = users.findMember(keyword);
        if (m == null) { // break 1a
            throw new GymSyncException("No member matches \"" + keyword + "\". Search again by name, ID or phone.");
        }
        member = m;
        goal = m.getActiveGoal();
        currentTrainer = m.getCurrentTrainer();
        return m;
    }

    // SD UC-08 steps 3-4 (uc08a): presence today via isPresentToday()
    public List<Trainer> viewTrainers(int memberId) {
        checkMember(memberId);
        List<Trainer> trainers = users.getActiveTrainers();
        LocalDate today = LocalDate.now();
        presentToday.clear();
        for (Trainer t : trainers) {
            t.getMemberCount();
            presentToday.put(t.getUserId(), attendance.isPresent(t, today));
        }
        if (trainers.isEmpty()) { // 4a (not drawn)
            throw new GymSyncException("No trainer is available. The member stays without a trainer for now.");
        }
        return trainers;
    }

    // SD UC-08 steps 5-6 (uc08a): true when the trainer has room and is present today
    public boolean selectTrainer(int trainerId) {
        Trainer t = users.findTrainer(trainerId);
        if (t == null || !Trainer.ACTIVE.equals(t.getStatus())) {
            throw new GymSyncException("Choose one of the active trainers.");
        }
        boolean hasRoom = t.hasCapacity();
        boolean present = attendance.isPresent(t, LocalDate.now());
        trainer = t;
        alternatives = List.of();
        if (!hasRoom || !present) { // opt 6a: other available trainers; a substitute needs a reason
            alternatives = users.getActiveTrainers().stream()
                    .filter(o -> o != t && o.hasCapacity() && attendance.isPresent(o, LocalDate.now()))
                    .toList();
            substitute = true;
        }
        return hasRoom && present;
    }

    // SD UC-08 steps 7-9 (uc08b)
    public TrainerAssignment confirmAssignment(int memberId, int trainerId, LocalDate startDate, LocalDate endDate) {
        checkMember(memberId);
        if (trainer == null || trainer.getUserId() != trainerId) {
            throw new GymSyncException("Select the trainer first.");
        }
        if (startDate == null || (endDate != null && !endDate.isAfter(startDate))) {
            throw new GymSyncException("Give a start date, and an end date after it if the assignment is temporary.");
        }
        if (substitute && (reason == null || reason.isBlank())) {
            throw new GymSyncException("Write the reason for this choice (6a: the first choice was full or absent).");
        }
        TrainerAssignment a = member.assignTrainer(trainer, startDate, endDate); // closes the old one; both sides linked
        if (substitute) {
            a.setReason(reason.trim());
        }
        String message = member.getName() + " is assigned to trainer " + trainer.getName() + " from " + startDate
                + (endDate == null ? "." : " to " + endDate + ".");
        notifier.notify(member, message);
        notifier.notify(trainer, message);
        users.save(); // architecture §9
        return a;
    }

    // ---- addition (§11.8): multi-value returns (rule §5.3) and the 6a reason ----

    public FitnessGoal getGoal() {
        return goal;
    }

    public Trainer getCurrentTrainer() {
        return currentTrainer;
    }

    public boolean isPresentToday(Trainer t) {
        return presentToday.getOrDefault(t.getUserId(), false);
    }

    public List<Trainer> getAlternatives() {
        return alternatives;
    }

    // addition (§11.8d): UC-08 6a, the substitute's reason
    public void setSubstituteReason(String reason) {
        this.reason = reason;
    }

    private void checkMember(int memberId) {
        if (member == null || member.getUserId() != memberId) {
            throw new GymSyncException("Search for the member first.");
        }
    }
}
