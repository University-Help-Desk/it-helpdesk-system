<!-- Title: #<issue> <REQ-ID>: <summary> -->

Closes #

## Requirement / work item
- Requirement IDs:
- Acceptance criteria covered:

## Behavior change
<!-- What does the system do differently? Include error/boundary behavior. -->

## Tests
- [ ] Tests added/updated (unit / integration / acceptance):
- [ ] Full `./mvnw verify` passed for the last commit (local run with Docker, or link to the CI run of the push; not needed for documentation only) → tests, failures:
- TDD evidence (if this PR contains a documented cycle): TDD-xx, tags `tdd/TDD-xx-red|green|refactor`

## Documentation and traceability
- [ ] Docs / diagrams updated (or not needed because: … )
- [ ] Traceability matrix updated (requirement → issue → PR → tests)

## Known limitations / follow-ups

## Reviewer checklist
- [ ] Behavior matches the acceptance criteria and requirement statement
- [ ] Tests assert meaningful outcomes (incl. invalid input, boundaries, authorization)
- [ ] No secrets, real personal data or unrelated changes
- [ ] New log lines contain IDs and error types only: no passwords, tokens, user names or typed text
- [ ] CI is green, and the PR shows the result of the full verify
