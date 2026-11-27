# Bus Reservation System

Java web application for bus search and seat booking, following the Maven WAR + Tomcat + Jenkins style used in the E-Commerce project.

## Technology
Java 21 • Jakarta Servlet/JSP • Maven WAR • MySQL 8 • Tomcat 10.1 • Jenkins • Docker Compose

## Starter features
- Passenger registration with BCrypt password hashing
- Login/logout using sessions
- Search bus schedules by source, destination and date
- Reserve a seat and view booking history
- Unique `(schedule_id, seat_number)` constraint prevents duplicate seat reservations
- **Demo booking only:** no real payment gateway is connected

## Architecture
Browser → Tomcat (WAR) → Servlet/JSP + JDBC → MySQL

## Structure
```text
src/main/java/com/parimall/bus/  Java servlet and DB helper
src/main/webapp/                 JSP views and CSS
database/schema.sql              MySQL schema + demo schedule
pom.xml                         Maven build
Jenkinsfile                     Jenkins pipeline
Dockerfile                      Container build
docker-compose.yml               Local app + database
```

## Local setup
1. Install JDK 21, Maven, MySQL 8 and Tomcat 10.1.
2. Configure MySQL password in `database/schema.sql`, then import:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
3. Set database environment variables:
   ```bash
   export DB_URL='jdbc:mysql://localhost:3306/bus_reservation?useSSL=false&serverTimezone=UTC'
   export DB_USERNAME='busapp'
   export DB_PASSWORD='your-password'
   ```
4. Build:
   ```bash
   mvn clean test package
   ```
5. Deploy `target/bus-reservation.war` to Tomcat `webapps/`.
6. Open `http://TOMCAT_HOST:8080/bus-reservation/`.

## Docker Compose (optional)
```bash
cp .env.example .env
# Change passwords in .env
docker compose up --build
```
Open `http://localhost:8080/`. MySQL init scripts run only when the data volume is first initialized.

## Jenkins CI/CD
Pipeline stages: checkout → Maven test/package → archive WAR → deploy to Tomcat on `main`.

Jenkins agent needs JDK 21, Maven, Git, OpenSSH and Pipeline/Git/Credentials Binding/SSH Agent plugins.

Configure credentials:
- `TOMCAT_DEPLOY_SSH`: SSH private key, username `ubuntu`
- `TOMCAT_HOST`: Secret Text with Tomcat EC2 host/IP

Update the deployment path in `Jenkinsfile` to your Tomcat installation. Add the verified EC2 host key to Jenkins agent `known_hosts`. Configure GitHub webhook and enable the push trigger in Jenkins.

## Security and limitations
- Never commit passwords or private keys.
- Restrict SSH to trusted IPs; do not expose MySQL publicly.
- Demo booking does not process real payment.
- Add CSRF protection, secure cookie settings, admin bus management, cancellation/refund, real payment verification, automated integration tests, and production seat inventory locking before public/production use.
