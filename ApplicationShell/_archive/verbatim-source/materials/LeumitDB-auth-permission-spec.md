# LeumitDB Authentication, Authorization, Object Scope, and Avatica Access Specification

Status: implementation-ready specification  
Scope: current LeumitDB username/password authentication, USER/ADMIN roles, owner/public visibility, VDB/L0/function governance, Spring Security code examples  
Out of scope: groups, teams, ACLs, OAuth/OIDC, Keycloak, Azure/Entra, AD runtime integration, self-registration

---

## 1. Final implementation decisions

1. LeumitDB uses local username/password authentication.
2. LeumitDB has exactly two role levels in this phase:
   - regular user
   - admin
3. User records are managed by admins.
4. Self-registration is not implemented.
5. Active Directory is only a future possible implementation path and does not affect this phase.
6. Every user has a stable internal UUID.
7. Passwords are stored only as encoded password hashes.
8. User-managed IBM i connection profiles are owned by one LeumitDB user.
9. Connection display names are unique per user, not globally unique.
10. Object authorization uses the minimal vocabulary:
    - `ownerUserId`
    - `visibility: private | public`
    - admin override
11. No groups, teams, shared ACL tables, or role hierarchies are implemented.
12. Public VDB means visible and usable, including Avatica query access.
13. Public VDB does not mean editable.
14. Edit rights remain owner/admin only.
15. Private VDB means owner/admin only for list, view, use, clone, edit, delete, publish.
16. Published/running VDB access is derived from the owning VDB version; compiled runtime objects do not carry independent ownership.
17. Saved drafts are private to owner/admin unless explicitly published/applied.
18. Global imported metadata facts are backend facts, not user-owned objects.
19. Named metadata sets/L0 catalogs control organization, authoring visibility, and version selection.
20. Function-pack authoring is admin-only; function-pack usage is public through published versions.

---

## 2. Spring Security foundation

LeumitDB uses Spring Security username/password authentication with a database-backed user store. Spring Security documents username/password as a common authentication path and supports form login, HTTP Basic, DAO authentication, and database/LDAP user stores. The LeumitDB implementation uses a custom database-backed `UserDetailsService` rather than Spring's default JDBC table shape.

Official references:

- Spring Security username/password authentication: <https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/index.html>
- Spring Security JDBC authentication reference: <https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/jdbc.html>
- Spring Security method security reference: <https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html>
- Spring Security request authorization reference: <https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html>

Implementation choice:

```text
React login form
  -> Spring Security form-compatible login endpoint
  -> server-side session cookie
  -> Spring Security Authentication
  -> LeumitDB user UUID principal
  -> LeumitAuthorizationService for object-level checks
```

No JWT/OIDC is introduced in this phase.

---

## 3. User model

### 3.1 Required fields

```sql
create table leumit_user (
  id uuid primary key,
  username varchar(128) not null unique,
  password_hash varchar(255) not null,
  enabled boolean not null,
  admin boolean not null,
  display_name varchar(255),
  created_at timestamp not null,
  updated_at timestamp not null
);

create unique index ux_leumit_user_username
  on leumit_user (lower(username));
```

Required semantics:

| Field | Rule |
|---|---|
| `id` | Stable internal identity for ownership and authorization. |
| `username` | Human login name; unique case-insensitively. |
| `password_hash` | Encoded Spring Security password hash. Plain passwords are never stored. |
| `enabled` | Disabled users cannot authenticate. |
| `admin` | `true` grants admin override and admin endpoints. |

### 3.2 Admin user management

Admins can:

- create user
- set temporary password
- reset password
- enable user
- disable user
- grant admin
- revoke admin
- list users
- view user details

Regular users can:

- view their own identity
- change their own password after successful authentication

Not implemented:

- self-registration
- user invites
- password reset email
- groups
- teams
- per-resource ACLs

---

## 4. User roles and authorities

LeumitDB maps users to Spring authorities:

```text
regular enabled user -> ROLE_USER
admin enabled user   -> ROLE_USER, ROLE_ADMIN
```

The `admin` boolean is the only elevated role flag. Do not add `ROLE_CATALOG_ADMIN`, `ROLE_VDB_ADMIN`, `ROLE_FUNCTION_ADMIN`, groups, or teams in this phase.

Admin override is implemented inside the LeumitDB authorization service:

```text
if currentUser.admin == true:
  allow all management actions unless the action explicitly handles secrets
```

Secret handling remains strict:

- admins can manage user connection profile records
- admins must not read decrypted IBM i passwords
- password reset writes a new secret; it does not reveal the old one

---

## 5. Object scope

### 5.1 Scope summary

| Object | ownerUserId | visibility | Draft/saved visibility | Public effect | Admin override |
|---|---:|---:|---|---|---:|
| `LeumitUser` | no | no | admin-managed | none | yes |
| `UserConnectionProfile` | yes | no | owner-only | never public | limited |
| `ImportedMetadataObject` | no | no | system/internal | visible only through sets/catalogs | yes |
| `MetadataSet` | yes | yes | owner/admin | if public, set membership is visible | yes |
| `L0Catalog` | yes | effectively public when published | draft owner/admin | published versions visible/usable by all | yes |
| `L0CatalogVersion` | inherited | public when published | draft owner/admin | VDBs can pin it | yes |
| `VirtualDb` | yes | private/public | draft owner/admin | public VDB is visible and usable | yes |
| `VirtualDbVersion` | inherited | inherited | draft owner/admin | active version is usable by authorized users | yes |
| `CompiledVirtualDbRuntime` | inherited | inherited | runtime-only | Avatica endpoint follows VDB visibility | yes |
| `FunctionPack` | admin-owned | public when published | admin-only | usable by all VDBs | yes |
| `FunctionPackVersion` | admin-owned | public when published | admin-only | pinnable by VDBs | yes |

### 5.2 Object-specific decisions

#### UserConnectionProfile

User connection profiles are always private to the owning user.

```text
ownerUserId = current user's UUID
visibility = not applicable
```

Connection names are unique only for the owner:

```sql
create unique index ux_connection_owner_name
  on ibmi_connection_profile (owner_user_id, lower(name));
```

The same display name can exist for multiple users:

```text
asaf / PUB400 -> UUID A
dana / PUB400 -> UUID B
```

All runtime resolution must use UUIDs internally.

#### ImportedMetadataObject

Imported metadata objects live in a global backend pool.

They do not have `ownerUserId` or `visibility`.

They are not directly browsed as user objects.

They are reached through:

```text
metadata set
L0 catalog
L0 catalog version
VDB dependency
```

#### MetadataSet / L0Catalog

A metadata set is the named authoring organization over global imported metadata facts.

An L0 catalog is a versioned metadata set intended for VDB dependency use.

User-defined L0 catalogs are public after publication, privately modifiable by owner/admin, clonable by other users, and droppable only by admin.

Default L0 catalog:

```text
visible to all
admin-authorable only
admin-droppable only
```

User-defined L0 catalog:

```text
visible to all after publish
editable by owner/admin
clonable by any authenticated user
new clone owner is the cloner
droppable only by admin
```

Draft L0 catalog versions:

```text
visible to owner/admin only
not usable by other users
not pinnable by other users
not exposed through public VDB dependency selection
```

Published L0 catalog versions:

```text
visible to all authenticated users
pinnable by VDBs
clonable through parent catalog
```

#### VDB

VDBs carry:

```text
ownerUserId
visibility: private | public
```

Draft VDB state:

```text
owner/admin only
not visible in public/shared VDB list
not queryable through public Avatica endpoint
```

Applied active VDB version:

```text
inherits VDB visibility
queryable by owner/admin when private
queryable by all authenticated users when public
```

Compiled/published VDB runtime:

```text
does not have independent owner or visibility
inherits from active VirtualDbVersion and parent VirtualDb
```

#### FunctionPack

Function packs are admin-authored only.

Published function-pack versions are public for use.

Users can reference published function-pack functions in VDB DDL if the VDB authoring rules allow editing that VDB.

Users cannot edit Java function source, compile function packs, or publish function-pack versions.

---

## 6. Permission vocabulary

Use exactly these action names:

```java
public enum LeumitAction {
    LIST,
    VIEW,
    USE,
    CLONE,
    EDIT,
    DELETE,
    PUBLISH
}
```

Definitions:

| Action | Meaning |
|---|---|
| `LIST` | Object appears in explorer/list results. |
| `VIEW` | Object details and read-only content can be opened. |
| `USE` | Object can be executed/consumed, including VDB query through Avatica. |
| `CLONE` | A copy can be created under the current user. |
| `EDIT` | Draft/content/settings can be modified. |
| `DELETE` | Object can be removed. |
| `PUBLISH` | Draft can be published/applied as a visible/active version. |

Visibility values:

```java
public enum Visibility {
    PRIVATE,
    PUBLIC
}
```

No other visibility values are implemented.

---

## 7. Allowed actions matrix

### 7.1 UserConnectionProfile

| Action | Owner | Other user | Admin |
|---|---:|---:|---:|
| `LIST` | yes | no | yes |
| `VIEW` | yes | no | yes, without decrypted password |
| `USE` | yes | no | no, unless running as that user is explicitly implemented later |
| `CLONE` | no | no | no |
| `EDIT` | yes | no | yes, without reading old password |
| `DELETE` | yes | no | yes |
| `PUBLISH` | no | no | no |

### 7.2 MetadataSet

| Action | Owner private | Other private | Owner public | Other public | Admin |
|---|---:|---:|---:|---:|---:|
| `LIST` | yes | no | yes | yes | yes |
| `VIEW` | yes | no | yes | yes | yes |
| `USE` | yes | no | yes | yes | yes |
| `CLONE` | yes | no | yes | yes | yes |
| `EDIT` | yes | no | yes | no | yes |
| `DELETE` | no | no | no | no | yes |
| `PUBLISH` | yes | no | yes | no | yes |

Current L0 catalog rule overrides generic private metadata set behavior: published user-defined L0 catalogs are always public.

### 7.3 L0Catalog

| Action | Owner draft | Other draft | Owner published | Other published | Admin |
|---|---:|---:|---:|---:|---:|
| `LIST` | yes | no | yes | yes | yes |
| `VIEW` | yes | no | yes | yes | yes |
| `USE` | yes | no | yes | yes | yes |
| `CLONE` | yes | no | yes | yes | yes |
| `EDIT` | yes | no | yes | no | yes |
| `DELETE` | no | no | no | no | yes |
| `PUBLISH` | yes | no | yes | no | yes |

Default L0 catalog:

| Action | Regular user | Admin |
|---|---:|---:|
| `LIST` | yes | yes |
| `VIEW` | yes | yes |
| `USE` | yes | yes |
| `CLONE` | yes | yes |
| `EDIT` | no | yes |
| `DELETE` | no | yes |
| `PUBLISH` | no | yes |

### 7.4 VirtualDb

| Action | Private owner | Private other | Public owner | Public other | Admin |
|---|---:|---:|---:|---:|---:|
| `LIST` | yes | no | yes | yes | yes |
| `VIEW` | yes | no | yes | yes | yes |
| `USE` | yes | no | yes | yes | yes |
| `CLONE` | yes | no | yes | yes | yes |
| `EDIT` | yes | no | yes | no | yes |
| `DELETE` | yes | no | yes | no | yes |
| `PUBLISH` | yes | no | yes | no | yes |

Hard rule:

```text
Public VDB = visible + usable through Avatica by authenticated users.
Public VDB != editable by authenticated users.
```

### 7.5 VirtualDbVersion / compiled runtime

`VirtualDbVersion` and `CompiledVirtualDbRuntime` inherit from parent `VirtualDb`.

| Action | Rule |
|---|---|
| `LIST` | same as VDB |
| `VIEW` | same as VDB |
| `USE` | same as VDB |
| `CLONE` | clone creates new VDB draft owned by cloner |
| `EDIT` | active versions are immutable; edit creates new draft |
| `DELETE` | delete parent VDB or admin purge version by maintenance command |
| `PUBLISH` | owner/admin applies a valid draft |

Running runtime objects are never edited directly.

### 7.6 FunctionPack

| Action | Regular user | Admin |
|---|---:|---:|
| `LIST` | yes for published | yes |
| `VIEW` | yes for published | yes |
| `USE` | yes for published | yes |
| `CLONE` | no | yes |
| `EDIT` | no | yes |
| `DELETE` | no | yes |
| `PUBLISH` | no | yes |

---

## 8. Metadata global pool rule and leak rules

### 8.1 Global imported facts

Imported object facts are shared backend facts:

```text
library name
object name
object type
field names
field types
SQL/system names
members
record formats
access paths
relationship hints
```

These facts are deduplicated into the backend global pool.

The global pool is not a user-facing object tree.

### 8.2 Named sets control visibility and organization

Named metadata sets and L0 catalogs control:

```text
which imported facts are grouped together
which set appears in the explorer
who can edit the grouping
which published version can be pinned by VDBs
```

A private metadata set hides:

```text
set name
set description
set membership
set draft versions
set authoring notes
```

It does not grant exclusive ownership over the underlying imported facts.

### 8.3 Explicit leak rules

Rule 1: A global imported fact can appear in multiple sets.

```text
If user A imports APP/ORDPF and user B later imports APP/ORDPF, LeumitDB can reuse the same backend fact row.
```

Rule 2: Private metadata sets do not hide the existence of imported facts when those facts appear in another public set.

```text
Privacy applies to the named set and its authoring state, not to backend deduplicated facts.
```

Rule 3: Public L0 catalogs expose metadata, not data rows.

```text
A public L0 catalog can reveal names, fields, types, keys, access paths, and descriptions.
It must not expose table data values.
```

Rule 4: Public L0 catalogs do not expose IBM i credentials.

```text
No connection password, IBM i username/password pair, or user-owned connection profile secret is exposed.
```

Rule 5: Public VDB execution requires the querying user's own IBM i connection binding.

```text
The public VDB author's IBM i profile is never reused for another user.
```

Rule 6: Importing sensitive metadata into a public L0 catalog intentionally makes that metadata visible.

```text
The publish operation must show a warning: published L0 catalog metadata is visible to all authenticated users.
```

Rule 7: Drafts remain private.

```text
Draft metadata set, draft L0 catalog version, and draft VDB content are owner/admin only.
```

---

## 9. Avatica access rules

### 9.1 Public VDB query rule

A public VDB can be queried by another authenticated user through Avatica using that user's own IBM i connection profile.

Flow:

```text
Avatica request
  -> authenticate LeumitDB user
  -> authorize USE on VDB
  -> resolve VDB active version
  -> resolve source binding slot
  -> resolve user-owned IBM i connection profile by UUID or user-scoped name
  -> verify connection belongs to current user
  -> run compatibility checks
  -> open runtime session pinned to user + VDB version + connection UUID
```

### 9.2 Private VDB query rule

A private VDB can be queried only by:

```text
owner
admin
```

Even if another user knows the VDB id or Avatica URL, `USE` is denied.

### 9.3 JDBC URL shape

Preferred URL shape:

```text
jdbc:avatica:remote:url=http://leumitdb.local/avatica/vdb/{vdbId};serialization=protobuf;connection={connectionName}
```

Rules:

1. `{vdbId}` selects the VDB endpoint.
2. `connection={connectionName}` is resolved only within the authenticated user's connection profiles.
3. If connection name is ambiguous for the same user, the request fails. The database constraint prevents this.
4. Backend immediately resolves name to UUID.
5. Runtime uses UUID only.

UUID form is also accepted:

```text
jdbc:avatica:remote:url=http://leumitdb.local/avatica/vdb/{vdbId};serialization=protobuf;connectionId={uuid}
```

If both `connection` and `connectionId` are supplied, the request fails.

### 9.4 Session pinning

Each Avatica session is pinned to:

```text
userId
vdbId
virtualDbVersionId
l0CatalogVersionIds
functionPackVersionIds
userConnectionProfileIds
```

Session pinning prevents schema/function changes while a query is open.

---

## 10. Database schema templates

### 10.1 User table

```sql
create table leumit_user (
  id uuid primary key,
  username varchar(128) not null,
  password_hash varchar(255) not null,
  enabled boolean not null default true,
  admin boolean not null default false,
  display_name varchar(255),
  created_at timestamp not null,
  updated_at timestamp not null
);

create unique index ux_leumit_user_username_ci
  on leumit_user (lower(username));
```

### 10.2 IBM i connection profile

```sql
create table ibmi_connection_profile (
  id uuid primary key,
  owner_user_id uuid not null references leumit_user(id),
  name varchar(128) not null,
  host varchar(255) not null,
  port integer,
  secure boolean not null default false,
  ibmi_username varchar(128) not null,
  encrypted_password text not null,
  jdbc_naming varchar(16) not null,
  library_list text,
  ccsid_policy varchar(64),
  enabled boolean not null default true,
  created_at timestamp not null,
  updated_at timestamp not null
);

create unique index ux_ibmi_connection_owner_name_ci
  on ibmi_connection_profile(owner_user_id, lower(name));
```

### 10.3 Visibility enum columns

```sql
create type object_visibility as enum ('private', 'public');
```

### 10.4 L0 catalog

```sql
create table l0_catalog (
  id uuid primary key,
  owner_user_id uuid not null references leumit_user(id),
  name varchar(128) not null,
  display_name varchar(255),
  visibility object_visibility not null default 'public',
  default_catalog boolean not null default false,
  active_version_id uuid,
  created_at timestamp not null,
  updated_at timestamp not null
);

create unique index ux_l0_catalog_owner_name_ci
  on l0_catalog(owner_user_id, lower(name));
```

Constraint rule enforced in service:

```text
published user-defined L0 catalogs visibility = public
```

### 10.5 VDB

```sql
create table virtual_db (
  id uuid primary key,
  owner_user_id uuid not null references leumit_user(id),
  name varchar(128) not null,
  display_name varchar(255),
  visibility object_visibility not null default 'private',
  active_version_id uuid,
  draft_version_id uuid,
  created_at timestamp not null,
  updated_at timestamp not null
);

create unique index ux_virtual_db_owner_name_ci
  on virtual_db(owner_user_id, lower(name));
```

### 10.6 Function pack

```sql
create table function_pack (
  id uuid primary key,
  name varchar(128) not null unique,
  display_name varchar(255),
  active_version_id uuid,
  created_at timestamp not null,
  updated_at timestamp not null
);
```

Function packs are admin-authorable only. They do not need user visibility in this phase.

---

## 11. Spring code examples

### 11.1 Entity: `LeumitUser`

```java
package com.leumitdb.auth.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "leumit_user")
public class LeumitUser {
    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 128)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean enabled;

    @Column(nullable = false)
    private boolean admin;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected LeumitUser() {}

    public LeumitUser(UUID id, String username, String passwordHash, boolean enabled, boolean admin) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.enabled = enabled;
        this.admin = admin;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isEnabled() { return enabled; }
    public boolean isAdmin() { return admin; }
    public String getDisplayName() { return displayName; }
}
```

### 11.2 Repository

```java
package com.leumitdb.auth.store;

import com.leumitdb.auth.model.LeumitUser;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeumitUserRepository extends JpaRepository<LeumitUser, UUID> {
    Optional<LeumitUser> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
}
```

### 11.3 Principal

```java
package com.leumitdb.auth.security;

import com.leumitdb.auth.model.LeumitUser;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public final class LeumitPrincipal implements UserDetails {
    private final UUID userId;
    private final String username;
    private final String passwordHash;
    private final boolean enabled;
    private final boolean admin;

    public LeumitPrincipal(LeumitUser user) {
        this.userId = user.getId();
        this.username = user.getUsername();
        this.passwordHash = user.getPasswordHash();
        this.enabled = user.isEnabled();
        this.admin = user.isAdmin();
    }

    public UUID userId() { return userId; }
    public boolean admin() { return admin; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (admin) {
            return List.of(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ROLE_ADMIN")
            );
        }
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return username; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return enabled; }
}
```

### 11.4 UserDetailsService

```java
package com.leumitdb.auth.security;

import com.leumitdb.auth.store.LeumitUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class LeumitUserDetailsService implements UserDetailsService {
    private final LeumitUserRepository users;

    public LeumitUserDetailsService(LeumitUserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return users.findByUsernameIgnoreCase(username)
            .map(LeumitPrincipal::new)
            .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
    }
}
```

### 11.5 Security configuration

```java
package com.leumitdb.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(
            LeumitUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper objectMapper) throws Exception {
        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/**").authenticated()
                .requestMatchers("/avatica/**").authenticated()
                .anyRequest().permitAll()
            )
            .formLogin(form -> form
                .loginProcessingUrl("/api/auth/login")
                .successHandler((request, response, authentication) -> {
                    response.setStatus(HttpServletResponse.SC_OK);
                    response.setContentType("application/json");
                    objectMapper.writeValue(response.getOutputStream(), Map.of("ok", true));
                })
                .failureHandler((request, response, exception) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    objectMapper.writeValue(response.getOutputStream(), Map.of("ok", false));
                })
            )
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((request, response, authentication) -> {
                    response.setStatus(HttpServletResponse.SC_OK);
                })
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
```

### 11.6 Current user helper

```java
package com.leumitdb.auth.security;

import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserResolver {
    public UUID requireUserId(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof LeumitPrincipal p) {
            return p.userId();
        }
        throw new IllegalStateException("Authenticated principal is not LeumitPrincipal");
    }

    public boolean isAdmin(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        return principal instanceof LeumitPrincipal p && p.admin();
    }
}
```

---

## 12. Authorization service code examples

### 12.1 Visibility enum

```java
package com.leumitdb.securityz;

public enum Visibility {
    PRIVATE,
    PUBLIC
}
```

### 12.2 Action enum

```java
package com.leumitdb.securityz;

public enum LeumitAction {
    LIST,
    VIEW,
    USE,
    CLONE,
    EDIT,
    DELETE,
    PUBLISH
}
```

### 12.3 Authorization service interface

```java
package com.leumitdb.securityz;

import java.util.UUID;
import org.springframework.security.core.Authentication;

public interface LeumitAuthorizationService {
    boolean canUseVdb(Authentication auth, UUID vdbId);
    boolean canViewVdb(Authentication auth, UUID vdbId);
    boolean canEditVdb(Authentication auth, UUID vdbId);
    boolean canDeleteVdb(Authentication auth, UUID vdbId);
    boolean canPublishVdb(Authentication auth, UUID vdbId);
    boolean canCloneVdb(Authentication auth, UUID vdbId);

    boolean canViewL0Catalog(Authentication auth, UUID catalogId);
    boolean canUseL0Catalog(Authentication auth, UUID catalogId);
    boolean canEditL0Catalog(Authentication auth, UUID catalogId);
    boolean canDeleteL0Catalog(Authentication auth, UUID catalogId);
    boolean canPublishL0Catalog(Authentication auth, UUID catalogId);
    boolean canCloneL0Catalog(Authentication auth, UUID catalogId);

    boolean canUseConnection(Authentication auth, UUID connectionProfileId);
    boolean canAuthorFunctionPack(Authentication auth);
}
```

### 12.4 VDB authorization implementation

```java
package com.leumitdb.securityz;

import com.leumitdb.auth.security.CurrentUserResolver;
import com.leumitdb.vdb.VirtualDb;
import com.leumitdb.vdb.VirtualDbRepository;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service("leumitAuthz")
public class DefaultLeumitAuthorizationService implements LeumitAuthorizationService {
    private final CurrentUserResolver currentUser;
    private final VirtualDbRepository vdbs;
    private final L0CatalogRepository l0Catalogs;
    private final IbmiConnectionProfileRepository connections;

    public DefaultLeumitAuthorizationService(
            CurrentUserResolver currentUser,
            VirtualDbRepository vdbs,
            L0CatalogRepository l0Catalogs,
            IbmiConnectionProfileRepository connections) {
        this.currentUser = currentUser;
        this.vdbs = vdbs;
        this.l0Catalogs = l0Catalogs;
        this.connections = connections;
    }

    @Override
    public boolean canUseVdb(Authentication auth, UUID vdbId) {
        VirtualDb vdb = requireVdb(vdbId);
        if (currentUser.isAdmin(auth)) return true;
        UUID userId = currentUser.requireUserId(auth);
        return vdb.ownerUserId().equals(userId) || vdb.visibility() == Visibility.PUBLIC;
    }

    @Override
    public boolean canViewVdb(Authentication auth, UUID vdbId) {
        return canUseVdb(auth, vdbId);
    }

    @Override
    public boolean canEditVdb(Authentication auth, UUID vdbId) {
        VirtualDb vdb = requireVdb(vdbId);
        if (currentUser.isAdmin(auth)) return true;
        UUID userId = currentUser.requireUserId(auth);
        return vdb.ownerUserId().equals(userId);
    }

    @Override
    public boolean canDeleteVdb(Authentication auth, UUID vdbId) {
        return canEditVdb(auth, vdbId);
    }

    @Override
    public boolean canPublishVdb(Authentication auth, UUID vdbId) {
        return canEditVdb(auth, vdbId);
    }

    @Override
    public boolean canCloneVdb(Authentication auth, UUID vdbId) {
        return canViewVdb(auth, vdbId);
    }

    @Override
    public boolean canUseConnection(Authentication auth, UUID connectionProfileId) {
        if (currentUser.isAdmin(auth)) return false;
        UUID userId = currentUser.requireUserId(auth);
        return connections.existsByIdAndOwnerUserId(connectionProfileId, userId);
    }

    @Override
    public boolean canAuthorFunctionPack(Authentication auth) {
        return currentUser.isAdmin(auth);
    }

    private VirtualDb requireVdb(UUID id) {
        return vdbs.findById(id).orElseThrow(() -> new IllegalArgumentException("Unknown VDB"));
    }

    // L0 catalog methods are implemented with the matrix in section 7.3.
}
```

### 12.5 Method guard examples

```java
package com.leumitdb.vdb.api;

import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vdbs")
public class VirtualDbController {
    private final VirtualDbService service;

    public VirtualDbController(VirtualDbService service) {
        this.service = service;
    }

    @GetMapping("/{vdbId}")
    @PreAuthorize("@leumitAuthz.canViewVdb(authentication, #vdbId)")
    public VirtualDbDto get(@PathVariable UUID vdbId) {
        return service.get(vdbId);
    }

    @PostMapping("/{vdbId}/draft/ddl")
    @PreAuthorize("@leumitAuthz.canEditVdb(authentication, #vdbId)")
    public DraftValidationDto updateDdl(@PathVariable UUID vdbId, @RequestBody UpdateDdlRequest request) {
        return service.updateDraftDdl(vdbId, request);
    }

    @PostMapping("/{vdbId}/apply")
    @PreAuthorize("@leumitAuthz.canPublishVdb(authentication, #vdbId)")
    public VirtualDbVersionDto apply(@PathVariable UUID vdbId) {
        return service.apply(vdbId);
    }

    @PostMapping("/{vdbId}/clone")
    @PreAuthorize("@leumitAuthz.canCloneVdb(authentication, #vdbId)")
    public VirtualDbDto clone(@PathVariable UUID vdbId, @RequestBody CloneVdbRequest request) {
        return service.cloneForCurrentUser(vdbId, request);
    }
}
```

---

## 13. Admin user management API

### 13.1 Endpoints

```text
GET    /api/admin/users
POST   /api/admin/users
GET    /api/admin/users/{userId}
PATCH  /api/admin/users/{userId}
POST   /api/admin/users/{userId}/reset-password
POST   /api/admin/users/{userId}/enable
POST   /api/admin/users/{userId}/disable
POST   /api/admin/users/{userId}/grant-admin
POST   /api/admin/users/{userId}/revoke-admin
```

All endpoints require `ROLE_ADMIN`.

### 13.2 Controller template

```java
package com.leumitdb.auth.api;

import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final AdminUserService users;

    public AdminUserController(AdminUserService users) {
        this.users = users;
    }

    @PostMapping
    public LeumitUserDto create(@RequestBody CreateUserRequest request) {
        return users.createUser(request);
    }

    @PostMapping("/{userId}/reset-password")
    public void resetPassword(@PathVariable UUID userId, @RequestBody ResetPasswordRequest request) {
        users.resetPassword(userId, request.newPassword());
    }

    @PostMapping("/{userId}/enable")
    public void enable(@PathVariable UUID userId) {
        users.setEnabled(userId, true);
    }

    @PostMapping("/{userId}/disable")
    public void disable(@PathVariable UUID userId) {
        users.setEnabled(userId, false);
    }

    @PostMapping("/{userId}/grant-admin")
    public void grantAdmin(@PathVariable UUID userId) {
        users.setAdmin(userId, true);
    }

    @PostMapping("/{userId}/revoke-admin")
    public void revokeAdmin(@PathVariable UUID userId) {
        users.setAdmin(userId, false);
    }
}
```

### 13.3 Service template

```java
package com.leumitdb.auth.service;

import com.leumitdb.auth.model.LeumitUser;
import com.leumitdb.auth.store.LeumitUserRepository;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {
    private final LeumitUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(LeumitUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public LeumitUserDto createUser(CreateUserRequest request) {
        if (users.existsByUsernameIgnoreCase(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        LeumitUser user = new LeumitUser(
            UUID.randomUUID(),
            request.username(),
            passwordEncoder.encode(request.temporaryPassword()),
            true,
            request.admin()
        );
        return LeumitUserDto.from(users.save(user));
    }

    @Transactional
    public void resetPassword(UUID userId, String newPassword) {
        LeumitUser user = users.findById(userId).orElseThrow();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    @Transactional
    public void setEnabled(UUID userId, boolean enabled) {
        LeumitUser user = users.findById(userId).orElseThrow();
        user.setEnabled(enabled);
    }

    @Transactional
    public void setAdmin(UUID userId, boolean admin) {
        LeumitUser user = users.findById(userId).orElseThrow();
        user.setAdmin(admin);
    }
}
```

---

## 14. IBM i connection profile access

### 14.1 Resolver rule

```java
package com.leumitdb.ibmi.service;

import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class UserConnectionResolver {
    private final CurrentUserResolver currentUser;
    private final IbmiConnectionProfileRepository profiles;

    public UserConnectionResolver(CurrentUserResolver currentUser, IbmiConnectionProfileRepository profiles) {
        this.currentUser = currentUser;
        this.profiles = profiles;
    }

    public IbmiConnectionProfile resolveByUserScopedName(Authentication auth, String name) {
        UUID userId = currentUser.requireUserId(auth);
        return profiles.findByOwnerUserIdAndNameIgnoreCase(userId, name)
            .orElseThrow(() -> new IllegalArgumentException("No connection with this name for current user"));
    }

    public IbmiConnectionProfile resolveById(Authentication auth, UUID connectionId) {
        UUID userId = currentUser.requireUserId(auth);
        return profiles.findByIdAndOwnerUserId(connectionId, userId)
            .orElseThrow(() -> new IllegalArgumentException("No connection with this id for current user"));
    }
}
```

### 14.2 Avatica binding rule

```java
public record AvaticaBindingRequest(
    UUID vdbId,
    String connectionName,
    UUID connectionId
) {}
```

Validation:

```java
if (request.connectionName() != null && request.connectionId() != null) {
    throw new IllegalArgumentException("Specify connectionName or connectionId, not both");
}
```

Resolution:

```text
connectionId supplied -> resolve by current user + UUID
connectionName supplied -> resolve by current user + display name
none supplied -> use current user's default connection for the VDB source slot, if configured
```

---

## 15. Avatica guard template

```java
package com.leumitdb.avatica;

import com.leumitdb.ibmi.service.UserConnectionResolver;
import com.leumitdb.securityz.LeumitAuthorizationService;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AvaticaAccessGuard {
    private final LeumitAuthorizationService authz;
    private final UserConnectionResolver connections;
    private final VdbRuntimeManager runtimes;

    public AvaticaAccessGuard(
            LeumitAuthorizationService authz,
            UserConnectionResolver connections,
            VdbRuntimeManager runtimes) {
        this.authz = authz;
        this.connections = connections;
        this.runtimes = runtimes;
    }

    public RunningVdbSession openSession(Authentication auth, UUID vdbId, AvaticaConnectionSelector selector) {
        if (!authz.canUseVdb(auth, vdbId)) {
            throw new AccessDeniedException("VDB is not usable by current user");
        }

        IbmiConnectionProfile profile = selector.connectionId() != null
            ? connections.resolveById(auth, selector.connectionId())
            : connections.resolveByUserScopedName(auth, selector.connectionName());

        return runtimes.openSession(vdbId, profile.id(), auth);
    }
}
```

Session record:

```java
public record RunningVdbSession(
    UUID sessionId,
    UUID userId,
    UUID vdbId,
    UUID virtualDbVersionId,
    UUID connectionProfileId
) {}
```

---

## 16. Explorer visibility rules

### 16.1 Connections activity

Explorer sections:

```text
Connections
  My IBM i Connections
```

Rules:

- users see only their own connection profiles
- admins can open admin user management separately
- admins do not browse all user connection secrets in the normal connection explorer

### 16.2 Catalogs activity

Explorer sections:

```text
Catalogs
  Default
    Default L0 Catalog
  Users
    {username}
      published user-defined L0 catalogs
  My Drafts
    private owner/admin L0 drafts
  Admin
    default catalog editor
    drop/retire tools
```

Rules:

- published user L0 catalogs are visible under the owner's username
- drafts are owner/admin only
- default L0 catalog is visible to all and editable only by admin

### 16.3 Calcite activity

Explorer sections:

```text
Calcite
  My VDBs
    private VDBs
    public VDBs owned by me
  Other Visible VDBs
    public VDBs owned by others
  Running
    my active Avatica sessions
```

Rules:

- public VDBs owned by others appear under `Other Visible VDBs`
- private VDBs owned by others are not listed
- drafts owned by others are not listed
- public VDBs can be opened read-only by other users
- public VDBs can be queried through Avatica by other users with their own IBM i connection profile

---

## 17. UI permission DTO

Backend response:

```json
{
  "objectType": "VDB",
  "objectId": "00000000-0000-0000-0000-000000000001",
  "actions": {
    "list": true,
    "view": true,
    "use": true,
    "clone": true,
    "edit": false,
    "delete": false,
    "publish": false
  }
}
```

Frontend rule:

```text
Permission DTO controls command visibility and disabled state.
Backend authorization remains final for every mutation and runtime action.
```

---

## 18. Future Active Directory note

Active Directory is not implemented in this phase.

Future implementation path:

```text
Keep LeumitDB user UUIDs stable.
Add AD authentication provider later.
Map AD login identity to existing LeumitDB user UUID.
Keep LeumitDB authorization rules unchanged.
Use AD group membership only to set admin flag or coarse login eligibility.
```

No Azure, Entra, OAuth, OIDC, SAML, Keycloak, or AD code is added to this specification.

---

## 19. Acceptance criteria

### 19.1 Authentication

- A user can log in with username/password.
- A disabled user cannot log in.
- Passwords are stored only as encoded hashes.
- Admin can create users.
- Admin can reset passwords.
- Self-registration endpoint does not exist.

### 19.2 Roles

- Regular users receive `ROLE_USER`.
- Admin users receive `ROLE_USER` and `ROLE_ADMIN`.
- Admin-only endpoints reject regular users.

### 19.3 Connection ownership

- User can list only own IBM i connection profiles.
- Two users can both have a connection named `PUB400`.
- Runtime resolution maps `PUB400` to the current user's UUID-owned connection.
- Public VDB execution never uses another user's IBM i password.

### 19.4 L0 catalogs

- Default L0 catalog is visible to all.
- Default L0 catalog is editable only by admin.
- User-defined L0 catalog published version is visible to all.
- User-defined L0 catalog draft is owner/admin only.
- Other users can clone a published user-defined L0 catalog.
- Only admin can drop L0 catalogs.

### 19.5 VDBs

- Private VDB is listed only for owner/admin.
- Public VDB is listed for all authenticated users.
- Public VDB is usable through Avatica by all authenticated users.
- Public VDB is editable only by owner/admin.
- Draft VDB is owner/admin only.
- Applied runtime inherits the active VDB version visibility.

### 19.6 Global metadata pool

- Imported backend facts are deduplicated globally.
- Users cannot browse the global pool directly.
- Public L0 catalog exposes included metadata facts.
- Public L0 catalog exposes no data rows and no credentials.
- Private draft set membership is not visible to other users.

### 19.7 Avatica

- Public VDB query succeeds for another user with that user's own compatible IBM i profile.
- Private VDB query fails for non-owner regular user.
- Connection name is resolved within the authenticated user's connection namespace.
- Avatica session is pinned to user, VDB version, and connection UUID.

---

## 20. Implementation checklist

- Add `leumit_user` table.
- Add `admin` boolean to user model.
- Add `enabled` boolean to user model.
- Add Spring Security configuration.
- Add `LeumitUserDetailsService`.
- Add `LeumitPrincipal` with UUID.
- Add `LeumitAuthorizationService`.
- Add method-level guards on VDB, L0, function, connection, and admin APIs.
- Add user-scoped connection uniqueness.
- Add Avatica access guard.
- Add permission DTO endpoints.
- Add explorer filtering by permission.
- Add admin user management UI.
- Add tests for each acceptance criterion.
