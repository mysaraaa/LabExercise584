CampusBazaar database and guest access update
==============================================

Included changes
----------------
1. login.jsp now uses the same top header structure as index.html.
2. Login CSS and JavaScript are separate:
   - web/css/login.css
   - web/js/login.js
   The login/register form and slide animation markup are retained.
3. Guest can browse and add items before login.
4. Opening cart.html/cart.jsp requires login.
5. AuthFilter stores the requested protected page in the session. LoginServlet
   returns the user to that page and carries forward common guest-cart session
   attributes named "guestCart", "cart", or "cartItems".
6. Derby schema follows the uploaded ERD:
   - Users, Admin, PrelovedItem, Post, Orders, Report
7. DerbyAuthRepository implements the existing AuthRepository contract.

Database setup (NetBeans 8.2 / GlassFish 4.1.1)
----------------------------------------------
A. In NetBeans Services > Databases, create a Java DB database:
   Database Name: CampusBazaarDB
   User: app
   Password: choose a password and keep it for the GlassFish connection pool.
   (If your Java DB setup uses a different user/password, use those values.)

B. Run database/campusbazaar_derby.sql against CampusBazaarDB using the SQL
   command window. If your Derby connection does not use schema APP, run the
   script while connected as the APP user.

C. In GlassFish Admin Console:
   1. Resources > JDBC > JDBC Connection Pools > New
   2. Pool Name: CampusBazaarPool
   3. Resource Type: javax.sql.DataSource
   4. Database Driver Vendor: Java DB
   5. Set databaseName=CampusBazaarDB, serverName=localhost, portNumber=1527,
      user=app, password=<your database password>, createDatabase= no.
   6. Ping the pool successfully.
   7. Resources > JDBC > JDBC Resources > New
      JNDI Name: jdbc/CampusBazaarDB
      Pool Name: CampusBazaarPool

D. Deploy the project again. web.xml is already configured to use
   com.campusbazaar.integration.DerbyAuthRepository.

Important
---------
- This ZIP contains the database schema and JDBC integration, but it cannot
  create the database inside your local NetBeans/GlassFish installation.
  You must create CampusBazaarDB and run the SQL script on your computer.
- The ERD does not specify columns for cart/session persistence or payment
  gateway records. Guest cart is session-based; payment integration is not
  added here.
- Orders is used as the SQL table name because ORDER is a reserved SQL word.
- Admin login records must be inserted with a PBKDF2 password hash produced by
  PasswordUtil.hash(), not a plain-text password.
