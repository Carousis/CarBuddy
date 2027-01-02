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

        english, indonesian = read("values"), read("values-in")
        self.assertEqual(english.keys(), indonesian.keys())
        for key, base in english.items():
            translated = indonesian[key]
            self.assertEqual(sorted(FORMAT.findall("".join(base.itertext()))),
                             sorted(FORMAT.findall("".join(translated.itertext()))), key)
            if base.tag == "plurals":
                self.assertEqual([item.attrib["quantity"] for item in base],
                                 [item.attrib["quantity"] for item in translated], key)

        # Numeric format arguments must match their Kotlin types (CI #66).
        numeric_arguments = {
            "text_arg_service_record_s_have_unknown_costs_to_cab54": (1,),
            "text_sample_arg_arg_arg_intervals_16d17": (3,),
            "text_backup_arg_nvehicles_arg_nvehicle_photos_a_f7263": (2, 3),
            "text_device_arg_arg_android_arg_api_arg_9cedf": (4,),
            "text_app_display_arg_x_arg_px_arg_x_arg_dp_font_95f25": (1, 2, 3, 4),
            "text_device_ram_total_arg_mib_available_arg_mib_5ed61": (1, 2),
            "text_process_pss_arg_kib_java_heap_used_arg_kib_925e9": (2,),
            "text_process_age_args_cab35": (1,),
            "text_arg_arg_median_samples_arg_fcdf6": (2,),
            "text_frames_arg_observed_arg_over_refresh_budge_e9174": (1, 2, 4),
            "text_arg_records_insert_arg_full_expense_report_0410d": (1, 2, 3, 4),
            "text_arg_reminders_78579": (1,),
            "text_arg_page_s_a4_pdf_61e0e": (1,),
            "text_page_arg_6654d": (1,),
        }
        for key, positions in numeric_arguments.items():
            formats = FORMAT.findall(english[("string", key)].text)
            for position in positions:
                self.assertIn(f"%{position}$d", formats, key)

        for source in MAIN.rglob("*.kt"):
            for kind, name in re.findall(r"(?<!android\.)R\.(string|plurals)\.(\w+)", source.read_text()):
                self.assertIn((kind, name), english, f"{source.name}: {name}")
