# Seed data

These UTF-8 files use pipe-delimited records and contain fictional menus and
prices for demonstration. The named halls are real University of Dhaka halls.

`users.txt` uses the format already read by `duconnect.service.FileManager`:

`ROLE|id|active|base64(name)|base64(email)|base64(password hash)|base64(role detail)`

The admin record uses the demo password hash `duconnect-demo-admin-hash`; it
is a placeholder, not a production credential.

`outlets.txt` records are produced and read by the outlet subtype's
`toFileLine` / `fromFileLine` methods. Text fields are Base64 encoded so pipes
in names and locations do not split a record. The first field is the subtype:
`HALL`, `CART`, `CAFE`, or `SELLER`.

`items.txt` records use `outlet id|item type|base64(item toFileLine)`.
Item types are `FOOD` and `PRODUCT`; each item's existing file-line parser
restores its ID and fields.

`daily.txt` records use:

`outlet id|item id|date|base64(slot)|prepared quantity|remaining quantity`

`reviews.txt` records use `student id|item id|rating`.

Load data in this order: outlets, items attached to those outlets, daily menu
entries attached to their outlet and item, then reviews resolved against users
and items. Missing referenced records cause only the affected line to be
skipped.
