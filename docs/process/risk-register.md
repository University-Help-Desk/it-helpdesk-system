# Risk Register

Likelihood and impact: Low / Medium / High. Review the top risks at every checkpoint (CP1–CP6).
Owners are assigned once roles are confirmed.

| ID | Risk | Owner | Likelihood | Impact | Mitigation | Status | Last review |
|---|---|---|---|---|---|---|---|
| RISK-01 | The remaining calendar time to the 1 Jan 2027 target is shorter than the six-week project window, and it covers the holiday period | _TBD_ | High | High | Confirm dates with instructor (#1); keep MVP narrow; start CI and TDD in the first week | Open | – |
| RISK-02 | No technical branch protection on the Free-plan private repository; unreviewed merges possible | _TBD_ | Medium | Medium | Team policy (DEC-003), PR template checklist, weekly check of merged PRs without approval | Open | – |
| RISK-03 | GitHub Actions minutes quota for private repositories may be exhausted by Testcontainers and Docker builds | _TBD_ | Medium | Medium | Maven cache, concurrency cancel, skip heavy jobs for docs-only changes, monitor usage weekly | Open | – |
| RISK-04 | Client / role-player availability for interviews and weekly feedback | _TBD_ | Medium | High | Name a role-player early (#3); log unanswered questions with assumptions | Open | – |
| RISK-05 | Business rule details (priorities, deadlines, reopen limit) remain unknown, blocking TDD of core rules | _TBD_ | Medium | High | Ask in the first interview; record assumptions; design rules as configurable values | Open | – |
