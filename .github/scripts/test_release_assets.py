from pathlib import Path
import tempfile
import unittest

from release_assets import validate_tag, verify_assets
from test_verify_artifacts import ArtifactVerificationTest
from verify_artifacts import TARGETS, verify_target


class ReleaseAssetsTest(unittest.TestCase):
    def setUp(self):
        fixture = ArtifactVerificationTest()
        fixture.setUp()
        self.addCleanup(fixture.doCleanups)
        self.root = fixture.root
        for target in TARGETS:
            fixture.fixture(target)
            verify_target(self.root, target, '1.0.2')

    def test_accepts_exactly_six_validated_assets(self):
        result = verify_assets(self.root, self.root / 'output', 'v1.0.2')
        self.assertEqual(6, len(result))

    def test_rejects_wrong_tag_and_output_injection(self):
        for tag in ('1.0.2', 'v9.0.0', 'v1.0.2\nother=value', '../v1.0.2'):
            with self.subTest(tag=tag), self.assertRaises(ValueError):
                validate_tag(self.root, tag)

    def test_rejects_missing_target(self):
        (self.root / 'output/HToolKits-forge-1.12.2-1.0.2.jar').unlink()
        with self.assertRaisesRegex(ValueError, 'exactly'):
            verify_assets(self.root, self.root / 'output', 'v1.0.2')

    def test_rejects_extra_assets(self):
        (self.root / 'output/MEMORY.md').write_text('private', encoding='utf-8')
        with self.assertRaisesRegex(ValueError, 'exactly'):
            verify_assets(self.root, self.root / 'output', 'v1.0.2')

    def test_rejects_modified_download(self):
        (self.root / 'output/HToolKits-forge-1.12.2-1.0.2.jar').write_bytes(b'tampered')
        with self.assertRaisesRegex(ValueError, 'SHA-256 mismatch'):
            verify_assets(self.root, self.root / 'output', 'v1.0.2')


if __name__ == '__main__':
    unittest.main()
