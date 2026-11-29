/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package frontend;

/**
 *
 * @author 4rtur
 */
import java.awt.*;
import javax.swing.*;
import sistemas.menu;
import vehiculo.vehiculo;

public class BusquedaVehiculoFrame extends BaseFrame {

    private JTextField txtPatente;
    private JTextArea txtResultado;

    public BusquedaVehiculoFrame(menu backend) {
        super("Busqueda de Vehiculo por Patente", backend);
        setSize(550, 400);
    }

    @Override
    public void mostrar() {
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // titulo en el norte
        JLabel lblTitulo = new JLabel("Buscar Vehiculo por Patente", SwingConstants.CENTER);
        lblTitulo.setFont(Estilo.fuente_titulo);
        add(lblTitulo, BorderLayout.NORTH);

        // panel de busqueda en el centro-norte
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBusqueda.add(new JLabel("Patente:"));
        
        txtPatente = new JTextField(12);
        panelBusqueda.add(txtPatente);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(Estilo.color_principal);
        btnBuscar.setFont(Estilo.fuente_boton);
        btnBuscar.addActionListener(e -> buscarPatente());
        panelBusqueda.add(btnBuscar);

        // busqueda en el centro
        txtResultado = new JTextArea();
        txtResultado.setEditable(false);
        txtResultado.setFont(Estilo.fuente_normal);
        JScrollPane scroll = new JScrollPane(txtResultado);

        JPanel panelCentro = new JPanel(new BorderLayout(5, 5));
        panelCentro.add(panelBusqueda, BorderLayout.NORTH);
        panelCentro.add(scroll, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);

        // boton volver en el sur
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnVolver = new JButton("Volver");
        btnVolver.setFont(Estilo.fuente_boton);
        btnVolver.addActionListener(e -> {
            dispose();
            new InicioVista(backend).mostrar();
        });
        panelSur.add(btnVolver);
        add(panelSur, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buscarPatente() {
        String patenteIngresada = txtPatente.getText().trim();
        if (patenteIngresada.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese una patente para buscar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        vehiculo vehiculoencontrado;

        //
        vehiculoencontrado = backend.buscarVehiculo(patenteIngresada);

        if (vehiculoencontrado != null) {
            txtResultado.setText(
                "Descripcion: "+vehiculoencontrado.obtenerDescripcion() + "\n" +
                "Patente: "+vehiculoencontrado.getPatente() + "\n" +
                "Marca: "+vehiculoencontrado.getMarca() + "\n" +
                "Modelo: "+vehiculoencontrado.getModelo() + "\n" +
                "Anio: "+vehiculoencontrado.getAño() + "\n" +
                "Costo Base: $"+(int)vehiculoencontrado.calcularCostoBase()
            );
        } else {
            txtResultado.setText("");
            JOptionPane.showMessageDialog(this,"No se encontro ningun vehiculo","Sin Coincidencias",JOptionPane.INFORMATION_MESSAGE);
        }
    }
}