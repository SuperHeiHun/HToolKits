import hashlib
import json
from pathlib import Path
import struct
import tempfile
import unittest
from zipfile import ZipFile

from verify_artifacts import TARGETS, read_version, verify_target


class ArtifactVerificationTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        for target in TARGETS:
            directory = self.root / 'targets' / target
            directory.mkdir(parents=True)
            (directory / 'gradle.properties').write_text('mod_version=1.0.2\n', encoding='utf-8')
        (self.root / 'licenses').mkdir()
        self.notices = {'LICENSE': b'MIT', 'THIRD_PARTY_NOTICES.md': b'Provenance',
                        'licenses/README.md': b'Index', 'licenses/upstream.txt': b'Original license'}
        for name, contents in self.notices.items():
            (self.root / name).write_bytes(contents)

    def fixture(self, target='forge-1.20.1', extra=None, version='1.0.2', major=None,
                tests=3, failures=0, errors=0, skipped=0):
        maximum, metadata = TARGETS[target]
        entries = dict(self.notices)
        entries['META-INF/MANIFEST.MF'] = f'Implementation-Version: {version}\n'.encode()
        if metadata == 'mcmod.info':
            entries[metadata] = json.dumps([{'modid': 'htoolkits', 'version': version}]).encode()
        else:
            entries[metadata] = f'modId="htoolkits"\nversion="{version}"\n'.encode()
        entries['com/heihun/toolkits/Example.class'] = b'\xca\xfe\xba\xbe' + struct.pack('>HH', 0, major or maximum)
        entries.update(extra or {})
        released = self.root / 'output' / f'HToolKits-{target}-1.0.2.jar'
        released.parent.mkdir(exist_ok=True)
        with ZipFile(released, 'w') as jar:
            for name, contents in entries.items():
                jar.writestr(name, contents)
        built = self.root / 'targets' / target / 'build/libs' / released.name
        built.parent.mkdir(parents=True, exist_ok=True)
        built.write_bytes(released.read_bytes())
        report = self.root / 'targets' / target / 'build/test-results/test/TEST-Example.xml'
        report.parent.mkdir(parents=True, exist_ok=True)
        report.write_text(f'<testsuite tests="{tests}" failures="{failures}" errors="{errors}" skipped="{skipped}"/>',
                          encoding='utf-8')
        return released

    def test_accepts_all_three_targets_and_writes_checksums(self):
        self.assertEqual('1.0.2', read_version(self.root))
        for target in TARGETS:
            with self.subTest(target=target):
                released = self.fixture(target)
                result = verify_target(self.root, target, '1.0.2')
                expected = hashlib.sha256(released.read_bytes()).hexdigest()
                self.assertEqual(expected, result['sha256'])
                self.assertEqual(f'{expected}  {released.name}\n',
                                 released.with_suffix('.jar.sha256').read_text(encoding='ascii'))

    def test_rejects_mismatched_versions(self):
        file = self.root / 'targets/forge-1.12.2/gradle.properties'
        file.write_text('mod_version=9.0.0\n', encoding='utf-8')
        with self.assertRaisesRegex(ValueError, 'versions differ'):
            read_version(self.root)

    def test_rejects_missing_production_copy(self):
        with self.assertRaisesRegex(ValueError, 'missing'):
            verify_target(self.root, 'forge-1.20.1', '1.0.2')

    def test_rejects_different_release_copy(self):
        released = self.fixture()
        released.write_bytes(b'not the built artifact')
        with self.assertRaisesRegex(ValueError, 'differs'):
            verify_target(self.root, 'forge-1.20.1', '1.0.2')

    def test_rejects_modified_notices(self):
        self.fixture(extra={'licenses/upstream.txt': b'Changed copyright'})
        with self.assertRaisesRegex(ValueError, 'notice mismatch'):
            verify_target(self.root, 'forge-1.20.1', '1.0.2')

    def test_rejects_wrong_manifest_version(self):
        self.fixture(version='2.0.0')
        with self.assertRaisesRegex(ValueError, 'manifest version'):
            verify_target(self.root, 'forge-1.20.1', '1.0.2')

    def test_rejects_wrong_mod_metadata(self):
        self.fixture(extra={'META-INF/mods.toml': b'version="2.0.0"'})
        with self.assertRaisesRegex(ValueError, 'metadata version'):
            verify_target(self.root, 'forge-1.20.1', '1.0.2')

    def test_rejects_newer_java_bytecode(self):
        self.fixture(major=65)
        with self.assertRaisesRegex(ValueError, 'Java major'):
            verify_target(self.root, 'forge-1.20.1', '1.0.2')

    def test_rejects_private_files_and_nonproduction_code(self):
        for name in ('MEMORY.md', 'publish.ps1', 'inject/README.md',
                     'com/heihun/toolkits/inject/Agent.class', 'nested.jar',
                     'xaero/Example.class', 'com/heihun/toolkits/ExampleTest.class'):
            with self.subTest(name=name):
                self.fixture(extra={name: b'not for distribution'})
                with self.assertRaises(ValueError):
                    verify_target(self.root, 'forge-1.20.1', '1.0.2')

    def test_rejects_failed_or_entirely_skipped_tests(self):
        for options in ({'failures': 1}, {'errors': 1}, {'skipped': 3}):
            with self.subTest(options=options):
                self.fixture(**options)
                with self.assertRaisesRegex(ValueError, 'JUnit results'):
                    verify_target(self.root, 'forge-1.20.1', '1.0.2')

    def test_rejects_missing_test_reports(self):
        self.fixture()
        for report in self.root.glob('targets/*/build/test-results/test/*.xml'):
            report.unlink()
        with self.assertRaisesRegex(ValueError, 'JUnit reports missing'):
            verify_target(self.root, 'forge-1.20.1', '1.0.2')


if __name__ == '__main__':
    unittest.main()
