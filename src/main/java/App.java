import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.HashMap; // Added missing import
import java.util.concurrent.ConcurrentHashMap;

public class App {
    private static final String FILE_PATH = "/data/inventory.txt";
    private static final Map<String, String> orders = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                Map<String, String> currentData = loadOrders();
                
                // Unique ID to prevent duplication
                String orderId = "Order-" + System.currentTimeMillis();
                
                synchronized(orders) {
                    if (!currentData.containsKey(orderId)) {
                        currentData.put(orderId, "STATUS_PROCESSED_DELIVERED");
                        saveOrders(currentData);
                    }
                }

                String response = "<html><body>" +
                    "<h1>Food Delivery System</h1>" +
                    "<p><b>Success:</b> Order " + orderId + " processed efficiently.</p>" +
                    "<p><b>History:</b> " + currentData.size() + " orders in system.</p>" +
                    "</body></html>";

                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        System.out.println("Server started on port 8080...");
        server.setExecutor(null);
        server.start();
    }

    private static synchronized void saveOrders(Map<String, String> data) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (Map.Entry<String, String> entry : data.entrySet()) {
                writer.println(entry.getKey() + ":" + entry.getValue());
            }
        } catch (IOException e) {
            System.err.println("File Write Error: " + e.getMessage());
        }
    }

    private static Map<String, String> loadOrders() {
        Map<String, String> data = new HashMap<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return data;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2) {
                    data.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            System.err.println("File Read Error: " + e.getMessage());
        }
        return data;
    }
}
