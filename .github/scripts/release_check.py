"""Gate of the release workflow (#47): checks the pushed tag and names the previous release.

Usage: python3 .github/scripts/release_check.py <tag> <actor>
Prints `previous=<tag or empty>`; exits with 1 and the reasons on stderr if the tag may not be released.
"""
import re
import subprocess
import sys

NUMBER = r"(0|[1-9]\d*)"
RELEASE_RE = re.compile(rf"^v{NUMBER}\.{NUMBER}\.{NUMBER}$")
TAG_RE = re.compile(rf"^v{NUMBER}\.{NUMBER}\.{NUMBER}(-rc\.{NUMBER})?$")
APPROVAL_RE = re.compile(r"^Approved-by:\s*@?([A-Za-z0-9-]+)\s*$", re.M)


def check_tag(name, object_type, message, actor):
    """Return the list of reasons why this tag must not be released (empty when it may)."""
    problems = []
    if not TAG_RE.match(name):
        problems.append(f"'{name}' is not vMAJOR.MINOR.PATCH (optionally -rc.N)")
    if object_type != "tag":
        problems.append("the tag must be annotated: git tag -a")
        return problems
    approvers = APPROVAL_RE.findall(message)
    if not approvers:
        problems.append("the tag message has no 'Approved-by: <GitHub handle>' line")
    elif all(a.lower() == actor.lower() for a in approvers):
        problems.append("the release author is never the approver (release-process.md section 5)")
    return problems


def version(tag):
    return tuple(int(n) for n in RELEASE_RE.match(tag).groups())


def previous_release(name, tags):
    """Highest final release below `name`; release candidates and other tags are ignored."""
    current = tuple(int(n) for n in TAG_RE.match(name).groups()[:3])
    older = [t for t in tags if RELEASE_RE.match(t) and version(t) < current]
    return max(older, key=version, default=None)


def git(*args):
    return subprocess.run(["git", *args], capture_output=True, text=True, check=True).stdout


def main(argv):
    name, actor = argv
    ref = f"refs/tags/{name}"
    kind = git("cat-file", "-t", ref).strip()
    message = git("tag", "-l", "--format=%(contents)", name) if kind == "tag" else ""
    problems = check_tag(name, kind, message, actor)
    if problems:
        for p in problems:
            print(f"Release refused: {p}", file=sys.stderr)
        return 1
    previous = previous_release(name, git("tag", "--merged", f"{ref}^{{commit}}").split())
    print(f"previous={previous or ''}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
