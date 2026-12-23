# Seed data

These UTF-8 files use pipe-delimited records and contain fictional menus and
prices for demonstration. The named halls are real University of Dhaka halls.

`users.txt` uses the format already read by `duconnect.service.FileManager`:

`ROLE|id|active|base64(name)|base64(email)|base64(password hash)|base64(role detail)`

The admin record uses the demo password hash `duconnect-demo-admin-hash`; it
is a placeholder, not a production credential.

`outlets.txt` records use these fields:

- Hall canteen: `HALL_CANTEEN|id|name|location|opening|closing|hall name|floor`
- Food cart: `FOOD_CART|id|name|location|opening|closing|area|cart number`
- Campus cafe: `CAMPUS_CAFE|id|name|location|opening|closing|building|floor`

`items.txt` records use:

`item id|outlet id|item type|name|price|category`

Outlet and item IDs are seed-data references. The current project does not yet
have outlet or item file loading, so these files are data fixtures for that
work.
