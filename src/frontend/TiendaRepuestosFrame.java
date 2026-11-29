package frontend;

/**
 *
 * @author 4rtur
 */

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import modelos.ordenesdetrabajo;
import modelos.repuesto;
import sistemas.menu;

public class TiendaRepuestosFrame extends BaseFrame {
    //componentes para la lista de repuestos ya existente
    private DefaultListModel<String> modelRepuestos;
    private JList<String> listRepuestos;

    private DefaultListModel<String> modelCarro;
    private JList<String> listCarro;
    private JLabel labeltotal;

    //control del total y lista
    private double totalVenta = 0.0;
    private List<repuesto> listaRepuestos;

    public TiendaRepuestosFrame(menu backend) {
        super("Tienda de Repuestos", backend);
        setSize(750, 520);
        obtenerListaRepuestos();
    }

    private void obtenerListaRepuestos() {
        if (backend != null && backend.getRepuestos() != null && !backend.getRepuestos().isEmpty()) {
            listaRepuestos = backend.getRepuestos();
        } else {
            //al no tener nada en datos.dat, se añaden elementos hardcodeados
            listaRepuestos = new ArrayList<>();
            listaRepuestos.add(new repuesto("0", "Pastillas de freno", 25000, 8));
            listaRepuestos.add(new repuesto("1", "Bateria 12V", 75000, 15));
            listaRepuestos.add(new repuesto("2", "WD-40", 8000, 20));
        }
    }

    @Override
    public void mostrar() {
        //se crea en base a un BorderLayout
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(35, 20, 35, 20));
        
        //se agrega el titulo en el norte
        JLabel labeltitulo = new JLabel("Tienda de Repuestos", SwingConstants.CENTER);
        labeltitulo.setFont(Estilo.fuente_titulo);
        add(labeltitulo, BorderLayout.NORTH);

        //panel central (dividido en 2: repuestos a la izquierda, carro a la derecha)
        JPanel panelCentro = new JPanel(new GridLayout(1, 2, 15, 0));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(10, 50, 10, 50));

        //izquierda: repuestos
        JPanel panelIzquierdo = new JPanel(new BorderLayout(5, 5));
        panelIzquierdo.setBorder(BorderFactory.createEmptyBorder(0,0,0,25));
        JLabel labelrepuestos = new JLabel("Repuestos", SwingConstants.CENTER);
        labelrepuestos.setFont(Estilo.fuente_boton);
        panelIzquierdo.add(labelrepuestos, BorderLayout.NORTH);

        modelRepuestos = new DefaultListModel<>();
        listRepuestos = new JList<>(modelRepuestos);
        listRepuestos.setFont(Estilo.fuente_normal);
        listRepuestos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        actualizarListaRepuestosUI();

        JScrollPane scrollRepuestos = new JScrollPane(listRepuestos);
        panelIzquierdo.add(scrollRepuestos, BorderLayout.CENTER);

        //botones de la izquierda
        JPanel panelBotonesIzquierda = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        JButton botonagregar = new JButton("Agregar al Carro");
        botonagregar.setFont(Estilo.fuente_boton);
        botonagregar.addActionListener(e -> agregarAlCarro());

        JButton botoncrearRepuesto = new JButton("Crear Repuesto");
        botoncrearRepuesto.setFont(Estilo.fuente_boton);
        botoncrearRepuesto.addActionListener(e -> crearNuevoRepuesto());

        panelBotonesIzquierda.add(botonagregar);
        panelBotonesIzquierda.add(botoncrearRepuesto);
        panelIzquierdo.add(panelBotonesIzquierda, BorderLayout.SOUTH);


        JPanel panelDerecho = new JPanel(new BorderLayout(5, 5));
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(0,0,0,25));
        JLabel labelCarro = new JLabel("Carro", SwingConstants.CENTER);
        labelCarro.setFont(Estilo.fuente_boton);
        panelDerecho.add(labelCarro, BorderLayout.NORTH);

        modelCarro = new DefaultListModel<>();
        listCarro = new JList<>(modelCarro);
        listCarro.setFont(Estilo.fuente_normal);
        
        //se añade un scrollpanel al panel derecho
        JScrollPane scrollCarro = new JScrollPane(listCarro);
        panelDerecho.add(scrollCarro, BorderLayout.CENTER);

        labeltotal = new JLabel("Total: $0", SwingConstants.RIGHT);
        labeltotal.setFont(Estilo.fuente_boton);
        panelDerecho.add(labeltotal, BorderLayout.SOUTH);

        //se añade el panel de repuestos y el carro al panel central
        panelCentro.add(panelIzquierdo);
        panelCentro.add(panelDerecho);
        add(panelCentro, BorderLayout.CENTER);

        //panel sur botones volver y pagar venta
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton botonvolver = new JButton("Volver");
        botonvolver.setFont(Estilo.fuente_boton);
        botonvolver.addActionListener(e -> {
            dispose();
            new InicioVista(backend).mostrar();
        });

        JButton botonpagar = new JButton("Pagar Venta");
        botonpagar.addActionListener(e -> pagar());

        panelSur.add(botonvolver);
        panelSur.add(botonpagar);

        add(panelSur, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void actualizarListaRepuestosUI() {
        modelRepuestos.clear();
        for (repuesto repuesto: listaRepuestos) {
            modelRepuestos.addElement("[" + repuesto.getCodigo() + "] " + repuesto.getNombre() + " - $" + (int)repuesto.getPrecio() + " (Stock: " + repuesto.getStock() + ")");
        }
    }

    private void crearNuevoRepuesto() {
        JTextField textocodigo = new JTextField();
        JTextField textonombre = new JTextField();
        JTextField textoprecio = new JTextField();
        JTextField textostock = new JTextField();

        Object[] formulario = {
            "codigo:",textocodigo,"nombre:",textonombre,"Precio:",textoprecio,"Stock:",textostock
        };

        int opcion = JOptionPane.showConfirmDialog(this, formulario, "Registrar Nuevo Repuesto", JOptionPane.OK_CANCEL_OPTION);
        if (opcion == JOptionPane.OK_OPTION) {
            String codigo = textocodigo.getText().trim();
            String nombre = textonombre.getText().trim();
            String precioStr = textoprecio.getText().trim();
            String stockStr = textostock.getText().trim();

            if (codigo.isEmpty() || nombre.isEmpty() || precioStr.isEmpty() || stockStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Debe llenar todos los campos", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                double precio = Double.parseDouble(precioStr);
                int stock = Integer.parseInt(stockStr);

                if (precio <= 0 || stock < 0) {
                    JOptionPane.showMessageDialog(this, "Precio y stock deben ser valores positivos", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                //fin verificaciones
                repuesto nuevo = new repuesto(codigo, nombre, precio, stock);
                listaRepuestos.add(nuevo);

                // si el backend no tenia la lista actualizada
                if (backend != null && backend.getRepuestos() != null && !backend.getRepuestos().contains(nuevo)) {
                    backend.getRepuestos().add(nuevo);
                }
                
                //se actualiza la lista de repuestos
                actualizarListaRepuestosUI();
                JOptionPane.showMessageDialog(this, "Repuesto creado exitosamente", "Exito", JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Precio y stock deben ser numeros validos", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private void agregarAlCarro() {
        //si se intenta agregar algo al carro pero no se ha seleccionado nada
        int i = listRepuestos.getSelectedIndex();
        if (i < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un repuesto de la lista de la izquierda", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        repuesto repuesto = listaRepuestos.get(i);

        String cantidadString = JOptionPane.showInputDialog(this, "Ingrese cantidad a comprar", "Cantidad", JOptionPane.QUESTION_MESSAGE);

        try {
            int cantidad = Integer.parseInt(cantidadString.trim());
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a 0", "error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (cantidad > repuesto.getStock()) {
                JOptionPane.showMessageDialog(this, "El stock no es suficiente. stock disponible: " + repuesto.getStock(), "error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double subtotal = repuesto.getPrecio() * cantidad;
            totalVenta += subtotal;
            
            repuesto.disminuirStock(cantidad);
            
            modelCarro.addElement(repuesto.getNombre() + " x" + cantidad + " = $" + (int)subtotal);
            actualizarListaRepuestosUI();
            labeltotal.setText("Total: $" + (int)totalVenta);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un numero valido", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pagar() {
        //si el carro está vacio
        if (modelCarro.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El carro esta vacio", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirmacionPago = JOptionPane.showConfirmDialog(this, "Confirmar pago", "Confirmar Pago", JOptionPane.YES_NO_OPTION);
        if (confirmacionPago==JOptionPane.NO_OPTION) {
        return;
    }
        //segundo mensaje, se pregunta si se quiere asignar el costo a una orden de trabajo
        int respAsignar = JOptionPane.showConfirmDialog(this,"¿Asignar la compra a una orden de trabajo?","Asignar a Trabajo",JOptionPane.YES_NO_OPTION);
        
        //si se elige asignar a una orden, se muestra un combobox con todas las ordenes
        if (respAsignar == JOptionPane.YES_OPTION) {
             JComboBox<String> cbOrdenes = new JComboBox<>();
             //al combobox se le añaden todas las ordenes de trabajo
            for (ordenesdetrabajo orden : backend.getOrdenes()) {
                cbOrdenes.addItem(orden.getNumeroorden() + " - " + orden.getVehiculo().getPatente() + " (" + orden.getVehiculo().getMarca() + ")");
            }
            
            int seleccionOrden = JOptionPane.showConfirmDialog(this,cbOrdenes,"Seleccione el trabajo",JOptionPane.OK_CANCEL_OPTION);
            
            if (seleccionOrden == JOptionPane.OK_OPTION) {
                int ordenIdx = cbOrdenes.getSelectedIndex();
                ordenesdetrabajo ordenSeleccionada = backend.getOrdenes().get(ordenIdx);
                //se envian los repuestos del carro hacia la orden de trabajo
                for (repuesto repuesto: listaRepuestos) {
                    ordenSeleccionada.getRepuestosusado().add(repuesto);
                }
                //se calcula el costo total
                ordenSeleccionada.calcularCostoTotal();
                //se guardan los cambios en datos.dat
                backend.guardar();
            }
        }
        // Venta directa regular (sin asignar a trabajo)
            backend.guardar();
            // se limpia el carro
            modelCarro.clear();
            totalVenta = 0.0;
            labeltotal.setText("Total: $0");
    }
}
