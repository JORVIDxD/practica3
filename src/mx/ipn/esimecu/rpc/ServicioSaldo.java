package mx.ipn.esimecu.rpc;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class ServicioSaldo {
    public static void main(String[] args) throws Exception {
        int puerto = 9091; // Cambiado a 9091 para evitar conflicto con Cockpit
        HttpServer server = HttpServer.create(new InetSocketAddress(puerto), 0);
        
        server.createContext("/saldo", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String response = "{\n" +
                        "  \"cuenta\": \"IPN-ESIME-2026\",\n" +
                        "  \"titular\": \"Jorge - Computacion\",\n" +
                        "  \"saldo_disponible_mxn\": 85400.50,\n" +
                        "  \"estatus\": \"ACTIVA\",\n" +
                        "  \"nodo_jvm\": \"" + System.getenv().getOrDefault("HOSTNAME", "localhost") + "\"\n" +
                        "}";
                
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        server.setExecutor(null);
        System.out.println("Servicio JVM REST iniciado en http://localhost:" + puerto + "/saldo");
        server.start();
    }
}
