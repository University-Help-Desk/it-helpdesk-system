# Repository Settings Evidence

Evidence for BL-62 (#65, CC-25, CC-26): repository access, merge settings and the branch-protection
limitation. All values below were read from the GitHub API with read-only `gh api` GET calls
(no setting was changed while collecting them).

- Captured: **2026-12-22 12:01 UTC**, before the repository became public on 31 Dec 2026 (DEC-016). `private: true` and the
  HTTP 403 answers below show the state of that day.
- Repository: `University-Help-Desk/it-helpdesk-system`
- Captured by: Cem Ayyıldız (repository admin), authenticated `gh` session with `admin:org`/`repo` scope

## How to re-run

```bash
R=University-Help-Desk/it-helpdesk-system
# Section 1
gh api repos/$R --jq '{full_name,private,visibility,allow_merge_commit,allow_squash_merge,allow_rebase_merge,delete_branch_on_merge,default_branch}'
# Section 2
gh api repos/$R/collaborators --jq '.[]|{login,role_name,permissions}'
gh api "repos/$R/collaborators?affiliation=direct" --jq '.[].login'
gh api repos/$R/teams --jq '.[]|{slug,permission}'
gh api orgs/University-Help-Desk/teams/developers/repos --jq '.[]|{name,role_name}'
gh api orgs/University-Help-Desk/teams/developers/members --jq '.[].login'
gh api orgs/University-Help-Desk --jq '{plan:.plan.name,default_repository_permission}'
gh api orgs/University-Help-Desk/memberships/CemAyyildiz --jq '{role,state}'
# Section 3
gh api repos/$R/branches/main/protection
gh api repos/$R/rulesets
gh api repos/$R/branches/main --jq '{protected}'
```

## 1. Repository and merge settings

```text
$ gh api repos/$R --jq '{...}'
{"allow_merge_commit":true,"allow_rebase_merge":false,"allow_squash_merge":false,
 "default_branch":"main","delete_branch_on_merge":true,
 "full_name":"University-Help-Desk/it-helpdesk-system","private":true,"visibility":"private"}
```

## 2. Access of the four members

```text
$ gh api repos/$R/collaborators --jq '.[]|{login,role_name,permissions}'
{"login":"AhmetMAkarsu","role_name":"write","permissions":{"admin":false,"maintain":false,"pull":true,"push":true,"triage":true}}
{"login":"ridvanKarsli","role_name":"write","permissions":{"admin":false,"maintain":false,"pull":true,"push":true,"triage":true}}
{"login":"CemAyyildiz","role_name":"admin","permissions":{"admin":true,"maintain":true,"pull":true,"push":true,"triage":true}}
{"login":"GunduzogluTurhan","role_name":"write","permissions":{"admin":false,"maintain":false,"pull":true,"push":true,"triage":true}}

$ gh api "repos/$R/collaborators?affiliation=direct" --jq '.[].login'
(no output: nobody has a direct grant on the repository)

$ gh api repos/$R/teams --jq '.[]|{slug,permission}'
{"permission":"push","slug":"developers"}

$ gh api orgs/University-Help-Desk/teams/developers/repos --jq '.[]|{name,role_name}'
{"name":"it-helpdesk-system","role_name":"write"}

$ gh api orgs/University-Help-Desk/teams/developers/members --jq '.[].login'
AhmetMAkarsu
ridvanKarsli
CemAyyildiz
GunduzogluTurhan

$ gh api orgs/University-Help-Desk --jq '{plan:.plan.name,default_repository_permission}'
{"default_repository_permission":"read","plan":"free"}

$ gh api orgs/University-Help-Desk/memberships/CemAyyildiz --jq '{role,state}'   # captured 2026-12-23 12:01 UTC
{"role":"admin","state":"active"}
```

Where the roles come from: the three `write` roles come from the team `developers` (write on this
repository). Cem Ayyıldız is an **organization owner** (organization role `admin`); organization owners
have `admin` on every repository of the organization, which is the source of the `admin` role above. He
is also a member of `developers`, but that team only grants `write`.

Note: `gh api orgs/.../teams` lists the team's own base `permission` as `pull`. That field is the
team's legacy default; the effective role for this repository is `write` (`role_name` above).

## 3. Branch protection and rulesets on `main`

```text
$ gh api repos/$R/branches/main/protection
{"message":"Upgrade to GitHub Pro or make this repository public to enable this feature.",
 "documentation_url":"https://docs.github.com/rest/branches/branch-protection#get-branch-protection","status":"403"}
gh: Upgrade to GitHub Pro or make this repository public to enable this feature. (HTTP 403)

$ gh api repos/$R/rulesets
{"message":"Upgrade to GitHub Pro or make this repository public to enable this feature.",
 "documentation_url":"https://docs.github.com/rest/repos/rules#get-all-repository-rulesets","status":"403"}
gh: Upgrade to GitHub Pro or make this repository public to enable this feature. (HTTP 403)

$ gh api repos/$R/branches/main --jq '{protected}'
{"protected":false}
```

## Result per acceptance criterion

| Criterion (#65) | Result | Evidence |
|---|---|---|
| All 4 members can push branches (write) | **Met.** Three members have `write`, the admin has `admin`; all four show `push: true`. The `write` roles come from team `developers`; the `admin` role comes from organization ownership (section 2). | Section 2 |
| Merge-commit-only | **Met.** `allow_merge_commit: true`, `allow_squash_merge: false`, `allow_rebase_merge: false`. | Section 1 |
| Delete-branch-on-merge | **Met.** `delete_branch_on_merge: true`. | Section 1 |
| "No technical branch protection" limitation and substitute policy recorded as a DEC | **Met by existing records, no new DEC added.** DEC-003 records the limitation (protection/rulesets unavailable for private repos on Free) and the decision to enforce review and CI as team policy; the policy text is in `CONTRIBUTING.md` section 6 (reviewer is not the author, rotation, emergency exception with retro-review within 24 h) and the PR template checklist; the residual risk is RISK-02. Section 3 confirms the limitation is real (HTTP 403, `protected: false`). | Section 3, [decision log](decision-log.md) |

## Consistency with the documents

| Document | Claim | Real value |
|---|---|---|
| DEC-002 | Access via org team `developers`, write on the repo; org default is read | Matches (team role `write`, org default `read`) |
| DEC-003 | Repository private; no branch protection/rulesets on Free plan | Matches (`private: true`, org plan `free`, 403 on both endpoints) |
| DEC-004 | Merge commits only; delete head branches after merge | Matches |
| `CONTRIBUTING.md` section 6 and line 60 | Branch protection unavailable; merge commit only | Matches |

No contradiction was found. Open point: DEC-003 has status "Accepted – to be confirmed by all
members"; that confirmation by all four members is not visible in the API and is not evidenced here.
Closed on 2026-12-27: all four members confirmed DEC-003 in comments on #62.

## Known limitation

There is no technical enforcement on `main`: nothing blocks a direct push to `main`, a merge without
approval or a merge with red CI (`protected: false`). The substitute is the team policy in DEC-003 and
`CONTRIBUTING.md` section 6, checked by the reviewer with the PR template and by the weekly check in
RISK-02. The evidence is a point-in-time snapshot; re-run the commands above to refresh it.
