# Database initialization

The application has four Flyway migrations:

- `V1__create_all_tables.sql`: all 22 current business tables, fields, indexes, checks and foreign keys. Flyway manages its own history table.
- `V2__insert_apartment_data.sql`: roles, four existing account identities, apartment equipment and linked maintenance records. Password hashes are retained; token versions invalidate sessions issued before reset.
- `V3__add_account_avatars_and_device_images.sql`: stored images and optional avatar/device image references. Both reference columns explicitly use the image table's `utf8mb4_0900_ai_ci` collation because existing account tables may use `utf8mb4_0900_as_ci`.
- `V4__daily_work_and_six_month_maintenance.sql`: work dates and a technician/date index; existing owned equipment without a live plan receives a six-month maintenance cycle. New equipment receives its plan in the same transaction as creation. Existing live plans and maintenance history are retained.

On a fresh empty database, normal startup applies V1 through V4. The existing local business schema was verified against V1 before being baselined at version 1, then V2 was applied. Earlier history was privately backed up before replacement. Do not repeat a baseline reset against a populated database.

Roles: 1 apartment owner, 2 administrator, 3 technician. Accounts: admin, trungml, trung123, vandiep. Each of the two residents owns twelve appliances. Unique immutable equipment codes give separate QR codes to appliances sharing the same name. Technicians receive dated work assignments. Equipment may optionally reserve a preferred technician for its future six-month maintenance.

Automatic administrator creation remains disabled (`app.bootstrap.admin.enabled=false`); V2 provides the initial accounts.

Fixtures under src/test/resources/db/fixtures are only for tests. Private backups and preparation tools are under the ignored build directory. Applied V1/V2 must stay unchanged; later changes require new migration versions.
