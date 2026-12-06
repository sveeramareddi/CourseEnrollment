# Design Specification

## Scope and assumptions

- Course: `CS201 - Data Structures`
- Prerequisite: learner must have completed `CS101 - Introduction to Programming`.
- Offering capacity: 2 learners.
- Eligible learners join the waitlist in FIFO order only when the course is full.
- Ineligible learners receive `PREREQUISITE_NOT_MET`; they are never added to the waitlist.
- During promotion, ineligible waitlisted entries are skipped and removed; the next eligible learner is promoted. This implements an earliest-eligible policy and prevents an ineligible front entry from blocking the queue.
- A learner cannot be enrolled and waiting at the same time.
- Storage is in-memory only.

## Service boundary

`CourseRegistrationService` owns all enrollment state for the single offering. `Learner` is an immutable value object. `CourseRegistrationApplication` is a thin interactive CLI.

Public operations:

- `addLearner(Learner)` registers learner/prerequisite data.
- `enroll(String learnerId)` returns an `EnrollmentStatus` result.
- `drop(String learnerId)` removes an enrolled learner and promotes if possible.
- `getEnrolledLearnerIds()` and `getWaitlistLearnerIds()` expose snapshots.

## Invariants

1. Enrolled size never exceeds capacity.
2. Every learner ID appears at most once in enrolled state.
3. Every learner ID appears at most once in waitlist state.
4. A learner cannot be both enrolled and waitlisted.
5. An ineligible learner is never enrolled or waitlisted.
6. A repeated drop leaves state unchanged.

## State transitions

- Available + eligible: add to enrolled.
- Full + eligible: append to waitlist.
- Full + ineligible: return prerequisite failure.
- Duplicate enrolled: return already-enrolled.
- Duplicate waiting: return already-waitlisted.
- Valid drop: remove enrolled learner, then scan the waitlist from the front.
- Promotion: remove ineligible entries and promote the earliest eligible entry.

## Concurrency and persistence

All state-changing methods are synchronized on the service instance. This makes each enrollment or drop operation atomic in the single JVM process. It is a Java 21 in-memory prototype rather than a database-backed or distributed implementation.

