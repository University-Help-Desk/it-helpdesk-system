# Rollback and Recovery

Work item BL-53 (CC-41), issue #53. How to return to the previous version when a deployment fails or a release is bad.
A release tag is never moved or reused ([release-process.md](release-process.md)): the fix is released as a new patch version.

## Database compatibility

Flyway migrates the database when the application starts. **Returning to an older image does not undo a migration.**

| Migration in the newer version | Older image on the migrated database | What to do |
|---|---|---|
| None | Works | Roll back the image only |
| Only adds things the older code does not use (new nullable column, new table, new rows) | Works; the data stays | Roll back the image only, after checking the migration |
| Renames, removes or changes a column or constraint the older code uses | Can fail or write wrong data | Restore the backup taken before the upgrade, or fix forward with a new migration |

The older application starts even though the database has a newer migration: Flyway ignores applied migrations that
are newer than the ones it knows. A successful start therefore does not prove compatibility. Run the smoke test.

Restoring a backup removes every change made after the backup, including new tickets.

## Procedure

Run the commands in the repository directory with the `.env` of the environment. `IMAGE` is a release image, for
example `ghcr.io/university-help-desk/it-helpdesk-system:v1.0.0`.

1. **Before every upgrade**, write down the running image and back up the database:

   ```
   docker compose exec -T db pg_dump -U helpdesk -d helpdesk --clean --if-exists > backup.sql
   ```

2. **If the deployment fails** (a health check does not become healthy, or the smoke test fails), keep the log:
   `docker compose logs app > failed-app.log`.
3. Compare `src/main/resources/db/migration/` of the two versions and choose a row of the table above.
4. **Roll back the image:**

   ```
   APP_IMAGE=<previous IMAGE> docker compose up -d --no-build --wait app
   ```

5. **Only if the database must go back too:** stop the application, restore the backup into an empty schema, then start
   the previous image (step 4).

   ```
   docker compose stop app
   docker compose exec -T db psql -U helpdesk -d helpdesk -c "drop schema public cascade; create schema public"
   docker compose exec -T db psql -v ON_ERROR_STOP=1 -U helpdesk -d helpdesk < backup.sql
   ```

6. Run `scripts/smoke-test.sh <base-url>`. It must end with "Smoke test passed".
7. Record what happened in an issue and release the fix as a new version.

## Rehearsal of 30 December 2026

Run on a developer machine (macOS, Colima) with a separate Compose project and an empty database. No release existed
yet, so the two versions are images built locally from commits of `main`:

- N−1: `8aa12e9`, the last state before the login accounts moved into the database (migrations V1–V4)
- N: `603b12e` (V1–V5; V5 adds the column `users.password_hash` and the demo accounts)
- Failed deployment: N with a start command that exits at once

| Step (UTC) | Action | Result | Schema | Tickets |
|---|---|---|---|---|
| 16:33:33 | Deploy N−1 | Healthy, smoke test passed | V4 | 1 |
| before the upgrade | `pg_dump` | 309 lines | | |
| 16:33:45 | Upgrade to N | Healthy, smoke test passed | V5 | 2 |
| 16:33:52 | Deploy the broken image | `container ... is unhealthy`, `up` exit code 1 | V5 | |
| 16:33:53 | Recover: deploy N again | Healthy, smoke test passed | V5 | 3 |
| 16:34:00 | Roll back the image to N−1 | Healthy, smoke test passed | V5 | 4 |
| after 16:34:06 | Restore the backup, start N−1 | Healthy, smoke test passed | V4 | 2 |

The ticket counts include the ticket that each smoke test creates. After the restore, the three tickets created after
the backup were gone and the smoke test added one.

**Limits of the rehearsal:** the images were not release images from GHCR, and only the smoke test paths were checked
on the older version (health, sign-in, create a ticket).
