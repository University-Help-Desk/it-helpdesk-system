import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import release_check  # noqa: E402

MESSAGE = "Release v0.1.0\n\nApproved-by: ridvanKarsli\n"


class CheckTagTest(unittest.TestCase):
    def problems(self, name="v0.1.0", kind="tag", message=MESSAGE, actor="CemAyyildiz"):
        return release_check.check_tag(name, kind, message, actor)

    def test_accepts_annotated_tag_approved_by_another_member(self):
        self.assertEqual(self.problems(), [])

    def test_accepts_release_candidate(self):
        self.assertEqual(self.problems(name="v0.3.0-rc.1"), [])

    def test_rejects_other_tag_names(self):
        for name in ("v1", "1.0.0", "v1.0", "v01.0.0", "v1.0.0-beta", "vX.Y.Z"):
            self.assertEqual(len(self.problems(name=name)), 1, name)

    def test_rejects_lightweight_tag(self):
        self.assertIn("annotated", self.problems(kind="commit")[0])

    def test_rejects_missing_approval(self):
        self.assertIn("Approved-by", self.problems(message="Release v0.1.0\n")[0])

    def test_rejects_approval_by_the_person_who_pushed(self):
        problems = self.problems(message="Approved-by: @cemayyildiz\n")
        self.assertIn("never the approver", problems[0])


class PreviousReleaseTest(unittest.TestCase):
    def test_takes_the_highest_release_below_the_new_one(self):
        tags = ["v0.2.0", "v0.10.0", "v0.9.1", "v1.0.0", "v0.11.0-rc.1", "tdd/TDD-01-red"]
        self.assertEqual(release_check.previous_release("v1.0.0", tags), "v0.10.0")

    def test_first_release_has_none(self):
        self.assertIsNone(release_check.previous_release("v0.1.0", ["v0.1.0", "v0.1.0-rc.1"]))


if __name__ == "__main__":
    unittest.main()
