State of 1 Jan 2027. These gaps apply to the final release v1.0.2.

**Functions**

- No page sets or shows the campus-wide outage flag of a ticket. The rule exists in the domain and service layers only, so the 24/7 deadline of a Critical campus-wide outage (SR-13) cannot be used in the application.
- No page shows the deadline, warning or overdue state of a single ticket. Managers see only the number of overdue tickets on the dashboard. UR-06 (in-app warning for technicians and managers) is therefore met only in part.
- The dashboard has no workload per technician, average resolution time or top categories (SR-17, deferred to v2).
- A technician can claim any unassigned ticket; specialization is not checked.
- There are no e-mail or other notifications.

**Accounts and operation**

- Sign-in works only with the seeded synthetic demo accounts, which share a published password. There is no registration and no password change.
- Docker Compose serves plain HTTP. Use the application for demonstration only, not with real data.
- The public holidays are configured for 2027 only, and only as whole days (`helpdesk.public-holidays`).
- There is no permanent test server: the release workflow deploys to a temporary Compose environment on the GitHub Actions runner.

**Evidence still open**

- NFR-01, NFR-02, NFR-03 and NFR-05 were measured ([nfr-checks.md](../testing/nfr-checks.md)). The usability requirement NFR-04 is not met: only two team members did the walkthrough, and one needed 3 min 57 s (limit 3 min) and did not do the last step.
- Rollback was rehearsed with the release images rc.1 and rc.2, which have the same migrations; the case with a migration was rehearsed with locally built images only. Returning to an older image does not undo a database migration ([rollback.md](rollback.md)).
