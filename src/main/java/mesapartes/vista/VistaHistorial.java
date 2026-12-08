package mesapartes.vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import mesapartes.modelo.Catalogos;
import mesapartes.modelo.EstadoExpediente;
import mesapartes.modelo.Expediente;

final class VistaHistorial extends JPanel {
    private final List<Expediente> expedientes;
    private List<Expediente> visibles = List.of();
    private final JComboBox<String> filtro = new JComboBox<>();
    private final JLabel resumen = new JLabel();
    private final DefaultTableModel listado = tabla("Código", "Remitente", "Asunto",
            "Área actual", "Estado actual");
    private final DefaultTableModel movimientos = tabla("Fecha y hora", "Origen", "Destino",
            "Estado", "Observaciones");
    private final JTable filas = new JTable(listado);

    VistaHistorial(List<Expediente> expedientes) {
        super(new BorderLayout(8, 8));
        this.expedientes = List.copyOf(expedientes);
        setPreferredSize(new Dimension(790, 450));

        var opciones = new JPanel(new FlowLayout(FlowLayout.LEADING));
        var etiqueta = new JLabel("Estado actual");
        etiqueta.setLabelFor(filtro);
        opciones.add(etiqueta);
        filtro.addItem("Todos los estados");
        for (var estado : EstadoExpediente.values()) {
            filtro.addItem(estado.name());
        }
        opciones.add(filtro);
        opciones.add(resumen);
        add(opciones, BorderLayout.NORTH);

        filas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        filas.setFillsViewportHeight(true);
        filas.getColumnModel().getColumn(2).setPreferredWidth(220);
        var tablaMovimientos = new JTable(movimientos);
        tablaMovimientos.setFillsViewportHeight(true);
        tablaMovimientos.getColumnModel().getColumn(0).setPreferredWidth(130);
        tablaMovimientos.getColumnModel().getColumn(4).setPreferredWidth(240);
        var detalle = new JScrollPane(tablaMovimientos);
        detalle.setBorder(BorderFactory.createTitledBorder("Movimientos del expediente seleccionado"));
        var contenido = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(filas), detalle);
        contenido.setDividerLocation(190);
        contenido.setResizeWeight(0.45);
        add(contenido, BorderLayout.CENTER);

        filas.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                mostrarMovimientos();
            }
        });
        filtro.addActionListener(evento -> aplicarFiltro());
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        int seleccion = filtro.getSelectedIndex();
        EstadoExpediente estado = seleccion == 0 ? null : EstadoExpediente.values()[seleccion - 1];
        filas.clearSelection();
        visibles = expedientes.stream()
                .filter(expediente -> estado == null || expediente.consultarEstado() == estado)
                .toList();
        listado.setRowCount(0);
        for (var expediente : visibles) {
            listado.addRow(new Object[]{expediente.codigo(), expediente.remitente(), expediente.asunto(),
                Catalogos.AREAS.get(expediente.idAreaActual()), expediente.consultarEstado()});
        }
        resumen.setText(visibles.isEmpty() ? "No hay expedientes para mostrar."
                : "Expedientes: " + visibles.size());
        if (!visibles.isEmpty()) {
            filas.setRowSelectionInterval(0, 0);
        }
    }

    private void mostrarMovimientos() {
        int fila = filas.getSelectedRow();
        MenuMesaPartes.cargarMovimientos(movimientos, fila < 0 ? null : visibles.get(fila));
    }

    private static DefaultTableModel tabla(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }
}
