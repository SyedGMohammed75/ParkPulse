@echo off
echo Creating directory structure if not exists...
if not exist "src\main" mkdir "src\main"
if not exist "src\database" mkdir "src\database"
if not exist "src\ui" mkdir "src\ui"
if not exist "src\utils" mkdir "src\utils"
if not exist "src\management" mkdir "src\management"
if not exist "docs" mkdir "docs"
if not exist "resources\images" mkdir "resources\images"
if not exist "resources\database" mkdir "resources\database"
if not exist "lib" mkdir "lib"
if not exist "logs" mkdir "logs"
if not exist "scripts" mkdir "scripts"

echo Moving files to their directories...

REM Moving main application files
move MainApp.java src\main\
move CleanParkingApp.java src\main\
move CleanParkingGrid.java src\main\

REM Moving database files
move DatabaseManager.java src\database\
move ParkingSlotDAO.java src\database\
move SlotData.java src\database\

REM Moving UI components
move ModernDialog.java src\ui\
move ModernSlotPanel.java src\ui\
move RealisticParkingFloorPanel.java src\ui\
move RealisticParkingGridPanel.java src\ui\
move ParkingGridPanel.java src\ui\
move SmartParkingFloor.java src\ui\

REM Moving utility files
move AnimationUtils.java src\utils\
move AppEvents.java src\utils\

REM Moving management interface files
move DatabaseViewer.java src\management\
move HistoryViewer.java src\management\
move FloorPlanManager.java src\management\
move RentalToolbar.java src\management\
move RentalPortalDialog.java src\management\

REM Moving documentation files
move README.md docs\
move COMPILATION_GUIDE.md docs\
move IMPLEMENTATION_SUMMARY.md docs\
move CLEAN_INTERACTIVE_UI_SUMMARY.md docs\
move REALISTIC_FLOOR_PLAN_FEATURES.md docs\
move LOCATION_PICKER_README.md docs\
move LOCATION_PICKER_IMPLEMENTATION.md docs\
move MODERNIZATION_GUIDE.md docs\
move PROJECT_REPORT.md docs\
move PROJECT_CATALOG.md docs\

REM Moving build and execution files
move compile.bat scripts\
move run.bat scripts\

REM Moving integration files
move INTEGRATION_EXAMPLE.java src\main\
move IntegrationExample.java src\main\

REM Moving HTML components
move LocationPicker.html resources\

REM Moving UML diagrams
move output\MainApp.puml docs\

REM Moving additional UI components
move LegendPanel.java src\ui\
move PaymentDialog.java src\ui\
move SlotPanel.java src\ui\
move StatusBarPanel.java src\ui\
move ModernParkingFloorExample.java src\ui\

REM Moving image resources
move car.png resources\images\
move electric.jpg resources\images\

REM Moving library files
move sqlite-jdbc-3.50.3.0.jar lib\

REM Moving log files
move log.txt logs\

REM Moving database file
move parking.db resources\database\

echo Organization complete!
pause