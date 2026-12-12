"""Remove workstation-only proxy properties from a disposable CI checkout."""

import argparse
from pathlib import Path
import re

from verify_artifacts import ROOT, TARGETS


PROXY = re.compile(r'^\s*systemProp\.(?:https?|socks)\.(?:proxy\w*|nonProxyHosts)\s*[=:]')


def without_proxy_properties(text):
    return ''.join(line for line in text.splitlines(keepends=True) if not PROXY.match(line))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--target', required=True, choices=TARGETS)
    args = parser.parse_args()
    properties = ROOT / 'targets' / args.target / 'gradle.properties'
    text = properties.read_text(encoding='utf-8')
    properties.write_text(without_proxy_properties(text), encoding='utf-8')
    print(f'{args.target}: removed local proxy properties for this runner only')


if __name__ == '__main__':
    main()
