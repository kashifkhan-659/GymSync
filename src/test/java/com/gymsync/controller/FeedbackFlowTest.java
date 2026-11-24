package com.gymsync.controller;

import com.gymsync.app.AppContext;
import com.gymsync.domain.Feedback;
import com.gymsync.domain.Member;
import com.gymsync.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** UC-07 main scenario, 2a and 8a, in SSD order; plus UC-05 1a (trainer view of progress). */
class FeedbackFlowTest {

    @TempDir
    Path dir;

    @Test
    void sendFeedbackToAnAssignedMember() {
        String db = dir.resolve("uc07.db").toString();
        AppContext ctx = new AppContext(db);
        ctx.newSessionController().login("ali.trainer@gymsync.pk", "trainer123");

        FeedbackController c = ctx.newFeedbackController();
        List<Member> members = c.selectSendFeedback();
        assertEquals(List.of("Ahmed Khan", "Ayesha Siddiqui"), members.stream().map(User::getName).toList());
        assertNotNull(c.selectMember(members.get(0).getUserId()));
        assertNotNull(c.getGoal());
        c.chooseFeedbackTopic(Feedback.MEALS, Feedback.SUGGESTION);
        assertEquals(3, c.getReadyMadeMessages().size());

        assertThrows(GymSyncException.class, () -> c.submitFeedback("   ")); // 8a empty
        assertThrows(GymSyncException.class, () -> c.submitFeedback("x".repeat(1001))); // 8a too long
        LocalDateTime sent = c.submitFeedback("Add some protein to breakfast.");
        assertNotNull(sent);

        Member ahmed = new AppContext(db).getUsers().findMember("ahmed@gymsync.pk");
        assertEquals(2, ahmed.getFeedback().size()); // seeded one + this one
        ctx.newSessionController().login("ahmed@gymsync.pk", "member123");
        assertTrue(ctx.newSessionController().getInbox().get(0).getMessage().contains("Add some protein"));
    }

    @Test
    void trainerWithoutMembersEndsTheUseCase2a() {
        AppContext ctx = new AppContext(dir.resolve("uc07b.db").toString());
        ctx.newSessionController().login("omar.trainer@gymsync.pk", "trainer123");
        assertThrows(GymSyncException.class, () -> ctx.newFeedbackController().selectSendFeedback());
    }

    @Test
    void trainerSeesOnlyAssignedMembersProgress1a() {
        AppContext ctx = new AppContext(dir.resolve("uc05t.db").toString());
        ctx.newSessionController().login("ali.trainer@gymsync.pk", "trainer123");
        ProgressController c = ctx.newTrainerProgressController();
        assertEquals(2, c.getAssignedMembers().size());

        int bilalId = ctx.getUsers().findMember("bilal@gymsync.pk").getUserId();
        assertThrows(GymSyncException.class, () -> c.selectMemberProgress(bilalId)); // not Ali's member

        c.selectMemberProgress(ctx.getUsers().findMember("ahmed@gymsync.pk").getUserId());
        c.selectMyProgress();
        assertTrue(c.selectDateRange(java.time.LocalDate.now().minusDays(30), java.time.LocalDate.now()).getTrainingVolume() > 0);
        assertTrue(c.viewGoalProgress() > 0);
        assertThrows(GymSyncException.class, () -> c.recordWeight(80)); // only the member records weight
    }
}
