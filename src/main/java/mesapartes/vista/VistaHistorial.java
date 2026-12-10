package mesapartes.vista;

import java.util.Comparator;
import java.util.List;
import java.util.function.IntFunction;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import mesapartes.modelo.Catalogos;
import mesapartes.modelo.EstadoExpediente;
import mesapartes.modelo.Expediente;

public final class VistaHistorial extends JPanel {
    private List<Expediente> expedientes = List.of();
    private List<Expediente> visibles = List.of();
    private IntFunction<Expediente> siguientePorArea = area -> null;
    private final DefaultTableModel listado = tabla("Código", "Remitente", "Asunto",
            "Área actual", "Estado actual", "Prioridad");
    private final DefaultTableModel movimientos = tabla("Fecha y hora", "Origen", "Destino",
            "Estado", "Observaciones");

    public VistaHistorial() {
        initComponents();
        filtro.addItem("Todos los estados");
        for (var estado : EstadoExpediente.values()) {
            filtro.addItem(estado.name());
        }
        for (String nombre : Catalogos.AREAS) {
            areaSiguiente.addItem(nombre);
        }
        filas.setModel(listado);
        filas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        filas.getColumnModel().getColumn(2).setPreferredWidth(220);
        tablaMovimientos.setModel(movimientos);
        tablaMovimientos.getColumnModel().getColumn(0).setPreferredWidth(130);
        tablaMovimientos.getColumnModel().getColumn(4).setPreferredWidth(240);
        filas.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                mostrarMovimientos();
            }
        });
        filtro.addActionListener(evento -> aplicarFiltro());
        areaSiguiente.addActionListener(evento -> mostrarSiguiente());
        aplicarFiltro();
        mostrarSiguiente();
    }

    void cargar(List<Expediente> expedientes, int area,
            IntFunction<Expediente> siguientePorArea) {
        this.expedientes = expedientes.stream()
                .sorted(Comparator.comparing(Expediente::prioridad)
                        .thenComparing(Expediente::codigo))
                .toList();
        this.siguientePorArea = siguientePorArea;
        areaSiguiente.setSelectedIndex(area);
        mostrarSiguiente();
        aplicarFiltro();
    }

    private void mostrarSiguiente() {
        var expediente = siguientePorArea.apply(areaSiguiente.getSelectedIndex());
        siguiente.setText(expediente == null ? "No hay pendientes en esta área."
                : expediente.codigo() + " (" + expediente.prioridad() + ")");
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
                Catalogos.AREAS.get(expediente.idAreaActual()), expediente.consultarEstado(), expediente.prioridad()});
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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        etiquetaFiltro = new javax.swing.JLabel();
        etiquetaArea = new javax.swing.JLabel();
        etiquetaSiguiente = new javax.swing.JLabel();
        tituloMovimientos = new javax.swing.JLabel();
        siguiente = new javax.swing.JLabel();
        resumen = new javax.swing.JLabel();
        filtro = new javax.swing.JComboBox<>();
        areaSiguiente = new javax.swing.JComboBox<>();
        scrollExpedientes = new javax.swing.JScrollPane();
        filas = new javax.swing.JTable();
        scrollMovimientos = new javax.swing.JScrollPane();
        tablaMovimientos = new javax.swing.JTable();

        etiquetaFiltro.setText("Estado actual");

        etiquetaArea.setText("Bandeja de pendientes");

        etiquetaSiguiente.setText("Siguiente en atender");

        tituloMovimientos.setText("Movimientos del expediente seleccionado");

        filas.setFillsViewportHeight(true);
        scrollExpedientes.setViewportView(filas);

        tablaMovimientos.setFillsViewportHeight(true);
        scrollMovimientos.setViewportView(tablaMovimientos);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(etiquetaFiltro)
                        .addGap(8, 8, 8)
                        .addComponent(filtro, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(resumen))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(etiquetaArea)
                        .addGap(8, 8, 8)
                        .addComponent(areaSiguiente, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(etiquetaSiguiente)
                        .addGap(8, 8, 8)
                        .addComponent(siguiente))
                    .addComponent(scrollExpedientes, 0, 810, Short.MAX_VALUE)
                    .addComponent(tituloMovimientos)
                    .addComponent(scrollMovimientos, 0, 810, Short.MAX_VALUE))
                .addGap(8, 8, 8))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(etiquetaFiltro)
                    .addComponent(filtro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(resumen))
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(etiquetaArea)
                    .addComponent(areaSiguiente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(etiquetaSiguiente)
                    .addComponent(siguiente))
                .addGap(6, 6, 6)
                .addComponent(scrollExpedientes, 0, 190, Short.MAX_VALUE)
                .addGap(6, 6, 6)
                .addComponent(tituloMovimientos)
                .addGap(6, 6, 6)
                .addComponent(scrollMovimientos, 0, 175, Short.MAX_VALUE)
                .addGap(8, 8, 8))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> areaSiguiente;
    private javax.swing.JLabel etiquetaArea;
    private javax.swing.JLabel etiquetaFiltro;
    private javax.swing.JLabel etiquetaSiguiente;
    private javax.swing.JTable filas;
    private javax.swing.JComboBox<String> filtro;
    private javax.swing.JLabel resumen;
    private javax.swing.JScrollPane scrollExpedientes;
    private javax.swing.JScrollPane scrollMovimientos;
    private javax.swing.JLabel siguiente;
    private javax.swing.JTable tablaMovimientos;
    private javax.swing.JLabel tituloMovimientos;
    // End of variables declaration//GEN-END:variables
}
