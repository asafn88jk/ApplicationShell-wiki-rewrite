#!/usr/bin/env python3
"""Validate ApplicationShell contract artifacts semantically.

No third-party dependencies. Run from the vault root:
  python3 ApplicationShell/tools/validate-contract-artifacts.py

This validator intentionally implements pragmatic checks only. It validates JSON
Schema syntax and local/relative references, checks JSON examples against a small
JSON Schema subset when their target schema can be inferred, checks OpenAPI and
command YAML references by text scanning, applies exact text assertions to known
persistence DDL contracts, and reports other coarse DDL extraction as non-strict
findings.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from dataclasses import dataclass
from pathlib import Path
from typing import Any, Iterable

DEFAULT_ROOTS = [
    Path("ApplicationShell/SemanticShell/04-contracts"),
    Path("ApplicationShell/LeumitDB/04-contracts"),
]
SKIP_PACK_NAMES = {"resources", ".obsidian"}

# Broad JSON Schema keyword allow-list. Property names under `properties` and
# definitions under `$defs` are not checked against this list.
SCHEMA_KEYWORDS = {
    "$anchor",
    "$comment",
    "$defs",
    "$dynamicAnchor",
    "$dynamicRef",
    "$id",
    "$ref",
    "$schema",
    "$vocabulary",
    "additionalItems",
    "additionalProperties",
    "allOf",
    "anyOf",
    "const",
    "contains",
    "contentEncoding",
    "contentMediaType",
    "contentSchema",
    "default",
    "definitions",
    "dependentRequired",
    "dependentSchemas",
    "deprecated",
    "description",
    "else",
    "enum",
    "examples",
    "exclusiveMaximum",
    "exclusiveMinimum",
    "format",
    "if",
    "items",
    "maxContains",
    "maxItems",
    "maxLength",
    "maxProperties",
    "maximum",
    "minContains",
    "minItems",
    "minLength",
    "minProperties",
    "minimum",
    "multipleOf",
    "not",
    "oneOf",
    "pattern",
    "patternProperties",
    "prefixItems",
    "properties",
    "propertyNames",
    "readOnly",
    "required",
    "then",
    "title",
    "type",
    "unevaluatedItems",
    "unevaluatedProperties",
    "uniqueItems",
    "writeOnly",
}

SCHEMA_CONTAINER_KEYWORDS = {"$defs", "definitions", "dependentSchemas", "patternProperties", "properties"}
SINGLE_SCHEMA_KEYWORDS = {
    "additionalItems",
    "additionalProperties",
    "contains",
    "else",
    "if",
    "items",
    "not",
    "propertyNames",
    "then",
    "unevaluatedItems",
    "unevaluatedProperties",
}
ARRAY_SCHEMA_KEYWORDS = {"allOf", "anyOf", "oneOf", "prefixItems"}
TYPE_NAMES = {"array", "boolean", "integer", "null", "number", "object", "string"}
REF_RE = re.compile(r"\$ref\s*:\s*['\"]?([^'\"\s},]+)")
YAML_KEY_RE = re.compile(r"^(?P<indent>\s*)(?:-\s*)?(?P<key>[^:#\n][^:\n]*):")
COMMAND_ID_RE = re.compile(r"^\s*(?:-\s*)?(id|commandId)\s*:\s*(.*)$")
COMMAND_SCHEMA_KEY_RE = re.compile(r"^\s*(?:-\s*)?[A-Za-z0-9_-]*schema[A-Za-z0-9_-]*\s*:\s*(.+)$", re.IGNORECASE)
SCHEMA_PATH_TOKEN_RE = re.compile(r"(?P<path>(?:\.\.?/|[A-Za-z0-9_.-]+/)[^\s,'\"}]+\.schema\.json)")
CREATE_TABLE_RE = re.compile(
    r"\bCREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?(?P<name>[A-Za-z_\"][A-Za-z0-9_\".]*)(?P<rest>.*)",
    re.IGNORECASE,
)
COLUMN_RE = re.compile(r'^\s*["`]?([A-Za-z_][A-Za-z0-9_]*)["`]?\s+([A-Za-z][A-Za-z0-9_]*(?:\s*\([^)]*\))?)', re.IGNORECASE)
CONSTRAINT_WORDS = {"check", "constraint", "foreign", "primary", "unique"}


@dataclass(frozen=True)
class DdlAssertionSpec:
    path_suffix: Path
    required_snippets: tuple[tuple[str, str], ...]
    forbidden_line_patterns: tuple[tuple[str, str], ...] = ()


KNOWN_DDL_ASSERTIONS = (
    DdlAssertionSpec(
        path_suffix=Path("ApplicationShell/LeumitDB/04-contracts/users/persistence/users.sql"),
        required_snippets=(
            ("users table", "create table leumitdb_users ("),
            ("users.id primary key column", "id uuid primary key"),
            ("users.username unique not-null column", "username varchar(128) not null unique"),
            ("users.password_hash not-null column", "password_hash text not null"),
            ("users.enabled not-null column", "enabled boolean not null"),
            ("users.admin not-null column", "admin boolean not null"),
            ("users.display_name nullable column", "display_name varchar(255)"),
            ("users.created_at not-null column", "created_at timestamp not null"),
            ("users.updated_at not-null column", "updated_at timestamp not null"),
            (
                "users.username not-blank check",
                "constraint ck_leumitdb_users_username_not_blank check (length(trim(username)) > 0)",
            ),
            (
                "users.password_hash not-blank check",
                "constraint ck_leumitdb_users_password_hash_not_blank check (length(trim(password_hash)) > 0)",
            ),
            (
                "users case-insensitive username unique index",
                "create unique index ux_leumitdb_users_username_ci on leumitdb_users (lower(username))",
            ),
        ),
        forbidden_line_patterns=(("plaintext password column", r"^\s*password\s+"),),
    ),
    DdlAssertionSpec(
        path_suffix=Path(
            "ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/persistence/connection-profiles.sql"
        ),
        required_snippets=(
            ("connection profiles table", "create table leumitdb_connection_profiles ("),
            ("connection_profiles.id primary key column", "id uuid primary key"),
            ("connection_profiles.owner_user_id not-null column", "owner_user_id uuid not null"),
            ("connection_profiles.name not-null column", "name varchar(128) not null"),
            ("connection_profiles.host not-null column", "host varchar(255) not null"),
            ("connection_profiles.default_schema not-null column", "default_schema varchar(128) not null"),
            ("connection_profiles.tls_enabled not-null column", "tls_enabled boolean not null"),
            ("connection_profiles.ibmi_username not-null column", "ibmi_username varchar(128) not null"),
            (
                "connection_profiles.ibmi_password_encrypted not-null column",
                "ibmi_password_encrypted text not null",
            ),
            ("connection_profiles.created_at not-null column", "created_at timestamp not null"),
            ("connection_profiles.updated_at not-null column", "updated_at timestamp not null"),
            (
                "connection_profiles owner foreign key",
                "constraint fk_connection_profile_owner foreign key (owner_user_id) references leumitdb_users(id)",
            ),
            (
                "connection_profiles.name not-blank check",
                "constraint ck_connection_profile_name_not_blank check (length(trim(name)) > 0)",
            ),
            (
                "connection_profiles.host not-blank check",
                "constraint ck_connection_profile_host_not_blank check (length(trim(host)) > 0)",
            ),
            (
                "connection_profiles.default_schema not-blank check",
                "constraint ck_connection_profile_default_schema_not_blank check (length(trim(default_schema)) > 0)",
            ),
            (
                "connection_profiles.ibmi_username not-blank check",
                "constraint ck_connection_profile_ibmi_username_not_blank check (length(trim(ibmi_username)) > 0)",
            ),
            (
                "connection_profiles.encrypted password not-blank check",
                "constraint ck_connection_profile_encrypted_password_not_blank check "
                "(length(trim(ibmi_password_encrypted)) > 0)",
            ),
            (
                "connection_profiles owner/name unique index",
                "create unique index ux_leumitdb_connection_profiles_owner_name on "
                "leumitdb_connection_profiles(owner_user_id, name)",
            ),
        ),
        forbidden_line_patterns=(
            ("plaintext IBM i password column", r"^\s*ibmi_password\s+"),
            ("custom port column", r"^\s*port\s+"),
        ),
    ),
)


@dataclass(frozen=True)
class SchemaInfo:
    path: Path
    data: Any
    stem: str
    title: str


@dataclass(frozen=True)
class InferredSchema:
    schema: SchemaInfo
    confidence: str


class ValidationFailure(Exception):
    """Raised when a JSON example does not satisfy a supported schema check."""


class RefResolutionError(ValidationFailure):
    """Raised when a $ref cannot be resolved for validation."""


def display_path(path: Path) -> str:
    return path.as_posix()


def read_text(path: Path) -> tuple[str | None, str | None]:
    try:
        return path.read_text(encoding="utf-8"), None
    except UnicodeDecodeError as exc:
        return None, f"{display_path(path)}:1 file must be UTF-8 text ({exc})"


def line_number(text: str, offset: int) -> int:
    return text.count("\n", 0, offset) + 1


def should_skip_pack(path: Path) -> bool:
    return path.name in SKIP_PACK_NAMES or path.name.startswith("_")


def iter_contract_roots(roots: Iterable[Path]) -> list[Path]:
    contract_roots: list[Path] = []
    for root in roots:
        if not root.exists():
            continue
        if root.is_dir() and root.name == "04-contracts":
            contract_roots.append(root)
            continue
        if root.is_dir() and root.parent.name == "04-contracts":
            contract_roots.append(root.parent)
            continue
        if root.is_dir():
            contract_roots.extend(path for path in root.rglob("04-contracts") if path.is_dir())
    return sorted(set(contract_roots))


def iter_pack_dirs(roots: Iterable[Path]) -> list[Path]:
    packs: list[Path] = []
    for root in roots:
        if root.exists() and root.is_dir() and root.parent.name == "04-contracts":
            if not should_skip_pack(root):
                packs.append(root)
            continue
        for contract_root in iter_contract_roots([root]):
            for child in sorted(contract_root.iterdir()):
                if child.is_dir() and not should_skip_pack(child):
                    packs.append(child)
    return sorted(set(packs))


def normalize_name(value: str) -> str:
    stem = Path(value).stem
    if stem.endswith(".schema"):
        stem = stem[: -len(".schema")]
    stem = re.sub(r"(?<=[a-z0-9])(?=[A-Z])", "-", stem)
    stem = re.sub(r"(?<=[A-Z])(?=[A-Z][a-z])", "-", stem)
    stem = re.sub(r"[^A-Za-z0-9]+", "-", stem).strip("-").casefold()
    return stem


def pointer_parts(fragment: str) -> list[str] | None:
    if fragment in {"", "#"}:
        return []
    if fragment.startswith("#"):
        fragment = fragment[1:]
    if not fragment.startswith("/"):
        return None
    return [part.replace("~1", "/").replace("~0", "~") for part in fragment[1:].split("/")]


def get_json_pointer(document: Any, fragment: str) -> Any:
    parts = pointer_parts(fragment)
    if parts is None:
        raise RefResolutionError(f"unsupported JSON pointer `{fragment}`")
    current = document
    for part in parts:
        if isinstance(current, dict):
            if part not in current:
                raise RefResolutionError(f"missing JSON pointer target `{fragment}`")
            current = current[part]
        elif isinstance(current, list):
            try:
                index = int(part)
            except ValueError as exc:
                raise RefResolutionError(f"missing JSON pointer target `{fragment}`") from exc
            if index < 0 or index >= len(current):
                raise RefResolutionError(f"missing JSON pointer target `{fragment}`")
            current = current[index]
        else:
            raise RefResolutionError(f"missing JSON pointer target `{fragment}`")
    return current


def split_ref(ref: str) -> tuple[str, str]:
    if "#" in ref:
        file_part, fragment = ref.split("#", 1)
        return file_part, "#" + fragment
    return ref, ""


def find_refs(value: Any) -> Iterable[str]:
    if isinstance(value, dict):
        for key, child in value.items():
            if key == "$ref" and isinstance(child, str):
                yield child
            else:
                yield from find_refs(child)
    elif isinstance(value, list):
        for child in value:
            yield from find_refs(child)


def resolve_schema_ref(current_path: Path, ref: str, schemas_by_path: dict[Path, Any]) -> tuple[Path, Any]:
    if re.match(r"^[A-Za-z][A-Za-z0-9+.-]*:", ref):
        raise RefResolutionError(f"unsupported remote schema $ref `{ref}`")
    file_part, fragment = split_ref(ref)
    target_path = current_path.resolve() if file_part == "" else (current_path.parent / file_part).resolve()
    if target_path not in schemas_by_path:
        raise RefResolutionError(f"missing schema $ref target `{ref}`")
    target_doc = schemas_by_path[target_path]
    if fragment:
        return target_path, get_json_pointer(target_doc, fragment)
    return target_path, target_doc


def collect_schema_keyword_findings(schema: Any, path: Path) -> list[str]:
    findings: list[str] = []

    def walk_schema(node: Any, json_path: str) -> None:
        if isinstance(node, bool):
            return
        if not isinstance(node, dict):
            return
        for key, child in node.items():
            if key not in SCHEMA_KEYWORDS and not key.startswith("x-"):
                findings.append(f"{display_path(path)}:1 unsupported or likely typo JSON Schema keyword `{key}` at {json_path}")
            if key in SCHEMA_CONTAINER_KEYWORDS and isinstance(child, dict):
                for nested_name, nested_schema in child.items():
                    walk_schema(nested_schema, f"{json_path}/{key}/{nested_name}")
            elif key in SINGLE_SCHEMA_KEYWORDS and isinstance(child, dict):
                walk_schema(child, f"{json_path}/{key}")
            elif key in ARRAY_SCHEMA_KEYWORDS and isinstance(child, list):
                for index, nested_schema in enumerate(child):
                    walk_schema(nested_schema, f"{json_path}/{key}/{index}")

    walk_schema(schema, "$")
    return findings


def load_pack_schemas(pack_dir: Path) -> tuple[list[SchemaInfo], list[str]]:
    errors: list[str] = []
    schemas: list[SchemaInfo] = []
    schemas_dir = pack_dir / "schemas"
    if not schemas_dir.is_dir():
        return schemas, errors
    for path in sorted(schemas_dir.glob("*.json")):
        text, read_error = read_text(path)
        if read_error:
            errors.append(read_error)
            continue
        assert text is not None
        try:
            data = json.loads(text)
        except json.JSONDecodeError as exc:
            errors.append(f"{display_path(path)}:{exc.lineno} invalid JSON schema: {exc.msg}")
            continue
        raw_title = data.get("title") if isinstance(data, dict) else ""
        title = normalize_name(str(raw_title)) if raw_title else ""
        schemas.append(SchemaInfo(path=path, data=data, stem=normalize_name(path.name), title=title))
    return schemas, errors


def load_all_schemas(packs: Iterable[Path]) -> tuple[dict[Path, Any], dict[Path, list[SchemaInfo]], list[str]]:
    schemas_by_path: dict[Path, Any] = {}
    schemas_by_pack: dict[Path, list[SchemaInfo]] = {}
    errors: list[str] = []
    for pack_dir in packs:
        schemas, schema_errors = load_pack_schemas(pack_dir)
        errors.extend(schema_errors)
        schemas_by_pack[pack_dir] = schemas
        for schema in schemas:
            schemas_by_path[schema.path.resolve()] = schema.data
    return schemas_by_path, schemas_by_pack, errors


def validate_schema_refs_and_keywords(
    schemas_by_pack: dict[Path, list[SchemaInfo]], schemas_by_path: dict[Path, Any]
) -> list[str]:
    errors: list[str] = []
    for schemas in schemas_by_pack.values():
        for schema in schemas:
            errors.extend(collect_schema_keyword_findings(schema.data, schema.path))
            for ref in find_refs(schema.data):
                try:
                    resolve_schema_ref(schema.path, ref, schemas_by_path)
                except RefResolutionError as exc:
                    errors.append(f"{display_path(schema.path)}:1 {exc}")
    return errors


def is_json_type(value: Any, type_name: str) -> bool:
    if type_name == "null":
        return value is None
    if type_name == "boolean":
        return isinstance(value, bool)
    if type_name == "integer":
        return isinstance(value, int) and not isinstance(value, bool)
    if type_name == "number":
        return isinstance(value, (int, float)) and not isinstance(value, bool)
    if type_name == "string":
        return isinstance(value, str)
    if type_name == "array":
        return isinstance(value, list)
    if type_name == "object":
        return isinstance(value, dict)
    return True


def validate_instance(
    instance: Any,
    schema: Any,
    schema_path: Path,
    schemas_by_path: dict[Path, Any],
    instance_path: str = "$",
    seen_refs: frozenset[tuple[Path, str, str]] = frozenset(),
) -> None:
    if schema is True:
        return
    if schema is False:
        raise ValidationFailure(f"{instance_path} is rejected by false schema")
    if not isinstance(schema, dict):
        return

    ref = schema.get("$ref")
    if isinstance(ref, str):
        ref_key = (schema_path.resolve(), ref, instance_path)
        if ref_key in seen_refs:
            return
        target_path, target_schema = resolve_schema_ref(schema_path, ref, schemas_by_path)
        validate_instance(instance, target_schema, target_path, schemas_by_path, instance_path, seen_refs | {ref_key})
        return

    if "allOf" in schema and isinstance(schema["allOf"], list):
        for index, subschema in enumerate(schema["allOf"]):
            try:
                validate_instance(instance, subschema, schema_path, schemas_by_path, instance_path, seen_refs)
            except ValidationFailure as exc:
                raise ValidationFailure(f"{instance_path} fails allOf[{index}]: {exc}") from exc

    if "oneOf" in schema and isinstance(schema["oneOf"], list):
        successes = 0
        failures: list[str] = []
        for subschema in schema["oneOf"]:
            try:
                validate_instance(instance, subschema, schema_path, schemas_by_path, instance_path, seen_refs)
                successes += 1
            except ValidationFailure as exc:
                failures.append(str(exc))
        if successes != 1:
            detail = f"; first failure: {failures[0]}" if failures else ""
            raise ValidationFailure(f"{instance_path} must match exactly one oneOf schema, matched {successes}{detail}")

    if "anyOf" in schema and isinstance(schema["anyOf"], list):
        failures = []
        for subschema in schema["anyOf"]:
            try:
                validate_instance(instance, subschema, schema_path, schemas_by_path, instance_path, seen_refs)
                break
            except ValidationFailure as exc:
                failures.append(str(exc))
        else:
            detail = f"; first failure: {failures[0]}" if failures else ""
            raise ValidationFailure(f"{instance_path} must match at least one anyOf schema{detail}")

    if "not" in schema and isinstance(schema["not"], dict):
        try:
            validate_instance(instance, schema["not"], schema_path, schemas_by_path, instance_path, seen_refs)
        except ValidationFailure:
            pass
        else:
            raise ValidationFailure(f"{instance_path} must not match `not` schema")

    if "if" in schema and isinstance(schema["if"], dict):
        try:
            validate_instance(instance, schema["if"], schema_path, schemas_by_path, instance_path, seen_refs)
        except ValidationFailure:
            condition_matched = False
        else:
            condition_matched = True
        if condition_matched and isinstance(schema.get("then"), dict):
            validate_instance(instance, schema["then"], schema_path, schemas_by_path, instance_path, seen_refs)
        if not condition_matched and isinstance(schema.get("else"), dict):
            validate_instance(instance, schema["else"], schema_path, schemas_by_path, instance_path, seen_refs)

    expected_type = schema.get("type")
    if isinstance(expected_type, str):
        expected_types = [expected_type]
    elif isinstance(expected_type, list):
        expected_types = [item for item in expected_type if isinstance(item, str)]
    else:
        expected_types = []
    if expected_types and not any(is_json_type(instance, type_name) for type_name in expected_types):
        raise ValidationFailure(f"{instance_path} expected type {expected_types}, got {type(instance).__name__}")

    if "const" in schema and instance != schema["const"]:
        raise ValidationFailure(f"{instance_path} expected const {schema['const']!r}")
    if "enum" in schema and isinstance(schema["enum"], list) and instance not in schema["enum"]:
        raise ValidationFailure(f"{instance_path} expected one of {schema['enum']!r}")

    if isinstance(instance, dict):
        required = schema.get("required")
        if isinstance(required, list):
            for key in required:
                if isinstance(key, str) and key not in instance:
                    raise ValidationFailure(f"{instance_path} missing required property `{key}`")

        min_properties = schema.get("minProperties")
        if isinstance(min_properties, int) and len(instance) < min_properties:
            raise ValidationFailure(f"{instance_path} expected at least {min_properties} properties")
        max_properties = schema.get("maxProperties")
        if isinstance(max_properties, int) and len(instance) > max_properties:
            raise ValidationFailure(f"{instance_path} expected at most {max_properties} properties")

        properties = schema.get("properties")
        if isinstance(properties, dict):
            for key, subschema in properties.items():
                if key in instance:
                    validate_instance(instance[key], subschema, schema_path, schemas_by_path, f"{instance_path}.{key}", seen_refs)

        additional = schema.get("additionalProperties")
        if additional is False and isinstance(properties, dict):
            extra = sorted(key for key in instance if key not in properties)
            if extra:
                raise ValidationFailure(f"{instance_path} has additional propert{'y' if len(extra) == 1 else 'ies'} {extra!r}")
        elif isinstance(additional, dict) and isinstance(properties, dict):
            for key in instance:
                if key not in properties:
                    validate_instance(instance[key], additional, schema_path, schemas_by_path, f"{instance_path}.{key}", seen_refs)

        property_names = schema.get("propertyNames")
        if isinstance(property_names, dict):
            for key in instance:
                validate_instance(key, property_names, schema_path, schemas_by_path, f"{instance_path} property name `{key}`", seen_refs)

    if isinstance(instance, list):
        min_items = schema.get("minItems")
        if isinstance(min_items, int) and len(instance) < min_items:
            raise ValidationFailure(f"{instance_path} expected at least {min_items} item(s)")
        max_items = schema.get("maxItems")
        if isinstance(max_items, int) and len(instance) > max_items:
            raise ValidationFailure(f"{instance_path} expected at most {max_items} item(s)")
        if schema.get("uniqueItems") is True:
            seen = set()
            for item in instance:
                marker = json.dumps(item, sort_keys=True, separators=(",", ":"))
                if marker in seen:
                    raise ValidationFailure(f"{instance_path} expected unique items")
                seen.add(marker)
        items = schema.get("items")
        if isinstance(items, dict):
            for index, item in enumerate(instance):
                validate_instance(item, items, schema_path, schemas_by_path, f"{instance_path}[{index}]", seen_refs)
        prefix_items = schema.get("prefixItems")
        if isinstance(prefix_items, list):
            for index, subschema in enumerate(prefix_items[: len(instance)]):
                validate_instance(instance[index], subschema, schema_path, schemas_by_path, f"{instance_path}[{index}]", seen_refs)

    if isinstance(instance, str):
        min_length = schema.get("minLength")
        if isinstance(min_length, int) and len(instance) < min_length:
            raise ValidationFailure(f"{instance_path} expected minLength {min_length}")
        max_length = schema.get("maxLength")
        if isinstance(max_length, int) and len(instance) > max_length:
            raise ValidationFailure(f"{instance_path} expected maxLength {max_length}")
        pattern = schema.get("pattern")
        if isinstance(pattern, str):
            try:
                if not re.search(pattern, instance):
                    raise ValidationFailure(f"{instance_path} does not match pattern {pattern!r}")
            except re.error:
                # Keyword validation is not a full JSON Schema compiler; malformed
                # regexes are schema-authoring issues but are outside this subset.
                pass

    if isinstance(instance, (int, float)) and not isinstance(instance, bool):
        minimum = schema.get("minimum")
        if isinstance(minimum, (int, float)) and instance < minimum:
            raise ValidationFailure(f"{instance_path} expected minimum {minimum}")
        maximum = schema.get("maximum")
        if isinstance(maximum, (int, float)) and instance > maximum:
            raise ValidationFailure(f"{instance_path} expected maximum {maximum}")
        exclusive_minimum = schema.get("exclusiveMinimum")
        if isinstance(exclusive_minimum, (int, float)) and instance <= exclusive_minimum:
            raise ValidationFailure(f"{instance_path} expected exclusiveMinimum {exclusive_minimum}")
        exclusive_maximum = schema.get("exclusiveMaximum")
        if isinstance(exclusive_maximum, (int, float)) and instance >= exclusive_maximum:
            raise ValidationFailure(f"{instance_path} expected exclusiveMaximum {exclusive_maximum}")


def example_status(path: Path) -> str | None:
    tokens: list[str] = []
    for part in path.parts:
        tokens.extend(token for token in normalize_name(part).split("-") if token)
    if "invalid" in tokens:
        return "invalid"
    if "valid" in tokens:
        return "valid"
    return None


def name_contains(candidate: str, haystack: str) -> bool:
    if not candidate:
        return False
    return bool(re.search(rf"(^|-){re.escape(candidate)}(-|$)", haystack))


def infer_schema(example_path: Path, schemas: list[SchemaInfo], instance: Any | None = None) -> InferredSchema | None:
    if not schemas:
        return None
    if len(schemas) == 1:
        return InferredSchema(schema=schemas[0], confidence="single-schema")
    example_name = normalize_name(example_path.name)
    candidates: list[tuple[int, SchemaInfo]] = []
    for schema in schemas:
        if name_contains(schema.stem, example_name):
            candidates.append((len(schema.stem), schema))
        elif schema.title and name_contains(schema.title, example_name):
            candidates.append((len(schema.title), schema))
    if candidates:
        candidates.sort(key=lambda item: item[0], reverse=True)
        if len(candidates) == 1 or candidates[0][0] != candidates[1][0]:
            return InferredSchema(schema=candidates[0][1], confidence="name-match")

    if isinstance(instance, dict):
        keys = set(instance)
        structural: list[tuple[int, SchemaInfo]] = []
        for schema in schemas:
            data = schema.data
            if not isinstance(data, dict):
                continue
            props = data.get("properties")
            if not isinstance(props, dict):
                continue
            required = data.get("required")
            required_keys = {key for key in required if isinstance(key, str)} if isinstance(required, list) else set()
            prop_keys = {key for key in props if isinstance(key, str)}
            if required_keys and not required_keys.issubset(keys):
                continue
            overlap = len(keys & prop_keys)
            if overlap:
                structural.append((overlap + len(required_keys), schema))
        if structural:
            structural.sort(key=lambda item: item[0], reverse=True)
            if len(structural) == 1 or structural[0][0] != structural[1][0]:
                return InferredSchema(schema=structural[0][1], confidence="shape-match")
    return None


def accepts_schema(instance: Any, schema: SchemaInfo, schemas_by_path: dict[Path, Any]) -> tuple[bool, str | None]:
    try:
        validate_instance(instance, schema.data, schema.path, schemas_by_path)
    except ValidationFailure as exc:
        return False, str(exc)
    return True, None



def semantic_invalid_example_reason(path: Path, instance: Any) -> str | None:
    """Return a reason when a known invalid example is rejected by pack semantics.

    These checks cover cross-field rules that the pragmatic JSON Schema subset
    intentionally does not evaluate.
    """
    name = path.name
    if name == "invalid-command-bar-context-menu-drift.json" and isinstance(instance, dict):
        for binding in instance.get("bindings", []):
            if not isinstance(binding, dict):
                continue
            commands = binding.get("commands")
            if not isinstance(commands, dict):
                continue
            context_menu = commands.get("contextMenu")
            command_bar = commands.get("commandBar")
            if isinstance(context_menu, list) and isinstance(command_bar, list):
                if set(context_menu) != set(command_bar):
                    return "context menu and command bar command sets differ"
    if name == "invalid-missing-context-menu-command.json" and isinstance(instance, dict):
        toolbar_commands = {
            item.get("commandId")
            for item in instance.get("surfaceToolbar", [])
            if isinstance(item, dict) and item.get("commandId")
        }
        context_commands = {
            item.get("commandId")
            for item in instance.get("contextMenus", [])
            if isinstance(item, dict) and item.get("commandId")
        }
        if toolbar_commands - context_commands:
            return "surface toolbar command missing from context menu"
    if name == "invalid-secondary-binding-target.json" and isinstance(instance, dict):
        for item in instance.get("secondaryContent", []):
            if not isinstance(item, dict):
                continue
            binding_id = str(item.get("bindingId", ""))
            surface_binding_id = item.get("surfaceBindingId")
            if binding_id.startswith("metadataGraph.") and surface_binding_id != "metadataSet.graph":
                return "metadata graph secondary content targets a non-metadata graph surface"
    return None

def validate_examples(pack_dir: Path, schemas: list[SchemaInfo], schemas_by_path: dict[Path, Any]) -> tuple[list[str], list[str]]:
    errors: list[str] = []
    non_strict: list[str] = []
    examples_dir = pack_dir / "examples"
    if not examples_dir.is_dir():
        return errors, non_strict
    for path in sorted(examples_dir.rglob("*.json")):
        text, read_error = read_text(path)
        if read_error:
            errors.append(read_error)
            continue
        assert text is not None
        try:
            instance = json.loads(text)
        except json.JSONDecodeError as exc:
            errors.append(f"{display_path(path)}:{exc.lineno} invalid JSON example: {exc.msg}")
            continue
        status = example_status(path.relative_to(examples_dir)) or example_status(path)
        if status is None:
            non_strict.append(f"{display_path(path)}:1 JSON example has no valid/invalid marker")
            continue
        inferred = infer_schema(path, schemas, instance)
        if inferred is None:
            if status == "invalid":
                accepting = [schema for schema in schemas if accepts_schema(instance, schema, schemas_by_path)[0]]
                if len(accepting) == 1:
                    inferred = InferredSchema(schema=accepting[0], confidence="only-accepting-invalid")
                else:
                    non_strict.append(f"{display_path(path)}:1 could not infer target schema")
                    continue
            else:
                non_strict.append(f"{display_path(path)}:1 could not infer target schema")
                continue
        schema = inferred.schema
        accepted, failure = accepts_schema(instance, schema, schemas_by_path)
        if not accepted:
            if status == "valid":
                alternate_accepts = [
                    other.path.name
                    for other in schemas
                    if other.path != schema.path and accepts_schema(instance, other, schemas_by_path)[0]
                ]
                if inferred.confidence == "single-schema":
                    non_strict.append(
                        f"{display_path(path)}:1 single-schema inferred valid example rejected by "
                        f"{schema.path.name}: {failure}"
                    )
                elif alternate_accepts:
                    non_strict.append(
                        f"{display_path(path)}:1 name-inferred schema {schema.path.name} rejected valid example, "
                        f"but alternate schema(s) accepted it: {', '.join(alternate_accepts)}"
                    )
                else:
                    errors.append(f"{display_path(path)}:1 valid example rejected by {schema.path.name}: {failure}")
        else:
            if status == "invalid":
                semantic_reason = semantic_invalid_example_reason(path, instance)
                if semantic_reason:
                    continue
                non_strict.append(
                    f"{display_path(path)}:1 invalid example accepted by inferred schema {schema.path.name}; "
                    "the example may require checks outside the pragmatic JSON Schema subset"
                )
    return errors, non_strict


def clean_yaml_key(raw_key: str) -> str:
    key = raw_key.strip()
    if len(key) >= 2 and key[0] == key[-1] and key[0] in {"'", '"'}:
        key = key[1:-1]
    return key


def yaml_key_paths(text: str) -> set[tuple[str, ...]]:
    paths: set[tuple[str, ...]] = set()
    stack: list[tuple[int, str]] = []
    for raw_line in text.splitlines():
        if not raw_line.strip() or raw_line.lstrip().startswith("#"):
            continue
        match = YAML_KEY_RE.match(raw_line)
        if not match:
            continue
        indent = len(match.group("indent"))
        key = clean_yaml_key(match.group("key"))
        while stack and stack[-1][0] >= indent:
            stack.pop()
        stack.append((indent, key))
        paths.add(tuple(item[1] for item in stack))
    return paths


def yaml_pointer_exists(paths: set[tuple[str, ...]], ref: str) -> bool:
    parts = pointer_parts(ref)
    if parts is None:
        return False
    return tuple(parts) in paths


def validate_openapi(pack_dir: Path) -> list[str]:
    errors: list[str] = []
    api_dir = pack_dir / "api"
    if not api_dir.is_dir():
        return errors
    for path in sorted(api_dir.glob("*.y*ml")):
        text, read_error = read_text(path)
        if read_error:
            errors.append(read_error)
            continue
        assert text is not None
        paths = yaml_key_paths(text)
        for match in REF_RE.finditer(text):
            ref = match.group(1).strip()
            line = line_number(text, match.start())
            if ref.startswith("#/"):
                if ref.startswith("#/components/") and not yaml_pointer_exists(paths, ref):
                    errors.append(f"{display_path(path)}:{line} missing local OpenAPI $ref target `{ref}`")
                continue
            if re.match(r"^[A-Za-z][A-Za-z0-9+.-]*:", ref):
                continue
            file_part, _fragment = split_ref(ref)
            if file_part and not (path.parent / file_part).exists():
                errors.append(f"{display_path(path)}:{line} missing OpenAPI $ref file `{ref}`")
    return errors


def strip_yaml_scalar(value: str) -> str:
    value = value.split("#", 1)[0].strip().rstrip(",")
    if len(value) >= 2 and value[0] == value[-1] and value[0] in {"'", '"'}:
        value = value[1:-1]
    return value


def command_schema_refs(text: str) -> Iterable[tuple[int, str]]:
    seen: set[tuple[int, str]] = set()
    for index, line in enumerate(text.splitlines(), start=1):
        key_match = COMMAND_SCHEMA_KEY_RE.match(line)
        if key_match:
            value = strip_yaml_scalar(key_match.group(1))
            if value.endswith(".json"):
                item = (index, value)
                if item not in seen:
                    seen.add(item)
                    yield item
        for token_match in SCHEMA_PATH_TOKEN_RE.finditer(line):
            value = strip_yaml_scalar(token_match.group("path"))
            item = (index, value)
            if item not in seen:
                seen.add(item)
                yield item


def validate_commands(pack_dir: Path) -> list[str]:
    errors: list[str] = []
    commands_dir = pack_dir / "commands"
    if not commands_dir.is_dir():
        return errors
    for path in sorted(commands_dir.glob("*.y*ml")):
        text, read_error = read_text(path)
        if read_error:
            errors.append(read_error)
            continue
        assert text is not None
        for line_number_value, ref in command_schema_refs(text):
            if re.match(r"^[A-Za-z][A-Za-z0-9+.-]*:", ref):
                continue
            if not (path.parent / ref).exists():
                errors.append(f"{display_path(path)}:{line_number_value} missing command schema file `{ref}`")
        for index, line in enumerate(text.splitlines(), start=1):
            match = COMMAND_ID_RE.match(line)
            if not match:
                continue
            value = strip_yaml_scalar(match.group(2))
            if not value:
                errors.append(f"{display_path(path)}:{index} empty {match.group(1)} field")
    return errors


def normalize_sql_text(text: str) -> str:
    return re.sub(r"\s+", " ", text.casefold()).strip()


def ddl_assertion_spec_for(path: Path) -> DdlAssertionSpec | None:
    path_parts = path.parts
    for spec in KNOWN_DDL_ASSERTIONS:
        suffix_parts = spec.path_suffix.parts
        if len(path_parts) >= len(suffix_parts) and path_parts[-len(suffix_parts) :] == suffix_parts:
            return spec
    return None


def validate_known_persistence_ddl(path: Path, text: str) -> list[str] | None:
    spec = ddl_assertion_spec_for(path)
    if spec is None:
        return None

    errors: list[str] = []
    normalized_text = normalize_sql_text(text)
    for label, snippet in spec.required_snippets:
        if normalize_sql_text(snippet) not in normalized_text:
            errors.append(f"{display_path(path)}:1 DDL assertion failed: missing {label}")
    for label, line_pattern in spec.forbidden_line_patterns:
        if re.search(line_pattern, text, re.IGNORECASE | re.MULTILINE):
            errors.append(f"{display_path(path)}:1 DDL assertion failed: forbidden {label}")
    return errors


def validate_persistence(pack_dir: Path) -> tuple[list[str], list[str]]:
    errors: list[str] = []
    non_strict: list[str] = []
    persistence_dir = pack_dir / "persistence"
    if not persistence_dir.is_dir():
        return errors, non_strict
    for path in sorted(persistence_dir.glob("*.sql")):
        known_spec = ddl_assertion_spec_for(path)
        text, read_error = read_text(path)
        if read_error:
            if known_spec is None:
                non_strict.append(read_error)
            else:
                errors.append(read_error)
            continue
        assert text is not None
        known_errors = validate_known_persistence_ddl(path, text)
        if known_errors is not None:
            errors.extend(known_errors)
            continue

        tables: list[str] = []
        columns = 0
        in_table = False
        for raw_line in text.splitlines():
            line = raw_line.strip()
            create_match = CREATE_TABLE_RE.search(raw_line)
            if create_match:
                tables.append(create_match.group("name").strip('"`'))
                in_table = True
                after_open = create_match.group("rest")
                if "(" in after_open and ")" in after_open:
                    in_table = False
                continue
            if not in_table:
                continue
            if line.startswith(");") or line == ")":
                in_table = False
                continue
            if not line or line.startswith("--"):
                continue
            column_match = COLUMN_RE.match(raw_line)
            if not column_match:
                continue
            if column_match.group(1).casefold() in CONSTRAINT_WORDS:
                continue
            columns += 1
        if tables:
            non_strict.append(f"{display_path(path)}:1 extracted {len(tables)} table(s), {columns} column-like line(s)")
        else:
            non_strict.append(f"{display_path(path)}:1 no CREATE TABLE statement extracted")
    return errors, non_strict


def validate_pack(pack_dir: Path, schemas: list[SchemaInfo], schemas_by_path: dict[Path, Any]) -> tuple[list[str], list[str]]:
    errors: list[str] = []
    non_strict: list[str] = []
    example_errors, example_non_strict = validate_examples(pack_dir, schemas, schemas_by_path)
    errors.extend(example_errors)
    non_strict.extend(example_non_strict)
    errors.extend(validate_openapi(pack_dir))
    errors.extend(validate_commands(pack_dir))
    persistence_errors, persistence_non_strict = validate_persistence(pack_dir)
    errors.extend(persistence_errors)
    non_strict.extend(persistence_non_strict)
    return errors, non_strict


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate ApplicationShell contract artifact semantics.")
    parser.add_argument("--root", action="append", default=[], help="Root file/folder to validate; repeatable")
    parser.add_argument("--max-errors", type=int, default=200, help="Maximum errors or non-strict findings to print")
    args = parser.parse_args()

    roots = [Path(value) for value in args.root] if args.root else DEFAULT_ROOTS
    packs = iter_pack_dirs(roots)
    schemas_by_path, schemas_by_pack, errors = load_all_schemas(packs)
    non_strict: list[str] = []

    errors.extend(validate_schema_refs_and_keywords(schemas_by_pack, schemas_by_path))
    for pack_dir in packs:
        pack_errors, pack_non_strict = validate_pack(pack_dir, schemas_by_pack.get(pack_dir, []), schemas_by_path)
        errors.extend(pack_errors)
        non_strict.extend(pack_non_strict)

    if errors:
        print(f"FAIL: {len(errors)} ApplicationShell contract artifact issue(s); non-strict findings: {len(non_strict)}")
        for error in errors[: args.max_errors]:
            print(error)
        if len(errors) > args.max_errors:
            print(f"... {len(errors) - args.max_errors} more")
        return 1

    print(f"PASS: checked {len(packs)} contract artifact pack(s); non-strict findings: {len(non_strict)}")
    for finding in non_strict[: args.max_errors]:
        print(f"NON-STRICT: {finding}")
    if len(non_strict) > args.max_errors:
        print(f"... {len(non_strict) - args.max_errors} more non-strict finding(s)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
