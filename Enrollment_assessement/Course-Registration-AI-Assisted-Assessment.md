# Focused AI-Assisted Engineering Assessment: Course Waitlist

## Objective

Complete one bounded course-registration feature with AI used as an engineering assistant. Demonstrate clear task decomposition, thoughtful review of AI output, and independent verification.

This exercise is about a reliable service slice, not a complete registration platform.

\---

## Problem Statement

Implement enrollment, dropping, and FIFO waitlist promotion for one course offering in the provided starter project.

A learner may enroll only once. When the course is full, eligible learners join the waitlist. If a seat opens, promote the earliest eligible learner.

Use the starter's data model; if none is provided, a small service or command-line prototype with an in-memory store is sufficient.

State the prerequisite and waitlist assumptions. In particular, define whether an ineligible learner is skipped or remains waiting, and apply that policy consistently.

\---

## Acceptance Criteria

1. Enrollment succeeds when capacity remains and the learner satisfies the stated prerequisite rule.
2. When full, an eligible learner joins the waitlist once; duplicate enrollment requests do not create duplicate records.
3. Dropping an enrolled learner opens a seat and promotes the earliest eligible waitlisted learner according to the documented eligibility policy.
4. An ineligible learner is not enrolled or promoted. The documented policy for skipping or retaining that learner is applied consistently.
5. Invalid requests and duplicate drops return clear results without corrupting enrollment, capacity, or waitlist state.
6. Tests cover:

   * Available capacity
   * Full capacity
   * Duplicate requests
   * FIFO promotion
   * Prerequisite failure
   * Invalid or repeated drops

   If the starter uses concurrent requests, preserve its transaction or locking pattern and add a focused concurrency test where practical.

7. Use AI for at least one engineering activity. Record:

   * The prompts used
   * Relevant AI response or summary
   * Whether each suggestion was accepted, edited, or rejected
   * How the resulting work was verified

\---

## Scope Boundaries

* Implement only one offering's enrollment, drop, and waitlist-promotion slice; do not build the full registration product.
* Do not add:

  * A frontend
  * Course catalog
  * Payments
  * Identity integrations
  * Multi-term registration
  * Deployment
  * A new database

  Unless the starter project requires it.

* Do not implement separate:

  * Greenfield scenarios
  * Brownfield scenarios
  * Ambiguous scenarios

  Work in the supplied starter; otherwise use the minimal service or CLI fallback described above.

* State the prerequisite and waitlist assumptions; do not build a configurable policy engine.

\---

## Deliverables

### 1\. Runnable Code

Provide runnable code for the scoped feature and focused automated tests.

### 2\. Design Specification

Describe:

* Service boundary
* Relevant data/API design
* Enrollment and capacity invariants
* Waitlist-promotion rule
* Concurrency or persistence approach
* Key assumptions or tradeoffs

Keep it proportionate to this bounded feature.

### 3\. AI Prompt and Use Record

Include:

* Prompts used
* Relevant response excerpts or summaries
* How suggestions were accepted, edited, or rejected
* Files or decisions informed by the suggestions
* Verification evidence for AI-assisted changes

### 4\. Setup and Run Instructions

Provide:

* Setup instructions
* Commands used to execute tests

### 5\. Limitations and Risks

Provide a concise summary of:

* Current limitations
* Follow-up risks discovered within scope

\---

## Candidate Expectations

* Start by understanding the supplied project and its existing interfaces, persistence, and test conventions.
* State the prerequisite and waitlist assumptions, including what happens when an ineligible learner reaches the front of the queue.
* Use AI for at least one engineering activity, but independently review and verify any AI-generated suggestion before relying on it.
* Do not include credentials, secrets, or unnecessary sensitive data in prompts or submitted prompt records.
* Prioritize correct capacity behavior, correct queue behavior, focused tests, understandable changes, and evidence of independent review over feature count or extra infrastructure.
* Submit the implementation and all listed deliverables together so the work can be run and reviewed.

\---

## Suggested Timebox

**Suggested effort:** 7-8 hours.

Focus the time on:

* The scoped workflow
* Automated tests
* Design specification
* Clear record of AI use and verification

Use the AI-Assisted scorecard in `Course-Registration-Rubric-Score.md`, rating evidence relevant to this task's scope.

