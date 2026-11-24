package com.gymsync.bl.controller;

import com.gymsync.bl.domain.AttendanceRecord;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.User;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.UserRegistry;

import java.time.LocalDateTime;
import java.util.List;

/**
 * GRASP Controller for UC-12 Record Attendance (SD uc12). Check-in rights come from the polymorphic
 * User.canCheckIn(): a Member checks its membership, a Trainer its status, the Admin is always allowed.
 */
public class AttendanceController {

    public static final String CHECK_IN = "CHECK_IN";
    public static final String CHECK_OUT = "CHECK_OUT";

    private User person;
    private AttendanceRecord record;

    private final UserRegistry users;
    private final AttendanceRegistry attendance;

    public AttendanceController(UserRegistry users, AttendanceRegistry attendance) {
        this.users = users;
        this.attendance = attendance;
    }

    // SD UC-12 steps 1-2 (and 7-8 for the second scan)
    public User scanId(int personId) {
        User u = users.findUser(personId);
        if (u == null) { // break 2a
            throw new GymSyncException("ID " + personId + " not found. Search by name or phone instead.");
        }
        AttendanceRecord open = attendance.findOpenRecord(u);
        person = u;
        record = open;
        if (open == null) {
            u.getRole();
            boolean allowed = u.canCheckIn(); // polymorphism, no type check
            if (!allowed) { // break 2b
                throw new GymSyncException("Check-in refused for " + u.getName() + ": " + getStatusText()
                        + ". Send the member to Memberships to renew.");
            }
        } // else 2c: an open check-in exists, the scan becomes a check-out (continues at step 9)
        return u;
    }

    // SD UC-12 steps 3-4: returns the option to offer (CHECK_IN, or CHECK_OUT after 2c)
    public String confirmIdentity(int personId) {
        checkScanned(personId);
        return record == null ? CHECK_IN : CHECK_OUT;
    }

    // SD UC-12 steps 5-6
    public AttendanceRecord confirmCheckIn(int personId) {
        checkScanned(personId);
        if (record != null) {
            throw new GymSyncException(person.getName() + " is already checked in. Check out instead.");
        }
        AttendanceRecord rec = attendance.createCheckIn(person, LocalDateTime.now());
        record = rec;
        attendance.save(); // architecture §9
        return rec;
    }

    // SD UC-12 steps 9-10
    public AttendanceRecord confirmCheckOut(int personId) {
        checkScanned(personId);
        if (record == null || !record.isOpen()) {
            throw new GymSyncException(person.getName() + " is not checked in.");
        }
        try {
            record.checkOut(LocalDateTime.now());
        } catch (IllegalArgumentException e) { // 10a (not drawn)
            throw new GymSyncException(e.getMessage());
        }
        record.calculateDuration();
        attendance.save(); // architecture §9
        return record;
    }

    // ---- addition (§11.8): multi-value returns (rule §5.3) and the 2a search ----

    /** The open check-in found by the last scan (2c), or the record just created/closed. */
    public AttendanceRecord getRecord() {
        return record;
    }

    /** Membership status for a member, account status for a trainer; looked up by id, no type checks. */
    public String getStatusText() {
        if (person == null) {
            return "";
        }
        Member m = users.findMemberById(person.getUserId());
        if (m != null) {
            List<Membership> all = m.getMemberships();
            return all.isEmpty() ? "no membership" : "membership " + all.get(all.size() - 1).getStatus();
        }
        Trainer t = users.findTrainer(person.getUserId());
        return t != null ? "trainer " + t.getStatus() : "staff";
    }

    /** 2a: find a person by name or phone to get the ID. */
    public List<User> searchPeople(String keyword) {
        return users.searchUsers(keyword);
    }

    private void checkScanned(int personId) {
        if (person == null || person.getUserId() != personId) {
            throw new GymSyncException("Scan the ID first.");
        }
    }
}
