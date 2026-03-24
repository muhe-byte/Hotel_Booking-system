# Design Document: AccuWeb Cloud Deployment

## Overview

This document describes the technical design for migrating the Hotel Booking System from a local WAMP/NetBeans development environment to AccuWeb.Cloud Free Trial hosting. The migration involves four categories of change: database migration, JDBC reconfiguration, WAR packaging, and GlassFish deployment. No new features are added — this is a pure environment promotion from `localhost` to cloud.

The AccuWeb.Cloud Free Trial provides:
- cPanel control panel (for database and hosting management)
- MySQL database via phpMyAdmin
- GlassFish 4.1 application server (Java EE 7 compatible)
- A public domain/subdomain for the hosted application
- No credit card required at signup — suitable for users in Ethiopia

---

## Architecture

### Before: Local WAMP + NetBeans Development

```
┌─────────────────────────────────────────────────────┐
│                  Developer Machine                   │
│                                                     │
│  ┌──────────────┐     JDBC (localhost:3306)         │
│  │  GlassFish   │ ──────────────────────────────►  │
│  │  4.1 (local) │                                   │
│  │              │     ┌──────────────────────────┐  │
│  │  WAR deployed│     │  WAMP MySQL              │  │
│  │  at :8080    │     │  DB: hotel_booking       │  │
│  └──────────────┘     │  User: root / (no pwd)   │  │
│                       └──────────────────────────┘  │
└─────────────────────────────────────────────────────┘
```

### After: AccuWeb.Cloud PaaS

```
┌──────────────────────────────────────────────────────────────┐
│                     AccuWeb.Cloud                            │
│                                                              │
│  ┌──────────────────────┐    JDBC (mysql-host:3306)         │
│  │  GlassFish 4.1       │ ──────────────────────────────►  │
│  │  (AccuWeb managed)   │                                   │
│  │                      │    ┌──────────────────────────┐   │
│  │  WAR deployed via    │    │  AccuWeb MySQL           │   │
│  │  Admin Console :4848 │    │  DB: hotel_booking_db    │   │
│  │                      │    │  User: hotel_user        │   │
│  │  Public URL:         │    │  Pwd: YourPassword123    │   │
│  │  http://<domain>/    │    └──────────────────────────┘   │
│  │  HotelBookingSystem  │                                   │
│  └──────────────────────┘                                   │
│                                                              │
│  ┌──────────────────────┐                                   │
│  │  cPanel              │                                   │
│  │  - MySQL Databases   │                                   │
│  │  - phpMyAdmin        │                                   │
│  │  - File Manager      │                                   │
│  └──────────────────────┘                                   │
└──────────────────────────────────────────────────────────────┘
```

### Key Architectural Differences

| Aspect | Local (WAMP) | AccuWeb Cloud |
|---|---|---|
| MySQL host | `localhost` | AccuWeb-provided hostname |
| MySQL user | `root` | `hotel_user` (named user) |
| MySQL password | *(empty)* | Strong password |
| DB name | `hotel_booking` | `hotel_booking_db` |
| GlassFish access | `localhost:4848` | AccuWeb Admin Console URL |
| App URL | `localhost:8080/HotelBookingSystem` | `http://<domain>/HotelBookingSystem` |
| PROJECT_STAGE | `Development` | `Production` |
| Session cookie secure | `false` | `true` |

---

## Components and Interfaces

### 1. DatabaseConfig.java (Primary JDBC Configuration)

**Role:** Central JDBC connection factory used by all DAO classes in the application. Every database operation in the Hotel Booking System flows through this class.

**Why it must change:** The hardcoded `localhost` URL and `root`/empty-password credentials are only valid on the developer's machine. On AccuWeb Cloud, MySQL runs on a separate managed host with a named user and password enforced by cPanel.

**File path:** `src/java/com/hotel/config/DatabaseConfig.java`

---

### 2. DatabaseUpdater.java (Standalone Utility)

**Role:** A standalone utility class with its own JDBC connection string, used for database schema updates or data migrations. It does not share the connection from DatabaseConfig.

**Why it must change:** Even though this is a utility class, it still contains hardcoded `localhost` references. If it is ever invoked in the cloud environment (e.g., during a schema update), it would fail to connect unless updated.

**File path:** `src/java/com/hotel/util/DatabaseUpdater.java`

---

### 3. web.xml (Deployment Descriptor)

**Role:** Configures the JSF runtime and HTTP session behavior for the application.

**Why it must change:**
- `PROJECT_STAGE=Development` enables JSF debug features (verbose errors, resource reloading) that are a security risk and performance drain in production.
- `secure=false` on the session cookie means the session ID can be transmitted over plain HTTP, which is a security vulnerability.

**File path:** `web/WEB-INF/web.xml`

---

### 4. glassfish-web.xml (GlassFish Deployment Descriptor)

**Role:** Maps the application's JDBC resource reference (`jdbc/HotelBookingDB`) to a GlassFish connection pool, and sets the WAR context root to `/HotelBookingSystem`.

**Note:** This file references `jdbc/__default` as the JNDI resource. On AccuWeb Cloud, the simplest approach is to configure the JDBC connection directly in `DatabaseConfig.java` (direct JDBC, not JNDI lookup), which is already how the application works. The `glassfish-web.xml` JNDI mapping is present but the application's DAOs use `DatabaseConfig.java` directly — so no changes to `glassfish-web.xml` are needed.

---

### 5. mysql-connector-java-5.1.49.jar

**Role:** The MySQL JDBC driver that allows Java code to communicate with MySQL.

**Why no action needed:** This JAR is already bundled inside the WAR at `web/WEB-INF/lib/mysql-connector-java-5.1.49.jar`. When the WAR is deployed to GlassFish on AccuWeb Cloud, the driver is automatically available. There is no need to upload it separately to GlassFish's lib directory.

---

## Data Models

### Local Database → Cloud Database Mapping

| Local | Cloud |
|---|---|
| Database name: `hotel_booking` | Database name: `hotel_booking_db` |
| Schema source: `database/schema.sql` | Imported via phpMyAdmin |
| Seed data: `database/sample_data.sql` | Imported via phpMyAdmin |
| Tables: `rooms`, `guests`, `bookings` (and others per schema) | Same tables, same structure |

### Database Migration Flow

```
WAMP MySQL (localhost)
        │
        │  1. Export via mysqldump or phpMyAdmin Export
        ▼
  hotel_booking_dump.sql
        │
        │  2. Upload to AccuWeb phpMyAdmin
        ▼
AccuWeb MySQL (hotel_booking_db)
        │
        │  3. Tables and data now available in cloud
        ▼
  Application connects via updated JDBC URL
```

---

## Configuration Changes (Before / After)

### Change 1: DatabaseConfig.java

**Why:** The application cannot reach `localhost:3306` from AccuWeb's servers. The cloud MySQL instance has its own hostname, and the `root` user with no password is not available — AccuWeb requires a named user created via cPanel.

**Before:**
```java
// src/java/com/hotel/config/DatabaseConfig.java
private static final String DB_URL = "jdbc:mysql://localhost:3306/hotel_booking?zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = ""; // empty password
```

**After:**
```java
// src/java/com/hotel/config/DatabaseConfig.java
private static final String DB_URL = "jdbc:mysql://your-accuweb-mysql-host:3306/hotel_booking_db?zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true";
private static final String DB_USER = "hotel_user";
private static final String DB_PASSWORD = "YourPassword123";
```

> Replace `your-accuweb-mysql-host`, `hotel_booking_db`, `hotel_user`, and `YourPassword123` with the actual values from your AccuWeb cPanel MySQL section.

---

### Change 2: DatabaseUpdater.java

**Why:** Same reason as DatabaseConfig.java — this class has its own hardcoded localhost reference that must point to the cloud MySQL host.

**Before:**
```java
// src/java/com/hotel/util/DatabaseUpdater.java
private static final String DB_URL = "jdbc:mysql://localhost:3306/hotel_booking";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "";
```

**After:**
```java
// src/java/com/hotel/util/DatabaseUpdater.java
private static final String DB_URL = "jdbc:mysql://your-accuweb-mysql-host:3306/hotel_booking_db";
private static final String DB_USER = "hotel_user";
private static final String DB_PASSWORD = "YourPassword123";
```

---

### Change 3: web.xml — PROJECT_STAGE

**Why:** JSF's `Development` stage enables detailed error pages that expose stack traces, internal class names, and configuration details to end users — a security risk. `Production` stage disables these and enables performance optimizations like resource caching.

**Before:**
```xml
<!-- web/WEB-INF/web.xml -->
<context-param>
    <param-name>javax.faces.PROJECT_STAGE</param-name>
    <param-value>Development</param-value>
</context-param>
```

**After:**
```xml
<!-- web/WEB-INF/web.xml -->
<context-param>
    <param-name>javax.faces.PROJECT_STAGE</param-name>
    <param-value>Production</param-value>
</context-param>
```

---

### Change 4: web.xml — Session Cookie Secure Flag

**Why:** When `secure=false`, the browser will send the session cookie over both HTTP and HTTPS. This means an attacker on the same network could intercept the session ID over plain HTTP. Setting `secure=true` ensures the cookie is only sent over HTTPS, protecting user sessions.

**Before:**
```xml
<!-- web/WEB-INF/web.xml -->
<cookie-config>
    <secure>false</secure>
</cookie-config>
```

**After:**
```xml
<!-- web/WEB-INF/web.xml -->
<cookie-config>
    <secure>true</secure>
</cookie-config>
```

> Note: If AccuWeb Free Trial does not provide HTTPS, you may need to temporarily keep this as `false` to allow login over HTTP. Re-enable it once HTTPS is confirmed working.

---

## AccuWeb Cloud Signup and Setup Notes

### Free Trial Signup (No Credit Card Required)
1. Go to `https://www.accuwebhosting.com` and navigate to Cloud Hosting > Java Cloud Hosting
2. Select the Free Trial plan
3. Complete signup with name and email — no credit card is required
4. You will receive an email with:
   - cPanel login URL and credentials
   - Your assigned subdomain (e.g., `youraccount.accuwebhosting.com`)
   - GlassFish Admin Console URL and credentials

### What AccuWeb cPanel Provides
- **MySQL Databases** tool: Create databases and users, assign privileges
- **phpMyAdmin**: Import/export SQL files, browse tables
- **GlassFish Admin Console**: Deploy, undeploy, and manage WAR applications
- **File Manager**: Upload files if needed

### Finding Your MySQL Hostname
After logging into cPanel, go to **MySQL Databases**. The MySQL hostname is shown at the top of the page (e.g., `mysql.youraccount.accuwebhosting.com` or an IP address). Use this exact value as `your-accuweb-mysql-host` in the JDBC URL.

---

## Error Handling

### JDBC Connection Failures
- If `DatabaseConfig.java` has the wrong hostname, user, or password, GlassFish will throw a `java.sql.SQLException: Communications link failure` at runtime
- The application should display a user-friendly error page rather than a raw stack trace (ensured by setting `PROJECT_STAGE=Production`)
- To diagnose: check GlassFish server logs via the Admin Console under Monitoring > Log Viewer

### WAR Deployment Failures
- If the WAR fails to deploy, check the GlassFish Admin Console deployment log for `ClassNotFoundException` (missing dependency) or `DeploymentException`
- The mysql-connector JAR is already in `WEB-INF/lib`, so driver-related errors should not occur

### phpMyAdmin Import Failures
- If the SQL dump is too large for phpMyAdmin's upload limit, import `schema.sql` first, then `sample_data.sql` separately
- If a table already exists, the `CREATE TABLE IF NOT EXISTS` pattern in the schema prevents errors

### Session Cookie Secure Flag
- If `secure=true` is set but the site is accessed over plain HTTP, users will not be able to log in (cookie will not be sent)
- Temporarily revert to `secure=false` if HTTPS is not yet configured on AccuWeb

---

## Testing Strategy

This deployment spec is validated through manual verification steps rather than automated unit tests, since the changes are configuration-only (no new business logic is introduced).

### Unit Testing
- Not applicable for pure configuration changes
- Existing application unit tests (if any) should continue to pass after the JDBC URL change, provided the cloud database is accessible from the test environment

### Property-Based Testing
- Not applicable for deployment configuration changes

### Manual Verification Checklist
1. After database import: verify table count in phpMyAdmin matches local schema
2. After code changes: verify the three changed files compile without errors in NetBeans
3. After WAR build: verify `dist/HotelBookingSystem.war` exists and its size is reasonable (not empty)
4. After deployment: verify GlassFish Admin Console shows the application as "Running"
5. After deployment: navigate to the public URL and verify the home page loads with room data
6. After deployment: submit a test booking and verify it appears in phpMyAdmin

---

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

For this deployment specification, the "system under test" is the configuration transformation process itself. The properties below describe invariants that must hold after each configuration change.

Property 1: JDBC URL consistency
*For any* deployment environment, the MySQL hostname, database name, username, and password in `DatabaseConfig.java` and `DatabaseUpdater.java` SHALL be identical — no credential drift between the two files.
**Validates: Requirements 3.4, 4.4**

Property 2: No localhost references in production WAR
*For any* WAR file built for cloud deployment, the compiled classes SHALL contain zero occurrences of the string `localhost` in JDBC connection strings.
**Validates: Requirements 3.1, 4.1**

Property 3: PROJECT_STAGE is Production in deployed WAR
*For any* WAR file built for cloud deployment, the `web.xml` inside the WAR SHALL contain `<param-value>Production</param-value>` for the `javax.faces.PROJECT_STAGE` parameter.
**Validates: Requirements 5.1**

Property 4: Database round-trip integrity
*For any* booking record inserted via the application form, querying the `bookings` table in AccuWeb MySQL SHALL return a record with the same guest name, room ID, and dates that were submitted.
**Validates: Requirements 8.3**

Property 5: Schema completeness after import
*For any* table defined in `schema.sql`, that table SHALL exist in `hotel_booking_db` on AccuWeb Cloud after the import step completes.
**Validates: Requirements 2.6**
