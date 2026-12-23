"""Generate Markdown release notes for a tag range (read-only; see docs/operations/release-process.md).

Usage: python3 .github/scripts/release_notes.py --version v0.1.0 [--previous v0.0.1] [--target HEAD]
                                               [--limitations docs/operations/known-limitations.md] [--no-gh]

Uses `git log` and, when available, the read-only `gh pr view`, `gh issue view` and `gh run list`.
Closed issues come from the closing references of the merged PRs (`gh pr view --json closingIssuesReferences`),
because our merge commits contain only the PR title. It never calls a write API. Standard library only.
"""
import argparse
import json
import re
import shutil
import subprocess
import sys

SEP, FIELD = "\x1e", "\x1f"
CLOSES_RE = re.compile(r"\b(?:close[sd]?|fix(?:e[sd])?|resolve[sd]?)\s+#(\d+)", re.I)
REFS_RE = re.compile(r"\b(?:refs?|references?)\s+#(\d+)", re.I)
MERGE_RE = re.compile(r"^Merge pull request #(\d+) from ")
PR_SUFFIX_RE = re.compile(r"\(#(\d+)\)\s*$")
NO_GH_CLOSED = "_Closing issues of the PRs were not read (no gh); add them by hand._"
TODO_LIMITATIONS = (
    "<!-- TODO: a human lists the known limitations of this release here "
    "(or points to docs/operations/known-limitations.md). Do not leave this block in a published release. -->"
)


def parse_refs(text):
    """Return (closes, refs) as sorted lists of issue numbers found in a commit message."""
    closes = {int(n) for n in CLOSES_RE.findall(text)}
    refs = {int(n) for n in REFS_RE.findall(text)} - closes
    return sorted(closes), sorted(refs)


def parse_pr_number(subject):
    """PR number from a merge-commit subject, or from a trailing `(#N)`; else None."""
    m = MERGE_RE.match(subject) or PR_SUFFIX_RE.search(subject)
    return int(m.group(1)) if m else None


def parse_log(raw):
    """Parse `git log --format=%H<US>%s<US>%b<RS>` output into commit dicts."""
    commits = []
    for chunk in raw.split(SEP):
        chunk = chunk.strip("\n")
        if not chunk.strip():
            continue
        sha, subject, body = (chunk.split(FIELD, 2) + ["", ""])[:3]
        closes, refs = parse_refs(subject + "\n" + body)
        commits.append({"sha": sha.strip(), "subject": subject.strip(),
                        "pr": parse_pr_number(subject.strip()), "closes": closes, "refs": refs})
    return commits


def summarize(commits, pr_closes=None):
    """Aggregate PR numbers, closed issues and referenced-only issues across commits.

    pr_closes maps a PR number to the issues it closes (from GitHub); they are added to the closed issues.
    """
    prs = sorted({c["pr"] for c in commits if c["pr"]})
    closed = {n for c in commits for n in c["closes"]}
    closed |= {n for pr in prs for n in (pr_closes or {}).get(pr, [])}
    closed = sorted(closed)
    referenced = sorted({n for c in commits for n in c["refs"]} - set(closed))
    return prs, closed, referenced


def run(cmd):
    return subprocess.run(cmd, capture_output=True, text=True, check=True).stdout


def git_log(previous, target):
    rng = f"{previous}..{target}" if previous else target
    return parse_log(run(["git", "log", "--first-parent", f"--format=%H{FIELD}%s{FIELD}%b{SEP}", rng]))


def gh_json(args):
    """Read-only gh call; returns parsed JSON or None when gh is missing, fails or is not parseable."""
    if not shutil.which("gh"):
        return None
    try:
        return json.loads(run(["gh"] + args))
    except (subprocess.CalledProcessError, json.JSONDecodeError, OSError):
        return None


def title_of(kind, number, use_gh):
    if not use_gh:
        return None
    data = gh_json([kind, "view", str(number), "--json", "title"])
    return data.get("title") if data else None


def closing_numbers(data):
    """Issue numbers from `gh pr view --json closingIssuesReferences` output (sorted; [] when missing)."""
    if not data:
        return []
    return sorted({int(i["number"]) for i in data.get("closingIssuesReferences") or [] if "number" in i})


def closing_issues(prs, use_gh):
    """Map each PR to the issues it closes, or None when gh is not used."""
    if not use_gh:
        return None
    return {pr: closing_numbers(gh_json(["pr", "view", str(pr), "--json", "closingIssuesReferences"]))
            for pr in prs}


def successful_run_url(runs):
    """URL of the first run whose conclusion is success; a failed or unfinished run is never linked."""
    for r in runs or []:
        if r.get("conclusion") == "success":
            return r.get("url")
    return None


def ci_run_url(sha, use_gh):
    if not use_gh:
        return None
    return successful_run_url(
        gh_json(["run", "list", "--commit", sha, "--json", "url,conclusion,workflowName", "--limit", "20"]))


def item(kind, number, titles):
    title = titles.get((kind, number))
    return f"- #{number}" + (f": {title}" if title else "")


def render(version, previous, target_sha, commits, titles=None, ci_url=None, limitations=None, pr_closes=None):
    titles = titles or {}
    prs, closed, referenced = summarize(commits, pr_closes)
    out = [f"# Release {version}", "",
           f"- Tag: `{version}`",
           f"- Source revision (exact SHA): `{target_sha}`",
           f"- Previous release: {'`' + previous + '`' if previous else 'none (first release)'}",
           f"- CI run of the tagged commit: {ci_url if ci_url else '_no successful run found; add the run link by hand_'}",
           "- Evidence index: [docs/evidence-index.md](docs/evidence-index.md)", ""]
    out += ["## Closed issues", ""]
    out += [item("issue", n, titles) for n in closed] or ["_None._"]
    if pr_closes is None and prs:
        out += ["", NO_GH_CLOSED]
    out += ["", "## Referenced issues (not closed)", ""]
    out += [item("issue", n, titles) for n in referenced] or ["_None._"]
    out += ["", "## Merged pull requests", ""]
    out += [item("pr", n, titles) for n in prs] or ["_None._"]
    out += ["", "## Commits", ""]
    out += [f"- `{c['sha'][:7]}` {c['subject']}" for c in commits] or ["_No commits in range._"]
    out += ["", "## Known limitations", "", limitations.strip() if limitations else TODO_LIMITATIONS, ""]
    return "\n".join(out)


def main(argv=None):
    p = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    p.add_argument("--version", required=True, help="tag being released, e.g. v0.1.0")
    p.add_argument("--previous", help="previous tag; omit for the first release")
    p.add_argument("--target", default="HEAD", help="ref to release (default HEAD)")
    p.add_argument("--limitations", help="Markdown file whose content becomes the Known limitations section")
    p.add_argument("--no-gh", action="store_true", help="do not call the gh CLI (no titles, no CI run link)")
    a = p.parse_args(argv)

    sha = run(["git", "rev-parse", a.target]).strip()
    commits = git_log(a.previous, a.target)
    use_gh = not a.no_gh and shutil.which("gh") is not None
    pr_closes = closing_issues(summarize(commits)[0], use_gh)
    prs, closed, referenced = summarize(commits, pr_closes)
    titles = {}
    for kind, nums in (("pr", prs), ("issue", closed + referenced)):
        for n in nums:
            t = title_of(kind, n, use_gh)
            if t:
                titles[(kind, n)] = t
    limitations = None
    if a.limitations:
        with open(a.limitations, encoding="utf-8") as f:
            limitations = f.read()
    print(render(a.version, a.previous, sha, commits, titles, ci_run_url(sha, use_gh), limitations, pr_closes))
    return 0


if __name__ == "__main__":
    sys.exit(main())
