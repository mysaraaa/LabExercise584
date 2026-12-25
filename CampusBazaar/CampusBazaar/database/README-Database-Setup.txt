CampusBazaar database and guest access update
==============================================

Included changes
----------------
1. login.jsp now uses the same top header structure as index.html.
2. Login CSS and JavaScript are separate:
   - web/css/login.css
   - web/js/login.js
   The login/register form and slide animation markup are retained.
3. Guests can browse listings. The cart requires login.
4. Buying and reporting are disabled on listings until their handlers are ready.
5. Authentication and listings use the same GlassFish JDBC resource.

Database setup (NetBeans 8.2 / GlassFish 4.1.1)
----------------------------------------------
A. In NetBeans Services > Databases, open the existing Java DB database or
   create it if missing.
   Database Name: CampusBazaarDB
   User: app
   Password: choose a password and keep it for the GlassFish connection pool.
   (If your Java DB setup uses a different user/password, use those values.)

B. Choose one setup path in the SQL command window as the APP user.
   - Empty database: run database/campusbazaar_derby.sql once.
   - Original database with PrelovedItem but no ItemType or SubjectCategory:
     back it up and run database/upgrade_listings.sql once. The script keeps
     existing items and orders. Do not run the fresh setup script first.
   - Already using the full listings schema: no SQL changes are needed.
     If a previous setup stopped halfway, check the schema before running SQL.

   The upgrade matches category names ignoring case and surrounding spaces.
   A subject match sets both IDs. A type match sets only typeID. Other items
   keep their category with both IDs unset. Check stock after upgrading.
   Available items start with one unit, other items with zero.
   For sales totals, order quantities take priority. The stored soldCount
   applies only when an item has no orders.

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

Listings checks on a test database
----------------------------------
1. Give a test item category Science and link its subjectID to Engineering.
   The Engineering filter should show it. The Science filter should hide it.
   Clear subjectID and the Science filter should show the item again.
2. Give that item soldCount 8 and orders totalling 8 units. It should count
   as 8 sales and have no Popular star. Add an order for 7 more units and
   check that the star appears at 15.
3. Open /listings, /listings.html and /listings.jsp under the application
   context. All three should load the same view and accept the same filters.

Important
---------
- Cart persistence and payment processing are outside the listings update.
- Orders is used as the SQL table name because ORDER is a reserved SQL word.
- Admin login records must be inserted with a PBKDF2 password hash produced by
  PasswordUtil.hash(), not a plain-text password.
