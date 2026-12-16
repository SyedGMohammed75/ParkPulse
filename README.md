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

### Build & Run (Desktop Swing App)

From the project root:

```bat
compile.bat
run.bat
```

*(You can also double-click `compile.bat` / `run.bat` in the root folder or inside `scripts/` — both work from any working directory.)*

### Run the Web Interface (`WebServer`)

Launch the responsive browser dashboard (with floor map, rental portal + Leaflet map picker, live database viewer, and history log) on `http://localhost:8080`:

```bat
compile.bat
run-web.bat
```

You can also pass a custom port (e.g. `run-web.bat 9090`) or set the `PORT` / `PARKPULSE_DB` environment variables.

### Manual CLI Build & Run

```bat
javac -encoding UTF-8 -d output -cp "lib\sqlite-jdbc-3.50.3.0.jar;output" src\database\*.java src\utils\*.java src\ui\*.java src\management\*.java src\main\*.java src\web\*.java
java -cp "output;lib\sqlite-jdbc-3.50.3.0.jar" MainApp
```

Or for the Web UI:

```bat
java -cp "output;lib\sqlite-jdbc-3.50.3.0.jar" WebServer 8080
```

---

## Deployment (Docker & Cloud)

ParkPulse includes a zero-extra-dependency JDK HTTP server (`WebServer`), `Dockerfile`, and `render.yaml` so you can deploy it anywhere:

### Docker

```bash
docker build -t parkpulse .
docker run -p 8080:8080 -e PORT=8080 -v parkpulse-data:/app/data parkpulse
```

Open `http://localhost:8080`.

### Cloud Hosting (Render / Railway / Fly.io)
1. Push the repository to GitHub.
2. Create a new **Web Service** from the repo using the included `Dockerfile` (or `render.yaml` Blueprint on Render).
3. Configure environment variables:
   - `PORT` (provided automatically by most platforms; defaults to `8080`)
   - `PARKPULSE_DB` (defaults to `parking.db` locally or `/app/data/parking.db` in Docker; mount a persistent disk or set `/tmp/parking.db` for ephemeral free tiers)
4. Health check endpoint: `GET /api/health`.

### REST API Endpoints
- `GET /api/health` — Server health check
- `GET /api/floors/summary` — Per-floor and total occupancy counts
- `GET /api/slots?floor=1&q=...` — List or search slots (`floor=all` for all floors)
- `POST /api/slots/{id}/entry` — Park vehicle (`{"vehicleNumber":"..."}`)
- `POST /api/slots/{id}/exit` — Release vehicle (`{"ticketId":"..."}`)
- `POST /api/slots/{id}/reserve` — Reserve slot (`{"reserver":"..."}`)
- `POST /api/slots/{id}/release` — Release reservation
- `POST /api/slots/{id}/payment` — Update payment (`{"paymentStatus":"PAID|LATER|PENDING"}`)
- `GET /api/rentals`, `POST /api/rentals`, `DELETE /api/rentals/{id}` — Manage rental spaces
- `GET /api/history?q=...` — Searchable audit log

---

## Project Structure

```text
ParkPulse - Smart Parking System/
├── compile.bat                  # Root build script wrapper
├── run.bat                      # Root desktop app launcher
├── run-web.bat                  # Root web server launcher
├── cleanup.bat                  # Cleans compiled .class files and output/
├── Dockerfile                   # Multi-stage container build for WebServer
├── render.yaml                  # Render.com Docker deployment blueprint
├── parking.db                   # SQLite database (auto-created if missing)
├── lib/
│   └── sqlite-jdbc-3.50.3.0.jar # SQLite JDBC driver (drop flatlaf-3.2.5.jar here optionally)
├── resources/
│   ├── LocationPicker.html      # Interactive OpenStreetMap coordinate picker
│   ├── database/parking.db      # Archived sample database
│   ├── images/                  # Car and EV charging icons
│   └── web/                     # Web UI (index.html, styles.css, app.js)
├── scripts/
│   ├── compile.bat              # Compiles src/ into output/
│   ├── run.bat                  # Launches MainApp (auto-compiles if needed)
│   └── run-web.bat              # Launches WebServer on port 8080 (or %1)
├── src/
│   ├── main/                    # MainApp, CleanParkingApp, CleanParkingGrid
│   ├── database/                # DatabaseManager, ParkingSlotDAO, SlotData
│   ├── management/              # DatabaseViewer, HistoryViewer, RentalPortalDialog, RentalToolbar, FloorPlanManager
│   ├── ui/                      # SmartParkingFloor, PaymentDialog, ModernSlotPanel, ParkingGridPanel, etc.
│   ├── utils/                   # AppEvents, AnimationUtils
│   └── web/                     # WebServer (embedded HTTP server + REST JSON API)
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
