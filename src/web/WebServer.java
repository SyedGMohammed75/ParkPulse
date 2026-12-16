import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;

/**
 * Lightweight embedded HTTP server exposing ParkPulse REST API and Web UI.
 * Uses only standard JDK classes + existing ParkingSlotDAO.
 */
public class WebServer {
    private static final Path WEB_ROOT = Paths.get("resources", "web").toAbsolutePath().normalize();
    private static final Path IMAGES_ROOT = Paths.get("resources", "images").toAbsolutePath().normalize();
    private static final Path LOCATION_PICKER = Paths.get("resources", "LocationPicker.html").toAbsolutePath().normalize();

    private final ParkingSlotDAO dao;
    private final int port;
    private HttpServer server;

    public WebServer(ParkingSlotDAO dao, int port) {
        this.dao = dao;
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/api/", this::handleApi);
        server.createContext("/", this::handleStatic);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
    }

    public void stop(int delaySeconds) {
        if (server != null) {
            server.stop(delaySeconds);
        }
    }

    public int getPort() {
        return server != null ? server.getAddress().getPort() : port;
    }

    public static void main(String[] args) throws Exception {
        int port = resolvePort(args);
        ParkingSlotDAO dao = new ParkingSlotDAO();
        WebServer webServer = new WebServer(dao, port);
        webServer.start();
        System.out.println("ParkPulse Web UI running at http://localhost:" + webServer.getPort());
    }

    private static int resolvePort(String[] args) {
        if (args != null && args.length > 0) {
            try {
                return Integer.parseInt(args[0].trim());
            } catch (NumberFormatException ignored) {}
        }
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.trim().isEmpty()) {
            try {
                return Integer.parseInt(envPort.trim());
            } catch (NumberFormatException ignored) {}
        }
        return 8080;
    }

    // ---------------- Static File Serving ----------------

    private void handleStatic(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod()) && !"HEAD".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String rawPath = ex.getRequestURI().getPath();
        if (rawPath == null || rawPath.isEmpty() || "/".equals(rawPath)) {
            rawPath = "/index.html";
        }

        Path target = null;
        if ("/LocationPicker.html".equals(rawPath)) {
            target = LOCATION_PICKER;
        } else if (rawPath.startsWith("/images/")) {
            String rel = rawPath.substring("/images/".length());
            target = safeResolve(IMAGES_ROOT, rel);
        } else {
            String rel = rawPath.startsWith("/") ? rawPath.substring(1) : rawPath;
            target = safeResolve(WEB_ROOT, rel);
        }

        if (target == null || !Files.exists(target) || Files.isDirectory(target)) {
            // SPA fallback for unknown non-asset paths
            if (!rawPath.contains(".")) {
                target = WEB_ROOT.resolve("index.html");
            }
            if (target == null || !Files.exists(target) || Files.isDirectory(target)) {
                sendText(ex, 404, "text/plain; charset=utf-8", "404 Not Found");
                return;
            }
        }

        byte[] data = Files.readAllBytes(target);
        Headers headers = ex.getResponseHeaders();
        headers.set("Content-Type", contentType(target.getFileName().toString()));
        headers.set("Cache-Control", "no-cache");
        if ("HEAD".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(200, -1);
        } else {
            ex.sendResponseHeaders(200, data.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(data);
            }
        }
    }

    private static Path safeResolve(Path root, String relative) {
        if (relative == null || relative.contains("..")) return null;
        Path resolved = root.resolve(relative).normalize();
        return resolved.startsWith(root) ? resolved : null;
    }

    private static String contentType(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".html")) return "text/html; charset=utf-8";
        if (lower.endsWith(".css")) return "text/css; charset=utf-8";
        if (lower.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (lower.endsWith(".json")) return "application/json; charset=utf-8";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    // ---------------- REST API Routing ----------------

    private void handleApi(HttpExchange ex) throws IOException {
        addCorsHeaders(ex.getResponseHeaders());
        String method = ex.getRequestMethod().toUpperCase(Locale.ROOT);
        if ("OPTIONS".equals(method)) {
            ex.sendResponseHeaders(204, -1);
            return;
        }

        String path = ex.getRequestURI().getPath();
        Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());

        try {
            if ("GET".equals(method) && "/api/health".equals(path)) {
                sendJson(ex, 200, "{\"status\":\"ok\",\"app\":\"ParkPulse\"}");
                return;
            }

            if ("GET".equals(method) && "/api/floors/summary".equals(path)) {
                handleFloorsSummary(ex);
                return;
            }

            if ("GET".equals(method) && "/api/slots".equals(path)) {
                handleGetSlots(ex, query);
                return;
            }

            if ("GET".equals(method) && "/api/history".equals(path)) {
                handleGetHistory(ex, query);
                return;
            }

            if ("/api/rentals".equals(path)) {
                if ("GET".equals(method)) {
                    handleGetRentals(ex);
                    return;
                }
                if ("POST".equals(method)) {
                    handleCreateRental(ex);
                    return;
                }
                sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            if (path.startsWith("/api/rentals/") && "DELETE".equals(method)) {
                int slotId = parseTrailingId(path, "/api/rentals/");
                if (slotId <= 0) {
                    sendJson(ex, 400, "{\"error\":\"Invalid slot ID\"}");
                    return;
                }
                handleDeleteRental(ex, slotId);
                return;
            }

            if (path.startsWith("/api/slots/") && "POST".equals(method)) {
                handleSlotAction(ex, path);
                return;
            }

            sendJson(ex, 404, "{\"error\":\"Endpoint not found\"}");
        } catch (IllegalArgumentException badReq) {
            sendJson(ex, 400, "{\"error\":\"" + esc(badReq.getMessage()) + "\"}");
        } catch (Exception err) {
            err.printStackTrace();
            sendJson(ex, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private void handleFloorsSummary(HttpExchange ex) throws IOException {
        int totalFree = 0, totalOcc = 0, totalRes = 0, totalRental = 0, totalEv = 0;
        List<SlotData> all = dao.getAllSlots();
        StringBuilder floorsJson = new StringBuilder("[");
        for (int f = 1; f <= 4; f++) {
            int free = 0, occ = 0, res = 0, rental = 0, ev = 0, total = 0;
            for (SlotData s : all) {
                if (s.getFloor() != f) continue;
                total++;
                if (s.isCharging()) ev++;
                if (s.isRentalSlot() || s.isRental()) rental++;
                else if (s.isOccupied()) occ++;
                else if (s.isReserved()) res++;
                else if (s.isFree()) free++;
            }
            totalFree += free;
            totalOcc += occ;
            totalRes += res;
            totalRental += rental;
            totalEv += ev;
            if (f > 1) floorsJson.append(",");
            floorsJson.append(String.format(Locale.ROOT,
                    "{\"floor\":%d,\"total\":%d,\"free\":%d,\"occupied\":%d,\"reserved\":%d,\"rentals\":%d,\"charging\":%d}",
                    f, total, free, occ, res, rental, ev));
        }
        floorsJson.append("]");
        String json = String.format(Locale.ROOT,
                "{\"totals\":{\"total\":%d,\"free\":%d,\"occupied\":%d,\"reserved\":%d,\"rentals\":%d,\"charging\":%d},\"floors\":%s}",
                all.size(), totalFree, totalOcc, totalRes, totalRental, totalEv, floorsJson);
        sendJson(ex, 200, json);
    }

    private void handleGetSlots(HttpExchange ex, Map<String, String> query) throws IOException {
        String q = query.get("q");
        String floorParam = query.get("floor");
        List<SlotData> slots;

        if (q != null && !q.trim().isEmpty()) {
            slots = dao.searchSlots(q.trim());
            if (floorParam != null && !floorParam.trim().isEmpty() && !"all".equalsIgnoreCase(floorParam.trim())) {
                int f = parsePositiveInt(floorParam, "floor");
                List<SlotData> filtered = new ArrayList<>();
                for (SlotData s : slots) {
                    if (s.getFloor() == f) filtered.add(s);
                }
                slots = filtered;
            }
        } else if (floorParam == null || floorParam.trim().isEmpty() || "all".equalsIgnoreCase(floorParam.trim())) {
            slots = dao.getAllSlots();
        } else {
            int f = parsePositiveInt(floorParam, "floor");
            slots = dao.getSlotsForFloor(f);
        }

        int free = 0, occ = 0, res = 0, rental = 0, charging = 0;
        StringBuilder arr = new StringBuilder("[");
        for (int i = 0; i < slots.size(); i++) {
            SlotData s = slots.get(i);
            if (s.isCharging()) charging++;
            if (s.isRentalSlot() || s.isRental()) rental++;
            else if (s.isOccupied()) occ++;
            else if (s.isReserved()) res++;
            else if (s.isFree()) free++;

            if (i > 0) arr.append(",");
            arr.append(slotToJson(s));
        }
        arr.append("]");

        String json = String.format(Locale.ROOT,
                "{\"counts\":{\"total\":%d,\"free\":%d,\"occupied\":%d,\"reserved\":%d,\"rentals\":%d,\"charging\":%d},\"slots\":%s}",
                slots.size(), free, occ, res, rental, charging, arr);
        sendJson(ex, 200, json);
    }

    private void handleGetHistory(HttpExchange ex, Map<String, String> query) throws IOException {
        String q = query.getOrDefault("q", "");
        List<String[]> rows = dao.getHistory(q);
        StringBuilder arr = new StringBuilder("[");
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (i > 0) arr.append(",");
            arr.append("{")
                    .append("\"id\":").append(jsonStr(r.length > 0 ? r[0] : "")).append(",")
                    .append("\"slotId\":").append(jsonStr(r.length > 1 ? r[1] : "")).append(",")
                    .append("\"vehicleNumber\":").append(jsonStr(r.length > 2 ? r[2] : "")).append(",")
                    .append("\"ticketId\":").append(jsonStr(r.length > 3 ? r[3] : "")).append(",")
                    .append("\"action\":").append(jsonStr(r.length > 4 ? r[4] : "")).append(",")
                    .append("\"timestamp\":").append(jsonStr(r.length > 5 ? r[5] : ""))
                    .append("}");
        }
        arr.append("]");
        sendJson(ex, 200, "{\"history\":" + arr + "}");
    }

    private void handleGetRentals(HttpExchange ex) throws IOException {
        List<SlotData> rentals = dao.getRentalSpaces();
        StringBuilder arr = new StringBuilder("[");
        for (int i = 0; i < rentals.size(); i++) {
            if (i > 0) arr.append(",");
            arr.append(slotToJson(rentals.get(i)));
        }
        arr.append("]");
        sendJson(ex, 200, "{\"rentals\":" + arr + "}");
    }

    private void handleCreateRental(HttpExchange ex) throws IOException {
        Map<String, String> body = parseFlatJson(readBody(ex));
        int slotId = parsePositiveInt(body.get("slotId"), "slotId");
        String owner = requireNonEmpty(body.get("owner"), "Owner name is required");
        double price = parseDouble(body.get("price"), "price");
        if (price <= 0) {
            throw new IllegalArgumentException("Price per hour must be greater than 0");
        }
        double lat = body.containsKey("latitude") ? parseDouble(body.get("latitude"), "latitude") : 0.0;
        double lon = body.containsKey("longitude") ? parseDouble(body.get("longitude"), "longitude") : 0.0;
        if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            throw new IllegalArgumentException("Coordinates out of range");
        }

        SlotData slot = dao.getSlot(slotId);
        if (slot == null) {
            sendJson(ex, 404, "{\"error\":\"Slot not found\"}");
            return;
        }
        if (!slot.isFree()) {
            sendJson(ex, 409, "{\"error\":\"Only FREE slots can be converted to rental spaces\"}");
            return;
        }

        dao.createRentalSpace(slotId, owner, price, lat, lon);
        sendJson(ex, 201, "{\"slot\":" + slotToJson(dao.getSlot(slotId)) + "}");
    }

    private void handleDeleteRental(HttpExchange ex, int slotId) throws IOException {
        SlotData slot = dao.getSlot(slotId);
        if (slot == null) {
            sendJson(ex, 404, "{\"error\":\"Slot not found\"}");
            return;
        }
        if (!slot.isRentalSlot() && !slot.isRental()) {
            sendJson(ex, 409, "{\"error\":\"Slot is not a rental space\"}");
            return;
        }
        dao.removeRentalSpace(slotId);
        sendJson(ex, 200, "{\"removed\":true,\"slot\":" + slotToJson(dao.getSlot(slotId)) + "}");
    }

    private void handleSlotAction(HttpExchange ex, String path) throws IOException {
        // Expected: /api/slots/{id}/{action}
        String rest = path.substring("/api/slots/".length());
        int slash = rest.indexOf('/');
        if (slash <= 0 || slash == rest.length() - 1) {
            sendJson(ex, 404, "{\"error\":\"Invalid slot action path\"}");
            return;
        }
        int slotId = parsePositiveInt(rest.substring(0, slash), "slotId");
        String action = rest.substring(slash + 1).toLowerCase(Locale.ROOT);

        SlotData slot = dao.getSlot(slotId);
        if (slot == null) {
            sendJson(ex, 404, "{\"error\":\"Slot not found\"}");
            return;
        }

        Map<String, String> body = parseFlatJson(readBody(ex));

        switch (action) {
            case "entry": {
                if (slot.isOccupied()) {
                    sendJson(ex, 409, "{\"error\":\"Slot is already occupied\"}");
                    return;
                }
                if (slot.isRental() || slot.isRentalSlot()) {
                    sendJson(ex, 409, "{\"error\":\"Rental slot must be removed from Rental Portal first\"}");
                    return;
                }
                String vehicle = requireNonEmpty(body.get("vehicleNumber"), "Vehicle number is required");
                String ticket = UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
                dao.assignVehicle(slotId, vehicle, ticket);
                sendJson(ex, 200, "{\"ticketId\":" + jsonStr(ticket) + ",\"slot\":" + slotToJson(dao.getSlot(slotId)) + "}");
                break;
            }
            case "exit": {
                if (!slot.isOccupied()) {
                    sendJson(ex, 409, "{\"error\":\"Slot is not occupied\"}");
                    return;
                }
                String ticketId = requireNonEmpty(body.get("ticketId"), "Ticket ID is required").toUpperCase(Locale.ROOT);
                boolean released = dao.releaseVehicle(slotId, ticketId);
                if (!released) {
                    sendJson(ex, 400, "{\"error\":\"Invalid Ticket ID\"}");
                    return;
                }
                sendJson(ex, 200, "{\"released\":true,\"slot\":" + slotToJson(dao.getSlot(slotId)) + "}");
                break;
            }
            case "reserve": {
                if (slot.isOccupied()) {
                    sendJson(ex, 409, "{\"error\":\"Occupied slot cannot be reserved\"}");
                    return;
                }
                if (slot.isReserved()) {
                    sendJson(ex, 409, "{\"error\":\"Slot is already reserved\"}");
                    return;
                }
                if (slot.isRental() || slot.isRentalSlot()) {
                    sendJson(ex, 409, "{\"error\":\"Rental slot cannot be reserved here\"}");
                    return;
                }
                String reserver = requireNonEmpty(body.get("reserver"), "Reserver name is required");
                dao.reserveSlot(slotId, reserver);
                sendJson(ex, 200, "{\"slot\":" + slotToJson(dao.getSlot(slotId)) + "}");
                break;
            }
            case "release": {
                if (!slot.isReserved()) {
                    sendJson(ex, 409, "{\"error\":\"Slot is not reserved\"}");
                    return;
                }
                dao.releaseReservation(slotId);
                sendJson(ex, 200, "{\"slot\":" + slotToJson(dao.getSlot(slotId)) + "}");
                break;
            }
            case "payment": {
                String status = requireNonEmpty(body.get("paymentStatus"), "paymentStatus is required").toUpperCase(Locale.ROOT);
                if (!"PAID".equals(status) && !"LATER".equals(status) && !"PENDING".equals(status)) {
                    throw new IllegalArgumentException("paymentStatus must be PAID, LATER, or PENDING");
                }
                dao.updatePaymentStatus(slotId, status);
                sendJson(ex, 200, "{\"slot\":" + slotToJson(dao.getSlot(slotId)) + "}");
                break;
            }
            default:
                sendJson(ex, 404, "{\"error\":\"Unknown slot action\"}");
        }
    }

    // ---------------- JSON & HTTP Helpers ----------------

    private static String slotToJson(SlotData s) {
        if (s == null) return "null";
        String code = "F" + s.getFloor() + "P" + s.getSlotNumber();
        return String.format(Locale.ROOT,
                "{\"slotId\":%d,\"floor\":%d,\"slotNumber\":%d,\"code\":%s,\"slotName\":%s," +
                "\"status\":%s,\"slotType\":%s,\"reserver\":%s,\"vehicleNumber\":%s," +
                "\"ticketId\":%s,\"paymentStatus\":%s,\"rentalOwner\":%s," +
                "\"rentalPrice\":%.2f,\"latitude\":%.6f,\"longitude\":%.6f}",
                s.getSlotId(),
                s.getFloor(),
                s.getSlotNumber(),
                jsonStr(code),
                jsonStr(s.getSlotName()),
                jsonStr(s.getStatus()),
                jsonStr(s.getSlotType()),
                jsonStr(s.getReserver()),
                jsonStr(s.getVehicleNumber()),
                jsonStr(s.getTicketId()),
                jsonStr(s.getPaymentStatus()),
                jsonStr(s.getRentalOwner()),
                s.getRentalPrice(),
                s.getLatitude(),
                s.getLongitude());
    }

    private static String jsonStr(String s) {
        return s == null ? "null" : "\"" + esc(s) + "\"";
    }

    private static String esc(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\b': out.append("\\b"); break;
                case '\f': out.append("\\f"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        return out.toString();
    }

    private static String readBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            int total = 0;
            while ((n = is.read(buf)) != -1) {
                total += n;
                if (total > 65536) {
                    throw new IllegalArgumentException("Request body too large");
                }
                bos.write(buf, 0, n);
            }
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Parses a flat JSON object {"key": "value", "num": 12.3} into String key/value pairs.
     */
    private static Map<String, String> parseFlatJson(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null) return map;
        String trimmed = json.trim();
        if (trimmed.isEmpty() || "{}".equals(trimmed)) return map;
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) {
            throw new IllegalArgumentException("Invalid JSON object");
        }

        int i = 1;
        int len = trimmed.length() - 1;
        while (i < len) {
            while (i < len && (Character.isWhitespace(trimmed.charAt(i)) || trimmed.charAt(i) == ',')) i++;
            if (i >= len) break;

            if (trimmed.charAt(i) != '"') {
                throw new IllegalArgumentException("Expected JSON string key");
            }
            int[] keyEnd = new int[1];
            String key = readJsonString(trimmed, i, keyEnd);
            i = keyEnd[0];

            while (i < len && Character.isWhitespace(trimmed.charAt(i))) i++;
            if (i >= len || trimmed.charAt(i) != ':') {
                throw new IllegalArgumentException("Expected ':' after JSON key");
            }
            i++;
            while (i < len && Character.isWhitespace(trimmed.charAt(i))) i++;
            if (i >= len) break;

            String value;
            if (trimmed.charAt(i) == '"') {
                int[] valEnd = new int[1];
                value = readJsonString(trimmed, i, valEnd);
                i = valEnd[0];
            } else {
                int start = i;
                while (i < len && trimmed.charAt(i) != ',' && !Character.isWhitespace(trimmed.charAt(i))) {
                    i++;
                }
                value = trimmed.substring(start, i);
                if ("null".equals(value)) {
                    value = null;
                }
            }
            map.put(key, value);
        }
        return map;
    }

    private static String readJsonString(String src, int startQuote, int[] outNextIdx) {
        StringBuilder sb = new StringBuilder();
        int i = startQuote + 1;
        int len = src.length();
        while (i < len) {
            char c = src.charAt(i++);
            if (c == '"') {
                outNextIdx[0] = i;
                return sb.toString();
            }
            if (c == '\\' && i < len) {
                char esc = src.charAt(i++);
                switch (esc) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (i + 4 <= len) {
                            sb.append((char) Integer.parseInt(src.substring(i, i + 4), 16));
                            i += 4;
                        }
                        break;
                    default: sb.append(esc);
                }
            } else {
                sb.append(c);
            }
        }
        throw new IllegalArgumentException("Unterminated JSON string");
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> params = new HashMap<>();
        if (rawQuery == null || rawQuery.isEmpty()) return params;
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                try {
                    String k = URLDecoder.decode(pair.substring(0, eq), "UTF-8");
                    String v = URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
                    params.put(k, v);
                } catch (java.io.UnsupportedEncodingException ignored) {}
            }
        }
        return params;
    }

    private static int parseTrailingId(String path, String prefix) {
        String tail = path.substring(prefix.length());
        try {
            return Integer.parseInt(tail);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static int parsePositiveInt(String val, String field) {
        if (val == null || val.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required");
        }
        try {
            int n = Integer.parseInt(val.trim());
            if (n <= 0) throw new IllegalArgumentException(field + " must be positive");
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer for " + field);
        }
    }

    private static double parseDouble(String val, String field) {
        if (val == null || val.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required");
        }
        try {
            return Double.parseDouble(val.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number for " + field);
        }
    }

    private static String requireNonEmpty(String val, String message) {
        if (val == null || val.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return val.trim();
    }

    private static void addCorsHeaders(Headers headers) {
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendJson(HttpExchange ex, int status, String json) throws IOException {
        sendText(ex, status, "application/json; charset=utf-8", json);
    }

    private static void sendText(HttpExchange ex, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
