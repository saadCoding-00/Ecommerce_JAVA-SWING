package com.example;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.List;
import java.util.ArrayList;

public class GestorProductos extends JFrame implements ActionListener {
    private JTextField txtNombre, txtDescripcion, txtPrecio, txtStock,txtCategoria;
    private JButton btnAgregar, btnEliminar, btnListar, btnBuscar,btnAgregarCat;
    private JComboBox<Categoria> comboCategoria;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private List<Producto> productos = new ArrayList<>();
    private List<Categoria> categorias = new ArrayList<>();
    private final String archivo = "productos.dat";

    public GestorProductos() {
        setTitle("Gestor de Productos");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panelBotones = new JPanel(new GridLayout(1, 5, 10, 10));
        btnAgregar = new JButton("Agregar Producto");
        btnBuscar = new JButton("Buscar Producto");
        btnEliminar = new JButton("Eliminar Producto");
        btnListar = new JButton("Listar Producto");
        btnAgregarCat = new JButton("Agregar Categoria");
        panelBotones.add(btnAgregar);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnListar);
        panelBotones.add(btnAgregarCat);
        add(panelBotones, BorderLayout.NORTH);

        JPanel panelTextos = new JPanel(new GridLayout(3, 4, 10, 10));
        txtNombre = new JTextField();
        txtDescripcion = new JTextField();
        txtPrecio = new JTextField();
        txtStock = new JTextField();
        txtCategoria = new JTextField();
        comboCategoria = new JComboBox<>();
        panelTextos.add(new JLabel("Nombre:"));
        panelTextos.add(txtNombre);
        panelTextos.add(new JLabel("Descripcion:"));
        panelTextos.add(txtDescripcion);
        panelTextos.add(new JLabel("Precio:"));
        panelTextos.add(txtPrecio);
        panelTextos.add(new JLabel("Stock:"));
        panelTextos.add(txtStock);
        panelTextos.add(new JLabel("Nombre Categoria:"));
        panelTextos.add(txtCategoria);
        panelTextos.add(new JLabel("Elegir Categoria:"));
        panelTextos.add(comboCategoria);
        add(panelTextos, BorderLayout.CENTER);

        modeloTabla = new DefaultTableModel();
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.SOUTH);

        btnAgregar.addActionListener(this);
        btnBuscar.addActionListener(this);
        btnEliminar.addActionListener(this);
        btnListar.addActionListener(this);
        btnAgregarCat.addActionListener(this);

       
        cargarDesdeArchivo();
        listarProducto();
    }

    
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAgregar) {
            agregarProducto();
        } else if (e.getSource() == btnBuscar) {
            buscarProducto();
        } else if (e.getSource() == btnEliminar) {
            eliminarProducto();
        } else if (e.getSource() == btnListar) {
            listarProducto();
        }else if (e.getSource() == btnAgregarCat) {
            agregarCategoria();
        }
    }

    private void agregarProducto() {
        try {
            String nombre = txtNombre.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());
            Categoria categoria = (Categoria) comboCategoria.getSelectedItem();

            int id = productos.size() + 1;
            productos.add(new Producto(id, nombre, descripcion, precio, stock, categoria));

            guardarEnArchivo();
            limpiarCampos();
            listarProducto();
            JOptionPane.showMessageDialog(this, "Producto guardado en archivo.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error en el formato de precio o stock.");
        }
    }
    private void agregarCategoria(){
        String nombreCat = txtCategoria.getText().trim();
  
        if (nombreCat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre de la categoría no puede estar vacío.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int id = categorias.size() + 1;
        Categoria nuevaCat = new Categoria(id, nombreCat);
        categorias.add(nuevaCat);
       
        guardarEnArchivo(); 

        comboCategoria.addItem(nuevaCat); 
        comboCategoria.setSelectedItem(nuevaCat); 
        
        limpiarCampos();
        JOptionPane.showMessageDialog(this, "Categoría agregada correctamente.");
    }

    private void eliminarProducto() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto para eliminar.");
            return;
        }

        int id = (Integer) modeloTabla.getValueAt(fila, 0);
        productos.removeIf(p -> p.getId() == id);
        guardarEnArchivo();
        listarProducto();
        JOptionPane.showMessageDialog(this, "Producto eliminado.");
    }

    private void buscarProducto() {
        String nombreABuscar = txtNombre.getText().trim().toLowerCase();
        modeloTabla.setRowCount(0);
        modeloTabla.setColumnIdentifiers(new String[]{"ID", "Nombre", "Descripción", "Precio", "Categoría", "Stock"});
        for (Producto p : productos) {
            if (p.getNombre().toLowerCase().contains(nombreABuscar)) {
                modeloTabla.addRow(new Object[]{
                        p.getId(), p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getCategoria().getNombre(), p.getStock()
                });
            } 
        }
    }
    private void listarProducto() {
        modeloTabla.setRowCount(0);
        modeloTabla.setColumnIdentifiers(new String[]{"ID", "Nombre", "Descripción", "Precio", "Categoría", "Stock"});
        for (Producto p : productos) {
            modeloTabla.addRow(new Object[]{
                    p.getId(), p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getCategoria().getNombre(), p.getStock()
            });
        }
    }
    private void guardarEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivo))) {
            oos.writeObject(productos);
            oos.writeObject(categorias);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar en archivo: " + ex.getMessage());
        }
    }
    private void cargarDesdeArchivo() {
        File file = new File(archivo);
        if (file.exists() && file.length() > 0) { 
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                productos = (List<Producto>) ois.readObject();
                categorias = (List<Categoria>) ois.readObject();

            } catch (FileNotFoundException ex) {
                System.out.println("Archivo no encontrado al cargar: " + ex.getMessage());
            } catch (IOException | ClassNotFoundException ex) {
                JOptionPane.showMessageDialog(this, "Error al cargar archivo: " + ex.getMessage(), 
                                              "Error de Carga", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            productos = new ArrayList<>();
            categorias = new ArrayList<>();
          
            if (categorias.isEmpty()) {
                categorias.add(new Categoria(1, "General"));
            }
        }

        comboCategoria.removeAllItems();
        for(Categoria cat : categorias){
           comboCategoria.addItem(cat);
        }
    }
   

    private void limpiarCampos() {
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        txtCategoria.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GestorProductos().setVisible(true));
    }
}

