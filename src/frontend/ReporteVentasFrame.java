package frontend;

import java.awt.*;
import javax.swing.*;
import sistemas.menu;


/**
 *
 * @author 4rtur
 */

public class ReporteVentasFrame extends BaseFrame {
    public ReporteVentasFrame(menu backend) {
        super("Reporte de Ventas y Estadisticas", backend);
        setSize(700, 500);
    }

    @Override
    public void mostrar() {
        setLayout(new BorderLayout(10, 10));

        //titulo en el norte
        JLabel lblTitulo = new JLabel("Reporte Financiero y Estadistico", SwingConstants.CENTER);
        lblTitulo.setFont(Estilo.fuente_titulo);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        add(lblTitulo, BorderLayout.NORTH);

        //en el centro, jtextarea con el reporte
        JTextArea txtReporte = new JTextArea();
        txtReporte.setFont(Estilo.fuente_normal);
        txtReporte.setEditable(false);
        txtReporte.setMargin(new Insets(15, 15, 15, 15));

        //se carga la informacion del backend y genera el reporte
        txtReporte.setText(backend.reporte());

        JScrollPane scroll = new JScrollPane(txtReporte);
        scroll.setBorder(BorderFactory.createTitledBorder("Resumen General del Taller"));
        add(scroll, BorderLayout.CENTER);

        //sur boton "volver"
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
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
}
