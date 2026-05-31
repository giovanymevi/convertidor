package vista;

import modelo.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaAdmin extends JFrame {
    private Inventario inventario;
    private JTable tablaProductos;
    private DefaultTableModel model;
    private JTextField txtCodigo, txtNombre, txtPrecio, txtStock;

    public VentanaAdmin(Usuario usuario) {
        super("Administrador - " + usuario.getNombre());
        inventario = new Inventario();
        inicializarComponentes();
        cargarProductos();
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout());

        // Tabla de productos
        model = new DefaultTableModel(new String[]{"Código", "Nombre", "Precio", "Stock"}, 0);
        tablaProductos = new JTable(model);
        add(new JScrollPane(tablaProductos), BorderLayout.CENTER);

        // Panel de formulario
        JPanel panelForm = new JPanel(new GridLayout(5, 2, 5, 5));
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos del producto"));
        panelForm.add(new JLabel("Código:"));
        txtCodigo = new JTextField();
        panelForm.add(txtCodigo);
        panelForm.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panelForm.add(txtNombre);
        panelForm.add(new JLabel("Precio:"));
        txtPrecio = new JTextField();
        panelForm.add(txtPrecio);
        panelForm.add(new JLabel("Stock:"));
        txtStock = new JTextField();
        panelForm.add(txtStock);

        JButton btnAgregar = new JButton("Agregar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnActualizar = new JButton("Actualizar tabla");
        JButton btnCerrar = new JButton("Cerrar sesión");

        panelForm.add(btnAgregar);
        panelForm.add(btnModificar);
        panelForm.add(btnEliminar);
        panelForm.add(btnActualizar);
        panelForm.add(btnCerrar);

        add(panelForm, BorderLayout.SOUTH);

        // Listeners
        btnAgregar.addActionListener(e -> agregarProducto());
        btnModificar.addActionListener(e -> modificarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnActualizar.addActionListener(e -> cargarProductos());
        btnCerrar.addActionListener(e -> cerrarSesion());

        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tablaProductos.getSelectedRow();
                if (fila != -1) {
                    txtCodigo.setText(model.getValueAt(fila, 0).toString());
                    txtNombre.setText(model.getValueAt(fila, 1).toString());
                    txtPrecio.setText(model.getValueAt(fila, 2).toString());
                    txtStock.setText(model.getValueAt(fila, 3).toString());
                }
            }
        });
    }

    private void cargarProductos() {
        model.setRowCount(0);
        for (Producto p : inventario.listarProductos()) {
            model.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getPrecio(), p.getStock()});
        }
    }

    private void agregarProducto() {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String precioStr = txtPrecio.getText().trim();
        String stockStr = txtStock.getText().trim();

        if (codigo.isEmpty() || nombre.isEmpty() || precioStr.isEmpty() || stockStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos");
            return;
        }
        if (inventario.existeCodigo(codigo)) {
            JOptionPane.showMessageDialog(this, "Ya existe un producto con ese código");
            return;
        }
        try {
            double precio = Double.parseDouble(precioStr);
            int stock = Integer.parseInt(stockStr);
            inventario.agregarProducto(new Producto(codigo, nombre, precio, stock));
            inventario.guardar();
            cargarProductos();
            limpiarFormulario();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Precio y stock deben ser números válidos");
        }
    }

    private void modificarProducto() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty() || !inventario.existeCodigo(codigo)) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla o ingrese un código existente");
            return;
        }
        Producto p = inventario.buscarProducto(codigo);
        String nombre = txtNombre.getText().trim();
        String precioStr = txtPrecio.getText().trim();
        String stockStr = txtStock.getText().trim();
        if (nombre.isEmpty() || precioStr.isEmpty() || stockStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos");
            return;
        }
        try {
            double precio = Double.parseDouble(precioStr);
            int stock = Integer.parseInt(stockStr);
            p.setNombre(nombre);
            p.setPrecio(precio);
            p.setStock(stock);
            inventario.guardar();
            cargarProductos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Precio y stock deben ser números");
        }
    }

    private void eliminarProducto() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla");
            return;
        }
        String codigo = (String) model.getValueAt(fila, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar producto " + codigo + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            inventario.eliminarProducto(codigo);
            inventario.guardar();
            cargarProductos();
            limpiarFormulario();
        }
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
    }

    private void cerrarSesion() {
        dispose();
        new LoginFrame().setVisible(true);
    }
}