# Pizza Home iPOS – J2EE final project

Java 21, Spring Boot 3.5, Thymeleaf, Spring Security, Spring Data JPA, JdbcTemplate and MySQL. Single restaurant, simulated menu and local-only demo credentials.

## Offline presentation (recommended fallback)
Open [Java CI runs](https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza/actions), choose a successful run containing the H2 and MySQL smoke checks and download the `pizza-home-demo` artifact. Extract all files. Install Java 21, then double-click `start-demo.bat` on Windows or run `sh start-demo.sh` on Linux/macOS. Open http://localhost:8080. No Maven, Docker or Internet is required after download. See [Vietnamese demo script](docs/DEMO.md).

## Local start
Install Java 21 and Maven 3.9+, then:
```sh
git clone https://github.com/ngoquocdat/J2EE_IPos_Home_Pizza.git
cd J2EE_IPos_Home_Pizza
mvn clean verify
mvn spring-boot:run
```
Open http://localhost:8080. Default profile uses persistent H2 (data/ipos). For MySQL use Docker Desktop or Docker Engine + Compose:
```sh
docker compose up --build
```
To stop: docker compose down. To erase MySQL demo data: docker compose down -v (destructive). To reset H2, stop app then remove data/ (destructive).

## Demo accounts
All five accounts share the local demo password `Demo123!`: admin, manager, cashier, waiter, kitchen. Never expose this demo deployment publicly. Passwords are hashed with BCrypt in the database.

## Demo full flow
1. Sign in as manager: create a category/product, edit price, search and sort.
2. Sign out; sign in as waiter: POS > open available table > add pizza and drinks > update quantities > send to kitchen.
3. Sign in as kitchen: open kitchen queue > start preparing > mark ready.
4. Sign in as waiter: POS > open the order > mark served.
5. Sign in as cashier: open order > choose CASH or TRANSFER > confirm payment > print receipt.
6. Check table is available again. Manager > Reports > select dates and view revenue and best sellers.
7. Admin > Staff > create or disable a staff account. Test authorization by attempting a restricted URL as waiter.
8. Repeat using takeaway, or cancel a draft as manager.

## Design and course coverage
Package-level MVC: controller validates HTTP input, service enforces order transitions and transaction boundaries, repositories persist JPA entities. JDBC aggregates paid orders. Spring Security enforces server-side role permissions and CSRF. Product price snapshots preserve historical totals. Pessimistic locks serialize order updates and table opening; @Version provides an additional concurrency safeguard.

Tests: unit assertions for price snapshot and initial state; Spring integration tests for workflow, rejection, cart, table release, authorization, CSRF and template rendering. Run mvn clean verify. GitHub Actions configuration builds and tests automatically if enabled. Test results must be verified before claiming readiness.

## Scope and limitations
No inventory, online ordering, gateway integration, multi-branch or AI. Pizza sizes are represented as separate menu items; separate topping configuration, discounts, individual kitchen item states, table transfers and full category CRUD are not implemented in this baseline. Kitchen refresh is manual. Receipts are internal demo receipts, not fiscal invoices. Schema is managed by Hibernate update for local demo, not production migrations. CI is configured to verify the packaged JAR against H2 and MySQL using real HTTP requests and five demo accounts. Check the latest successful run for evidence. This is not a browser automation suite.
