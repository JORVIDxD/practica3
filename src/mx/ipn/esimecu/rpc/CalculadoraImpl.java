package mx.ipn.esimecu.rpc;

import java.net.InetAddress;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class CalculadoraImpl extends UnicastRemoteObject implements Calculadora {
    private static final long serialVersionUID = 1L;
    private static final String DB_URL = "jdbc:sqlite:/root/rmi-lab/bitacora.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Error al cargar el driver de SQLite: " + e.getMessage());
        }
    }

    protected CalculadoraImpl() throws RemoteException { 
        super(0, new SslRMIClientSocketFactory(), new SslRMIServerSocketFactory()); 
    }

    private void registrarEnBD(String operacion, double a, double b, String resultado) {
        String sql = "INSERT INTO operaciones(operacion, operando_a, operando_b, resultado) VALUES(?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, operacion);
            pstmt.setDouble(2, a);
            pstmt.setDouble(3, b);
            pstmt.setString(4, resultado);
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.err.println("Error al guardar en bitácora: " + e.getMessage());
        }
    }

    @Override 
    public double sumar(double a, double b) { 
        double res = a + b;
        registrarEnBD("SUMA", a, b, String.valueOf(res));
        return res; 
    }

    @Override 
    public double restar(double a, double b) { 
        double res = a - b;
        registrarEnBD("RESTA", a, b, String.valueOf(res));
        return res; 
    }

    @Override 
    public double multiplicar(double a, double b) { 
        double res = a * b;
        registrarEnBD("MULTIPLICACION", a, b, String.valueOf(res));
        return res; 
    }

    @Override 
    public double dividir(double a, double b) throws RemoteException {
        if (b == 0.0) {
            registrarEnBD("DIVISION", a, b, "ERROR: División entre cero");
            throw new RemoteException("División entre cero");
        }
        double res = a / b;
        registrarEnBD("DIVISION", a, b, String.valueOf(res));
        return res;
    }

    @Override 
    public String quienSoy() throws RemoteException {
        try {
            return "Calculadora Segura (SSL/TLS) en " + InetAddress.getLocalHost();
        } catch (Exception e) {
            throw new RemoteException("No se pudo resolver el host", e);
        }
    }
}
