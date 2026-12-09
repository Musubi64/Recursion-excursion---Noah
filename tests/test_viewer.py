"""Checks for the two-map page and the supplied connection reader."""
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


def java_tool(name):
    if os.environ.get('JAVA_HOME'):
        candidate = Path(os.environ['JAVA_HOME']) / 'bin' / name
        if candidate.is_file():
            return str(candidate)
    candidate = Path('/opt/homebrew/opt/openjdk/bin') / name
    return str(candidate) if candidate.is_file() else shutil.which(name) or name


class MapPageTests(unittest.TestCase):
    def test_reference_maps_match_the_connection_files(self):
        page = (ROOT / 'viewer/graph.html').read_text()
        maps = json.loads(re.search(r'<script id="maps" type="application/json">(.*?)</script>', page, re.S).group(1))
        self.assertEqual([item['id'] for item in maps], ['switzerland', 'practice'])
        for item in maps:
            source = (ROOT / 'maps' / (item['id'] + '.txt')).read_text()
            self.assertEqual(item['source'], source)
            expected = [line.split()[::2] for line in source.splitlines() if line.strip()]
            self.assertEqual(item['edges'], expected)
            names = {name for edge in expected for name in edge}
            geo = item['geography']
            self.assertEqual({r['id'] for r in geo['regions']}, names)
            self.assertEqual({p['id'] for p in geo['shapes']}, names)
            self.assertTrue(all('color' not in p and 'fill' not in p for p in geo['shapes']))

    def test_practice_visual_has_the_same_eight_borders_as_its_file(self):
        page = (ROOT / 'viewer/graph.html').read_text()
        maps = json.loads(re.search(r'<script id="maps" type="application/json">(.*?)</script>', page, re.S).group(1))
        practice = next(item for item in maps if item['id'] == 'practice')
        self.assertEqual({region['id'] for region in practice['geography']['regions']}, set('ABCDE'))
        segments = {}
        for shape in practice['geography']['shapes']:
            coordinates = [int(value) for value in re.findall(r'-?\d+', shape['d'])]
            points = list(zip(coordinates[::2], coordinates[1::2]))
            segments[shape['id']] = {tuple(sorted((points[i], points[(i+1) % len(points)]))) for i in range(len(points))}
        borders = {tuple(sorted((a,b))) for a in segments for b in segments if a < b and segments[a] & segments[b]}
        self.assertEqual(borders, {tuple(sorted(edge)) for edge in practice['edges']})
        self.assertEqual(len(borders), 8)

    def test_no_comments_in_connection_files(self):
        for path in (ROOT / 'maps').glob('*.txt'):
            for line in path.read_text().splitlines():
                if line.strip():
                    self.assertRegex(line, r'^\s*[A-Za-z0-9_-]+\s+<->\s+[A-Za-z0-9_-]+\s*$')

    def test_reader_rejects_comments_and_preserves_connection_tokens(self):
        with tempfile.TemporaryDirectory(prefix='map-reader-test-') as folder:
            tmp = Path(folder)
            (tmp / 'ReaderCheck.java').write_text('''
public class ReaderCheck {
    public static void main(String[] args) throws Exception {
        MAP map = new MAP(args[0]);
        while (map.hasNext()) System.out.println(map.next());
    }
}
''')
            subprocess.run([java_tool('javac'), '--release', '17', '-d', str(tmp),
                            str(ROOT / 'src/Node.java'), str(ROOT / 'src/MAP.java'),
                            str(tmp / 'ReaderCheck.java')], check=True, capture_output=True)
            file = tmp / 'input.txt'
            for source, valid in [('  North-1\t<->   South_2  \n', True),
                                  ('# comment\nA <-> B\n', False), ('A <-> B # comment\n', False)]:
                file.write_text(source)
                result = subprocess.run([java_tool('java'), '-cp', str(tmp), 'ReaderCheck', str(file)],
                                        capture_output=True, text=True, timeout=5)
                self.assertEqual(result.returncode == 0, valid)
                if valid:
                    self.assertEqual(result.stdout.strip(), source.strip())


if __name__ == '__main__':
    unittest.main()
