# Requirements Document

## Introduction

This document captures the deployment requirements for migrating the Hotel Booking System from a local WAMP/GlassFish development environment to AccuWeb.Cloud Free Trial hosting. The system is built with Java EE (JSF/PrimeFaces), GlassFish 4.1, and MySQL. The goal is a fully functional cloud deployment accessible via a public URL, with no credit card required for signup.

## Glossary

- **Hotel_Booking_System**: The Java EE web application packaged as a WAR file with context root `/HotelBookingSystem`
- **WAMP**: Local Windows development stack (Apache, MySQL, PHP) running MySQL on `localhost:3306`
- **AccuWeb_Cloud**: The target PaaS hosting provider (AccuWeb.Cloud Free Trial) providing cPanel, MySQL via phpMyAdmin, and GlassFish 4.1
- **DatabaseConfig**: `src/java/com/hotel/config/DatabaseConfig.java` — the primary JDBC configuration class used by all DAOs
- **DatabaseUpdater**: `src/java/com/hotel/util/DatabaseUpdater.java` — standalone utility class with its own JDBC connection
- **WAR**: Web Application Archive — the deployable artifact produced by the Ant build, located in `/dist/HotelBookingSystem.war`
- **GlassFish_Admin_Console**: The GlassFish web-based administration UI, typically accessible at port 4848 on AccuWeb Cloud
- **cPanel**: AccuWeb Cloud's hosting control panel used to manage databases, users, and hosting resources
- **phpMyAdmin**: Web-based MySQL management tool accessible via cPanel
- **JDBC_Resource**: The JDBC connection pool and resource defined in GlassFish, referenced as `jdbc/HotelBookingDB` in `glassfish-web.xml`
- **schema.sql**: `database/schema.sql` — the full database schema defining rooms, guests, and bookings tables
- **sample_data.sql**: `database/sample_data.sql` — seed data for the hotel rooms and initial records

---

## Requirements

### Requirement 1: Database Export from Local WAMP

**User Story:** As a developer, I want to export the local MySQL database from WAMP, so that I can migrate the full schema and data to AccuWeb Cloud.

#### Acceptance Criteria

1. WHEN the developer runs a database export, THE Hotel_Booking_System SHALL produce a complete SQL dump file containing all table definitions from `schema.sql`
2. WHEN the export is complete, THE SQL dump file SHALL include all data rows currently present in the local `hotel_booking` database
3. IF the developer uses phpMyAdmin on WAMP for export, THEN THE export tool SHALL produce a `.sql` file compatible with MySQL 5.x import
4. THE SQL dump file SHALL include `CREATE TABLE IF NOT EXISTS` statements to prevent import errors on a fresh database

---

### Requirement 2: Database Creation and Import on AccuWeb Cloud

**User Story:** As a developer, I want to create a MySQL database and user on AccuWeb Cloud and import the schema, so that the cloud application has a properly initialized database.

#### Acceptance Criteria

1. WHEN the developer logs into AccuWeb cPanel, THE cPanel interface SHALL provide a MySQL Databases tool to create a new database named `hotel_booking_db`
2. WHEN the developer creates a MySQL user on AccuWeb cPanel, THE cPanel interface SHALL allow setting a strong password for the new user (e.g., `hotel_user`)
3. WHEN the developer assigns the user to the database, THE cPanel MySQL tool SHALL grant ALL PRIVILEGES on `hotel_booking_db` to `hotel_user`
4. WHEN the developer opens phpMyAdmin via cPanel, THE phpMyAdmin interface SHALL allow importing the SQL dump file into `hotel_booking_db`
5. IF the SQL dump file exceeds phpMyAdmin's upload size limit, THEN THE developer SHALL split the import into schema and data files separately (`schema.sql` then `sample_data.sql`)
6. WHEN the import completes, THE `hotel_booking_db` database SHALL contain all tables defined in `schema.sql` with data from `sample_data.sql`

---

### Requirement 3: Update JDBC Connection String in DatabaseConfig.java

**User Story:** As a developer, I want to update the hardcoded localhost JDBC URL in DatabaseConfig.java, so that the application connects to the AccuWeb Cloud MySQL instance instead of the local WAMP server.

#### Acceptance Criteria

1. THE DatabaseConfig SHALL replace the value of `DB_URL` from `jdbc:mysql://localhost:3306/hotel_booking` to `jdbc:mysql://your-accuweb-mysql-host:3306/hotel_booking_db?zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true`
2. THE DatabaseConfig SHALL replace the value of `DB_USER` from `root` to the AccuWeb Cloud MySQL username (e.g., `hotel_user`)
3. THE DatabaseConfig SHALL replace the value of `DB_PASSWORD` from an empty string to the AccuWeb Cloud MySQL password (e.g., `YourPassword123`)
4. WHEN the updated DatabaseConfig is compiled and deployed, THE Hotel_Booking_System SHALL successfully open a JDBC connection to the AccuWeb Cloud MySQL host
5. IF the AccuWeb Cloud MySQL hostname is not yet known, THEN THE developer SHALL use the placeholder `your-accuweb-mysql-host` until the actual hostname is retrieved from cPanel

---

### Requirement 4: Update JDBC Connection String in DatabaseUpdater.java

**User Story:** As a developer, I want to update the hardcoded localhost JDBC URL in DatabaseUpdater.java, so that the standalone utility also targets the cloud database.

#### Acceptance Criteria

1. THE DatabaseUpdater SHALL replace the value of `DB_URL` from `jdbc:mysql://localhost:3306/hotel_booking` to `jdbc:mysql://your-accuweb-mysql-host:3306/hotel_booking_db`
2. THE DatabaseUpdater SHALL replace the value of `DB_USER` from `root` to the AccuWeb Cloud MySQL username
3. THE DatabaseUpdater SHALL replace the value of `DB_PASSWORD` from an empty string to the AccuWeb Cloud MySQL password
4. WHEN DatabaseUpdater.java is updated, THE values SHALL match exactly the credentials used in DatabaseConfig.java to ensure consistency

---

### Requirement 5: Update web.xml for Production

**User Story:** As a developer, I want to update web.xml configuration for production deployment, so that the application runs securely and efficiently on AccuWeb Cloud.

#### Acceptance Criteria

1. THE web.xml SHALL change the `javax.faces.PROJECT_STAGE` context parameter value from `Development` to `Production`
2. THE web.xml SHALL change the session cookie `<secure>` flag from `false` to `true`
3. WHEN `PROJECT_STAGE` is set to `Production`, THE Hotel_Booking_System SHALL disable JSF development-mode features such as verbose error pages and resource reloading
4. WHEN the session cookie `secure` flag is `true`, THE Hotel_Booking_System SHALL only transmit session cookies over HTTPS connections

---

### Requirement 6: Build the WAR File Using NetBeans/Ant

**User Story:** As a developer, I want to build a clean WAR file using NetBeans and Ant, so that all code changes are compiled and packaged into a deployable artifact.

#### Acceptance Criteria

1. WHEN the developer runs "Clean and Build Project" in NetBeans 8.2, THE Ant build tool SHALL compile all Java source files under `src/java/`
2. WHEN the build completes successfully, THE Ant build tool SHALL produce `HotelBookingSystem.war` in the `/dist` directory
3. THE WAR file SHALL include `mysql-connector-java-5.1.49.jar` in `WEB-INF/lib` (already present — no separate upload needed)
4. THE WAR file SHALL include the updated `DatabaseConfig.class`, `DatabaseUpdater.class`, and `web.xml` reflecting all changes from Requirements 3, 4, and 5
5. IF the build produces compilation errors, THEN THE developer SHALL resolve them before proceeding to deployment
6. WHEN the WAR is built, THE context root SHALL remain `/HotelBookingSystem` as defined in `glassfish-web.xml`

---

### Requirement 7: Deploy WAR to GlassFish on AccuWeb Cloud

**User Story:** As a developer, I want to deploy the WAR file to GlassFish on AccuWeb Cloud via the Admin Console, so that the application is accessible at a public URL.

#### Acceptance Criteria

1. WHEN the developer accesses the GlassFish Admin Console on AccuWeb Cloud, THE Admin Console SHALL be reachable via the URL provided in cPanel (typically on port 4848)
2. WHEN the developer navigates to Applications > Deploy in the GlassFish Admin Console, THE console SHALL provide a file upload interface to select the WAR file
3. WHEN the WAR file is uploaded and deployed, THE GlassFish_Admin_Console SHALL report a successful deployment status
4. WHEN deployment succeeds, THE Hotel_Booking_System SHALL be accessible at `http://<accuweb-domain>/HotelBookingSystem`
5. IF a previous version of the application is already deployed, THEN THE developer SHALL undeploy it before deploying the new WAR to avoid conflicts
6. WHERE the AccuWeb Free Trial provides GlassFish 4.1, THE Hotel_Booking_System SHALL deploy without requiring any additional GlassFish configuration beyond the WAR upload

---

### Requirement 8: End-to-End Verification

**User Story:** As a developer, I want to verify the deployed application works end-to-end, so that I can confirm the migration was successful before a presentation or demo.

#### Acceptance Criteria

1. WHEN the developer navigates to `http://<accuweb-domain>/HotelBookingSystem`, THE Hotel_Booking_System SHALL load the home page without HTTP 404 or 500 errors
2. WHEN the home page loads, THE Hotel_Booking_System SHALL display hotel room listings retrieved from the AccuWeb Cloud MySQL database
3. WHEN a user submits a booking form, THE Hotel_Booking_System SHALL persist the booking record to the `hotel_booking_db` database on AccuWeb Cloud
4. IF the application fails to connect to the database, THEN THE Hotel_Booking_System SHALL display a meaningful error rather than a blank page
5. WHEN the application is running in Production stage, THE Hotel_Booking_System SHALL NOT expose stack traces or internal error details to end users
