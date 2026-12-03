package sistemas;
import frontend.InicioVista;
import javax.swing.SwingUtilities;
/*
import modelos.cliente;
import modelos.estadoorden;
import modelos.mecanico;
import modelos.ordenesdetrabajo;
import modelos.repuesto;
import vehiculo.auto;
import vehiculo.camioneta;
import vehiculo.moto;
import vehiculo.tipovehiculo;
*/

public class main {
    public static void main(String[] args) {
        menu aMenu = new menu();
        aMenu.cargar();
        
        SwingUtilities.invokeLater(() -> {
            new InicioVista(aMenu).mostrar();
        });
    }
}