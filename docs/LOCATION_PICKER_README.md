# Interactive Location Picker with Leaflet.js

A minimal, free-to-use location picker using Leaflet.js and OpenStreetMap that can be embedded in Java desktop applications.

## Features

- ✅ **Free for commercial and student use** (OpenStreetMap)
- ✅ **No API key required**
- ✅ **Interactive map** centered on India
- ✅ **Click to drop markers**
- ✅ **Display latitude and longitude**
- ✅ **Ready for Java integration**

## Files

- `LocationPicker.html` - The HTML file with Leaflet.js integration
- `LocationPickerJavaBridge.java` - Example Java class for JavaFX integration
- `LOCATION_PICKER_README.md` - This file

## Quick Start

### 1. HTML File (Standalone)

Simply open `LocationPicker.html` in a web browser:
- Click anywhere on the map to drop a marker
- The coordinates will be displayed in the popup and info panel

### 2. Java Integration (JavaFX)

#### Step 1: Add Dependencies

Make sure your Java project has JavaFX configured. For Java 11+, you may need to include JavaFX separately.

#### Step 2: Add the HTML File

Copy `LocationPicker.html` to your project directory (e.g., `resources/locationpicker.html`).

#### Step 3: Use the JavaBridge Class

```java
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;

public class MainApp {
    public void start(Stage stage) {
        // Create the location picker
        LocationPickerJavaBridge picker = new LocationPickerJavaBridge();
        
        // Initialize with the HTML file path
        String htmlPath = getClass().getResource("locationpicker.html").toExternalForm();
        picker.initializeLocationPicker(htmlPath);
        
        // Add to your UI
        BorderPane root = new BorderPane();
        root.setCenter(picker.getWebView());
        
        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("Location Picker");
        stage.setScene(scene);
        stage.show();
    }
}
```

#### Step 4: Handle Location Callbacks

The `LocationReceiver` class in `LocationPickerJavaBridge.java` receives location updates:

```java
public static class LocationReceiver {
    public void onLocationSelected(double lat, double lon) {
        // Handle the selected location
        System.out.println("Selected: " + lat + ", " + lon);
        
        // TODO: Save to database, update UI, etc.
    }
}
```

## Java API Methods

The `LocationPickerJavaBridge` class provides these methods:

### Initialize
```java
picker.initializeLocationPicker(htmlFilePath);
```

### Set Location Programmatically
```java
// Jump to a specific location (e.g., from saved data)
picker.setLocation(20.5937, 78.9629); // India coordinates
```

### Get Current Location
```java
// Get the currently selected location
double[] location = picker.getCurrentLocation();
if (location != null) {
    double lat = location[0];
    double lon = location[1];
    System.out.println("Current location: " + lat + ", " + lon);
}
```

### Clear Selection
```java
// Remove the current marker
picker.clearLocation();
```

### Get WebView
```java
// Get the WebView for embedding in your UI
WebView webView = picker.getWebView();
```

## JavaScript-to-Java Bridge

The HTML file includes commented sections showing where to add JS-Java bridge calls:

```javascript
// In LocationPicker.html, line ~67:
try {
    if (typeof window.javaObject !== 'undefined') {
        window.javaObject.onLocationSelected(lat, lon);
    }
} catch (e) {
    console.log('Java bridge not available: ' + e.message);
}
```

The Java side automatically sets up `window.javaObject` when the page loads.

## Customization

### Change Initial Location

Edit the map initialization in `LocationPicker.html` (line 34):

```javascript
const map = L.map('map').setView([20.5937, 78.9629], 5); // India coordinates
// Change to: [latitude, longitude, zoom level]
```

### Change Map Zoom Level

The last parameter controls zoom:
- 0 = World view
- 5 = Country view (default for India)
- 10 = City view
- 15 = Street view
- 19 = Maximum detail

### Customize Popup Text

Edit the popup content in `LocationPicker.html` (line 56):

```javascript
const popupContent = `
    <b>Your Custom Text</b><br>
    Latitude: ${lat.toFixed(6)}<br>
    Longitude: ${lon.toFixed(6)}
`;
```

## Integration with Smart Parking System

This location picker is designed for the Smart Parking System project. You can use it to:

1. **Select parking locations** on a map
2. **Store GPS coordinates** in the database
3. **Visualize existing parking spots** on the map
4. **Enable users** to pick custom locations for parking

### Database Integration Example

```java
public static class LocationReceiver {
    private ParkingSlotDAO dao;
    
    public void onLocationSelected(double lat, double lon) {
        // Save to database
        if (dao != null) {
            dao.updateParkingLocation(parkingSlotId, lat, lon);
        }
        
        // Update UI
        Platform.runLater(() -> {
            // Refresh parking grid, etc.
        });
    }
}
```

## Requirements

- **HTML**: Modern web browser with JavaScript enabled
- **Java**: Java 8+ with JavaFX support
- **Network**: Internet connection for loading map tiles (OpenStreetMap tiles are cached)

## License

This solution uses:
- **Leaflet.js** - BSD 2-Clause License
- **OpenStreetMap** - Open Database License

Both are free for commercial and educational use.

## Notes

- The map loads tiles from OpenStreetMap servers, requiring an internet connection
- Consider using a local tile server for offline use
- Coordinates are in WGS84 format (standard GPS coordinates)
- The implementation is minimal and can be extended as needed

## Troubleshooting

### Map Not Loading
- Check internet connection
- Verify the HTML file path is correct
- Check browser console for errors

### Java Bridge Not Working
- Make sure `LocationPickerJavaBridge.java` is compiled
- Verify `javaObject` is exposed to JavaScript
- Check Java console for error messages

### Coordinates Not Being Received
- Verify the `LocationReceiver` class is set up correctly
- Check that the HTML has been modified to call `javaObject.onLocationSelected()`
- Ensure the page is fully loaded before interacting

