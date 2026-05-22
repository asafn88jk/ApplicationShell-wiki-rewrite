---
id: l0-relationship-identity-consistency-2026-05-19
status: completed
kind: plan
owner: ApplicationShell
created: 2026-05-19
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec.md
testingDeps: []
---

# L0 Relationship Identity Consistency Plan

## Lane A — comments and UI wording

- [x] Handle `shell-contribution-ui-descriptions` inline comments.
  - [x] Remove persistent `+ New profile` and `Refresh` controls from the Connections explorer header.
  - [x] Make Connections tree rows clean: status dot + profile name only.
  - [x] Move connection host/schema/TLS/status details to `connectionProfile.form`.
  - [x] Remove SecondarySideBar from Connections profile editing in current scope.
  - [x] Remove separate table/view text column in Metadata Catalog tree example; use icons/source-kind badges instead.
  - [x] Replace user-facing `Area` terminology with `Schema` / schema grouping for metadata catalog grouping and graph projection.
- [x] Remove L0-visible “FK overlay set/table” wording from UI descriptions.
  - [x] Rename L0 surface wording to relationship wording.
  - [x] Remove standalone `metadataSet.relationshipsTable` editor variant.
  - [x] Keep global relationship storage hidden behind contextual object/graph editors.

## Lane B — identity and fixture/schema guidelines

- [x] Add explicit positive identity guideline.
  - [x] Persisted domain records use UUIDs for identity/references.
  - [x] Natural names are import/display attributes only.
  - [x] UI node/table IDs are projections over UUIDs.
  - [x] Runtime/compiled artifacts may denormalize generated names.
  - [x] Avatica URL path names are runtime selectors, not persisted cross-record references.
- [x] Add explicit negative guideline.
  - [x] Do not use SQL names as persisted IDs.
  - [x] Do not repeat names/types on saved relationship records.
  - [x] Do not display an FK set as a user-facing object.
  - [x] Do not store a converse duplicate relationship with source/target roles swapped.

## Lane C — L0 relationship contract/fixture repair

- [x] Add L0 relationship contract pack.
  - [x] UUID `id`.
  - [x] UUID `sourceObjectId` and `targetObjectId`.
  - [x] Ordered `columnPairs` with UUID column refs.
  - [x] Cardinality enum.
  - [x] No repeated column names/types in saved relationship.
  - [x] Contract tests record duplicate/converse/delete-warning requirements.
- [x] Update L0 fixture expected results.
  - [x] Use UUID object IDs and column IDs.
  - [x] Represent formal FK as relationship/constraint with UUID refs.
  - [x] Keep SQL names as attributes only.
  - [x] Remove loose “relation” wording from assertions.
- [x] Update saved-state fixture to stop using natural name object IDs and `fkOverlays` set terminology.
  - [x] Saved state ids, user refs, profile refs, metadata set refs, schema refs, virtual DB refs use UUIDs.
  - [x] Saved state manifest includes `l0Relationships`.
  - [x] Connection profile restore matches by UUID id, not `(ownerUsername, name)`.

## Lane D — deep scan and downstream repair

- [x] Run scan over all `ApplicationShell/LeumitDB` schemas, examples, fixtures.
  - [x] Find natural-name IDs in persisted/domain fixtures.
  - [x] Find relationship records that repeat names/types.
  - [x] Find FK overlay/set terminology in UI/domain places.
  - [x] Find API/persistence path/name refs affected by UUID identity decisions.
- [x] Persist findings in this plan under audit section.
- [x] Repair affected fixtures/schemas/examples enough for current spec consistency.
- [x] Re-run validators and JSON parsing.

## Audit findings and actions

- [x] `shell-contribution-ui-descriptions.md` had inline `//` comments for clean tree behavior and last connected wording.
  - Action: comments removed; Connections tree now shows only status dot + profile name; `last connected` used in profile header.
- [x] L0 UI had a standalone metadata-set relationship table variant.
  - Action: removed `metadataSet.relationshipsTable` from node-class/surface/provider schemas and examples; relationship editing is now through `metadataSet.graph`, `metadataSet.objectsTable`, and `importedTable.form`.
- [x] L0 relationship fixture shape repeated display information risk.
  - Action: added `l0-relationships` contract pack and fixture using UUID endpoint/object/column refs only.
- [x] Old `fkOverlays` terminology remained in saved-state manifest and downstream specs.
  - Action: replaced with `l0Relationships`; renamed Metadata Catalog flow files to `author-relationships.md` and `propose-relationships.md`.
- [x] Saved-state examples used natural ids (`saved-state-before-claims-change`, `user-admin`).
  - Action: examples now use UUID ids; invalid example still fails for the intended included-session reason.
- [x] User/profile API and persistence still used username/profile name as primary path/reference in places.
  - Action: frontend API and connection profile API paths now use `{userId}` and `{connectionProfileId}` for CRUD/test/connect; Avatica keeps `connectionProfileName` as explicit runtime selector per earlier decision.
- [x] Connection profile persistence used `(owner_username, name)` as the key.
  - Action: persistence now has profile `id`, `owner_user_id`, and unique `(owner_user_id, name)`; user persistence now has UUID `id` and unique username.
- [x] User-management DDL/fixture used username-owned profile rows.
  - Action: DDL and E2E fixture now use UUID user/profile ids and `owner_user_id`.
- [x] Runtime code snippets used owner username for internal profile ownership.
  - Action: snippets now use `UUID userId/profileId` internally; Avatica basic auth resolves username/password to an authenticated user record before resolving profile name.
- [x] JSON parse scan.
  - Result: all `ApplicationShell/**/*.json` and `ApplicationShell/**/*.excalidraw` parse.
- [x] Forbidden old-term scan.
  - Result: no `metadataSet.relationshipsTable`, `relationshipsTable`, `fkOverlays`, `fkOverlay`, old FK flow filenames, `ProfileNameRequest`, `/connection-profiles/{name}`, `/users/{username}`, `owner_username`, or `findByOwnerUsername` remain under `ApplicationShell/LeumitDB`.
- [x] Validator scan.
  - Result: resource standard, contract packs, contract methodology, and contract artifacts validators pass. Contract artifacts still report existing non-strict findings unrelated to this pass.

## Verification commands

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --max-errors 500
python3 ApplicationShell/tools/validate-contract-packs.py --max-errors 500
python3 ApplicationShell/tools/validate-contract-methodology.py --max-errors 500
python3 ApplicationShell/tools/validate-contract-artifacts.py --max-errors 200
python3 - <<'PY'
import json,pathlib
for p in pathlib.Path('ApplicationShell').rglob('*.json'):
    json.loads(p.read_text())
for p in pathlib.Path('ApplicationShell').rglob('*.excalidraw'):
    json.loads(p.read_text())
print('json/excalidraw ok')
PY
git diff --check -- ApplicationShell
```
