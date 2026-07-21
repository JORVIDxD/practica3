package mx.ipn.esimecu.rpc;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.rmi.ssl.SslRMIClientSocketFactory;
import java.util.List;

public class ClienteRMI {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        
        Registry registry = LocateRegistry.getRegistry(host, 1099, new SslRMIClientSocketFactory());
        
        Calculadora c = (Calculadora) registry.lookup("CalculadoraIPN");
        BitacoraRemota b = (BitacoraRemota) registry.lookup("BitacoraIPN");
        
        System.out.println("=== EJECUTANDO OPERACIONES EN CALCULADORA SEGURA (SSL/TLS) ===");
        System.out.println("Conectado a " + c.quienSoy());
        System.out.println("15 + 25 = " + c.sumar(15, 25));
        System.out.println("50 - 18 = " + c.restar(50, 18));
        System.out.println("12 * 4 = " + c.multiplicar(12, 4));
        
        try {
            System.out.println("10 / 0 = " + c.dividir(10, 0));
        } catch (Exception e) {
            System.out.println("Error remoto controlado: " + e.getMessage());
        }

        System.out.println("\n=== CONSULTANDO BITÁCORA PERSISTENTE CIFRADA (SQLITE) ===");
        List<String> historial = b.obtenerHistorial();
        for (String registro : historial) {
            System.out.println(registro);
        }
    }
}
