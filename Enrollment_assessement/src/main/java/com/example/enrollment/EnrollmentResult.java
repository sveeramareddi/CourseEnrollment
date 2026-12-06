package com.example.enrollment;

public record EnrollmentResult(EnrollmentStatus status, String learnerId, String promotedLearnerId) {
    public static EnrollmentResult of(EnrollmentStatus status, String learnerId) {
        return new EnrollmentResult(status, learnerId, null);
    }

    public static EnrollmentResult promoted(EnrollmentStatus status, String learnerId, String promotedLearnerId) {
        return new EnrollmentResult(status, learnerId, promotedLearnerId);
    }
}

