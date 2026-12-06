package com.example.enrollment;

import java.util.Scanner;

public class CourseRegistrationApplication {
    public static void main(String[] args) {
        CourseRegistrationService service = new CourseRegistrationService(2);
        service.addLearner(new Learner("L001", java.util.Set.of("CS101")));
        service.addLearner(new Learner("L002", java.util.Set.of("CS101")));
        service.addLearner(new Learner("L003", java.util.Set.of("CS101")));
        service.addLearner(new Learner("L004", java.util.Set.of()));
        service.addLearner(new Learner("L005", java.util.Set.of("CS101")));

        System.out.println("Course: CS201 - Data Structures (capacity 2)");
        System.out.println("Commands: enroll <id>, drop <id>, status, exit");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String[] parts = scanner.nextLine().trim().split("\\s+");
                if (parts.length == 0 || parts[0].isBlank()) {
                    continue;
                }
                switch (parts[0].toLowerCase()) {
                    case "enroll" -> {
                        if (parts.length == 2) {
                            EnrollmentResult result = service.enroll(parts[1]);
                            if (result.status() == EnrollmentStatus.LEARNER_NOT_FOUND) {
                                System.out.println("To enroll in the course, you must be registered first.");
                            } else {
                                System.out.println(result.status());
                            }
                        } else {
                            System.out.println("Usage: enroll <learner-id>");
                        }
                    }
                    case "drop" -> {
                        if (parts.length == 2) {
                            EnrollmentResult result = service.drop(parts[1]);
                            System.out.println(result.status()
                                    + (result.promotedLearnerId() == null
                                    ? "" : ", promoted=" + result.promotedLearnerId()));
                        } else {
                            System.out.println("Usage: drop <learner-id>");
                        }
                    }
                    case "status" -> {
                        System.out.println("Course: " + CourseRegistrationService.COURSE_ID);
                        System.out.println("Capacity: " + service.getCapacity());
                        System.out.println("Enrollment count: " + service.getEnrollmentCount());
                        System.out.println("Course full: " + (service.getEnrollmentCount() >= service.getCapacity()));
                        System.out.println("Enrolled: " + service.getEnrolledLearnerIds());
                        System.out.println("Waitlist: " + service.getWaitlistLearnerIds());
                    }
                    case "exit", "quit" -> {
                        return;
                    }
                    default -> System.out.println("Unknown command");
                }
            }
        }
    }
}
