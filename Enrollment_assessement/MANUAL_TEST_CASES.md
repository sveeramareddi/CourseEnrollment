# Manual Test Cases

Use the CLI:

```powershell
mvn compile
java -cp target/classes com.example.enrollment.CourseRegistrationApplication
```

| ID | Scenario | Setup / Steps | Expected Result | Actual Result | Pass/Fail | Evidence |
|---|---|---|---|---|---|---|
| MT-01 | Available capacity | Run `enroll L001`; run `status` | L001 is ENROLLED; enrolled list is `[L001]` | ENROLLED; `[L001]` | Pass | CLI output |
| MT-02 | Full capacity | Run `enroll L001`, `enroll L002`, `enroll L003` | First two are enrolled; L003 is WAITLISTED | L001/L002 ENROLLED; L003 WAITLISTED | Pass | CLI output |
| MT-03 | Duplicate enrollment | Enroll L001 twice | Second result is ALREADY_ENROLLED; no duplicate | ALREADY_ENROLLED; one L001 record | Pass | JUnit/CLI |
| MT-04 | Duplicate waitlist | Fill course; enroll L003 twice | Second result is ALREADY_WAITLISTED; no duplicate | ALREADY_WAITLISTED; one L003 waitlist record | Pass | JUnit |
| MT-05 | FIFO promotion | Fill course with L001/L002; waitlist L003; drop L001 | L003 is promoted; `[L002, L003]` enrolled | DROPPED_AND_PROMOTED; L003 promoted | Pass | CLI/JUnit |
| MT-06 | Prerequisite failure | Restart; run `enroll L004` | PREREQUISITE_NOT_MET; no state change | PREREQUISITE_NOT_MET; no state change | Pass | JUnit/CLI |
| MT-07 | Invalid ID | Run `enroll   ` or `drop UNKNOWN` | Clear invalid/not-found result; no state change | INVALID_REQUEST/LEARNER_NOT_FOUND | Pass | JUnit |
| MT-08 | Repeated drop | Enroll L001; drop L001; drop L001 again | Second drop is NOT_ENROLLED; no state corruption | NOT_ENROLLED after repeated drop | Pass | JUnit |
| MT-09 | Ineligible front skip | Make L003 ineligible after joining behind L001/L002; waitlist L003 and L004; drop L001 | L003 is skipped and removed; L004 is promoted | L004 promoted; L003 removed | Pass | JUnit |
| MT-10 | Multiple waitlist FIFO | Enroll L001/L002; waitlist L003/L004/L005; drop L001 | L003 promotes; `[L004, L005]` remain in FIFO order | L003 promoted; waitlist `[L004, L005]` | Pass | JUnit |
| MT-11 | Null or blank ID | Execute service or CLI enrollment/drop with null or blank input | `INVALID_REQUEST`; no state change | INVALID_REQUEST; no state change | Pass | JUnit |
| MT-12 | Unknown learner ID | Enroll/drop `UNKNOWN` | `LEARNER_NOT_FOUND`; no state change | CLI enrollment prints registration-required message; drop remains a learner-not-found result | Pass | JUnit/CLI |
| MT-13 | Concurrent enrollment | Start five eligible enrollment requests concurrently for capacity 2 | Exactly two enrolled, exactly three waitlisted, no duplicates | Two enrolled; three unique waitlisted | Pass | JUnit concurrency test |
| MT-14 | Concurrent duplicate enrollment | Start three simultaneous requests for L001 | Exactly one enrolled result and one L001 enrollment record | One ENROLLED result; L001 appears once | Pass | JUnit concurrency test |
| MT-15 | Re-enrollment after drop | Enroll L001, drop L001, enroll L001 again | Re-enrollment returns ENROLLED; L001 appears once | ENROLLED; one L001 record | Pass | JUnit |
| MT-16 | Drop with empty waitlist | Enroll L001/L002, drop L001, then enroll L003 | L001 drops; no promotion; L003 enrolls directly | DROPPED; L003 ENROLLED | Pass | JUnit |
| MT-17 | All waitlisted learners ineligible | Fill course, waitlist L003/L004, make both ineligible, drop L001 | L003/L004 are removed; no promotion; seat is available | Ineligible entries removed; seat available | Pass | JUnit |

Record actual output and pass/fail for each execution.
