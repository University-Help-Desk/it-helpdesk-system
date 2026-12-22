import os
import sys
import unittest

sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))
import release_notes as rn  # noqa: E402

RAW = (
    "aaa1111\x1fMerge pull request #12 from University-Help-Desk/feat/9-x\x1fCloses #9\n\nRefs #4\x1e\n"
    "bbb2222\x1fSR-05 (#27): reject invalid transition (#30)\x1ffixes #27 and resolves #28\x1e\n"
    "ccc3333\x1fdocs: tidy\x1f\x1e"
)


class ParseTest(unittest.TestCase):
    def test_refs_split_closes_and_refs(self):
        self.assertEqual(rn.parse_refs("Closes #9\nRefs #4, refs #9"), ([9], [4]))

    def test_refs_multiple_keywords_case_insensitive(self):
        self.assertEqual(rn.parse_refs("fixes #27 and Resolves #28"), ([27, 28], []))

    def test_refs_none(self):
        self.assertEqual(rn.parse_refs("nothing here #5"), ([], []))

    def test_pr_number_merge_and_suffix(self):
        self.assertEqual(rn.parse_pr_number("Merge pull request #12 from a/b"), 12)
        self.assertEqual(rn.parse_pr_number("fix: thing (#30)"), 30)
        self.assertIsNone(rn.parse_pr_number("docs: tidy"))

    def test_parse_log_and_summarize(self):
        commits = rn.parse_log(RAW)
        self.assertEqual([c["sha"] for c in commits], ["aaa1111", "bbb2222", "ccc3333"])
        prs, closed, referenced = rn.summarize(commits)
        self.assertEqual(prs, [12, 30])
        self.assertEqual(closed, [9, 27, 28])
        self.assertEqual(referenced, [4])


class RenderTest(unittest.TestCase):
    def setUp(self):
        self.commits = rn.parse_log(RAW)

    def test_render_sections_and_titles(self):
        md = rn.render("v0.1.0", None, "f" * 40, self.commits,
                       titles={("pr", 12): "Add x", ("issue", 9): "Do x"}, ci_url="https://example.test/run/1")
        for heading in ("# Release v0.1.0", "## Closed issues", "## Referenced issues (not closed)",
                        "## Merged pull requests", "## Commits", "## Known limitations"):
            self.assertIn(heading, md)
        self.assertIn("- #9: Do x", md)
        self.assertIn("- #12: Add x", md)
        self.assertIn("- #30\n", md)
        self.assertIn("none (first release)", md)
        self.assertIn("https://example.test/run/1", md)
        self.assertIn("`" + "f" * 40 + "`", md)

    def test_render_without_gh_marks_todo_and_missing_ci(self):
        md = rn.render("v0.2.0", "v0.1.0", "a" * 40, [])
        self.assertIn("_not found; add the run link by hand_", md)
        self.assertIn("TODO", md)
        self.assertIn("_No commits in range._", md)
        self.assertIn("`v0.1.0`", md)

    def test_render_uses_given_limitations(self):
        md = rn.render("v0.2.0", None, "a" * 40, [], limitations="- Only synthetic data.\n")
        self.assertIn("- Only synthetic data.", md)
        self.assertNotIn("TODO", md)


if __name__ == "__main__":
    unittest.main()
