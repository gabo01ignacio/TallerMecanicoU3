package frontend;

/**
 *
 * @author 4rtur
 */

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.FileOutputStream;

import java.awt.*;
import javax.swing.*;
import modelos.cliente;
import modelos.ordenesdetrabajo;
import sistemas.menu;

public class ConsultasFrame extends BaseFrame {

    private JTextField campotextorut;
    private JLabel labelnombrevalor;
    private JLabel labelrutvalor;
    private JLabel labeltelefonovalor;
    private JTextArea areatextohistorial;
    private JLabel labelmontototal;

    public ConsultasFrame(menu backend) {
        super("Consultas de Clientes", backend);
        setSize(650, 520);
    }

    @Override
    public void mostrar() {
        setLayout(new BorderLayout(10, 10));
        //norte: titulo de la ventana
        JLabel labeltitulo = new JLabel("Consulta de Clientes", SwingConstants.CENTER);
        labeltitulo.setFont(Estilo.fuente_titulo);
        labeltitulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(labeltitulo, BorderLayout.NORTH);

        //centro: panel principal
        JPanel panelcentro = new JPanel(new BorderLayout(10, 10));
        panelcentro.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        //panel de busqueda por rut
        JPanel panelbusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelbusqueda.add(new JLabel("Ingrese Rut del Cliente:"));

        campotextorut = new JTextField(15);
        panelbusqueda.add(campotextorut);

        JButton botonbuscar = new JButton("Buscar");
        botonbuscar.addActionListener(e -> buscarcliente());
        panelbusqueda.add(botonbuscar);

        panelcentro.add(panelbusqueda, BorderLayout.NORTH);

        //panel de detalles (informacion del cliente e historial)
        JPanel paneldetalles = new JPanel(new BorderLayout(10, 10));

        //seccion informacion del cliente
        JPanel panelinformacioncompleto = new JPanel(new BorderLayout(5, 5));
        JLabel labeltituloinformacion = new JLabel("Informacion del Cliente");
        panelinformacioncompleto.add(labeltituloinformacion, BorderLayout.NORTH);

        JPanel panelinformacioncliente = new JPanel(new GridLayout(3, 1, 5, 5));

        labelrutvalor = new JLabel("Rut:");
        panelinformacioncliente.add(labelrutvalor);

        labelnombrevalor = new JLabel("Nombre:");
        panelinformacioncliente.add(labelnombrevalor);

        labeltelefonovalor = new JLabel("Telefono:");
        panelinformacioncliente.add(labeltelefonovalor);

        panelinformacioncompleto.add(panelinformacioncliente, BorderLayout.CENTER);
        paneldetalles.add(panelinformacioncompleto, BorderLayout.NORTH);

        //seccion historial de ordenes y vehiculos
        JPanel panelhistorialcompleto = new JPanel(new BorderLayout(5, 5));

        JLabel labeltitulohistorial = new JLabel("Historial de Ordenes y Vehiculos");
        panelhistorialcompleto.add(labeltitulohistorial, BorderLayout.NORTH);

        //se crea el area de texto del historial
        areatextohistorial = new JTextArea();
        areatextohistorial.setEditable(false);

        JScrollPane panelscrollhistorial = new JScrollPane(areatextohistorial);
        panelscrollhistorial.setBorder(null);
        panelhistorialcompleto.add(panelscrollhistorial, BorderLayout.CENTER);

        paneldetalles.add(panelhistorialcompleto, BorderLayout.CENTER);

        //monto total acumulado
        labelmontototal = new JLabel("Monto Total Gastado: $0", SwingConstants.RIGHT);
        labelmontototal.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        paneldetalles.add(labelmontototal, BorderLayout.SOUTH);

        panelcentro.add(paneldetalles, BorderLayout.CENTER);
        add(panelcentro, BorderLayout.CENTER);

        // boton pdf tarea 3
        JButton botonpdf = new JButton("Exportar PDF");
        botonpdf.setBackground(Estilo.color_principal);
        botonpdf.setForeground(Color.WHITE);
        botonpdf.setFont(Estilo.fuente_boton);
        botonpdf.setOpaque(true);
        botonpdf.addActionListener(e -> exportarPDF());

        //sur: boton volver
        JPanel panelsur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton botonvolver = new JButton("Volver");
        botonvolver.addActionListener(e -> {
            dispose();
            new InicioVista(backend).mostrar();
        });
        panelsur.add(botonvolver);
        panelsur.add(botonpdf);
        add(panelsur, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buscarcliente() {
        String rutbuscado = campotextorut.getText().trim();
        if (rutbuscado.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un rut para buscar", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        //busqueda en datos.dat
        cliente clienteencontrado = null;
        if (backend != null && backend.getClientes() != null) {
            clienteencontrado = backend.getClientes().get(rutbuscado);
        }
        
        //si el cliente existe
        if (clienteencontrado != null) {
            labelrutvalor.setText("Rut: " + clienteencontrado.getRut());
            labelnombrevalor.setText("Nombre: " + clienteencontrado.getNombre());
            labeltelefonovalor.setText("Telefono: " + clienteencontrado.getTelefono());
            areatextohistorial.setText("");
            double montototalacumulado = 0.0;
            boolean tieneordenes = false;
            
            //si las ordenes no estan vacias
            if (backend.getOrdenes() != null) {
                for (ordenesdetrabajo orden : backend.getOrdenes()) {
                    if (orden.getCliente() != null && orden.getCliente().getRut().equalsIgnoreCase(rutbuscado)) {
                        tieneordenes = true;
                        montototalacumulado += orden.getCostoTotal();
                        areatextohistorial.append(orden.obtenerDetalleCompleto() + "\n");
                    }
                }
            }
            //si no existen ordenes
            if (!tieneordenes) {
                areatextohistorial.setText("El cliente no registra ordenes de trabajo");
            }
            labelmontototal.setText("Monto Total Gastado: $" + (int) montototalacumulado);
        }
        //si el cliente no existe
        else {
            labelrutvalor.setText("Rut:");
            labelnombrevalor.setText("Nombre:");
            labeltelefonovalor.setText("Telefono:");
            areatextohistorial.setText("");
            labelmontototal.setText("Monto total gastado: $0");
            JOptionPane.showMessageDialog(this, "No se encontro el cliente con el rut indicado", "Aviso", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportarPDF() {
        String rut = campotextorut.getText().trim();
        if (rut.isEmpty()) {
            JOptionPane.showMessageDialog(this, "primero busque un cliente");
            return;
        }

        try {
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream("Cliente_" + rut + ".pdf"));
            doc.open();
            Paragraph parrafo = new Paragraph("Taller Mecanico");
            parrafo.setAlignment(parrafo.ALIGN_CENTER);
            doc.add(parrafo);
            doc.add(new Paragraph("  "));
            doc.add(new Paragraph(labelrutvalor.getText()));
            doc.add(new Paragraph(labelnombrevalor.getText()));
            doc.add(new Paragraph(labeltelefonovalor.getText()));
            doc.add(new Paragraph("  "));
            doc.add(new Paragraph(areatextohistorial.getText()));
            doc.add(new Paragraph("  "));
            doc.add(new Paragraph(labelmontototal.getText()));

            doc.close();
            JOptionPane.showMessageDialog(this, "pdf guardado");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "error al crear pdf");
        }
    }
}
