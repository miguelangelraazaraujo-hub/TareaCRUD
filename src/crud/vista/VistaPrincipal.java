package crud.vista;

import crud.controlador.Controlador;
import crud.modelo.*;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class VistaPrincipal extends JFrame {

    // ---- Customers tab ----
    private DefaultTableModel tmCustomers;
    private JTable tblCustomers;
    private JTextField txtCustName;
    private JButton btnCustNuevo, btnCustGuardar, btnCustModificar, btnCustBorrar;

    // ---- Orders tab ----
    private DefaultTableModel tmOrders;
    private JTable tblOrders;
    private JComboBox<Customer> comboCustOrder;
    private JTextField txtOrderDate;
    private JButton btnOrderNuevo, btnOrderGuardar, btnOrderModificar, btnOrderBorrar;

    // ---- Shipments tab ----
    private DefaultTableModel tmShipments;
    private JTable tblShipments;
    private JComboBox<Order> comboOrderShip;
    private JTextField txtShipDate;
    private JButton btnShipNuevo, btnShipGuardar, btnShipModificar, btnShipBorrar;

    // Injected by CRUD.main after construction
    private Controlador controlador;

    // Row being edited (-1 = none / new record)
    private int editCustId  = -1;
    private int editOrderId = -1;
    private int editShipId  = -1;

    public VistaPrincipal() {
        setTitle("Tienda — CRUD MVC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Clientes", buildCustomersTab());
        tabs.addTab("Pedidos",  buildOrdersTab());
        tabs.addTab("Envíos",   buildShipmentsTab());
        add(tabs, BorderLayout.CENTER);

        pack();
        setMinimumSize(new Dimension(750, 500));
        setLocationRelativeTo(null);
    }

    /** Called from CRUD.main once the Controlador is ready. */
    public void setControlador(Controlador ctrl) {
        this.controlador = ctrl;
        wireCustomers();
        wireOrders();
        wireShipments();
    }

    // ================================================================ Customers tab

    private JPanel buildCustomersTab() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 8, 8, 8));

        tmCustomers = new DefaultTableModel(new String[]{"ID", "Nombre"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCustomers = new JTable(tmCustomers);
        tblCustomers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblCustomers.getColumnModel().getColumn(0).setMaxWidth(60);
        p.add(new JScrollPane(tblCustomers), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Datos"));
        GridBagConstraints gc = gbc();
        form.add(new JLabel("Nombre:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        txtCustName = new JTextField(20);
        form.add(txtCustName, gc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        btnCustNuevo     = new JButton("Nuevo");
        btnCustGuardar   = new JButton("Guardar");
        btnCustModificar = new JButton("Modificar");
        btnCustBorrar    = new JButton("Borrar");
        btns.add(btnCustNuevo); btns.add(btnCustGuardar);
        btns.add(btnCustModificar); btns.add(btnCustBorrar);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(btns, BorderLayout.SOUTH);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private void wireCustomers() {
        btnCustNuevo.addActionListener(e -> {
            tblCustomers.clearSelection();
            txtCustName.setText("");
            editCustId = -1;
            txtCustName.requestFocus();
        });
        btnCustGuardar.addActionListener(e ->
            controlador.insertarCustomer(txtCustName.getText()));
        btnCustModificar.addActionListener(e -> {
            if (editCustId < 0) { aviso("Selecciona un cliente de la tabla."); return; }
            controlador.actualizarCustomer(editCustId, txtCustName.getText());
        });
        btnCustBorrar.addActionListener(e -> {
            if (editCustId < 0) { aviso("Selecciona un cliente de la tabla."); return; }
            controlador.borrarCustomer(editCustId);
            editCustId = -1;
            txtCustName.setText("");
        });
        tblCustomers.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tblCustomers.getSelectedRow();
            if (row >= 0) {
                editCustId = (int) tmCustomers.getValueAt(row, 0);
                txtCustName.setText((String) tmCustomers.getValueAt(row, 1));
            }
        });
    }

    // ================================================================ Orders tab

    private JPanel buildOrdersTab() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 8, 8, 8));

        tmOrders = new DefaultTableModel(
                new String[]{"ID", "Cliente", "Fecha pedido"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblOrders = new JTable(tmOrders);
        tblOrders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblOrders.getColumnModel().getColumn(0).setMaxWidth(60);
        p.add(new JScrollPane(tblOrders), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Datos"));
        GridBagConstraints gc = gbc();
        form.add(new JLabel("Cliente:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        comboCustOrder = new JComboBox<>();
        form.add(comboCustOrder, gc);
        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        form.add(new JLabel("Fecha (AAAA-MM-DD):"), gc);
        gc.gridx = 1; gc.weightx = 1;
        txtOrderDate = new JTextField(LocalDate.now().toString(), 12);
        form.add(txtOrderDate, gc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        btnOrderNuevo     = new JButton("Nuevo");
        btnOrderGuardar   = new JButton("Guardar");
        btnOrderModificar = new JButton("Modificar");
        btnOrderBorrar    = new JButton("Borrar");
        btns.add(btnOrderNuevo); btns.add(btnOrderGuardar);
        btns.add(btnOrderModificar); btns.add(btnOrderBorrar);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(btns, BorderLayout.SOUTH);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private void wireOrders() {
        btnOrderNuevo.addActionListener(e -> {
            tblOrders.clearSelection();
            txtOrderDate.setText(LocalDate.now().toString());
            editOrderId = -1;
        });
        btnOrderGuardar.addActionListener(e -> {
            Customer c = (Customer) comboCustOrder.getSelectedItem();
            if (c == null) { aviso("Selecciona un cliente."); return; }
            controlador.insertarOrder(c.getId(), txtOrderDate.getText());
        });
        btnOrderModificar.addActionListener(e -> {
            if (editOrderId < 0) { aviso("Selecciona un pedido de la tabla."); return; }
            Customer c = (Customer) comboCustOrder.getSelectedItem();
            if (c == null) { aviso("Selecciona un cliente."); return; }
            controlador.actualizarOrder(editOrderId, c.getId(), txtOrderDate.getText());
        });
        btnOrderBorrar.addActionListener(e -> {
            if (editOrderId < 0) { aviso("Selecciona un pedido de la tabla."); return; }
            controlador.borrarOrder(editOrderId);
            editOrderId = -1;
        });
        tblOrders.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tblOrders.getSelectedRow();
            if (row >= 0) {
                editOrderId = (int) tmOrders.getValueAt(row, 0);
                txtOrderDate.setText(tmOrders.getValueAt(row, 2).toString());
                String custName = tmOrders.getValueAt(row, 1).toString();
                for (int i = 0; i < comboCustOrder.getItemCount(); i++) {
                    if (comboCustOrder.getItemAt(i).getName().equals(custName)) {
                        comboCustOrder.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
    }

    // ================================================================ Shipments tab

    private JPanel buildShipmentsTab() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 8, 8, 8));

        tmShipments = new DefaultTableModel(
                new String[]{"ID", "Pedido ID", "Fecha envío"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblShipments = new JTable(tmShipments);
        tblShipments.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblShipments.getColumnModel().getColumn(0).setMaxWidth(60);
        tblShipments.getColumnModel().getColumn(1).setMaxWidth(80);
        p.add(new JScrollPane(tblShipments), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Datos"));
        GridBagConstraints gc = gbc();
        form.add(new JLabel("Pedido:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        comboOrderShip = new JComboBox<>();
        form.add(comboOrderShip, gc);
        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        form.add(new JLabel("Fecha (AAAA-MM-DD):"), gc);
        gc.gridx = 1; gc.weightx = 1;
        txtShipDate = new JTextField(LocalDate.now().toString(), 12);
        form.add(txtShipDate, gc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        btnShipNuevo     = new JButton("Nuevo");
        btnShipGuardar   = new JButton("Guardar");
        btnShipModificar = new JButton("Modificar");
        btnShipBorrar    = new JButton("Borrar");
        btns.add(btnShipNuevo); btns.add(btnShipGuardar);
        btns.add(btnShipModificar); btns.add(btnShipBorrar);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(btns, BorderLayout.SOUTH);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private void wireShipments() {
        btnShipNuevo.addActionListener(e -> {
            tblShipments.clearSelection();
            txtShipDate.setText(LocalDate.now().toString());
            editShipId = -1;
        });
        btnShipGuardar.addActionListener(e -> {
            Order o = (Order) comboOrderShip.getSelectedItem();
            if (o == null) { aviso("Selecciona un pedido."); return; }
            controlador.insertarShipment(o.getId(), txtShipDate.getText());
        });
        btnShipModificar.addActionListener(e -> {
            if (editShipId < 0) { aviso("Selecciona un envío de la tabla."); return; }
            Order o = (Order) comboOrderShip.getSelectedItem();
            if (o == null) { aviso("Selecciona un pedido."); return; }
            controlador.actualizarShipment(editShipId, o.getId(), txtShipDate.getText());
        });
        btnShipBorrar.addActionListener(e -> {
            if (editShipId < 0) { aviso("Selecciona un envío de la tabla."); return; }
            controlador.borrarShipment(editShipId);
            editShipId = -1;
        });
        tblShipments.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tblShipments.getSelectedRow();
            if (row >= 0) {
                editShipId = (int) tmShipments.getValueAt(row, 0);
                txtShipDate.setText(tmShipments.getValueAt(row, 2).toString());
                int ordId = (int) tmShipments.getValueAt(row, 1);
                for (int i = 0; i < comboOrderShip.getItemCount(); i++) {
                    if (comboOrderShip.getItemAt(i).getId() == ordId) {
                        comboOrderShip.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
    }

    // ================================================================ public setters (called by Controlador)

    public void setCustomers(List<Customer> list) {
        tmCustomers.setRowCount(0);
        for (Customer c : list)
            tmCustomers.addRow(new Object[]{c.getId(), c.getName()});
    }

    public void setOrders(List<Order> list) {
        tmOrders.setRowCount(0);
        for (Order o : list)
            tmOrders.addRow(new Object[]{o.getId(), o.getCustomerName(), o.getOrderDate()});
    }

    public void setShipments(List<Shipment> list) {
        tmShipments.setRowCount(0);
        for (Shipment s : list)
            tmShipments.addRow(new Object[]{s.getId(), s.getOrderId(), s.getShipmentDate()});
    }

    public void refreshOrderCombo(List<Customer> customers) {
        comboCustOrder.removeAllItems();
        for (Customer c : customers) comboCustOrder.addItem(c);
    }

    public void refreshShipmentCombo(List<Order> orders) {
        comboOrderShip.removeAllItems();
        for (Order o : orders) comboOrderShip.addItem(o);
    }

    // ================================================================ helpers

    private static GridBagConstraints gbc() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(4, 6, 4, 6);
        gc.anchor  = GridBagConstraints.WEST;
        gc.fill    = GridBagConstraints.HORIZONTAL;
        gc.gridx   = 0;
        gc.gridy   = 0;
        gc.weightx = 0;
        return gc;
    }

    private void aviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
