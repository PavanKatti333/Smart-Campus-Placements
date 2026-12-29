# Smart Campus Placements | Render Free + TiDB Cloud Starter

This deployment copy contains the Spring Boot sources and the built React UI. Your Windows project stays separate. Use fictional data for a supervised review. The recruiter account sees all demo applicants.

1. Create an empty MySQL-compatible TiDB Cloud Starter instance with no spending limit enabled and no payment method. Use its Connect screen to find the hostname, port, username with prefix and password. Use the test database on this new instance only, or adjust MYSQLDATABASE to an empty database you created. Change MYSQLPORT if needed.
2. Put this directory's contents in a private Git repository. Dockerfile, pom.xml and render.yaml belong at the root. Keep credentials out of Git.
3. In Render, create a Blueprint from the repo. Check the free instance selection. Set MYSQLHOST to the hostname only, MYSQLUSER to the full username and MYSQLPASSWORD to the database password. Enter secrets directly in Render. Stop if prompted for a paid plan.
4. Once live, check /healthz for ok. Open the assigned HTTPS link in a private window. Use review and the generated REVIEW_PASSWORD at the browser prompt. In the portal, use admin@campus.test, student@campus.test or recruiter@campus.test with the corresponding ADMIN_PASSWORD, STUDENT_PASSWORD or RECRUITER_PASSWORD from the Render environment. The three app passwords seed once on an empty user table. Keep these variables stable during redeploys.
5. Register a test student, submit an application and refresh after a restart to verify persistence. No laptop data is imported. Keep the local MySQL edition available for offline presentations.
