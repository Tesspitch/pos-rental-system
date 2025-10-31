POS Rental System (Minimal scaffold)
=================================

This project is a Spring Boot + Maven application with Thymeleaf (Bootstrap) frontend. It contains a minimal, clean scaffold implementing core domain models and basic pages for a POS rental system. It is intended as a starting point for the full system described in the requirements.

What is included
- Spring Boot backend with JPA entities: User, Product, Promotion, Order, OrderItem, Address
- Repositories, basic services, controllers (Home, Auth, Product, Admin)
- Thymeleaf templates using Bootstrap for basic UI: home, products, register, login, admin dashboard
- MySQL configuration (application.properties) for XAMPP
- Seed data: `src/main/resources/data.sql` inserts product samples
- Security: Spring Security with DB-backed users and an initial admin created at startup

Prerequisites
- Java 21
- Maven
- MySQL (XAMPP recommended) running on localhost:3306


Setup (Windows / XAMPP)
1. Start MySQL (via XAMPP Control Panel). You can create the database in two ways:

   a) Run the included SQL script (recommended):

   Open PowerShell and run (adjust path to your XAMPP mysql if necessary):

```powershell
# if using XAMPP default mysql (adjust path if your XAMPP is installed elsewhere)
& C:\\xampp\\mysql\\bin\\mysql.exe -u root -p < create_db.sql
# or if mysql is in PATH
mysql -u root -p < create_db.sql
```

   When prompted for root password press Enter if your XAMPP root has no password.

   b) Or create manually (SQL):

```sql
CREATE DATABASE pos_rental_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Edit `src/main/resources/application.properties` if your MySQL username/password is different. Example values in that file use `root` with empty password (XAMPP default). If you prefer to use the optional helper user from `create_db.sql`, uncomment and create the user and then set:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/pos_rental_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=pos_user
spring.datasource.password=pos_pass
```

3. Build and run:
```powershell
mvnw.cmd clean package
mvnw.cmd spring-boot:run
```

4. Open browser:
- Home: http://localhost:8080/
- Products: http://localhost:8080/products
- Admin dashboard: http://localhost:8080/admin/dashboard (login as admin)

Importing schema + seed (single file)
------------------------------------
I added `create_schema_and_seed.sql` which creates all tables and inserts sample products and promotions. To run it (PowerShell / Windows + XAMPP):

```powershell
# Run against the pos_rental_system DB. If DB doesn't exist run create_db.sql first.
# Using XAMPP's bundled mysql.exe (adjust path if your XAMPP is installed elsewhere):
& C:\\xampp\\mysql\\bin\\mysql.exe -u root -p pos_rental_system < create_schema_and_seed.sql
# or if mysql is in PATH:
# mysql -u root -p pos_rental_system < create_schema_and_seed.sql
```

When prompted for password press Enter if root has no password (XAMPP default). The script will create tables and seed products and promotions.

Notes
- The initial admin user is created automatically by the Spring Boot startup code (DataInitializer). Do not insert admin password manually here.
- If you prefer separate steps: first run `create_db.sql` to create the database, then run `create_schema_and_seed.sql`.

Initial admin credentials
- email: admin@example.com
- password: admin123

Notes & next steps
- Security, file upload (reports with images/video), payment integration, order/dispatch lifecycle, contract generation, return inspection, scheduled notifications and advanced promotion rules are not fully implemented in this scaffold. The code is organized to make these features straightforward to add.
- See `src/main/java/com/tesspitch/pos_rental_system` for code structure and follow-service/controller pattern.

If you'd like, I can continue by implementing: detailed checkout flows, realtime price calculation JS, promotion engines, stock availability checks for rental periods, report upload (images/videos), and admin order management + dispatch/return flows. Tell me which to implement next and I'll continue.
