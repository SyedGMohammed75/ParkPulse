# Smart Parking System

A modern, interactive parking management system built with Java Swing, featuring real-time visualization, multi-floor support, and comprehensive parking space management.

## 🚀 Quick Start

### Prerequisites
- Java Runtime Environment (JRE) 8 or higher
- SQLite support
- Minimum 4GB RAM
- 1024x768 or higher screen resolution

### Installation
1. Clone the repository or download the source code
2. Ensure Java is installed and properly configured
3. Run the compilation script:
```bash
compile.bat
```
4. Start the application:
```bash
run.bat
```

## 🎯 Key Features

- **Interactive Floor Plans**: Real-time visualization of parking spaces across multiple floors
- **Smart Space Management**: Dynamic slot allocation, reservations, and vehicle tracking
- **Modern UI**: Clean, responsive interface with intuitive controls
- **Administrative Tools**: Database viewer, history logging, and rental management
- **Special Parking**: Support for disabled spaces and charging stations

## 📚 Documentation Index

### User Guides
- [Project Report](PROJECT_REPORT.md) - Comprehensive project documentation
- [Implementation Summary](IMPLEMENTATION_SUMMARY.md) - Technical implementation details
- [Compilation Guide](COMPILATION_GUIDE.md) - Build and run instructions

### Technical Documentation
- [Clean Interactive UI](CLEAN_INTERACTIVE_UI_SUMMARY.md) - UI/UX implementation details
- [Realistic Floor Plan](REALISTIC_FLOOR_PLAN_FEATURES.md) - Floor plan visualization features
- [Location Picker Guide](LOCATION_PICKER_README.md) - Location selection implementation
- [Modernization Guide](MODERNIZATION_GUIDE.md) - Code modernization and updates
 - [System Architecture Diagram](SYSTEM_ARCHITECTURE.puml) - High-level components and relationships (PlantUML)
  - [System Architecture (Medium)](SYSTEM_ARCHITECTURE_MED.puml) - Medium detail view
  - [System Architecture (Condensed)](SYSTEM_ARCHITECTURE_MIN.puml) - Minimal components & data flow
 - [Class Diagram](CLASS_DIAGRAM.puml) - Core classes and relationships (PlantUML)
  - [MainApp UML (Condensed)](MAINAPP_CLASS_MIN.puml) - Minimal class view

#### Rendering the Architecture Diagram
Use any PlantUML renderer or VS Code extension to export `SYSTEM_ARCHITECTURE.puml` to PNG/SVG.
Example (Docker):
```bash
docker run --rm -v $(pwd)/docs:/work plantuml/plantuml -tpng SYSTEM_ARCHITECTURE.puml
```

#### Rendering the Medium Architecture Diagram
```bash
docker run --rm -v $(pwd)/docs:/work plantuml/plantuml -tpng SYSTEM_ARCHITECTURE_MED.puml
```

#### Rendering the Condensed Architecture Diagram
```bash
docker run --rm -v $(pwd)/docs:/work plantuml/plantuml -tpng SYSTEM_ARCHITECTURE_MIN.puml
```

#### Rendering the Class Diagram
```bash
docker run --rm -v $(pwd)/docs:/work plantuml/plantuml -tpng CLASS_DIAGRAM.puml
```

#### Rendering the Condensed MainApp UML
```bash
docker run --rm -v $(pwd)/docs:/work plantuml/plantuml -tpng MAINAPP_CLASS_MIN.puml
```

## 💡 Core Features

### Parking Management
- Real-time slot status tracking
- Vehicle entry/exit management
- Ticket generation and validation
- Reservation system
- Special slot types (disabled, charging)

### Administrative Features
- Database management interface
- Transaction history tracking
- Rental period management
- Occupancy statistics
- Floor status monitoring

### User Interface
- Interactive slot selection
- Context menus for quick actions
- Real-time status updates
- Responsive design
- Visual feedback and animations

## 🔧 Technical Stack

- **Frontend**: Java Swing with FlatLaf Look & Feel
- **Graphics**: Java2D for custom components
- **Database**: SQLite with JDBC
- **Architecture**: MVC pattern with event-driven updates

## 📋 Usage Guide

### Basic Operations
1. **Vehicle Entry**
   - Click available slot
   - Select "Vehicle Entry"
   - Enter vehicle number
   - Receive parking ticket

2. **Vehicle Exit**
   - Click occupied slot
   - Choose "Vehicle Exit"
   - Enter ticket number
   - Confirm exit

3. **Slot Reservation**
   - Select empty slot
   - Choose "Reserve"
   - Enter reservation details

### Administrative Tasks
1. **View Database**: Menu → View → Database Viewer
2. **Check History**: Menu → View → History Log
3. **Manage Rentals**: Menu → View → Rental Portal
4. **Floor Status**: Menu → View → Floor Status

## 🛠 Development

### Building from Source
1. Ensure JDK 8 or higher is installed
2. Clone the repository
3. Run `compile.bat`
4. Start with `run.bat`

### Project Structure
```
Smart Parking System/
├── src/
│   ├── MainApp.java           # Application entry point
│   ├── DatabaseManager.java   # Database operations
│   ├── UI Components/        
│   │   ├── SmartParkingFloor.java
│   │   ├── ParkingSlotComponent.java
│   │   └── ModernSlotPanel.java
│   └── Utils/
│       ├── AppEvents.java
│       └── AnimationUtils.java
├── resources/
│   └── database/
│       └── parking.db
├── docs/
│   └── (documentation files)
└── scripts/
    ├── compile.bat
    └── run.bat
```

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🔍 Support

For support and queries:
1. Check the documentation
2. Review existing issues
3. Create a new issue if needed

## 🎉 Acknowledgments

- Development Team
- UI/UX Contributors
- Testing Team
- Documentation Contributors