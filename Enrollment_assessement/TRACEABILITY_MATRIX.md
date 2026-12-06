# Acceptance Traceability Matrix

| Requirement ID | Acceptance evidence | Implementation | Automated test | Manual test | Status |
|---|---|---|---|---|---|
| AC-01 | Eligible enrollment with available capacity | `CourseRegistrationService.enroll` | `enrollsEligibleLearnerWhenCapacityIsAvailable` | MT-01 | Covered |
| AC-02 | Eligible full-course learner waits once; duplicate request is rejected | `enroll`, waitlist contains check | `addsEligibleLearnerToWaitlistWhenFull`, `duplicateWaitlistRequest...` | MT-02, MT-04 | Covered |
| AC-03 | Valid drop promotes FIFO eligible learner and leaves later learners waiting | `drop`, `promoteEarliestEligible` | `multipleWaitlistedLearnersRemainInFifoOrderAfterPromotion` | MT-10 | Covered |
| AC-04 | Ineligible front learner is skipped and next eligible learner is promoted | prerequisite check and promotion scan | `ineligibleFrontLearnerIsSkippedAndRemovedThenNextEligibleIsPromoted` | MT-09 | Covered |
| AC-05 | Null, blank, unknown, never-enrolled, and repeated drops preserve state | ID checks and state checks | `nullAndBlankLearnerIds...`, `unknownLearnerIds...`, `droppingLearnerWhoWasNever...`, `repeatedDrop...` | MT-07, MT-11, MT-12 | Covered |
| AC-06 | Required focused test categories | JUnit 5 test class | All tests in `CourseRegistrationServiceTest` | MT-01 to MT-17 | Covered |
| AC-06B | Concurrent capacity, duplicate, and waitlist consistency | synchronized service methods | `concurrentEnrollmentNeverExceeds...`, `concurrentDuplicateRequests...` | MT-13, MT-14 | Covered |
| AC-07 | AI use and review are recorded | AI log and design documents | Not directly automated | Not applicable | Covered |
| AC-03A | Learner can re-enroll after a valid drop | drop removes enrollment; enrollment accepts learner again | `allowsLearnerToReEnrollAfterDropping` | MT-15 | Covered |
| AC-03B | Drop with empty waitlist opens and preserves a usable seat | drop removes enrollment and leaves capacity | `droppingLearnerWithEmptyWaitlistMakesSeatAvailable` | MT-16 | Covered |
| AC-04A | All ineligible waitlisted entries are removed and seat remains available | promotion scan removes each ineligible candidate | `skipsAllIneligibleWaitlistedLearnersAndKeepsSeatAvailable` | MT-17 | Covered |
