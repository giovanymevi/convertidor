package vista;

import modelo.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class VentanaCajero extends JFrame {
    private Inventario inventario;
    private Venta ventaActual;
    private JTable tablaProductos, tablaVenta;
    private DefaultTableModel modelProductos, modelVenta;
    private JLabel lblTotal;
    private JTextField txtCodigo, txtCantidad;

    public VentanaCajero(Usuario usuario) {
        super("Módulo Cajero - " + usuario.getNombre());
        inventario = new Inventario();
        ventaActual = new Venta();
        inicializarComponentes();
        cargarProductos();
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout());

        // Panel izquierdo: lista de productos
        JPanel panelIzq = new JPanel(new BorderLayout());
        panelIzq.setBorder(BorderFactory.createTitledBorder("Productos disponibles"));
        modelProductos = new DefaultTableModel(new String[]{"Código", "Nombre", "Precio", "Stock"}, 0);
        tablaProductos = new JTable(modelProductos);
        panelIzq.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
        add(panelIzq, BorderLayout.WEST);

        // Panel derecho: venta actual
        JPanel panelDer = new JPanel(new BorderLayout());
        panelDer.setBorder(BorderFactory.createTitledBorder("Venta actual"));
        modelVenta = new DefaultTableModel(new String[]{"Producto", "Cantidad", "Subtotal"}, 0);
        tablaVenta = new JTable(modelVenta);
        panelDer.add(new JScrollPane(tablaVenta), BorderLayout.CENTER);

        JPanel panelTotal = new JPanel(new FlowLayout());
        lblTotal = new JLabel("Total: $0.00");
        panelTotal.add(lblTotal);
        panelDer.add(panelTotal, BorderLayout.SOUTH);
        add(panelDer, BorderLayout.CENTER);

        // Panel inferior: agregar productos
        JPanel panelAgregar = new JPanel(new FlowLayout());
        panelAgregar.setBorder(BorderFactory.createTitledBorder("Agregar producto a la venta"));
        panelAgregar.add(new JLabel("Código:"));
        txtCodigo = new JTextField(6);
        panelAgregar.add(txtCodigo);
        panelAgregar.add(new JLabel("Cantidad:"));
        txtCantidad = new JTextField(4);
        panelAgregar.add(txtCantidad);
        JButton btnAgregar = new JButton("Agregar");
        btnAgregar.addActionListener(e -> agregarProducto());
        panelAgregar.add(btnAgregar);

        JButton btnEliminar = new JButton("Eliminar seleccionado");
        btnEliminar.addActionListener(e -> eliminarProducto());
        panelAgregar.add(btnEliminar);

        JButton btnFinalizar = new JButton("Finalizar venta");
        btnFinalizar.addActionListener(e -> finalizarVenta());
        panelAgregar.add(btnFinalizar);

        JButton btnCancelar = new JButton("Cancelar venta");
        btnCancelar.addActionListener(e -> cancelarVenta());
        panelAgregar.add(btnCancelar);

        JButton btnCerrar = new JButton("Cerrar sesión");
        btnCerrar.addActionListener(e -> cerrarSesion());
        panelAgregar.add(btnCerrar);

        add(panelAgregar, BorderLayout.SOUTH);
    }

    private void cargarProductos() {
        modelProductos.setRowCount(0);
        for (Producto p : inventario.listarProductos()) {
            modelProductos.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getPrecio(), p.getStock()});
        }
    }

    private void agregarProducto() {
        String codigo = txtCodigo.getText().trim();
        String cantStr = txtCantidad.getText().trim();
        if (codigo.isEmpty() || cantStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese código y cantidad");
            return;
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(cantStr);
            if (cantidad <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida");
            return;
        }
        Producto p = inventario.buscarProducto(codigo);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Producto no encontrado");
            return;
        }
        try {
            ventaActual.agregarProducto(p, cantidad);
            actualizarVistaVenta();
            cargarProductos(); // actualizar stock en tabla
            txtCodigo.setText("");
            txtCantidad.setText("");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void eliminarProducto() {
        int fila = tablaVenta.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la venta");
            return;
        }
        String nombreProducto = (String) modelVenta.getValueAt(fila, 0);
        Producto productoAEliminar = null;
        for (Map.Entry<Producto, Integer> entry : ventaActual.getItems().entrySet()) {
            if (entry.getKey().getNombre().equals(nombreProducto)) {
                productoAEliminar = entry.getKey();
                break;
            }
        }
        if (productoAEliminar != null) {
            ventaActual.eliminarProducto(productoAEliminar);
            actualizarVistaVenta();
            cargarProductos();
        }
    }

    private void actualizarVistaVenta() {
        modelVenta.setRowCount(0);
        for (Map.Entry<Producto, Integer> entry : ventaActual.getItems().entrySet()) {
            Producto p = entry.getKey();
            int cant = entry.getValue();
            double sub = p.getPrecio() * cant;
            modelVenta.addRow(new Object[]{p.getNombre(), cant, sub});
        }
        lblTotal.setText(String.format("Total: $%.2f", ventaActual.getTotal()));
    }

    private void finalizarVenta() {
        if (ventaActual.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay productos en la venta");
            return;
        }
        String ticket = ventaActual.generarTicket();
        new TicketDialog(this, ticket).setVisible(true);
        inventario.guardar();
        ventaActual.limpiar();
        actualizarVistaVenta();
        cargarProductos();
    }

    private void cancelarVenta() {
        if (!ventaActual.isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(this, "¿Cancelar la venta actual?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                // Devolver stock
                for (Map.Entry<Producto, Integer> entry : ventaActual.getItems().entrySet()) {
                    entry.getKey().aumentarStock(entry.getValue());
                }
                ventaActual.limpiar();
                actualizarVistaVenta();
                cargarProductos();
                inventario.guardar();
            }
        }
    }

    private void cerrarSesion() {
        dispose();
        new LoginFrame().setVisible(true);
    }
}