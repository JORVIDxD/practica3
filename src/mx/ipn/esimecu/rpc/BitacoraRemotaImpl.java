package mx.ipn.esimecu.rpc;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BitacoraRemotaImpl extends UnicastRemoteObject implements BitacoraRemota {
    private static final long serialVersionUID = 1L;
    private static final String DB_URL = "jdbc:sqlite:/root/rmi-lab/bitacora.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Error al cargar el driver de SQLite: " + e.getMessage());
        }
    }

    protected BitacoraRemotaImpl() throws RemoteException {
        super(0, new SslRMIClientSocketFactory(), new SslRMIServerSocketFactory());
    }

    @Override
    public List<String> obtenerHistorial() throws RemoteException {
        List<String> historial = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, fecha, operacion, operando_a, operando_b, resultado FROM operaciones ORDER BY id ASC")) {
            
            while (rs.next()) {
                String log = String.format("[%s] ID %d: %s(%.2f, %.2f) = %s",
                        rs.getString("fecha"),
                        rs.getInt("id"),
                        rs.getString("operacion"),
                        rs.getDouble("operando_a"),
                        rs.getDouble("operando_b"),
                        rs.getString("resultado"));
                historial.add(log);
            }
        } catch (Exception e) {
            throw new RemoteException("Error al consultar la bitácora SQLite", e);
        }
        return historial;
    }
}
