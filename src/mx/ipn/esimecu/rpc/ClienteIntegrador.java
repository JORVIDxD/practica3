package mx.ipn.esimecu.rpc;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ClienteIntegrador {
    private static final String BASE_URL = "http://localhost:8080/cgi-bin/rpc/cotizar.cgi";

    public static void main(String[] args) {
        System.out.println("=== CLIENTE INTEGRADOR RPC HETEROGÉNEO (JAVA -> NGINX -> BASH) ===");
        
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        // Probar dos escenarios de cotización
        consultarCotizacion(client, 2500.0, "premium");
        System.out.println("------------------------------------------------------------------");
        consultarCotizacion(client, 1200.0, "estudiante");
    }

    private static void consultarCotizacion(HttpClient client, double monto, String categoria) {
        try {
            String url = String.format("%s?monto=%.2f&categoria=%s", BASE_URL, monto, categoria);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("URL Solicitada: " + url);
            System.out.println("Código HTTP Response: " + response.statusCode());
            System.out.println("Respuesta Servidor CGI (JSON):");
            System.out.println(response.body());

        } catch (Exception e) {
            System.err.println("Error al comunicar con el Gateway Nginx: " + e.getMessage());
        }
    }
}
