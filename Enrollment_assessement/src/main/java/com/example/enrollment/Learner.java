package com.example.enrollment;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;

public record Learner(String id, Set<String> completedCourseIds) {
    public Learner {
        Objects.requireNonNull(id, "learner id must not be null");
        if (id.isBlank()) {
            throw new IllegalArgumentException("learner id must not be blank");
        }
        Objects.requireNonNull(completedCourseIds, "completed courses must not be null");
        completedCourseIds = Collections.unmodifiableSet(Set.copyOf(completedCourseIds));
    }
}

