# Project 05 · ShackPulse (3-tier: React → Java Spring Boot → MySQL)

> **DevOps Shack · Build Tools Module.** Training material by [DevOps Shack](https://devopsshack.com), © 2026, created by Aditya Jaiswal. Keep the branding intact (see [`LICENSE`](LICENSE)).

## What this application is

**ShackPulse** is the project portfolio tracker that our delivery team uses to follow every client project. Each project (we call it an **engagement**, for example `ENG-2026-104`) has a budget, an amount spent, a progress %, a health colour (GREEN, AMBER or RED) and milestones. Project managers post a weekly status update, and leadership checks the whole portfolio on one dashboard.

It is the same application as Project 01, but built the way companies build it: as **three separate programs**, called **tiers**.

---

## The 3 tiers

```
   Browser
      │  http://<vm-ip>:3001
      ▼
┌──────────────────────┐  /api/...  ┌───────────────────────────┐   SQL    ┌──────────────────┐
│ Tier 1 · Frontend    │──────────▶ │ Tier 2 · Backend          │────────▶ │ Tier 3 · Database│
│ React                │            │ Java Spring Boot          │          │ MySQL            │
│ folder: frontend/    │            │ folder: backend/          │          │ installed on VM  │
│ port 3001            │            │ port 8081                 │          │ port 3306        │
│ build tool: npm/Vite │            │ build tool: Maven         │          │ (no build)       │
└──────────────────────┘            └───────────────────────────┘          └──────────────────┘
```

| Tier | What it is | Built with | What you get after the build | How it runs |
|---|---|---|---|---|
| **1. Frontend** | the screens you see in the browser | `npm` + Vite | the `dist/` folder (HTML, CSS, JS files) | a web server serves the files: Vite preview for testing, Nginx in production |
| **2. Backend** | the business logic and the REST API | Maven | one file: `target/shackpulse-api.jar` | `java -jar` |
| **3. Database** | stores clients, projects and milestones | nothing to build | – | MySQL, a Linux service |

**What each tier contains:**

- **Tier 1 · Frontend:** the React screens (the files in `dist/`), plus the web server that sends them to the browser. That server is `npm run preview` on your VM and Nginx in production. It also passes every `/api/...` request on to the backend.
- **Tier 2 · Backend:** the Spring Boot JAR, which has two parts:
  - **API:** the list of URLs the backend answers, each returning data as JSON (they are listed in `PortfolioApiController.java`). For example:
    - `GET /api/projects` returns all engagements.
    - `PATCH /api/projects/4` updates one engagement.
    - `POST /api/clients` adds a client.

    An **API call** is one request to one of these URLs. React makes one every time you click something. You can make one yourself: `curl localhost:8081/api/projects`.
  - **Business logic:** the rules that run behind each URL, such as working out the budget burn % or creating the next engagement ID. This code then reads or writes MySQL.
- **Tier 3 · Database:** MySQL. Only the backend talks to it.

**How one click travels through the tiers:**

1. You open `http://<vm-ip>:3001`. The frontend server sends the React app to your browser.
2. The app runs inside your browser and asks for data, for example `GET /api/projects`.
3. The frontend server forwards every `/api/...` request to the backend on port 8081. This forwarding is called a **proxy**.
4. The backend runs the logic and reads or writes MySQL on port 3306.
5. The answer comes back the same way: MySQL → backend → frontend → browser.

Two things to notice:

- The browser only ever talks to port **3001**. It never talks to the backend or the database directly.
- Only the backend knows the database password.

Because each tier needs the one after it, we always start them in this order: **database → backend → frontend**.

---

## The files you need to know

You don't need to read the Java or React code. As a DevOps engineer you need to know **which file controls what**.

### Tier 2 · Backend (`backend/`)

```
backend/
├── pom.xml                                          ◀ Maven build file: dependencies + name of the JAR
└── src/
    ├── main/
    │   ├── java/com/devopsshack/shackpulse/
    │   │   ├── ShackPulseApiApplication.java        ◀ ENTRY POINT: the main() method that starts the app
    │   │   ├── controller/PortfolioApiController.java   the REST API: every /api/... URL
    │   │   ├── model/          Client, Project, Milestone: each class becomes one MySQL table
    │   │   ├── repository/     reads and writes those tables
    │   │   ├── service/        dashboard numbers (KPIs)
    │   │   └── config/DataSeeder.java               inserts sample data on the first start
    │   └── resources/
    │       └── application.properties               ◀ CONFIG: port, database address, user, password
    └── test/java/...                                unit tests (run by Maven)
```

**`pom.xml`: the Maven build file.** It answers two questions for Maven: *what libraries does this app need?* and *what should the final file be called?*

| Part of `pom.xml` | What it means |
|---|---|
| `<parent>spring-boot-starter-parent 3.3.5` | we use Spring Boot 3.3.5, which also fixes the versions of all Spring libraries |
| `<java.version>17</java.version>` | the code needs Java 17 or newer |
| `spring-boot-starter-web` | web server (Tomcat, built in) + REST API support |
| `spring-boot-starter-data-jpa` | saves Java objects into database tables (Hibernate) |
| `spring-boot-starter-actuator` | adds the health check URL `/actuator/health` |
| `mysql-connector-j` | the **MySQL driver**: the library that lets Java connect to MySQL on port 3306 |
| `spring-boot-starter-test` (scope `test`) | JUnit, used only by `mvn test`, never put into the JAR |
| `<finalName>shackpulse-api</finalName>` | the JAR will be called `target/shackpulse-api.jar` |
| `spring-boot-maven-plugin` | packs the app **and all its libraries** into that one JAR (a "fat JAR"), so the server needs nothing but Java |

**`application.properties`: the backend's configuration.**

```properties
server.port=${SERVER_PORT:8081}
spring.datasource.url=jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:shackpulse}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=${DB_USER:shackpulse}
spring.datasource.password=${DB_PASSWORD:shackpulse123}
spring.jpa.hibernate.ddl-auto=update
```

- `${DB_HOST:localhost}` means: use the environment variable `DB_HOST` if it is set, otherwise use `localhost`. Every setting works this way.
- So the **same JAR** runs on your VM, in QA and in production. Only the environment variables change, never the code. For example:
  `DB_HOST=10.0.1.25 DB_PASSWORD='S3cret!' java -jar target/shackpulse-api.jar`
- `spring.datasource.url` is the **JDBC URL**: the address of the database, in the form `jdbc:mysql://host:port/database-name`.
- `ddl-auto=update` tells the backend to **create the tables itself** on start-up if they don't exist. That's why nobody runs a "create tables" script for this app.

**`ShackPulseApiApplication.java`: the entry point.** This is where Java starts the program (`main()`). It starts the built-in web server on port 8081.

### Tier 1 · Frontend (`frontend/`)

```
frontend/
├── package.json         ◀ npm file: dependencies + the build/run commands
├── package-lock.json    ◀ exact version of every library (makes builds repeatable)
├── vite.config.js       ◀ Vite settings: port 3001 + proxy /api → backend
├── index.html           the single HTML page; it loads src/main.jsx
├── src/main.jsx         ◀ ENTRY POINT of the React app
├── src/App.jsx          the screens
├── src/api.js           every call to the backend goes to /api/...
└── nginx.conf           Nginx settings for production
```

**`package.json`: the npm file.** It plays the same role for the frontend that `pom.xml` plays for the backend.

```json
"scripts": { "dev": "vite", "build": "vite build", "preview": "vite preview" },
"dependencies":    { "react": "^18.3.1", "react-dom": "^18.3.1" },
"devDependencies": { "vite": "^5.4.10", "@vitejs/plugin-react": "^4.3.3" }
```

- `scripts` are the commands you run with `npm run <name>`. `npm run build` simply runs `vite build`.
- `dependencies` are libraries the app itself uses (React).
- `devDependencies` are only needed to **build** the app (Vite). They are not needed to run it.

**`package-lock.json`** records the exact version of every library. `npm ci` installs exactly these versions, so every build gives the same result.

**`vite.config.js`: the Vite settings.**

```js
const API_URL = process.env.API_URL || 'http://localhost:8081';
preview: { port: 3001, host: true, proxy: { '/api': API_URL } },
```

- The frontend server listens on **port 3001**.
- `host: true` lets other machines connect, so you can open it from your laptop with the VM's IP.
- `proxy: { '/api': API_URL }` forwards every `/api/...` request to the backend. If the backend is on another server, set `API_URL`, for example `API_URL=http://10.0.1.30:8081 npm run preview`.

**`src/api.js`** sends every request to a **relative** path (`/api/...`), never to a full address like `http://10.0.1.30:8081`. That's why the same build works on every environment: the proxy decides where the backend is.

### Tier 3 · Database (`database/`)

**`database/init.sql`** creates an empty database and the user the backend logs in with:

```sql
CREATE DATABASE IF NOT EXISTS shackpulse;
CREATE USER IF NOT EXISTS 'shackpulse'@'%' IDENTIFIED BY 'shackpulse123';
GRANT ALL PRIVILEGES ON shackpulse.* TO 'shackpulse'@'%';
```

- `'shackpulse'@'%'` means the user `shackpulse`, connecting from any host.
- `GRANT ... ON shackpulse.*` gives this user rights on the `shackpulse` database only. The app never uses the MySQL `root` user.
- The tables are **not** in this file. The backend creates them (see `ddl-auto=update` above).

---

## Run it, step by step

Use an **Ubuntu** VM (or WSL2 on Windows) and open **three terminals**. Each step tells you which terminal to use.

### Step 1 · Install the tools (once per VM)

```bash
sudo apt update
sudo apt install -y openjdk-17-jdk maven git curl mysql-server
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install -y nodejs
sudo systemctl enable --now mysql
```

| Command | What it does |
|---|---|
| `apt install openjdk-17-jdk` | **Java 17 JDK**: compiles and runs the backend |
| `apt install maven` | **Maven**: the backend's build tool (`mvn`) |
| `apt install mysql-server` | **MySQL**: the database (tier 3) |
| `curl ... setup_20.x` + `apt install nodejs` | **Node.js 20 + npm**, from NodeSource, because Ubuntu's own Node.js is older. Needed to build the frontend |
| `systemctl enable --now mysql` | `--now` starts MySQL now; `enable` starts it automatically after every reboot |

Check that everything is installed:

```bash
java -version             # openjdk version "17..."
mvn -v                    # Apache Maven 3...
node -v                   # v20...
systemctl is-active mysql # active
```

### Step 2 · Get the code

```bash
git clone https://github.com/DevOps-Shack-BuildTools-CC-Projects/shackpulse-react-java-mysql.git
cd shackpulse-react-java-mysql
```

If you got the project as a ZIP from the course, extract it and `cd` into the folder instead.

### Step 3 · Tier 3: prepare the database (terminal 1)

MySQL is already running (Step 1). Create the database and the user:

```bash
sudo mysql < database/init.sql
```

`sudo mysql` logs in to MySQL as its admin (`root`) without a password, because you are `root` on the VM. `< database/init.sql` feeds the file into MySQL, which runs the three statements shown above.

Now log in **as the app's user**, the same way the backend will:

```bash
mysql -h 127.0.0.1 -u shackpulse -pshackpulse123 -e "SHOW DATABASES;"
```

- `-h 127.0.0.1`: connect over the network to this machine on port 3306, like the backend does
- `-u shackpulse`: the user name
- `-pshackpulse123`: the password (no space after `-p`)
- `-e "..."`: run this one SQL command and exit

You should see `shackpulse` in the list. You only do Step 3 once.

### Step 4 · Tier 2: build and start the backend (terminal 2)

```bash
cd shackpulse-react-java-mysql/backend
mvn clean package
```

`mvn clean package` does four things in order:

1. **clean**: deletes the old `target/` folder, so nothing is left from a previous build.
2. **download**: fetches every library listed in `pom.xml` from Maven Central into `~/.m2/repository`. This happens only the first time, so the first build takes a few minutes.
3. **compile and test**: compiles the Java code into `.class` files, then runs the unit tests. If a test fails, the build stops here.
4. **package**: puts everything into one file, `target/shackpulse-api.jar`.

You should see `BUILD SUCCESS`. Check the artifact:

```bash
ls -lh target/shackpulse-api.jar
```

Start the backend:

```bash
java -jar target/shackpulse-api.jar
```

Wait for `Started ShackPulseApiApplication`. During start-up the backend:

- reads `application.properties`,
- starts its built-in web server on **port 8081**,
- connects to MySQL with the user `shackpulse`,
- creates the tables `clients`, `projects` and `milestones`,
- inserts the sample data (6 clients and 6 engagements), only if the tables are empty.

This terminal is now busy running the backend. Leave it open. Check the backend from **terminal 1**:

```bash
curl localhost:8081/actuator/health
curl localhost:8081/api/projects
```

- The first command should show `"status":"UP"`, including `"db":{"status":"UP"...}`, which means the backend can reach MySQL. This is the URL that load balancers and monitoring tools call.
- The second command returns the 6 engagements as JSON. This is the same data the React app will show.

### Step 5 · Tier 1: build and start the frontend (terminal 3)

```bash
cd shackpulse-react-java-mysql/frontend
npm ci
npm run build
npm run preview
```

| Command | What it does |
|---|---|
| `npm ci` | installs the exact library versions from `package-lock.json` into `node_modules/`. Use `npm ci` in pipelines and on servers; `npm install` may update versions |
| `npm run build` | runs `vite build`: turns the React source (`src/`) into plain files in **`dist/`**: `index.html` plus `assets/*.js` and `assets/*.css`. **`dist/` is the frontend's artifact**; nothing else is needed to serve the UI |
| `npm run preview` | runs `vite preview`: serves `dist/` on **port 3001** and forwards `/api` to the backend on 8081 |

You should see `Local: http://localhost:3001/`. Leave this terminal open too.

> **`npm run dev`** is what developers use while they write code: it serves the source directly and reloads the page on every change. For testing a build, use `npm run build` + `npm run preview`, as above.

### Step 6 · Open it and test the whole chain

Open **`http://<vm-ip>:3001`** in your browser (on your own machine: `http://localhost:3001`). On a cloud VM, allow **port 3001** in the security group. You don't need to open 8081 or 3306, because the browser never talks to them.

Open engagement **ENG-2026-104**, post a weekly status update (change the health and the progress %), then check that it reached the database. In **terminal 1**:

```bash
mysql -h 127.0.0.1 -u shackpulse -pshackpulse123 shackpulse \
  -e "SELECT engagement_id, health, progress FROM projects;"
```

Your change is there. It went from browser → frontend (3001) → backend (8081) → MySQL (3306).

### Step 7 · Stop and start again

| To | Do this |
|---|---|
| stop the frontend / backend | press **Ctrl + C** in terminal 3 / terminal 2 |
| start them again | run the last command again: `java -jar target/shackpulse-api.jar` and `npm run preview` (no rebuild needed) |
| stop / start MySQL | `sudo systemctl stop mysql` / `sudo systemctl start mysql` (the data stays in `/var/lib/mysql`) |
| start with an empty database | stop the backend, run `sudo mysql -e "DROP DATABASE shackpulse;"`, repeat Step 3, start the backend again |

---

## Run the unit tests

Unit tests check small pieces of the business logic (budget burn %, overdue milestones) without MySQL or a browser. A CI pipeline runs them on every commit; if one fails, the pipeline stops.

```bash
cd shackpulse-react-java-mysql/backend
mvn test
```

You should see:

```
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

- The tests are in `backend/src/test/java/` (`ProjectTest.java` and `MilestoneTest.java`). Maven runs every class whose name ends in `Test`.
- `mvn clean package` runs the same tests before it builds the JAR.
- The results are saved in `target/surefire-reports/`, which is what Jenkins and other CI tools read.

---

## Production: serve the frontend with Nginx

In production we don't run `npm run preview`. **Nginx**, a production web server, serves the `dist/` files and forwards `/api` to the backend. `frontend/nginx.conf` holds those settings. These are the important lines:

```nginx
root /var/www/shackpulse;                       # where the dist/ files are
location /     { try_files $uri $uri/ /index.html; }   # every page is served by index.html (React)
location /api/ { proxy_pass http://127.0.0.1:8081; }   # forward API calls to the backend
```

To try it, run these from `frontend/` after `npm run build`:

```bash
sudo apt install -y nginx
sudo mkdir -p /var/www/shackpulse && sudo cp -r dist/* /var/www/shackpulse/
sudo cp nginx.conf /etc/nginx/sites-available/shackpulse
sudo ln -sf /etc/nginx/sites-available/shackpulse /etc/nginx/sites-enabled/shackpulse
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t && sudo systemctl reload nginx
```

- `nginx -t` checks the config file for errors.
- `reload` applies it without stopping Nginx.

Open `http://<vm-ip>/` (port 80). The app works exactly as on port 3001, and Node.js isn't involved any more.

---

## Useful database commands

```bash
mysql -h 127.0.0.1 -u shackpulse -pshackpulse123 shackpulse      # open a MySQL prompt as the app user
```

```sql
SHOW TABLES;                                                 -- clients, milestones, projects
DESCRIBE projects;                                           -- the columns of a table
SELECT engagement_id, name, health, budget, spent FROM projects;
exit
```

| Task | Command |
|---|---|
| backup the database to a file | `mysqldump -h 127.0.0.1 -u shackpulse -pshackpulse123 --no-tablespaces shackpulse > shackpulse-backup.sql` |
| restore that backup | `mysql -h 127.0.0.1 -u shackpulse -pshackpulse123 shackpulse < shackpulse-backup.sql` |
| see all databases and users (as admin) | `sudo mysql -e "SHOW DATABASES; SELECT user, host FROM mysql.user;"` |
| MySQL service status / logs | `systemctl status mysql` / `sudo journalctl -u mysql -n 30` |

---

## What to remember as a DevOps engineer

- **3 tiers = 3 things to build, run and monitor.** The artifacts are `dist/` (frontend) and `shackpulse-api.jar` (backend); the database is a server whose data must be backed up.
- **Build tools:** Maven reads `pom.xml` and produces the JAR. npm reads `package.json` and `package-lock.json`, and Vite produces `dist/`.
- **Start order:** database → backend → frontend.
- **Configuration comes from environment variables** (`DB_HOST`, `DB_PASSWORD`, `API_URL`), so one build runs in every environment.
- **Health checks:** `/actuator/health` for the backend and its database connection, and `systemctl status mysql` for MySQL.
- **Ports:** only 3001 (or 80 with Nginx) is opened to users. 8081 and 3306 stay private.

---

## Common errors

| Error | Cause and fix |
|---|---|
| Backend: `Communications link failure` | MySQL isn't running. `sudo systemctl start mysql`, then start the backend again |
| Backend: `Access denied for user 'shackpulse'` or `Unknown database 'shackpulse'` | Step 3 wasn't done. Run `sudo mysql < database/init.sql` from the project folder |
| Backend: `Port 8081 was already in use` | The backend is already running in another terminal. Stop it with Ctrl + C, or find it: `sudo ss -ltnp \| grep 8081` |
| `mvn: command not found` / `npm: command not found` | Step 1 wasn't finished. Install Maven / Node.js |
| Browser shows the page but "API not reachable" | The backend isn't running on 8081, or `API_URL` points to the wrong address |
| Browser can't open `<vm-ip>:3001` at all | Port 3001 isn't allowed in the cloud security group / firewall |

---

## DevOps Shack branding & license

This application is **DevOps Shack training material** (© 2026 DevOps Shack, created by Aditya Jaiswal). You may build it, run it, change it and show it in your portfolio as a project you implemented during DevOps Shack training. You may **not** remove the branding, claim it as your own work, or republish it. See [`LICENSE`](LICENSE).

The branding is checked in several places, and the app stops working if it is removed:

- **In the browser:** a DevOps Shack strip and badge on every page; if they are hidden or deleted, the page is replaced with a "branding removed" screen.
- **At build time:** `npm run build` fails if `src/brand/` is changed (the `devops-shack-brand-guard` plugin in `vite.config.js`).
- **At start-up:** `DevOpsShackBrand.verify()` runs before the backend starts; if the brand text was changed, the backend refuses to start (exit code 78, fingerprint `161fd73c`).
- **On every API response:** `X-Built-By: DevOps Shack (devopsshack.com)` headers, and `GET /api/brand` shows `"intact": true`.
