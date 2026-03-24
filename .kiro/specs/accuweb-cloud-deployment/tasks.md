# Implementation Plan: AccuWeb Cloud Deployment

## Overview

Sequential deployment tasks to migrate the Hotel Booking System from local WAMP/GlassFish to AccuWeb.Cloud Free Trial. Tasks are grouped into four phases: database migration, code changes, WAR build, and deployment/verification. Each task includes a "Why" note for interview and presentation purposes.

## Tasks

- [ ] 1. Phase 1 — Database Migration

  - [x] 1.1 Export the hotel_booking database from local WAMP
    - Open phpMyAdmin on WAMP at `http://localhost/phpmyadmin`
    - Select the `hotel_booking` database
    - Click Export → Quick → Format: SQL → Go
    - Save the resulting `.sql` file (e.g., `hotel_booking_dump.sql`)
    - Alternatively, run from command line: `mysqldump -u root hotel_booking > hotel_booking_dump.sql`
    - **Why:** The cloud MySQL instance starts empty. We need a complete snapshot of the local schema and data to recreate the database on AccuWeb. The dump captures all `CREATE TABLE` and `INSERT` statements in one file.
    - _Requirements: 1.1, 1.2, 1.4_

  - [x] 1.2 Create the database and user on AccuWeb Cloud via cPanel
    - Log into AccuWeb cPanel (URL provided in your signup email)
    - Go to **MySQL Databases**
    - Create a new database named `hotel_booking_db`
    - Create a new MySQL user named `hotel_user` with a strong password (e.g., `YourPassword123`)
    - Under "Add User to Database", assign `hotel_user` to `hotel_booking_db` with **ALL PRIVILEGES**
    - Note the MySQL hostname shown at the top of the MySQL Databases page — you will need it in Phase 2
    - **Why:** AccuWeb Cloud does not allow using `root` with no password like WAMP does. cPanel enforces named users with passwords for security. The hostname is needed because MySQL is not on `localhost` — it runs on a separate managed server.
    - _Requirements: 2.1, 2.2, 2.3_

  - [ ] 1.3 Import the SQL dump into AccuWeb Cloud MySQL via phpMyAdmin
    - In cPanel, open **phpMyAdmin**
    - Select the `hotel_booking_db` database from the left panel
    - Click **Import** → Choose File → select `hotel_booking_dump.sql` → Go
    - If the file is too large: import `database/schema.sql` first, then `database/sample_data.sql` separately
    - After import, verify the tables exist by browsing the database in phpMyAdmin
    - **Why:** The application's DAOs expect specific tables (`rooms`, `guests`, `bookings`, etc.) to exist. Without the schema, every database call will throw a `Table not found` SQL error. The sample data ensures the home page shows room listings immediately.
    - _Requirements: 2.4, 2.5, 2.6_

- [ ] 2. Phase 2 — Code Changes

  - [ ] 2.1 Update DatabaseConfig.java with AccuWeb Cloud credentials
    - Open `src/java/com/hotel/config/DatabaseConfig.java` in NetBeans
    - Replace the three constants as follows:
      ```java
      // BEFORE
      private static final String DB_URL = "jdbc:mysql://localhost:3306/hotel_booking?zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true";
      private static final String DB_USER = "root";
      private static final String DB_PASSWORD = "";

      // AFTER
      private static final String DB_URL = "jdbc:mysql://your-accuweb-mysql-host:3306/hotel_booking_db?zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true";
      private static final String DB_USER = "hotel_user";
      private static final String DB_PASSWORD = "YourPassword123";
      ```
    - Replace `your-accuweb-mysql-host` with the actual hostname from cPanel (Task 1.2)
    - Replace `hotel_user` and `YourPassword123` with your actual AccuWeb credentials
    - Save the file
    - **Why:** This is the primary connection factory for all DAO classes. Every database read/write in the application goes through this class. Without this change, every page that touches the database will fail with a `Communications link failure` because `localhost:3306` is unreachable from AccuWeb's servers.
    - _Requirements: 3.1, 3.2, 3.3_

  - [ ] 2.2 Update DatabaseUpdater.java with AccuWeb Cloud credentials
    - Open `src/java/com/hotel/util/DatabaseUpdater.java` in NetBeans
    - Replace the three constants:
      ```java
      // BEFORE
      private static final String DB_URL = "jdbc:mysql://localhost:3306/hotel_booking";
      private static final String DB_USER = "root";
      private static final String DB_PASSWORD = "";

      // AFTER
      private static final String DB_URL = "jdbc:mysql://your-accuweb-mysql-host:3306/hotel_booking_db";
      private static final String DB_USER = "hotel_user";
      private static final String DB_PASSWORD = "YourPassword123";
      ```
    - Use the exact same hostname, username, and password as in Task 2.1
    - Save the file
    - **Why:** DatabaseUpdater has its own hardcoded connection string separate from DatabaseConfig. If left pointing to localhost, any invocation of this utility on the cloud server would fail. Keeping both files in sync prevents credential drift (Design Property 1).
    - _Requirements: 4.1, 4.2, 4.3, 4.4_

  - [ ] 2.3 Update web.xml for production configuration
    - Open `web/WEB-INF/web.xml` in NetBeans
    - Change `javax.faces.PROJECT_STAGE`:
      ```xml
      <!-- BEFORE -->
      <param-value>Development</param-value>

      <!-- AFTER -->
      <param-value>Production</param-value>
      ```
    - Change the session cookie secure flag:
      ```xml
      <!-- BEFORE -->
      <secure>false</secure>

      <!-- AFTER -->
      <secure>true</secure>
      ```
    - Save the file
    - **Why (PROJECT_STAGE):** JSF Development mode exposes full stack traces and internal error details to the browser. In a public deployment, this leaks implementation details and is a security risk. Production mode suppresses these and enables resource caching for better performance.
    - **Why (secure cookie):** With `secure=false`, the session ID cookie is sent over plain HTTP, making it interceptable. Setting it to `true` ensures the cookie only travels over HTTPS. Note: if AccuWeb Free Trial does not provide HTTPS, temporarily revert this to `false` until HTTPS is confirmed.
    - _Requirements: 5.1, 5.2, 5.3, 5.4_

- [ ] 3. Checkpoint — Verify code changes before building
  - In NetBeans, right-click each modified file and check for red error markers
  - Confirm `DatabaseConfig.java` has no `localhost` in the DB_URL string
  - Confirm `DatabaseUpdater.java` credentials match `DatabaseConfig.java` exactly
  - Confirm `web.xml` shows `Production` and `<secure>true</secure>`
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 4. Phase 3 — Build the WAR File

  - [ ] 4.1 Clean and build the WAR in NetBeans
    - In NetBeans, right-click the project → **Clean and Build**
    - Wait for the build to complete — the Output window should show `BUILD SUCCESSFUL`
    - Verify the WAR file exists at `dist/HotelBookingSystem.war`
    - Check the file size is non-zero (a valid WAR is typically several MB)
    - **Why:** "Clean" removes all previously compiled `.class` files, ensuring the build starts fresh. "Build" recompiles everything and packages it into the WAR. This guarantees the updated `DatabaseConfig.class` and `DatabaseUpdater.class` (with cloud credentials) are included, not stale local versions.
    - _Requirements: 6.1, 6.2_

  - [ ]* 4.2 Verify WAR contents include required files
    - Open a terminal and run: `jar tf dist/HotelBookingSystem.war | findstr /i "mysql-connector\|DatabaseConfig\|DatabaseUpdater\|web.xml\|glassfish-web.xml"`
    - Confirm the output includes:
      - `WEB-INF/lib/mysql-connector-java-5.1.49.jar`
      - `WEB-INF/classes/com/hotel/config/DatabaseConfig.class`
      - `WEB-INF/classes/com/hotel/util/DatabaseUpdater.class`
      - `WEB-INF/web.xml`
      - `WEB-INF/glassfish-web.xml`
    - **Why:** The mysql-connector JAR must be inside the WAR — GlassFish on AccuWeb does not have it pre-installed. Verifying WAR contents catches packaging errors before upload (Design Property 2, 3).
    - _Requirements: 6.3, 6.4, 6.6_

- [ ] 5. Phase 4 — Deploy to AccuWeb GlassFish

  - [ ] 5.1 Log into the AccuWeb GlassFish Admin Console
    - Use the GlassFish Admin Console URL from your AccuWeb signup email (typically `http://<your-domain>:4848`)
    - Log in with the GlassFish admin credentials provided by AccuWeb
    - **Why:** The GlassFish Admin Console is the web-based management interface for deploying, undeploying, and monitoring Java EE applications. It is the standard way to deploy WAR files to a remote GlassFish instance without command-line access.
    - _Requirements: 7.1_

  - [ ] 5.2 Undeploy any existing version of the application
    - In the Admin Console, go to **Applications**
    - If `HotelBookingSystem` is listed, check its checkbox and click **Undeploy**
    - Wait for the undeploy to complete
    - **Why:** Deploying over an existing application can cause class loader conflicts or stale cached resources. A clean undeploy + redeploy ensures the new WAR is loaded fresh.
    - _Requirements: 7.5_

  - [ ] 5.3 Deploy the new WAR file
    - In the Admin Console, go to **Applications** → **Deploy**
    - Click **Choose File** and select `dist/HotelBookingSystem.war`
    - Set the Application Name to `HotelBookingSystem` (if not auto-detected)
    - Set the Context Root to `/HotelBookingSystem` (if not auto-detected from `glassfish-web.xml`)
    - Click **OK** to deploy
    - Wait for the deployment status to show **Running**
    - **Why:** This uploads the WAR to GlassFish, which extracts it, loads the classes, and starts the application. The context root `/HotelBookingSystem` determines the URL path where the app is accessible.
    - _Requirements: 7.2, 7.3, 7.6_

- [ ] 6. Checkpoint — Verify deployment status
  - In the GlassFish Admin Console, confirm `HotelBookingSystem` shows status **Running**
  - Check the GlassFish server log (Admin Console → Monitoring → Log Viewer) for any `SEVERE` errors
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 7. Phase 4 — End-to-End Verification

  - [ ] 7.1 Verify the application home page loads
    - Open a browser and navigate to `http://<your-accuweb-domain>/HotelBookingSystem`
    - Confirm the page loads without HTTP 404 (Not Found) or HTTP 500 (Server Error)
    - Confirm hotel room listings are displayed (pulled from AccuWeb MySQL)
    - **Why:** A 404 means the WAR was not deployed or the context root is wrong. A 500 means the application started but encountered a runtime error — most likely a JDBC connection failure. Room listings appearing confirms the full stack is working: GlassFish → DatabaseConfig → AccuWeb MySQL → hotel_booking_db.
    - _Requirements: 8.1, 8.2_

  - [ ] 7.2 Verify booking persistence (round-trip test)
    - Navigate to the booking form in the application
    - Submit a test booking with a guest name, room selection, and dates
    - Open phpMyAdmin on AccuWeb and browse the `bookings` table
    - Confirm the submitted booking record appears with the correct values
    - **Why:** This validates the full write path: browser → JSF managed bean → DAO → DatabaseConfig → AccuWeb MySQL. It confirms the JDBC credentials are correct and the database has write permissions. This is the most important end-to-end test (Design Property 4).
    - _Requirements: 8.3_

  - [ ]* 7.3 Verify error handling with wrong credentials (optional smoke test)
    - Temporarily change `DB_PASSWORD` in `DatabaseConfig.java` to a wrong value, rebuild, and redeploy
    - Navigate to the home page and confirm a user-friendly error message appears (not a raw stack trace)
    - Revert the password, rebuild, and redeploy
    - **Why:** Confirms that `PROJECT_STAGE=Production` is working correctly — JSF should suppress stack traces and show a generic error page. This is important for the presentation to demonstrate security awareness.
    - _Requirements: 8.4, 8.5_

- [ ] 8. Final Checkpoint — Deployment complete
  - Confirm the public URL loads the home page with room data
  - Confirm a test booking persists to the cloud database
  - Confirm no stack traces are visible in the browser
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for a faster deployment
- Replace all placeholder values (`your-accuweb-mysql-host`, `hotel_user`, `YourPassword123`, `hotel_booking_db`) with your actual AccuWeb credentials from cPanel
- The `mysql-connector-java-5.1.49.jar` is already bundled in `web/WEB-INF/lib` — no separate upload to GlassFish is needed
- If AccuWeb Free Trial does not provide HTTPS, keep `<secure>false</secure>` in web.xml until HTTPS is confirmed
- AccuWeb Free Trial signup at `https://www.accuwebhosting.com` requires no credit card
- Design Properties validated by these tasks: Property 1 (Task 2.2), Property 2 (Task 4.2), Property 3 (Task 4.2), Property 4 (Task 7.2), Property 5 (Task 1.3)
