package frontend;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn; //combobox en la tabla
import modelos.estadoorden;
import modelos.mecanico;
import modelos.ordenesdetrabajo;
import sistemas.menu;

/**
 *
 * @author 4rtur
 */


//[requisito JTable]
public class MostrarTrabajosFrame extends BaseFrame {
    private JTable tablatrabajos;
    private DefaultTableModel modelotabla;
    private boolean esEditable = false;
    private JButton botonEditar; 
    private JButton botonGuardar;
    public MostrarTrabajosFrame(menu backend) {
        super("Mostrar trabajos", backend);
        setSize(1200, 900);
    }
    @Override
    public void mostrar() {
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        //titulo principal de la vista
        JLabel etiquetatitulo = new JLabel("Lista de Ordenes de Trabajo", SwingConstants.CENTER);
        etiquetatitulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        add(etiquetatitulo, BorderLayout.NORTH);

        //[requisito jtable] columnas y defaultablemodel
        String[] columnas = {
            "Orden","Tipo","Vehiculo","Rut Cliente","Mecanico","Estado","Costo Total"};
        modelotabla = new DefaultTableModel(columnas, 0){
            @Override 
            public boolean isCellEditable(int row, int columna){
                //solo permite editar las columnas 4, 5 y 6
                return esEditable && columna >=4;
            }
        };
        tablatrabajos = new JTable(modelotabla);
        tablatrabajos.setAutoCreateRowSorter(true);
        
        //combobox para editar mecanicos
        JComboBox<String> comboboxmecanicos = new JComboBox<>();
        //se añaden los mecanicos al combobox
        for (mecanico mecanico : backend.getMecanicos()) {
                comboboxmecanicos.addItem(mecanico.getNombre());
        }
        //tablecolumn establece la tercera columna como la de los mecanicos
        TableColumn columnaMecanico = tablatrabajos.getColumnModel().getColumn(4);
        //conecta al combobox de los mecanicos como el editor de la columna
        columnaMecanico.setCellEditor(new DefaultCellEditor(comboboxmecanicos));
        
        //combobox para editar estados, se conecta directamente con los valores del enum
        JComboBox<estadoorden> comboboxestados = new JComboBox<>(estadoorden.values());
        //se establece la cuarta columna como la de los estados
        TableColumn columnaEstado = tablatrabajos.getColumnModel().getColumn(5);
        //conecta al combobox de los estados como el editor de la columna
        columnaEstado.setCellEditor(new DefaultCellEditor(comboboxestados));
        
        
        //[requisito jtable] envolver la tabla en un jscrollpane
        JScrollPane panelscrolltabla = new JScrollPane(tablatrabajos);
        panelscrolltabla.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(panelscrolltabla, BorderLayout.CENTER);
        //panel inferior con los botones de accion
        JPanel panelsur = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton botonactualizar = new JButton("Actualizar Tabla");
        
        botonactualizar.addActionListener(e -> CargarTabla());
        
        //botones de editar y guardar cambios
        botonEditar = new JButton("Editar"); 
        botonGuardar = new JButton("Guardar Cambios"); 
        botonGuardar.setEnabled(false);
        
        botonEditar.addActionListener(e -> { esEditable = !esEditable;
        if (esEditable) { 
            botonEditar.setText("Cancelar"); 
            botonGuardar.setEnabled(true);
        } else {
            botonEditar.setText("Editar"); 
            botonGuardar.setEnabled(false);
            CargarTabla();} 
        });
        
        botonGuardar.addActionListener(e -> guardarCambios());
        
        JButton botonvolver = new JButton("Volver al menu");
        botonvolver.addActionListener(e -> {
            dispose();
            new InicioVista(backend).mostrar();
        });
        
        panelsur.add(botonvolver);
        add(panelsur, BorderLayout.SOUTH);
        panelsur.add(botonEditar); 
        panelsur.add(botonGuardar);
        //panelsur.add(botonactualizar);
        //[requisito jtable] cargar los datos del backend al abrir la vista
        CargarTabla();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void CargarTabla() {
        modelotabla.setRowCount(0);
        for (ordenesdetrabajo orden : backend.getOrdenes()) {
            modelotabla.addRow(new Object[]{
                orden.getNumeroorden(),
                orden.getVehiculo().getTipoMotor(),
                orden.getVehiculo().getPatente() + " (" + orden.getVehiculo().getMarca() + " " + orden.getVehiculo().getModelo() + ")",
                orden.getCliente().getRut(),
                orden.getMecanicoasignado().getNombre(),
                orden.getEstado(),
                "$" + (int) orden.getCostoTotal()
            });
        }
    }
    
    private void guardarCambios() {
        try {
            //se recorre la tabla y actualiza cada orden en el backend
            for (int i = 0; i < modelotabla.getRowCount(); i++) {
                ordenesdetrabajo orden = backend.getOrdenes().get(i);
                //cambiar mecanico
                String nombreMecanico = modelotabla.getValueAt(i, 4).toString().trim();
                
                for (mecanico mecanico : backend.getMecanicos()) {
                    if (mecanico.getNombre().equalsIgnoreCase(nombreMecanico)) {
                        orden.setMecanicoasignado(mecanico);
                        break;
                    }
                }

                //cambiar estado (enum)
                Object estadoobject = modelotabla.getValueAt(i, 5);
                orden.setEstado((estadoorden) estadoobject);
               
                //cambiar el costo total
                String costoStr = modelotabla.getValueAt(i, 6).toString().replace("$", "").trim();
                double nuevoCosto = Double.parseDouble(costoStr);
                orden.setCostoTotal(nuevoCosto);
            }

            //guardar los cambios en datos.dat
            backend.guardar();

            //cambiar los botones
            esEditable = false;
            botonEditar.setText("Editar");
            botonGuardar.setEnabled(false);
            CargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error, verifica los cambios hechos", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

}
