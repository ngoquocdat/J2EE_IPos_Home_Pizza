# Windows 11 / VS Code – Seminar nhóm 15

## Requirements
Java JDK 21, Git, VS Code, Extension Pack for Java, Maven 3.9+ for command-line tests. Spring Boot Extension Pack optional. Docker Desktop only for MySQL. Verify in a new PowerShell terminal: java -version; javac -version; mvn -v; git --version.

## Open source
```powershell
git clone https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza.git
cd J2EE_IPos_Home_Pizza
code .
mvn clean verify
```
If cloned already, use git pull --ff-only from the repository. Trust this workspace if appropriate, allow Maven import to finish, and use Java: Configure Java Runtime to select JDK 21 for the project. Open the folder containing pom.xml, not src.

## Start in VS Code with H2
Run and Debug (Ctrl+Shift+D), choose Pizza Home — Local H2 (offline), press F5. Open http://localhost:8080. Stop with Shift+F5. Alternatively use mvn spring-boot:run. Default H2 database persists under data/. First Maven dependency download needs Internet.

## Start in VS Code with MySQL (recommended if Docker Desktop available)
Start Docker Desktop. In PowerShell at repository root:
```powershell
docker compose -f compose.yaml -f compose.vscode.yaml up -d --wait db
```
Select Pizza Home — Local MySQL in Run and Debug, press F5. The app runs directly in VS Code and connects to MySQL at 127.0.0.1:3307. Demo credentials only. To stop, Shift+F5 and:
```powershell
docker compose -f compose.yaml -f compose.vscode.yaml stop db
```

## Demonstrate
manager / Demo123!: Menu → 30 products → 5 items/page → keyword L + Pizza → price ascending → Next → price descending. Invalid request: http://localhost:8080/menu?size=500 (HTTP 400). Then waiter → kitchen → waiter → cashier → manager → admin, password Demo123! for all. See DEMO.md and seminar slides. Do not edit seed prices before demonstrating the 428000 VND sample receipt.

## Show source and test
CatalogService.java: breakpoint at PageRequest.of and inspect page, size, sort. Repositories.java: derived query methods. WebController.java: parameters and Model. templates/menu.html: retained filters. CatalogTest.java: test size, sorting, filtering and invalid requests. Use Testing view or Terminal > Run Task > Pizza Home: Build and test.

## Offline fallback
Download verified pizza-home-demo artifact from https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions/runs/47524799810/artifacts/15934917241 . Extract to a separate folder; stop VS Code app, run start-demo.bat. No Maven, Docker or Internet needed after download. Requires Java 21. Do not run two servers on port 8080 or two apps on the same H2 database. To reset H2 demo, stop app, back up data folder, rename it, restart; creates fresh data. This resets local demo state only. Port conflict: inspect Get-NetTCPConnection -LocalPort 8080 -State Listen; stop your previous app or use another port. VS Code launch configurations are provided but must be verified on your own Windows laptop.
