# Ecometer

Ecometer is a browser-based carbon-footprint estimator. Users create an account, enter monthly activity, save estimates, and review their history. It is an educational estimate rather than a certified emissions inventory.

Live demo: [ecometer-web-production.up.railway.app](https://ecometer-web-production.up.railway.app)

This web version adapts the calculator from [Simna-Rachel's original Java mini project](https://github.com/Simna-Rachel/Java-mini_project). The browser interface, account system, persistence, and Railway deployment were added for Ecometer.

## Requirements

- Java 21 and Maven 3.9+ to build locally, or Docker Desktop with Compose
- MySQL 8.4 for a non-container local run

## Run locally with Docker

1. Copy `.env.example` to `.env` and replace both sample passwords with strong local-only values.
2. Start the app and database:

   ```powershell
   docker compose up --build
   ```

3. Open [http://localhost:8080](http://localhost:8080) and create an account.
4. Stop the services with `Ctrl+C`; run `docker compose down` to stop them. The MySQL data stays in the `mysql_data` volume. To delete the local database as well, run `docker compose down -v`.

Flyway creates the database tables at startup. Do not use the sample `.env.example` passwords outside a local development machine.

## Build and run without Docker

Create a MySQL 8.4 database and a restricted user, then set these environment variables to your local values: `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, and `COOKIE_SECURE=false`.

Build the executable JAR:

```powershell
mvn -B clean package -DskipTests
```

Run it:

```powershell
java -jar target/ecometer.jar
```

The app listens on port `8080` by default. Set `PORT` to change it. Never commit `.env` files, database credentials, or production secrets.

## Deploy to Railway

Railway is the recommended host for this Java + MySQL app because it can run the Dockerfile and provision a MySQL service in the same project. The app uses Railway's private database networking; Flyway applies schema migrations when the app starts.

The current live instance was deployed from this local repository with Railway CLI and uses a private MySQL service. To update it from this checkout, install the Railway CLI if needed, sign in, link this folder to the existing app service, then upload a deployment:

```powershell
npm install --global @railway/cli
railway login
railway link --project 8cd7b2e1-4cda-4d42-b965-9c6b988ba178 --environment b2d60263-ce69-4e38-8813-a4efcafcd68f --service 31790bcc-29b0-4b08-8a5a-4820eceb9df1
railway up
```

This deploys the contents of the current folder to Railway. It does not push code to GitHub.

1. Create a Railway account and install the CLI from PowerShell:

   ```powershell
   npm install --global @railway/cli
   ```

2. From this repository directory, sign in and create a project:

   ```powershell
   railway login
   railway init
   ```

3. In the Railway project dashboard, add a **MySQL** service. Leave it private. Note the exact MySQL service name shown on the canvas.
4. Back in this repository directory, deploy the local code:

   ```powershell
   railway up
   ```

   Railway builds the root `Dockerfile`. The app service health check is `/actuator/health` and it sleeps when idle to reduce Free-plan usage.

5. In the app service's **Variables** tab, add the following. Replace `MySQL` in the reference expressions with the exact service name from step 3 if it differs:

   ```text
   DATABASE_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?serverTimezone=UTC&sslMode=DISABLED&connectTimeout=5000&socketTimeout=10000
   DATABASE_USERNAME=${{MySQL.MYSQLUSER}}
   DATABASE_PASSWORD=${{MySQL.MYSQLPASSWORD}}
   COOKIE_SECURE=true
   DB_POOL_SIZE=3
   ```

   Apply the staged variable changes and redeploy. Do not paste database passwords into source files or commit them.

6. When the service is healthy, open its **Settings → Networking → Public Networking** and select **Generate Domain**. Use the generated HTTPS `*.up.railway.app` URL to open the site. Railway provisions HTTPS for that domain.
7. Railway Free does not include automatic MySQL backups. Do not store important user data there without choosing a plan or external backup method that supports backups. A single MySQL service is not highly available by default.

### Railway cost and availability

Railway Free currently includes $5 of monthly resource usage with no card required, but app and database services sleep when idle. The first visit after sleep may be slow, and services stop for the rest of the cycle if the included usage runs out. Railway Hobby is $5/month minimum usage and keeps services always on; usage beyond its included $5 can cost extra. Check the current [Railway Free plan](https://docs.railway.com/pricing/free-plan) and [pricing](https://railway.com/pricing) before deploying. This setup does not upgrade the account or enable paid usage.

## Security and launch notes

- Accounts use BCrypt password hashes, CSRF protection, secure session-cookie settings for production, input validation, and authenticated per-user history.
- Production credentials are read from environment variables. The Railway MySQL service should remain private.
- The calculator uses fixed, simplified factors (car 0.192 kg CO2/km, electricity 0.142 kg CO2/kWh, meals 2.5 kg CO2/meal, flights 250 kg CO2/flight). Estimates are approximate and should not be presented as audited measurements.
- This is a small portfolio/demo deployment. Before using it as a public consumer service, add account recovery and email verification, abuse/rate controls, a privacy notice and retention policy, and tested database backups. There is no email/password reset flow.
- The original repository history included database credentials in source. Those files are removed from the current app, but a new clone still contains the old history; rotate any real credential that was ever committed and do not reuse it.
- No license file was present in the upstream checkout. Confirm the author's licensing terms before redistributing the project.

## Project structure

```text
src/main/java/com/gamedevstb/ecometer/     Spring Boot app
src/main/resources/templates/              Thymeleaf pages
src/main/resources/static/                  CSS and JavaScript
src/main/resources/db/migration/            Flyway schema migrations
Dockerfile                                  Railway and container build
compose.yaml                                Local app + MySQL
```
