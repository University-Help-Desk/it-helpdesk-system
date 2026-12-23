# Release Process

Work item BL-49 (CC-29), issue #50. This document defines how a release is versioned, documented and
recorded. The automated release workflow is a separate item (#47, BL-48) and does not exist yet; until it
does, a release is cut by hand using the steps in section 6. No release has been cut so far.

## 1. What a release is

A release is an annotated Git tag `vMAJOR.MINOR.PATCH` on a commit of `main` whose CI run is green, together
with release notes (section 3) and the deployable build of that exact commit. A tag is never moved or reused;
a bad release is superseded by a new patch version.

## 2. Versioning

[Semantic Versioning](https://semver.org/) with a leading `v`: `vMAJOR.MINOR.PATCH`.

- PATCH: bug fixes and documentation corrections that change no behavior contract.
- MINOR: new behavior that is backwards compatible, including new work items from the backlog.
- MAJOR: incompatible change to the user-facing pages and forms (URLs, form fields, roles; the application
  is server-rendered, `DEC-007`) or to data that needs manual migration.
- Pre-1.0 (`v0.y.z`): the pages and data are not stable. MINOR may contain breaking changes (call them out in the notes);
  PATCH stays fix-only. `v1.0.0` is the course submission release, cut after the requirements baseline and all
  Must items are done.
- Pre-release candidates use a suffix such as `v0.3.0-rc.1` and are not recorded in the evidence index.

## 3. Release notes content

Every release has notes following [release-notes-template.md](release-notes-template.md) with:

1. Tag and exact source SHA, and the previous tag.
2. Closed issues (`Closes #n`) and referenced issues (`Refs #n`) in the range since the previous tag.
3. Merged pull requests in the range.
4. The link to the CI run of the tagged commit (it must be green).
5. Known limitations, written by a human. If the project keeps `docs/operations/known-limitations.md`, the
   generator can include it with `--limitations`; otherwise the generator leaves a marked TODO block that
   must be replaced before publishing.
6. A link to the [evidence index](../evidence-index.md) and any migration or rollback notes
   (see [rollback.md](rollback.md)).

## 4. Generating the draft

```
python3 .github/scripts/release_notes.py --version v0.1.0 [--previous v0.0.1] [--target HEAD] \
    [--limitations docs/operations/known-limitations.md] [--no-gh] > release-notes.md
```

The script reads `git log --first-parent` for the range and takes the PR numbers from merge commit subjects
(`Merge pull request #N from ...`) and `(#N)` suffixes. Our merge commits contain only the PR title, and
`Closes #n` stays in the PR description, so when the `gh` CLI is installed and authenticated the closed issues
are read from each merged PR (`gh pr view <n> --json closingIssuesReferences`); `Closes/Refs #n` lines in
commit messages are used as well. With `gh` it also adds titles and the link to a **successful** CI run of
the tagged commit (`gh run list --commit <sha>`); a failed or unfinished run is never linked. Without `gh` or
with `--no-gh` it still works, but the notes say that the closed issues were not read, and titles and the CI
link are left for the human to add. It only uses read commands and never writes to GitHub. Tests:
`python3 -m unittest discover -s .github/scripts/tests` from the repository root; CI runs them in the
"Build and test" job.

The release workflow (#47) will call this script to produce the notes for the GitHub Release.

## 5. Approval

The release author is never the approver. At least one other team member reviews the notes and the
checklist in section 6, and the release is cut only after that person confirms in the release issue or PR.
Cutting a release is an outward-facing action and is done by a human, not by automation without a manual
approval step.

## 6. Manual steps to cut a release

1. Confirm `main` is green and the commit to release is the tip of `main`; note its full SHA. The version in
   `pom.xml` stays `0.0.1-SNAPSHOT` and is not changed for a release: the Git tag is the release version. The release image
   is labelled with the tag instead (`VERSION` build argument of the `Dockerfile` from #46; automated in #47).
2. Run the generator for the range since the previous tag and complete the notes (limitations, summary,
   closed-issue check). Save them for the release body.
3. Get the approval from section 5.
4. Create the annotated tag on that SHA and push it: `git tag -a vX.Y.Z <sha> -m "Release vX.Y.Z"`, then
   `git push origin vX.Y.Z`.
5. Create the GitHub Release for the tag with the approved notes (until #47 automates this).
6. Record the CI run link of the tagged commit in the notes if it was not found automatically.
7. If this is the final release for assessment, fill the "Final release tag" and "Source revision (SHA)" rows
   of [evidence-index.md](../evidence-index.md) with the tag and the exact full SHA, in a PR reviewed by
   another member. Never record a SHA that was not verified with `git rev-parse vX.Y.Z^{commit}`.
8. Close the release issue.

## 7. Status against issue #50

| Acceptance criterion | Status |
|---|---|
| Release notes list closed issues, PRs, CI run and known limitations | Process, template and generator delivered; applies to each real release |
| Final release tag and exact SHA recorded in the evidence index | Open: the "Final release tag" and "Source revision (SHA)" rows of the evidence index are filled when the final release is cut (step 7) |
