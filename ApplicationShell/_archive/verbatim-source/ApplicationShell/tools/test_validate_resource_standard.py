#!/usr/bin/env python3
"""Tests for validate-resource-standard.py contract pack handling."""
from __future__ import annotations

import subprocess
import sys
import tempfile
import unittest
from pathlib import Path


SCRIPT = Path(__file__).with_name("validate-resource-standard.py").resolve()


class ResourceStandardValidatorTests(unittest.TestCase):
    def test_contract_pack_artifact_markdown_is_not_a_spec_note(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp) / "ApplicationShell" / "SemanticShell"
            pack = root / "04-contracts" / "sample-contract"
            (pack / "tests").mkdir(parents=True)
            (pack / "spec.md").write_text(
                "---\n"
                "id: sample-contract\n"
                "status: draft\n"
                "kind: contract\n"
                "owner: SemanticShell\n"
                "contractKind: command\n"
                "implementationDeps: []\n"
                "testingDeps: []\n"
                "---\n"
                "# Sample Contract\n",
                encoding="utf-8",
            )
            (pack / "tests" / "contract-tests.md").write_text(
                "# Contract Tests\n\n- case: valid command input\n",
                encoding="utf-8",
            )

            result = subprocess.run(
                [sys.executable, str(SCRIPT), "--root", str(root)],
                cwd=tmp,
                text=True,
                stdout=subprocess.PIPE,
                stderr=subprocess.STDOUT,
            )

        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertIn("PASS", result.stdout)


if __name__ == "__main__":
    unittest.main()
