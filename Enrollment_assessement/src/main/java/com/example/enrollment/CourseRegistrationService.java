package com.example.enrollment;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CourseRegistrationService {
    public static final String COURSE_ID = "CS201";
    public static final String PREREQUISITE_ID = "CS101";

    private final int capacity;
    private final Map<String, Learner> learners;
    private final LinkedHashMap<String, Learner> enrolled;
    private final ArrayDeque<String> waitlist;

    public CourseRegistrationService(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity must not be negative");
        }
        this.capacity = capacity;
        this.learners = new LinkedHashMap<>();
        this.enrolled = new LinkedHashMap<>();
        this.waitlist = new ArrayDeque<>();
    }

    public synchronized void addLearner(Learner learner) {
        Objects.requireNonNull(learner, "learner must not be null");
        learners.put(learner.id(), learner);
    }

    public synchronized EnrollmentResult enroll(String learnerId) {
        if (!isValidId(learnerId)) {
            return EnrollmentResult.of(EnrollmentStatus.INVALID_REQUEST, learnerId);
        }
        Learner learner = learners.get(learnerId);
        if (learner == null) {
            return EnrollmentResult.of(EnrollmentStatus.LEARNER_NOT_FOUND, learnerId);
        }
        if (enrolled.containsKey(learnerId)) {
            return EnrollmentResult.of(EnrollmentStatus.ALREADY_ENROLLED, learnerId);
        }
        if (waitlist.contains(learnerId)) {
            return EnrollmentResult.of(EnrollmentStatus.ALREADY_WAITLISTED, learnerId);
        }
        if (!isEligible(learner)) {
            return EnrollmentResult.of(EnrollmentStatus.PREREQUISITE_NOT_MET, learnerId);
        }
        if (enrolled.size() < capacity) {
            enrolled.put(learnerId, learner);
            return EnrollmentResult.of(EnrollmentStatus.ENROLLED, learnerId);
        }
        waitlist.addLast(learnerId);
        return EnrollmentResult.of(EnrollmentStatus.WAITLISTED, learnerId);
    }

    public synchronized EnrollmentResult drop(String learnerId) {
        if (!isValidId(learnerId)) {
            return EnrollmentResult.of(EnrollmentStatus.INVALID_REQUEST, learnerId);
        }
        if (!learners.containsKey(learnerId)) {
            return EnrollmentResult.of(EnrollmentStatus.LEARNER_NOT_FOUND, learnerId);
        }
        if (!enrolled.containsKey(learnerId)) {
            return EnrollmentResult.of(EnrollmentStatus.NOT_ENROLLED, learnerId);
        }

        enrolled.remove(learnerId);
        String promoted = promoteEarliestEligible();
        if (promoted != null) {
            return EnrollmentResult.promoted(EnrollmentStatus.DROPPED_AND_PROMOTED, learnerId, promoted);
        }
        return EnrollmentResult.of(EnrollmentStatus.DROPPED, learnerId);
    }

    private String promoteEarliestEligible() {
        while (!waitlist.isEmpty() && enrolled.size() < capacity) {
            String candidateId = waitlist.removeFirst();
            Learner candidate = learners.get(candidateId);
            if (candidate != null && isEligible(candidate)) {
                enrolled.put(candidateId, candidate);
                return candidateId;
            }
            // Ineligible candidates are skipped and removed so they do not block later learners.
        }
        return null;
    }

    public synchronized boolean isEligible(Learner learner) {
        return learner.completedCourseIds().contains(PREREQUISITE_ID);
    }

    private boolean isValidId(String learnerId) {
        return learnerId != null && !learnerId.isBlank();
    }

    public synchronized List<String> getEnrolledLearnerIds() {
        return Collections.unmodifiableList(new ArrayList<>(enrolled.keySet()));
    }

    public synchronized List<String> getWaitlistLearnerIds() {
        return Collections.unmodifiableList(new ArrayList<>(waitlist));
    }

    public synchronized int getCapacity() {
        return capacity;
    }

    public synchronized int getEnrollmentCount() {
        return enrolled.size();
    }
}

