package frontend;

/**
 *
 * @author 4rtur
 */

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelos.mecanico;
import sistemas.menu;

public class AdministracionFrame extends BaseFrame {

    private JTable tablaMecanicos;
    private DefaultTableModel modeloTabla;

    public AdministracionFrame(menu backend) {
        super("Administracion de Trabajadores", backend);
        setSize(1200, 900);
    }

    @Override
    public void mostrar() {
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        //titulo principal
        JLabel lblTitulo = new JLabel("Gestion de trabajadores y mecanicos", SwingConstants.CENTER);
        lblTitulo.setFont(Estilo.fuente_titulo);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        add(lblTitulo, BorderLayout.NORTH);

        //configuracion de jtable para listar mecanicos
        String[] columnas = {"Rut", "Nombre", "Cargo"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaMecanicos = new JTable(modeloTabla);
        tablaMecanicos.setFont(Estilo.fuente_normal);
        tablaMecanicos.getTableHeader().setFont(Estilo.fuente_normal);
        tablaMecanicos.getTableHeader().setReorderingAllowed(false);
        tablaMecanicos.setRowHeight(25);
        tablaMecanicos.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(tablaMecanicos);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(scroll, BorderLayout.CENTER);

        // Panel inferior de botones
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        panelSur.setBackground(Estilo.color_fondo);

        JButton btnVolver = new JButton("Volver");
        btnVolver.setFont(Estilo.fuente_boton);
        btnVolver.addActionListener(e -> {
            dispose();
            new InicioVista(backend).mostrar();
        });

        JButton btnRegistrar = new JButton("Registrar trabajador");
        btnRegistrar.setBackground(Estilo.color_principal);
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(Estilo.fuente_boton);
        btnRegistrar.setOpaque(true);
        btnRegistrar.addActionListener(e -> registrarMecanico());

        //se añaden los botones al panel sur
        panelSur.add(btnVolver);
        panelSur.add(btnRegistrar);
        //se añade el panel sur al sur
        add(panelSur, BorderLayout.SOUTH);
        
        
        //se carga la tabla
        cargarTabla();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    //recorre directamente backend.getMecanicos()
    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        for (mecanico m : backend.getMecanicos()) {
            modeloTabla.addRow(new Object[]{
                m.getRut(),
                m.getNombre(),
                m.getCargo()
            });
        }
    }

    //formulario de registro directo sin validaciones de campos vacios ni cancelación
    private void registrarMecanico() {
        JTextField txtRut = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtCargo = new JTextField();

        Object[] formulario = {
            "Ingrese los datos del nuevo trabajador:",
            "Rut:", txtRut,
            "Nombre completo:", txtNombre,
            "Cargo / Puesto:", txtCargo
        };

        JOptionPane.showConfirmDialog(
            this,
            formulario,
            "Registrar Nuevo Trabajador",
            JOptionPane.OK_CANCEL_OPTION
        );

        String rut = txtRut.getText().trim();
        String nombre = txtNombre.getText().trim();
        String cargo = txtCargo.getText().trim();

        //agrega directamente al backend y se guarda
        mecanico nuevo = new mecanico(rut, nombre, cargo);
        backend.getMecanicos().add(nuevo);
        backend.guardar();

        cargarTabla();
    }
}
