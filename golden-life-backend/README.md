# Golden Life Backend — Modular Scaffold

Target: Java 26, Spring Boot 4.2.0, MySQL 8.0.40.
Base package: `com.goldenlife.backend`.

## Install
1. Stop the running Spring Boot application.
2. Extract this ZIP.
3. Copy `src/main/java/com/goldenlife/backend/` into your project's
   `src/main/java/com/goldenlife/backend/`, merging folders.
4. Keep your existing `GoldenLifeBackendApplication.java` and `application.properties`.
5. Refresh Maven in IntelliJ and run `.\mvnw.cmd clean compile`.

## Important
This is a package scaffold, not finished business logic. Package folders are retained with `package-info.java`.
No guessed entity fields, migrations, or duplicate tables are included because the supplied database listing confirms table names, not full DDL.
Keep `spring.jpa.hibernate.ddl-auto=validate`; never use `create`, `create-drop`, or `update` on the existing database.
Referral/reward payouts remain out of scope until qualified Indian legal review.
