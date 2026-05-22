# LeumitDB

LeumitDB implementation repo.

## Structure

```text
backend/   Spring Boot backend
frontend/  Vite React frontend
contracts/ API/schema contract workspace
ai-docs/   implementation and product-readiness evidence
```

## Prerequisites

- Node.js 22+
- `pnpm@10.24.0` (`corepack enable` if needed)
- Java 21
- Maven

## Install dependencies

```bash
pnpm install --frozen-lockfile
```

## Local backend

Run backend tests:

```bash
mvn -f backend/pom.xml test
```

Run the backend locally with a bootstrap admin user:

```bash
LEUMITDB_BOOTSTRAP_ADMIN_USERNAME=admin \
LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD=secret \
SERVER_PORT=8080 \
pnpm run dev:backend
```

Backend auth smoke:

```bash
curl -i -c /tmp/leumitdb.cookies \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"secret"}' \
  http://127.0.0.1:8080/api/leumitdb/login

curl -i -b /tmp/leumitdb.cookies \
  http://127.0.0.1:8080/api/leumitdb/me
```

## Local frontend

Run frontend checks:

```bash
pnpm run check:frontend
```

Run the Vite dev server:

```bash
pnpm run dev:frontend
```

Open the URL printed by Vite, normally `http://127.0.0.1:5173/`.

## Product smoke

Use three terminals after `pnpm install --frozen-lockfile`:

```bash
# Terminal 1: backend
LEUMITDB_BOOTSTRAP_ADMIN_USERNAME=admin LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD=secret SERVER_PORT=8080 pnpm run dev:backend

# Terminal 2: frontend
pnpm run dev:frontend

# Terminal 3: backend auth smoke
curl -i -c /tmp/leumitdb.cookies -H 'Content-Type: application/json' -d '{"username":"admin","password":"secret"}' http://127.0.0.1:8080/api/leumitdb/login
curl -i -b /tmp/leumitdb.cookies http://127.0.0.1:8080/api/leumitdb/me
```

Manual product smoke after frontend/backend integration:

1. Login screen appears before authentication.
2. Login uses `/api/leumitdb/login`.
3. Session bootstrap uses `/api/leumitdb/me`.
4. Activity bar exposes User Admin, Connections, Metadata Catalog, and Virtual Databases.
5. Logout uses `/api/leumitdb/logout` and clears the session.

Do not treat this manual smoke as final readiness. Final readiness requires the gates in [[ai-docs/product-readiness/README.md]].

## CI parity and gates

CI runs the same combined frontend/backend command:

```bash
pnpm run check
```

Expanded commands:

```bash
pnpm run check:frontend
mvn -f backend/pom.xml test
```

E2E and product-readiness release gates are intentionally local/documented until implementation lanes merge and deterministic browser artifacts exist:

```bash
pnpm run check:e2e
python3 ../../tools/product-readiness/validate-product-readiness.py --implementation-root "$PWD" --format json
python3 ai-docs/implementation-strategy/tools/validate-zero-trust-packets.py --packet-root ai-docs/implementation-strategy/execution-packets/appshell-implementation-ready-2026-05-20 --phase verified --format json
```

See [[ai-docs/product-readiness/verification-commands.md]] for the full command reference and expected blocked states before lane integration.
