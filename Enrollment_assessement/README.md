# Course Registration Waitlist Assessment

## Prerequisites

- Java 21
- Maven 3.9 or later

## Assumptions

- Course: `CS201 - Data Structures`
- Fixed prerequisite: `CS101 - Introduction to Programming`
- Capacity: 2
- Ineligible waitlist entries are skipped and removed during promotion.

## Run tests

```powershell
mvn clean test
```

Then open:

```text
target/extent-reports/course-registration-report.html
```

The Extent report shows every test, pass/fail status, test steps, and final enrollment/waitlist state. Maven Surefire output also remains available under `target/surefire-reports`.

## Run the CLI

```powershell
mvn compile
java -cp target/classes com.example.enrollment.CourseRegistrationApplication
```

Example commands:

```text
enroll L001
enroll L002
enroll L003
status
drop L001
status
exit
```

The CLI supplies learners L001-L003 and L005 as eligible. L004 is ineligible because it has not completed CS101.

## Documentation

- `DESIGN.md`: implementation specification
- `MANUAL_TEST_CASES.md`: manual scripts
- `TRACEABILITY_MATRIX.md`: requirements traceability
- `AI_PROMPT_LOG.md`: AI use record
- `LIMITATIONS_AND_RISKS.md`: limitations and risks