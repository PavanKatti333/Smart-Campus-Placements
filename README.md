# Smart Campus Placements

Final-year placement management project with student, recruiter and placement officer dashboards. Students can check eligibility, apply, follow interviews and respond to offers. Recruiters manage candidates. Placement officers manage jobs and review placement analytics.

## Project layout

- `frontend/` contains the uploaded React and Vite source.
- `src/main/resources/static/` contains the matching prebuilt website from the Windows project.
- `src/main/java/` contains the Spring Boot API and the hosted demo login configuration.
- `Dockerfile` builds the Java 21 application with Maven. The Render Blueprint uses the free web service plan.

## Run the hosted edition

Configure a dedicated MySQL-compatible database with verified TLS. Set MYSQLHOST, MYSQLPORT, MYSQLDATABASE, MYSQLUSER and MYSQLPASSWORD in the host's environment. Use separate random 16–64 character printable ASCII values without spaces for STUDENT_PASSWORD, RECRUITER_PASSWORD and ADMIN_PASSWORD. Keep these out of Git.

With JDK 21 and Maven installed, run `mvn spring-boot:run`. Configure HTTPS in front of the app for secure session cookies. PORT defaults to 8080. The health endpoint is `/healthz`.

The homepage opens publicly. Select Sign In / Register to access the portal. New registrations receive the student role. The portal accounts are `student@campus.test`, `recruiter@campus.test` and `admin@campus.test`. Each uses its corresponding role password. Startup checks these three demo accounts and synchronizes their passwords. Use fictional data for demonstrations.

## Updating the UI

Run `npm ci` and `npm run build` inside frontend with Node 24. Replace the files in src/main/resources/static with the contents of frontend/dist before committing. Render deploys from the render-free branch. Keep the same tested release on main.
