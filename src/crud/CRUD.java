package crud;

import crud.controlador.Controlador;
import crud.modelo.Modelo;
import crud.vista.VistaPrincipal;
import javax.swing.SwingUtilities;

public class CRUD {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Modelo modelo       = new Modelo();
            VistaPrincipal vista = new VistaPrincipal();
            Controlador ctrl    = new Controlador(vista, modelo);
            vista.setControlador(ctrl);
            vista.setVisible(true);
        });
    }
}
