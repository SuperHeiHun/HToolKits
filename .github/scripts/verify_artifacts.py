"""Verify installable Mod JARs and JUnit reports without starting Minecraft."""

import argparse
import hashlib
import json
from pathlib import Path
import re
import struct
import sys
import xml.etree.ElementTree as ET
from zipfile import ZipFile


ROOT = Path(__file__).resolve().parents[2]
TARGETS = {
    'forge-1.12.2': (52, 'mcmod.info'),
    'forge-1.20.1': (61, 'META-INF/mods.toml'),
    'neoforge-1.21.1': (65, 'META-INF/neoforge.mods.toml'),
}


def require(condition, message):
    if not condition:
        raise ValueError(message)


def read_version(root):
    versions = []
    for target in TARGETS:
        text = (root / 'targets' / target / 'gradle.properties').read_text(encoding='utf-8')
        matches = re.findall(r'^mod_version\s*=\s*(\S+)\s*$', text, re.MULTILINE)
        require(len(matches) == 1, f'{target}: expected one mod_version')
        versions.extend(matches)
    require(len(set(versions)) == 1, f'Mod versions differ: {versions}')
    version = versions[0]
    require(re.fullmatch(r'[0-9A-Za-z][0-9A-Za-z.+-]*', version), 'Unsafe Mod version')
    return version


def verify_archive(root, target, version, released):
    maximum, metadata = TARGETS[target]
    notices = [root / 'LICENSE', root / 'THIRD_PARTY_NOTICES.md']
    notices.extend(file for file in (root / 'licenses').rglob('*') if file.is_file())
    with ZipFile(released) as jar:
        names = jar.namelist()
        require(len(names) == len(set(names)), f'{target}: duplicate ZIP entries')
        require(jar.testzip() is None, f'{target}: corrupt ZIP entry')
        for file in notices:
            name = file.relative_to(root).as_posix()
            require(jar.read(name) == file.read_bytes(), f'{target}: notice mismatch: {name}')
        manifest = jar.read('META-INF/MANIFEST.MF').decode('utf-8').splitlines()
        require(f'Implementation-Version: {version}' in manifest, f'{target}: manifest version mismatch')
        if metadata == 'mcmod.info':
            mods = json.loads(jar.read(metadata))
            require(any(mod.get('modid') == 'htoolkits' and mod.get('version') == version
                        for mod in mods), f'{target}: Mod metadata version mismatch')
        else:
            text = jar.read(metadata).decode('utf-8')
            require(re.search(r'^version\s*=\s*"' + re.escape(version) + r'"\s*$', text, re.MULTILINE),
                    f'{target}: Mod metadata version mismatch')
        classes = 0
        for name in names:
            lower = name.lower()
            require('memory.md' not in lower and 'publish.ps1' not in lower
                    and 'inject' not in lower.split('/'), f'{target}: local-only file: {name}')
            require(not lower.endswith('.jar'), f'{target}: unexpected nested JAR: {name}')
            require(not name.startswith(('dev/isxander/', 'xaero/', 'net/irisshaders/',
                                         'net/coderbot/', 'org/objectweb/asm/', 'xyz/jpenilla/')),
                    f'{target}: bundled external implementation: {name}')
            if name.endswith('.class'):
                require(not name.endswith('Test.class') and 'Contracts' not in name
                        and 'NativeAudit' not in name and '/smoke/' not in lower,
                        f'{target}: test/audit class: {name}')
                data = jar.read(name)
                require(len(data) >= 8 and data[:4] == b'\xca\xfe\xba\xbe', f'{target}: invalid class: {name}')
                major = struct.unpack('>H', data[6:8])[0]
                require(major <= maximum, f'{target}: Java major {major} exceeds {maximum}: {name}')
                classes += 1
        require(classes > 0, f'{target}: no compiled classes')
    return classes


def verify_target(root, target, version):
    released = root / 'output' / f'HToolKits-{target}-{version}.jar'
    built = root / 'targets' / target / 'build' / 'libs' / released.name
    require(released.is_file() and built.is_file(), f'{target}: production JAR missing')
    contents = released.read_bytes()
    require(contents == built.read_bytes(), f'{target}: output/ differs from build/libs/')
    classes = verify_archive(root, target, version, released)
    totals = dict.fromkeys(('tests', 'failures', 'errors', 'skipped'), 0)
    reports = list((root / 'targets' / target / 'build/test-results/test').glob('TEST-*.xml'))
    require(reports, f'{target}: JUnit reports missing (run build, not only assemble)')
    for report in reports:
        suite = ET.parse(report).getroot()
        require(suite.tag == 'testsuite', f'{target}: unexpected JUnit report: {report}')
        for key in totals:
            totals[key] += int(suite.get(key, '0'))
    require(totals['tests'] > totals['skipped'] and totals['failures'] == totals['errors'] == 0,
            f'{target}: unsuccessful JUnit results: {totals}')
    sha256 = hashlib.sha256(contents).hexdigest()
    released.with_suffix('.jar.sha256').write_text(f'{sha256}  {released.name}\n', encoding='ascii')
    return {'file': released.name, 'sha256': sha256, 'classes': classes, 'junit': totals}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--target', choices=TARGETS, help='Omit to verify all three targets')
    args = parser.parse_args()
    version = read_version(ROOT)
    for target in ([args.target] if args.target else TARGETS):
        result = verify_target(ROOT, target, version)
        print(json.dumps(result, ensure_ascii=True))


if __name__ == '__main__':
    try:
        main()
    except (ValueError, OSError, KeyError, ET.ParseError) as error:
        print(f'Artifact verification failed: {error}', file=sys.stderr)
        sys.exit(1)
