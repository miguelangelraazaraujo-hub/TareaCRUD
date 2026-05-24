package crud.controlador;

import crud.modelo.*;
import crud.vista.VistaPrincipal;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JOptionPane;

public class Controlador {

    private final VistaPrincipal vista;
    private final Modelo modelo;

    public Controlador(VistaPrincipal vista, Modelo modelo) {
        this.vista  = vista;
        this.modelo = modelo;
        try {
            modelo.inicializarBD();
            recargarTodo();
        } catch (SQLException e) {
            error("Error al inicializar la BD", e);
        }
    }

    // --------------------------------------------------------- refresh

    public void recargarTodo() {
        recargarCustomers();
        recargarOrders();
        recargarShipments();
    }

    public void recargarCustomers() {
        try {
            vista.setCustomers(modelo.getCustomers());
        } catch (SQLException e) { error("Error al cargar clientes", e); }
    }

    public void recargarOrders() {
        try {
            vista.setOrders(modelo.getOrders());
            vista.refreshOrderCombo(modelo.getCustomers());
        } catch (SQLException e) { error("Error al cargar pedidos", e); }
    }

    public void recargarShipments() {
        try {
            vista.setShipments(modelo.getShipments());
            vista.refreshShipmentCombo(modelo.getOrders());
        } catch (SQLException e) { error("Error al cargar envíos", e); }
    }

    // --------------------------------------------------------- Customers

    public void insertarCustomer(String name) {
        if (name.isBlank()) { aviso("El nombre no puede estar vacío."); return; }
        try {
            modelo.insertCustomer(name.trim());
            recargarCustomers();
            recargarOrders();   // combos depend on customers
        } catch (SQLException e) { error("Error al insertar cliente", e); }
    }

    public void actualizarCustomer(int id, String name) {
        if (name.isBlank()) { aviso("El nombre no puede estar vacío."); return; }
        try {
            modelo.updateCustomer(id, name.trim());
            recargarCustomers();
            recargarOrders();
        } catch (SQLException e) { error("Error al modificar cliente", e); }
    }

    public void borrarCustomer(int id) {
        if (!confirmar("¿Borrar cliente y todos sus pedidos/envíos?")) return;
        try {
            modelo.deleteCustomer(id);
            recargarTodo();
        } catch (SQLException e) { error("Error al borrar cliente", e); }
    }

    // --------------------------------------------------------- Orders

    public void insertarOrder(int customerId, String dateStr) {
        LocalDate date = parseDate(dateStr);
        if (date == null) return;
        try {
            modelo.insertOrder(customerId, date);
            recargarOrders();
            recargarShipments();
        } catch (SQLException e) { error("Error al insertar pedido", e); }
    }

    public void actualizarOrder(int id, int customerId, String dateStr) {
        LocalDate date = parseDate(dateStr);
        if (date == null) return;
        try {
            modelo.updateOrder(id, customerId, date);
            recargarOrders();
        } catch (SQLException e) { error("Error al modificar pedido", e); }
    }

    public void borrarOrder(int id) {
        if (!confirmar("¿Borrar pedido y todos sus envíos?")) return;
        try {
            modelo.deleteOrder(id);
            recargarOrders();
            recargarShipments();
        } catch (SQLException e) { error("Error al borrar pedido", e); }
    }

    // --------------------------------------------------------- Shipments

    public void insertarShipment(int orderId, String dateStr) {
        LocalDate date = parseDate(dateStr);
        if (date == null) return;
        try {
            modelo.insertShipment(orderId, date);
            recargarShipments();
        } catch (SQLException e) { error("Error al insertar envío", e); }
    }

    public void actualizarShipment(int id, int orderId, String dateStr) {
        LocalDate date = parseDate(dateStr);
        if (date == null) return;
        try {
            modelo.updateShipment(id, orderId, date);
            recargarShipments();
        } catch (SQLException e) { error("Error al modificar envío", e); }
    }

    public void borrarShipment(int id) {
        if (!confirmar("¿Borrar este envío?")) return;
        try {
            modelo.deleteShipment(id);
            recargarShipments();
        } catch (SQLException e) { error("Error al borrar envío", e); }
    }

    // --------------------------------------------------------- helpers

    private LocalDate parseDate(String s) {
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            aviso("Fecha inválida. Usa el formato AAAA-MM-DD.");
            return null;
        }
    }

    private void aviso(String msg) {
        JOptionPane.showMessageDialog(vista, msg, "Aviso",
            JOptionPane.WARNING_MESSAGE);
    }

    private boolean confirmar(String msg) {
        return JOptionPane.showConfirmDialog(vista, msg, "Confirmar",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void error(String msg, Exception e) {
        JOptionPane.showMessageDialog(vista,
            msg + ":\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
