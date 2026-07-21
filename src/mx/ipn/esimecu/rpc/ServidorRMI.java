package mx.ipn.esimecu.rpc;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;

public class ServidorRMI {
    public static void main(String[] args) throws Exception {
        SslRMIClientSocketFactory csf = new SslRMIClientSocketFactory();
        SslRMIServerSocketFactory ssf = new SslRMIServerSocketFactory();

        Registry registry = LocateRegistry.createRegistry(1099, csf, ssf); 
        
        Calculadora servicioCalc = new CalculadoraImpl();
        BitacoraRemota servicioBitacora = new BitacoraRemotaImpl();
        
        registry.rebind("CalculadoraIPN", servicioCalc);
        registry.rebind("BitacoraIPN", servicioBitacora);
        
        System.out.println("Servidor RMI SEGURO (SSL/TLS) listo en puerto 1099");
    }
}
