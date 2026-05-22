#!/usr/bin/env python3
"""Tests for validate-contract-artifacts.py."""
from __future__ import annotations

import subprocess
import sys
import tempfile
import textwrap
import unittest
from pathlib import Path


SCRIPT = Path(__file__).with_name("validate-contract-artifacts.py").resolve()


class ContractArtifactValidatorTests(unittest.TestCase):
    def run_validator(self, root: Path) -> subprocess.CompletedProcess[str]:
        return subprocess.run(
            [sys.executable, str(SCRIPT), "--root", str(root)],
            cwd=root.parents[3],
            text=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
        )

    def test_recursive_schema_ref_validates_nested_invalid_example(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            pack = Path(tmp) / "ApplicationShell" / "LeumitDB" / "04-contracts" / "node-classes"
            (pack / "schemas").mkdir(parents=True)
            (pack / "examples").mkdir()
            (pack / "schemas" / "activity-tree-node.schema.json").write_text(
                '{'
                '"$schema":"https://json-schema.org/draft/2020-12/schema",'
                '"type":"object",'
                '"required":["node"],'
                '"properties":{"node":{"$ref":"#/$defs/treeNode"}},'
                '"$defs":{"treeNode":{"type":"object","required":["kind"],'
                '"properties":{"kind":{"enum":["metadataSet"]},'
                '"children":{"type":"array","items":{"$ref":"#/$defs/treeNode"}}}}}'
                '}',
                encoding="utf-8",
            )
            (pack / "examples" / "invalid-activity-tree-node-child-kind.json").write_text(
                '{"node":{"kind":"metadataSet","children":[{"kind":"inputSqlName"}]}}\n',
                encoding="utf-8",
            )

            result = self.run_validator(pack)

        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertIn("non-strict findings: 0", result.stdout)

    def test_known_cross_field_invalid_ui_binding_is_handled(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            pack = Path(tmp) / "ApplicationShell" / "LeumitDB" / "04-contracts" / "ui-bindings"
            (pack / "schemas").mkdir(parents=True)
            (pack / "examples").mkdir()
            (pack / "schemas" / "ui-binding-manifest.schema.json").write_text(
                '{"$schema":"https://json-schema.org/draft/2020-12/schema","type":"object"}\n',
                encoding="utf-8",
            )
            (pack / "examples" / "invalid-missing-context-menu-command.json").write_text(
                '{"surfaceToolbar":[{"commandId":"publishVirtualDatabase"}],"contextMenus":[]}\n',
                encoding="utf-8",
            )

            result = self.run_validator(pack)

        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertIn("non-strict findings: 0", result.stdout)

    def test_known_users_ddl_exact_assertions_pass_without_non_strict_finding(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            pack = Path(tmp) / "ApplicationShell" / "LeumitDB" / "04-contracts" / "users"
            (pack / "persistence").mkdir(parents=True)
            (pack / "persistence" / "users.sql").write_text(
                textwrap.dedent(
                    """
                    create table leumitdb_users (
                      id uuid primary key,
                      username varchar(128) not null unique,
                      password_hash text not null,
                      enabled boolean not null,
                      admin boolean not null,
                      display_name varchar(255),
                      created_at timestamp not null,
                      updated_at timestamp not null,
                      constraint ck_leumitdb_users_username_not_blank check (length(trim(username)) > 0),
                      constraint ck_leumitdb_users_password_hash_not_blank check (length(trim(password_hash)) > 0)
                    );

                    create unique index ux_leumitdb_users_username_ci
                      on leumitdb_users (lower(username));
                    """
                ).lstrip(),
                encoding="utf-8",
            )

            result = self.run_validator(pack)

        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertIn("non-strict findings: 0", result.stdout)
        self.assertNotIn("NON-STRICT:", result.stdout)

    def test_known_users_ddl_exact_assertions_fail_missing_required_index(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            pack = Path(tmp) / "ApplicationShell" / "LeumitDB" / "04-contracts" / "users"
            (pack / "persistence").mkdir(parents=True)
            (pack / "persistence" / "users.sql").write_text(
                textwrap.dedent(
                    """
                    create table leumitdb_users (
                      id uuid primary key,
                      username varchar(128) not null unique,
                      password_hash text not null,
                      enabled boolean not null,
                      admin boolean not null,
                      display_name varchar(255),
                      created_at timestamp not null,
                      updated_at timestamp not null,
                      constraint ck_leumitdb_users_username_not_blank check (length(trim(username)) > 0),
                      constraint ck_leumitdb_users_password_hash_not_blank check (length(trim(password_hash)) > 0)
                    );
                    """
                ).lstrip(),
                encoding="utf-8",
            )

            result = self.run_validator(pack)

        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertIn("DDL assertion failed: missing users case-insensitive username unique index", result.stdout)

    def test_known_ibmi_connection_profile_ddl_exact_assertions_fail_plaintext_password_column(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            pack = Path(tmp) / "ApplicationShell" / "LeumitDB" / "04-contracts" / "ibmi-connection-profiles"
            (pack / "persistence").mkdir(parents=True)
            (pack / "persistence" / "connection-profiles.sql").write_text(
                textwrap.dedent(
                    """
                    create table leumitdb_connection_profiles (
                      id uuid primary key,
                      owner_user_id uuid not null,
                      name varchar(128) not null,
                      host varchar(255) not null,
                      default_schema varchar(128) not null,
                      tls_enabled boolean not null,
                      ibmi_username varchar(128) not null,
                      ibmi_password text not null,
                      created_at timestamp not null,
                      updated_at timestamp not null,
                      constraint fk_connection_profile_owner
                        foreign key (owner_user_id) references leumitdb_users(id),
                      constraint ck_connection_profile_name_not_blank
                        check (length(trim(name)) > 0),
                      constraint ck_connection_profile_host_not_blank
                        check (length(trim(host)) > 0),
                      constraint ck_connection_profile_default_schema_not_blank
                        check (length(trim(default_schema)) > 0),
                      constraint ck_connection_profile_ibmi_username_not_blank
                        check (length(trim(ibmi_username)) > 0),
                      constraint ck_connection_profile_encrypted_password_not_blank
                        check (length(trim(ibmi_password_encrypted)) > 0)
                    );

                    create unique index ux_leumitdb_connection_profiles_owner_name
                      on leumitdb_connection_profiles(owner_user_id, name);
                    """
                ).lstrip(),
                encoding="utf-8",
            )

            result = self.run_validator(pack)

        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertIn("missing connection_profiles.ibmi_password_encrypted not-null column", result.stdout)
        self.assertIn("forbidden plaintext IBM i password column", result.stdout)


if __name__ == "__main__":
    unittest.main()
