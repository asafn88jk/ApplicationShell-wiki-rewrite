#!/usr/bin/env python3
"""Tests for validate-contract-packs.py."""
from __future__ import annotations

import subprocess
import sys
import tempfile
import unittest
from pathlib import Path


SCRIPT = Path(__file__).with_name("validate-contract-packs.py").resolve()


class ContractPackValidatorTests(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name) / "ApplicationShell"
        self.contracts = self.root / "SemanticShell" / "04-contracts"
        self.contracts.mkdir(parents=True)

    def tearDown(self) -> None:
        self.tmp.cleanup()

    def run_validator(self) -> subprocess.CompletedProcess[str]:
        return subprocess.run(
            [sys.executable, str(SCRIPT), "--root", str(self.root)],
            cwd=self.tmp.name,
            text=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
        )

    def write_valid_pack(self, name: str = "good-contract") -> Path:
        pack = self.contracts / name
        (pack / "schemas").mkdir(parents=True)
        (pack / "examples").mkdir()
        (pack / "tests").mkdir()
        (pack / "spec.md").write_text(
            "---\n"
            f"id: {name}\n"
            "status: draft\n"
            "kind: contract\n"
            "owner: SemanticShell\n"
            "contractKind: schema\n"
            "implementationDeps: []\n"
            "testingDeps: []\n"
            "---\n"
            f"# {name}\n\nPurpose: defines a contract pack.\n",
            encoding="utf-8",
        )
        (pack / "schemas" / "shape.schema.json").write_text(
            '{"$schema":"https://json-schema.org/draft/2020-12/schema","type":"object"}\n',
            encoding="utf-8",
        )
        (pack / "examples" / "valid.json").write_text('{"name":"sample"}\n', encoding="utf-8")
        (pack / "tests" / "cases.yaml").write_text("cases:\n  - name: accepts sample\n", encoding="utf-8")
        return pack

    def test_valid_contract_pack_passes(self) -> None:
        self.write_valid_pack()

        result = self.run_validator()

        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertIn("PASS", result.stdout)

    def test_missing_spec_md_fails(self) -> None:
        pack = self.contracts / "missing-spec"
        (pack / "examples").mkdir(parents=True)
        (pack / "examples" / "sample.json").write_text("{}\n", encoding="utf-8")

        result = self.run_validator()

        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertIn("missing required spec.md", result.stdout)

    def test_bad_json_and_yaml_fail(self) -> None:
        pack = self.write_valid_pack("syntax-contract")
        (pack / "schemas" / "broken.json").write_text('{"type": "object",}\n', encoding="utf-8")
        (pack / "examples" / "broken.yaml").write_text("\tbad: yaml\n", encoding="utf-8")

        result = self.run_validator()

        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertIn("invalid JSON", result.stdout)
        self.assertIn("invalid YAML structure", result.stdout)

    def test_placeholders_and_forbidden_words_fail(self) -> None:
        pack = self.write_valid_pack("placeholder-contract")
        (pack / "open-gaps").mkdir()
        (pack / "open-gaps" / "README.md").write_text("TBD\n", encoding="utf-8")
        (pack / "examples" / "bad.md").write_text("This token must fail.\n", encoding="utf-8")

        result = self.run_validator()

        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertIn("placeholder text", result.stdout)
        self.assertIn("forbidden wording", result.stdout)


if __name__ == "__main__":
    unittest.main()
