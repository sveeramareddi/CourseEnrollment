# AI Prompt and Use Record

I used AI as an engineering assistant, not as a source of unreviewed answers. Before using a suggestion, I reviewed the assessment scope, the starter project, state invariants, and test expectations. No credentials or sensitive information were included in prompts.

## P1: Analyze and decompose the assessment

**Prompt used:**
> “Analyse this Course Waitlist assessment and create a phase-wise plan. Do not implement it yet. Identify prerequisites, assumptions, deliverables, testing, documentation, and implementation phases.”

**Relevant AI response summary:**
The AI proposed a phased plan, JUnit 5 testing, an in-memory Java service, a CLI, and separate Markdown deliverables.

- **My independent analysis:** The starter had no existing Java source or test conventions, so it was appropriate to use a small Maven Java service and CLI. I did not treat every proposed limitation as work to implement.
- **Accepted:** The phase structure, JUnit 5, in-memory scope, and Markdown deliverables.
- **Edited:** I selected fixed example course `CS201 - Data Structures`, fixed prerequisite `CS101 - Introduction to Programming`, capacity `2`, and a skip-ineligible waitlist policy.
- **Rejected:** No UI, database, identity, payments, catalog, REST API, or distributed infrastructure, because they are outside the supplied scope.
- **Files or decisions informed:** The overall scope, `DESIGN.md`, and the selected package structure.
- **Verification:** I checked the plan against the acceptance criteria and starter project before implementation.

## P2: Design and implement the service

**Prompt used:**
> “Implement the course waitlist assessment using Java 21. Keep the scope to CS201 with prerequisite CS101 and capacity 2. A learner can enroll once. Eligible learners wait in FIFO order. When a waitlisted learner becomes ineligible, skip and remove that learner during promotion. Use explicit operation results and synchronized in-memory state. Do not add a UI or database.”

**Relevant AI response summary:**
The AI proposed learner and result records, a synchronized `CourseRegistrationService`, explicit status values, a CLI, JUnit 5 tests, and a Maven dependency configuration.

- **My independent review:** I checked that every state-changing method preserved enrollment, capacity, duplicate, and waitlist invariants. I did not rely on a suggestion merely because it compiled.
- **Accepted:** Java records for immutable learner data, explicit status/result types, synchronized service operations, and JUnit Jupiter.
- **Edited:** I added clear null/blank validation, unknown learner handling, explicit already-enrolled/already-waitlisted results, and a promotion method that skips and removes ineligible waitlist entries.
- **Rejected:** I did not add an HTTP API or persistence abstraction because the project had no existing interface or database and the assessment accepts a service/CLI prototype.
- **Files or decisions informed:** `Learner.java`, `EnrollmentStatus.java`, `EnrollmentResult.java`, `CourseRegistrationService.java`, `CourseRegistrationApplication.java`, `pom.xml`, and `DESIGN.md`.
- **Verification:** I reviewed the final source and ran `mvn clean test`. I also smoke-tested the CLI with available capacity, full capacity, waitlisting, promotion, and prerequisite failure.

## P3: Create test coverage

**Prompt used:**
> “Expand test coverage beyond a basic happy path. Cover available capacity, full capacity, duplicate enrollment and waitlist requests, multiple-learner FIFO, ineligible front-of-queue handling, prerequisite failure, null/blank/unknown inputs, never-enrolled and repeated drops, concurrent enrollment, re-enrollment, empty waitlists, and all-ineligible waitlists.”

**Relevant AI response summary:**
The AI proposed additional JUnit tests for FIFO, invalid requests, concurrency, re-enrollment, empty waitlist, and all-ineligible waitlist scenarios.

- **My independent review:** I checked each test setup and assertion for false positives. The concurrent tests were strengthened to check capacity, duplicate enrollments, waitlist uniqueness, and overlap between enrolled and waiting learners.
- **Accepted:** JUnit 5 test cases for required and edge scenarios.
- **Edited:** I made the FIFO test include L003, L004, and L005; I made the ineligible-front test promote L004 after removing ineligible L003; and I added direct assertions for uniqueness and seat availability.
- **Rejected:** I did not accept weak assertions that only checked one aggregate count. Assertions now verify resulting state and result statuses.
- **Files or decisions informed:** `CourseRegistrationServiceTest.java` and `TRACEABILITY_MATRIX.md`.
- **Verification:** `mvn clean test` ran 16 tests with 0 failures and 0 errors. I reviewed the test methods independently and confirmed they match the requested scenarios.

## P4: Create assessment evidence documents

**Prompt used:**
> “Create the required assessment documentation. Do not present scope-excluded features as missing implementation work. Add setup and run instructions, manual test scripts, traceability, AI usage evidence, and limitations/risks. Add the test-case names and assertions to the HTML overview.”

**Relevant AI response summary:**
The AI proposed Markdown files and an HTML overview for setup, design, manual testing, traceability, AI use, limitations, and test coverage.

- **My independent review:** I checked all documents against the source and actual test methods. I removed outdated test counts and added MT-10 through MT-17.
- **Accepted:** `README.md`, `DESIGN.md`, `MANUAL_TEST_CASES.md`, `TRACEABILITY_MATRIX.md`, `LIMITATIONS_AND_RISKS.md`, and `ASSESSMENT_OVERVIEW.html`.
- **Edited:** I added actual/expected result, pass/fail, and evidence fields to manual test cases. I listed the 16 actual JUnit methods and results in the HTML overview.
- **Rejected:** Scope-excluded features were documented as intentional limitations or future risks rather than implemented features.
- **Files or decisions informed:** All deliverable Markdown and HTML files.
- **Verification:** I checked for stale test counts and missing traceability entries, ran the Maven suite, and performed a CLI smoke test.

## Independent Review Summary

AI suggestions were used only after checking:

- The supplied starter project contained no existing model or test convention.
- The implementation remained within the bounded single-offering scope.
- Prerequisite and waitlist policies were explicit and consistently applied.
- Enrollment and waitlist invariants were preserved.
- Invalid and repeated operations returned clear results without state corruption.
- Automated tests asserted resulting state, not merely successful method execution.
- The final test count and HTML/traceability documentation matched the actual JUnit suite.

## Final Verification Evidence

- Build and tests: `mvn clean test`
- Verified suite: 16 tests, 0 failures, 0 errors, 0 skipped
- Verified CLI: enrollment, waitlisting, FIFO promotion, and prerequisite failure
- Verified documentation: Markdown and HTML deliverables correspond to implemented code and tests
- Verified reporting: `mvn clean test` generates `target/extent-reports/course-registration-report.html` with PASS/FAIL status and final state evidence
