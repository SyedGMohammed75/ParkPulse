# Compilation Guide - Smart Parking System

## Quick Start

### Option 1: Using Batch Scripts (Recommended)
```batch
# Compile the project
compile.bat

# Run the application
run.bat
```

### Option 2: Manual Compilation
```bash
# Compile all Java files
javac -cp "lib\sqlite-jdbc-3.50.3.0.jar;." *.java

# Run the application
java -cp "lib\sqlite-jdbc-3.50.3.0.jar;." MainApp
```

## Compilation Details

### Required Files
- SQLite JDBC driver: `lib\sqlite-jdbc-3.50.3.0.jar`
- All Java source files in the project directory

### Excluded Files
- `LocationPickerJavaBridge.java` - Requires JavaFX (optional, not used in current implementation)

### Core Compiled Files
- **SlotData.java** - Data model with location fields
- **ParkingSlotDAO.java** - Database operations with location support
- **RentalPortalDialog.java** - Rental UI with location picker
- **RentalToolbar.java** - Rental toolbar with location support
- **MainApp.java** - Main application
- All other UI and utility classes

## Features Compiled
✅ Database with location support (latitude, longitude)
✅ Location picker in rental portal
✅ Rental table with location display
✅ Quick-select buttons for Indian cities
✅ Location validation

## Troubleshooting

### "No suitable driver found"
**Problem:** SQLite JDBC driver not found in classpath.
**Solution:** Ensure `lib\sqlite-jdbc-3.50.3.0.jar` exists in the `lib` folder.

### Compilation errors
**Problem:** Multiple Java files showing errors.
**Solution:** 
1. Clean previous compilation: `del *.class`
2. Recompile: `compile.bat`

### LocationPickerJavaBridge errors
**Problem:** JavaFX package errors.
**Solution:** This file has been removed as it requires JavaFX. The location picker uses manual coordinate entry instead.

## Running the Application

After successful compilation, you can run the application using:

```batch
run.bat
```

Or directly:
```bash
java -cp "lib\sqlite-jdbc-3.50.3.0.jar;." MainApp
```

## Location Picker Usage

1. Open the application
2. Navigate to **Rental Portal**
3. Click **Add Rental Space**
4. Fill in slot, owner name, and price
5. Click **📍 Pick Location**
6. Enter coordinates or use quick-select buttons
7. Click **Apply Coordinates**
8. Click **Create Rental**
9. Location appears in the rental table

The location will be displayed in the table as: `Lat: X.XXXX, Lon: Y.YYYY` or `Not set` if not configured.

## Classpath Information

The application uses the following classpath:
```
lib\sqlite-jdbc-3.50.3.0.jar;.
```

Where:
- `lib\sqlite-jdbc-3.50.3.0.jar` - SQLite JDBC driver
- `.` - Current directory (compiled classes)

## Notes

- The database will be auto-created on first run: `parking.db`
- Location columns are automatically added to existing databases
- Default location values are `0.0` (not set)
- Location is optional for rental spaces

