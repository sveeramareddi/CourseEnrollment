package com.example.enrollment;

import com.example.enrollment.reporting.ExtentReportExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseRegistrationServiceTest {
    private CourseRegistrationService service;

    @RegisterExtension
    static final ExtentReportExtension EXTENT_REPORT = new ExtentReportExtension();

    @BeforeEach
    void setUp() {
        service = new CourseRegistrationService(2);
        addLearner("L001", true);
        addLearner("L002", true);
        addLearner("L003", true);
        addLearner("L004", true);
        addLearner("L005", true);
    }

    @AfterEach
    void addFinalStateToReport() {
        ExtentReportExtension.finalState(
                service.getCapacity(),
                service.getEnrollmentCount(),
                service.getEnrolledLearnerIds(),
                service.getWaitlistLearnerIds());
    }

    private void addLearner(String id, boolean eligible) {
        Set<String> completed = eligible ? Set.of("CS101") : Set.of();
        service.addLearner(new Learner(id, completed));
    }


    @Test
    void enrollsEligibleLearnerWhenCapacityIsAvailable() {
        EnrollmentResult result = service.enroll("L001");
        assertEquals(EnrollmentStatus.ENROLLED, result.status());
        assertEquals(List.of("L001"), service.getEnrolledLearnerIds());
    }

    @Test
    void addsEligibleLearnerToWaitlistWhenFull() {
        service.enroll("L001");
        service.enroll("L002");

        EnrollmentResult result = service.enroll("L003");

        assertEquals(EnrollmentStatus.WAITLISTED, result.status());
        assertEquals(List.of("L003"), service.getWaitlistLearnerIds());
    }

    @Test
    void duplicateEnrollmentDoesNotCreateDuplicateRecords() {
        service.enroll("L001");

        EnrollmentResult result = service.enroll("L001");

        assertEquals(EnrollmentStatus.ALREADY_ENROLLED, result.status());
        assertEquals(1, service.getEnrolledLearnerIds().stream().filter("L001"::equals).count());
    }

    @Test
    void duplicateWaitlistRequestDoesNotCreateDuplicateRecords() {
        service.enroll("L001");
        service.enroll("L002");
        service.enroll("L003");

        EnrollmentResult result = service.enroll("L003");

        assertEquals(EnrollmentStatus.ALREADY_WAITLISTED, result.status());
        assertEquals(List.of("L003"), service.getWaitlistLearnerIds());
    }

    @Test
    void multipleWaitlistedLearnersRemainInFifoOrderAfterPromotion() {
        service.enroll("L001");
        service.enroll("L002");
        assertEquals(EnrollmentStatus.WAITLISTED, service.enroll("L003").status());
        assertEquals(EnrollmentStatus.WAITLISTED, service.enroll("L004").status());
        assertEquals(EnrollmentStatus.WAITLISTED, service.enroll("L005").status());

        EnrollmentResult result = service.drop("L001");

        assertEquals(EnrollmentStatus.DROPPED_AND_PROMOTED, result.status());
        assertEquals("L003", result.promotedLearnerId());
        assertEquals(List.of("L002", "L003"), service.getEnrolledLearnerIds());
        assertEquals(List.of("L004", "L005"), service.getWaitlistLearnerIds());
    }

    @Test
    void ineligibleFrontLearnerIsSkippedAndRemovedThenNextEligibleIsPromoted() {
        service.enroll("L001");
        service.enroll("L002");
        service.enroll("L003");
        service.enroll("L004");

        addLearner("L003", false); // L003 becomes ineligible after joining the queue.
        EnrollmentResult result = service.drop("L001");

        assertEquals(EnrollmentStatus.DROPPED_AND_PROMOTED, result.status());
        assertEquals("L004", result.promotedLearnerId());
        assertEquals(List.of("L002", "L004"), service.getEnrolledLearnerIds());
        assertTrue(service.getWaitlistLearnerIds().isEmpty());
    }

    @Test
    void prerequisiteFailureDoesNotEnrollOrWaitlistLearner() {
        addLearner("L004", false);

        EnrollmentResult result = service.enroll("L004");

        assertEquals(EnrollmentStatus.PREREQUISITE_NOT_MET, result.status());
        assertTrue(service.getEnrolledLearnerIds().isEmpty());
        assertTrue(service.getWaitlistLearnerIds().isEmpty());
    }

    @Test
    void nullAndBlankLearnerIdsAreRejectedWithoutStateChange() {
        assertEquals(EnrollmentStatus.INVALID_REQUEST, service.enroll(null).status());
        assertEquals(EnrollmentStatus.INVALID_REQUEST, service.enroll("  ").status());
        assertEquals(EnrollmentStatus.INVALID_REQUEST, service.drop(null).status());
        assertEquals(EnrollmentStatus.INVALID_REQUEST, service.drop("  ").status());
        assertTrue(service.getEnrolledLearnerIds().isEmpty());
        assertTrue(service.getWaitlistLearnerIds().isEmpty());
    }

    @Test
    void unknownLearnerIdsAreRejectedWithoutStateChange() {
        assertEquals(EnrollmentStatus.LEARNER_NOT_FOUND, service.enroll("UNKNOWN").status());
        assertEquals(EnrollmentStatus.LEARNER_NOT_FOUND, service.drop("UNKNOWN").status());
        assertTrue(service.getEnrolledLearnerIds().isEmpty());
        assertTrue(service.getWaitlistLearnerIds().isEmpty());
    }

    @Test
    void droppingLearnerWhoWasNeverEnrolledDoesNotChangeState() {
        EnrollmentResult result = service.drop("L003");

        assertEquals(EnrollmentStatus.NOT_ENROLLED, result.status());
        assertTrue(service.getEnrolledLearnerIds().isEmpty());
        assertTrue(service.getWaitlistLearnerIds().isEmpty());
    }

    @Test
    void repeatedDropDoesNotCorruptState() {
        service.enroll("L001");
        assertEquals(EnrollmentStatus.DROPPED, service.drop("L001").status());

        EnrollmentResult repeated = service.drop("L001");

        assertEquals(EnrollmentStatus.NOT_ENROLLED, repeated.status());
        assertTrue(service.getEnrolledLearnerIds().isEmpty());
    }

    @Test
    void concurrentEnrollmentNeverExceedsCapacityOrCreatesDuplicateWaitlistRecords() throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(5)) {
            List<Future<EnrollmentResult>> futures = new ArrayList<>();
            for (String id : List.of("L001", "L002", "L003", "L004", "L005")) {
                futures.add(executor.submit(() -> service.enroll(id)));
            }

            List<EnrollmentResult> results = new ArrayList<>();
            for (Future<EnrollmentResult> future : futures) {
                results.add(future.get());
            }

            assertTrue(service.getEnrollmentCount() <= service.getCapacity());
            assertEquals(2, service.getEnrolledLearnerIds().size());
            assertEquals(3, service.getWaitlistLearnerIds().size());
            assertEquals(5, results.size());

            java.util.Set<String> enrolledSet = new java.util.HashSet<>(service.getEnrolledLearnerIds());
            java.util.Set<String> waitlistSet = new java.util.HashSet<>(service.getWaitlistLearnerIds());
            assertEquals(service.getEnrolledLearnerIds().size(), enrolledSet.size());
            assertEquals(service.getWaitlistLearnerIds().size(), waitlistSet.size());
            assertTrue(java.util.Collections.disjoint(enrolledSet, waitlistSet));
        }
    }

    @Test
    void concurrentDuplicateRequestsEnrollLearnerOnlyOnce() throws Exception {
        List<EnrollmentResult> results;
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
            List<Future<EnrollmentResult>> futures = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                futures.add(executor.submit(() -> service.enroll("L001")));
            }

            results = new ArrayList<>();
            for (Future<EnrollmentResult> future : futures) {
                results.add(future.get());
            }
        }

        long enrolledResults = results.stream()
                .filter(result -> result.status() == EnrollmentStatus.ENROLLED)
                .count();
        assertEquals(1, enrolledResults);
        assertEquals(List.of("L001"), service.getEnrolledLearnerIds());
        assertTrue(service.getWaitlistLearnerIds().isEmpty());
    }

    @Test
    void allowsLearnerToReEnrollAfterDropping() {
        assertEquals(EnrollmentStatus.ENROLLED, service.enroll("L001").status());
        assertEquals(EnrollmentStatus.DROPPED, service.drop("L001").status());

        EnrollmentResult reEnrolled = service.enroll("L001");

        assertEquals(EnrollmentStatus.ENROLLED, reEnrolled.status());
        assertEquals(List.of("L001"), service.getEnrolledLearnerIds());
    }

    @Test
    void droppingLearnerWithEmptyWaitlistMakesSeatAvailable() {
        service.enroll("L001");
        service.enroll("L002");

        assertEquals(EnrollmentStatus.DROPPED, service.drop("L001").status());
        assertTrue(service.getWaitlistLearnerIds().isEmpty());

        EnrollmentResult result = service.enroll("L003");

        assertEquals(EnrollmentStatus.ENROLLED, result.status());
        assertEquals(List.of("L002", "L003"), service.getEnrolledLearnerIds());
    }

    @Test
    void skipsAllIneligibleWaitlistedLearnersAndKeepsSeatAvailable() {
        service.enroll("L001");
        service.enroll("L002");
        service.enroll("L003");
        service.enroll("L004");
        addLearner("L003", false);
        addLearner("L004", false);

        EnrollmentResult result = service.drop("L001");

        assertEquals(EnrollmentStatus.DROPPED, result.status());
        assertEquals("L002", service.getEnrolledLearnerIds().getFirst());
        assertEquals(1, service.getEnrollmentCount());
        assertTrue(service.getWaitlistLearnerIds().isEmpty());

        assertEquals(EnrollmentStatus.ENROLLED, service.enroll("L005").status());
        assertEquals(List.of("L002", "L005"), service.getEnrolledLearnerIds());
    }
}
