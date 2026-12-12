import unittest

from prepare_ci import without_proxy_properties


class PrepareCiTest(unittest.TestCase):
    def test_removes_proxy_hosts_ports_and_credentials_but_preserves_build_properties(self):
        text = ('org.gradle.jvmargs=-Xmx2G\nmod_version=1.0.2\n'
                'systemProp.http.proxyHost=127.0.0.1\n'
                'systemProp.http.proxyPort=9090\n'
                'systemProp.https.proxyHost=127.0.0.1\n'
                'systemProp.https.proxyPort=9090\n'
                'systemProp.http.nonProxyHosts=localhost|127.0.0.1\n'
                'systemProp.https.proxyPassword=private\n'
                'systemProp.socks.proxyHost=localhost\n'
                '# systemProp.http.proxyHost=example\n'
                'systemProp.file.encoding=UTF-8\n')
        expected = ('org.gradle.jvmargs=-Xmx2G\nmod_version=1.0.2\n'
                    '# systemProp.http.proxyHost=example\n'
                    'systemProp.file.encoding=UTF-8\n')
        self.assertEqual(expected, without_proxy_properties(text))

    def test_handles_whitespace_crlf_and_is_idempotent(self):
        text = 'mod_version=1.0.2\r\n  systemProp.http.proxyHost : localhost\r\n'
        result = without_proxy_properties(text)
        self.assertEqual('mod_version=1.0.2\r\n', result)
        self.assertEqual(result, without_proxy_properties(result))


if __name__ == '__main__':
    unittest.main()
