"""Host-only guard for native resource parity and positional format arguments."""
from pathlib import Path
import re
import unittest
import xml.etree.ElementTree as ET

MAIN = Path(__file__).resolve().parents[2] / "kotlin-prototype/app/src/main"
FORMAT = re.compile(r"%(?:\d+\$)?[sdf]")


class LocalizationResourcesTest(unittest.TestCase):
    def test_base_and_indonesian_resources_match(self):
        def read(folder):
            root = ET.parse(MAIN / "res" / folder / "strings.xml").getroot()
            result = {(node.tag, node.attrib["name"]): node for node in root}
            self.assertEqual(len(root), len(result), "duplicate resource")
            return result

        english, indonesian = read("values"), read("values-id")
        self.assertEqual(english.keys(), indonesian.keys())
        for key, base in english.items():
            translated = indonesian[key]
            self.assertEqual(sorted(FORMAT.findall("".join(base.itertext()))),
                             sorted(FORMAT.findall("".join(translated.itertext()))), key)
            if base.tag == "plurals":
                self.assertEqual([item.attrib["quantity"] for item in base],
                                 [item.attrib["quantity"] for item in translated], key)

        for source in MAIN.rglob("*.kt"):
            for kind, name in re.findall(r"(?<!android\.)R\.(string|plurals)\.(\w+)", source.read_text()):
                self.assertIn((kind, name), english, f"{source.name}: {name}")
