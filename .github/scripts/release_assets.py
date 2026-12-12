"""Validate the requested release tag and the six artifacts from this workflow run."""

import argparse
import hashlib
from pathlib import Path
import sys

from verify_artifacts import ROOT, TARGETS, read_version, require, verify_archive


def validate_tag(root, tag):
    version = read_version(root)
    require(tag == f'v{version}', f'Tag must be v{version}; Mod versions are never changed automatically')
    return version


def verify_assets(root, directory, tag):
    version = validate_tag(root, tag)
    expected = {f'HToolKits-{target}-{version}.jar{suffix}'
                for target in TARGETS for suffix in ('', '.sha256')}
    actual = {file.name for file in directory.iterdir()}
    require(actual == expected, f'Release must contain exactly three JARs and three SHA-256 files: {actual}')
    for target in TARGETS:
        jar = directory / f'HToolKits-{target}-{version}.jar'
        require(jar.is_file(), f'Missing release JAR: {jar.name}')
        digest = hashlib.sha256(jar.read_bytes()).hexdigest()
        checksum = jar.with_suffix('.jar.sha256')
        require(checksum.read_text(encoding='ascii').strip() == f'{digest}  {jar.name}',
                f'SHA-256 mismatch: {jar.name}')
        verify_archive(root, target, version, jar)
    return sorted(expected)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--tag', required=True)
    parser.add_argument('--directory', type=Path)
    args = parser.parse_args()
    version = validate_tag(ROOT, args.tag)
    if args.directory:
        for name in verify_assets(ROOT, args.directory, args.tag):
            print(name)
    else:
        # Safe to append to GITHUB_OUTPUT: validated against the repository's version.
        print(f'tag={args.tag}')
        print(f'version={version}')


if __name__ == '__main__':
    try:
        main()
    except (ValueError, OSError, KeyError) as error:
        print(f'Release validation failed: {error}', file=sys.stderr)
        sys.exit(1)
