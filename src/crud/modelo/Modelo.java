package crud.modelo;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Modelo {

    private static final String URL_BASE = "jdbc:mariadb://localhost:3306/";
    private static final String URL_DB   = "jdbc:mariadb://localhost:3306/Tienda";
    private static final String USER     = "root";
    private static final String PASSWORD = "entrada";

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL_DB, USER, PASSWORD);
    }

    // ------------------------------------------------------------------ init

    public void inicializarBD() throws SQLException {
        try (Connection c = DriverManager.getConnection(URL_BASE, USER, PASSWORD);
             Statement st = c.createStatement()) {
            st.executeUpdate(
                "CREATE DATABASE IF NOT EXISTS Tienda " +
                "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
            );
        }
        try (Connection c = conectar(); Statement st = c.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS Customers (" +
                "  customer_id   INT AUTO_INCREMENT PRIMARY KEY," +
                "  customer_name CHAR(50) NOT NULL" +
                ")"
            );
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS Orders (" +
                "  order_id    INT AUTO_INCREMENT PRIMARY KEY," +
                "  customer_id INT NOT NULL," +
                "  order_date  DATE NOT NULL," +
                "  FOREIGN KEY (customer_id) REFERENCES Customers(customer_id)" +
                "    ON DELETE CASCADE ON UPDATE CASCADE" +
                ")"
            );
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS Shipments (" +
                "  shipment_id   INT AUTO_INCREMENT PRIMARY KEY," +
                "  order_id      INT NOT NULL," +
                "  shipment_date DATE NOT NULL," +
                "  FOREIGN KEY (order_id) REFERENCES Orders(order_id)" +
                "    ON DELETE CASCADE ON UPDATE CASCADE" +
                ")"
            );
        }
    }

    // --------------------------------------------------------- Customers CRUD

    public List<Customer> getCustomers() throws SQLException {
        List<Customer> list = new ArrayList<>();
        try (Connection c = conectar();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT customer_id, customer_name FROM Customers ORDER BY customer_id")) {
            while (rs.next()) {
                list.add(new Customer(rs.getInt("customer_id"),
                                      rs.getString("customer_name")));
            }
        }
        return list;
    }

    public int insertCustomer(String name) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO Customers (customer_name) VALUES (?)",
                 Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                k.next();
                return k.getInt(1);
            }
        }
    }

    public void updateCustomer(int id, String name) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE Customers SET customer_name=? WHERE customer_id=?")) {
            ps.setString(1, name);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void deleteCustomer(int id) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM Customers WHERE customer_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------ Orders CRUD

    public List<Order> getOrders() throws SQLException {
        List<Order> list = new ArrayList<>();
        try (Connection c = conectar();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT o.order_id, o.customer_id, c.customer_name, o.order_date " +
                 "FROM Orders o JOIN Customers c USING(customer_id) ORDER BY o.order_id")) {
            while (rs.next()) {
                list.add(new Order(
                    rs.getInt("order_id"),
                    rs.getInt("customer_id"),
                    rs.getString("customer_name"),
                    rs.getDate("order_date").toLocalDate()
                ));
            }
        }
        return list;
    }

    public int insertOrder(int customerId, LocalDate date) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO Orders (customer_id, order_date) VALUES (?,?)",
                 Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            ps.setDate(2, Date.valueOf(date));
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                k.next();
                return k.getInt(1);
            }
        }
    }

    public void updateOrder(int id, int customerId, LocalDate date) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE Orders SET customer_id=?, order_date=? WHERE order_id=?")) {
            ps.setInt(1, customerId);
            ps.setDate(2, Date.valueOf(date));
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void deleteOrder(int id) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM Orders WHERE order_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // --------------------------------------------------------- Shipments CRUD

    public List<Shipment> getShipments() throws SQLException {
        List<Shipment> list = new ArrayList<>();
        try (Connection c = conectar();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT shipment_id, order_id, shipment_date " +
                 "FROM Shipments ORDER BY shipment_id")) {
            while (rs.next()) {
                list.add(new Shipment(
                    rs.getInt("shipment_id"),
                    rs.getInt("order_id"),
                    rs.getDate("shipment_date").toLocalDate()
                ));
            }
        }
        return list;
    }

    public int insertShipment(int orderId, LocalDate date) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO Shipments (order_id, shipment_date) VALUES (?,?)",
                 Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, orderId);
            ps.setDate(2, Date.valueOf(date));
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                k.next();
                return k.getInt(1);
            }
        }
    }

    public void updateShipment(int id, int orderId, LocalDate date) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE Shipments SET order_id=?, shipment_date=? WHERE shipment_id=?")) {
            ps.setInt(1, orderId);
            ps.setDate(2, Date.valueOf(date));
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void deleteShipment(int id) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM Shipments WHERE shipment_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
