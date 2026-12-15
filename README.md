# ParkPulse — Smart Parking System

**ParkPulse** is an interactive multi-floor smart parking management desktop application built with **Java Swing** and **SQLite**. It turns multi-level lot operations into a live visual floor plan with vehicle ticketing, slot reservations, EV charging bays, peer-to-peer rental space listings with map coordinates, and searchable audit logs.

---

## Key Features

- **Interactive Multi-Floor Floor Plan (`MainApp` / `SmartParkingFloor`)**
  - Manage **4 floors × 42 slots** (`168` total slots) arranged in structured parking bays with driving aisles, directional lane arrows, and Entry/Exit gates.
  - Color-coded live slot statuses:
    - **Green** — Available (`FREE`)
    - **Red** — Occupied (`OCCUPIED`, with car indicator)
    - **Yellow** — Reserved (`RESERVED`)
    - **Blue (`⚡`)** — EV Charging Station (corner bays `P1`, `P7`, `P36`, `P42` on every floor)
  - Hover highlights, rich tooltips, left-click action picker, and right-click context menu.
  - Live status bar showing per-floor counts (`Free`, `Occupied`, `Reserved`, and active `Rentals`).
- **Vehicle Entry, Exit & Reservations**
  - Automatic 6-character ticket ID generation on vehicle entry and ticket-verified release on exit.
  - Slot reservation and release tracking.
- **Rental Space Portal (`RentalPortalDialog`)**
  - List available slots across floors 1–4 as hourly rental spaces with owner name and hourly rate.
  - Pick GPS coordinates via the interactive **Leaflet / OpenStreetMap** picker (`resources/LocationPicker.html`) with automatic clipboard import, or enter coordinates manually (with quick city presets).
- **Admin & Audit Tools**
  - **Database Viewer** (`View → Database Viewer`) — Searchable, sortable live table of all slots by slot name, vehicle number, ticket ID, or reserver.
  - **History Log** (`View → History Log`) — Searchable timestamped audit trail of `ENTRY`, `EXIT`, `RESERVE`, `RELEASE`, `RENTAL_CREATED`, `RENTAL_REMOVED`, and payment events.
  - **Floor Status** (`View → Floor Status`) — Quick summary of occupancy on the active floor.
- **SQLite Persistence (with In-Memory Fallback)**
  - Automatically initializes `parking.db` on first run via `sqlite-jdbc` (`lib/sqlite-jdbc-3.50.3.0.jar`), and gracefully falls back to an in-memory store if the JDBC driver is absent.
  - Optional **FlatLaf** theme support if `lib/flatlaf-3.2.5.jar` is added.

---

## Quick Start (Windows)

### Prerequisites
- **Java Development Kit (JDK) 8 or higher** (tested on JDK 25)
- SQLite JDBC driver (already bundled in `lib/sqlite-jdbc-3.50.3.0.jar`)

### Build & Run

From the project root:

```bat
compile.bat
run.bat
```

*(You can also double-click `compile.bat` / `run.bat` in the root folder or inside `scripts/` — both work from any working directory.)*

### Manual CLI Build & Run

```bat
javac -encoding UTF-8 -d output -cp "lib\sqlite-jdbc-3.50.3.0.jar;output" src\database\*.java src\utils\*.java src\ui\*.java src\management\*.java src\main\*.java
java -cp "output;lib\sqlite-jdbc-3.50.3.0.jar" MainApp
```

---

## Project Structure

```text
Smart Parking System/
├── compile.bat                  # Root build script wrapper
├── run.bat                      # Root run script wrapper
├── cleanup.bat                  # Cleans compiled .class files and output/
├── parking.db                   # SQLite database (auto-created if missing)
├── lib/
│   └── sqlite-jdbc-3.50.3.0.jar # SQLite JDBC driver (drop flatlaf-3.2.5.jar here optionally)
├── resources/
│   ├── LocationPicker.html      # Interactive OpenStreetMap coordinate picker
│   ├── database/parking.db      # Archived sample database
│   └── images/                  # Car and EV charging icons
├── scripts/
│   ├── compile.bat              # Compiles src/ into output/
│   └── run.bat                  # Launches MainApp (auto-compiles if needed)
├── src/
│   ├── main/                    # MainApp, CleanParkingApp, CleanParkingGrid
│   ├── database/                # DatabaseManager, ParkingSlotDAO, SlotData
│   ├── management/              # DatabaseViewer, HistoryViewer, RentalPortalDialog, RentalToolbar, FloorPlanManager
│   ├── ui/                      # SmartParkingFloor, PaymentDialog, ModernSlotPanel, ParkingGridPanel, etc.
│   └── utils/                   # AppEvents, AnimationUtils
└── docs/                        # Project report, UML (.puml) diagrams, and technical guides
```

---

## Documentation

Additional design notes, architecture diagrams, and guides are available in `docs/`:
- [Project Report](docs/PROJECT_REPORT.md)
- [Project Catalog](docs/PROJECT_CATALOG.md)
- [Compilation Guide](docs/COMPILATION_GUIDE.md)
- [Location Picker Guide](docs/LOCATION_PICKER_README.md)
- [System Architecture UML](docs/SYSTEM_ARCHITECTURE.puml) & [Class Diagram](docs/CLASS_DIAGRAM.puml)

---

## Authors

Developed by:
- **Syed Gaffar Mohammed**
- **Aryav Pandey**
- **Snehal Haldar**
- **Anuj Kumar**
