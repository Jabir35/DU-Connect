# DU-Connect
DU Campus Food Finder

University of Dhaka has various food outlets across its campus, including hall canteens, food carts, campus cafés, and individual student sellers. However, students often face difficulties finding suitable food because information about available dishes, prices, outlet locations, operating hours, and remaining quantities is scattered and not easily accessible from one place.

Students generally have to visit different outlets physically or depend on informal communication to discover what is available. They may travel to an outlet only to find that their preferred food is unavailable or sold out. Similarly, comparing food prices and quality across different outlets can be inconvenient due to the lack of a centralized information system. Small food vendors and student entrepreneurs also have limited opportunities to promote their products and reach potential customers across the campus.

To address these problems, we propose DU Campus Food Finder, a centralized campus food discovery and management application. The system will allow students to search for food, explore available dishes, compare prices, check remaining quantities, discover currently open outlets, and view ratings and reviews. Vendors will be able to manage their outlets, maintain menus, update food availability, and promote their offerings. Administrators will manage outlets and monitor platform activities through reports.

The application will also provide features such as food rankings, personalized following and notifications to improve the overall discovery experience.

The primary objective is to make campus food discovery more convenient for students while helping food vendors and student entrepreneurs reach a wider campus audience through a single platform.

## Project layout

- `src/` contains the application code.
- `src/duconnect/model/user/`, `outlet/`, `item/`, `menu/`, and `review/` group related domain models.
- `tests/` contains the standalone Java test programs, with package paths preserved.

## Compile and run tests (PowerShell)

```powershell
$build = Join-Path $env:TEMP 'du-connect-classes'
New-Item -ItemType Directory -Force -Path $build | Out-Null
$sources = Get-ChildItem src, tests -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d $build $sources

java -cp $build OutletServiceTest
java -cp $build SearchServiceTest
java -cp $build duconnect.service.FileManagerTest
```

Run the console with `java -cp $build Main` after compiling.
