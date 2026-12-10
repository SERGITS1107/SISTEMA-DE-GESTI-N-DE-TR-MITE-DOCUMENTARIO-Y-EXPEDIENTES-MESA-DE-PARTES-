package mesapartes.vista;

import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import mesapartes.modelo.Catalogos;
import mesapartes.modelo.Catalogos.Operacion;
import mesapartes.modelo.Expediente;
import mesapartes.modelo.Prioridad;

public final class MenuMesaPartes extends JPanel {
    private final DefaultTableModel movimientos = new DefaultTableModel(
            new String[]{"Fecha y hora", "Origen", "Destino", "Estado", "Observaciones"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final Map<Operacion, JButton> botones = new EnumMap<>(Operacion.class);

    public MenuMesaPartes() {
        initComponents();
        cargarOpciones(rol, Catalogos.ROLES);
        cargarOpciones(tipo, Catalogos.TIPOS_TRAMITE);
        cargarOpciones(areaAtencion, Catalogos.AREAS);
        cargarOpciones(destino, Catalogos.AREAS);
        prioridad.setModel(new javax.swing.DefaultComboBoxModel<>(Prioridad.values()));
        historial.setModel(movimientos);
        int[] anchos = {145, 120, 120, 110, 330};
        for (int i = 0; i < anchos.length; i++) {
            historial.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        botones.put(Operacion.REGISTRAR, registrar);
        botones.put(Operacion.TOMAR, tomar);
        botones.put(Operacion.CONSULTAR, consultar);
        botones.put(Operacion.DERIVAR, derivar);
        botones.put(Operacion.OBSERVAR, observar);
        botones.put(Operacion.ATENDER, atender);
        botones.put(Operacion.ARCHIVAR, archivar);
        codigo.addActionListener(evento -> consultar.doClick());
    }

    private static void cargarOpciones(JComboBox<String> combo, List<String> valores) {
        combo.setModel(new javax.swing.DefaultComboBoxModel<>(valores.toArray(String[]::new)));
    }

    public void alEjecutar(Operacion operacion, Runnable accion) {
        botones.get(operacion).addActionListener(evento -> accion.run());
    }

    public void alCambiarRol(Runnable accion) {
        rol.addActionListener(evento -> accion.run());
    }

    public void habilitar(Operacion operacion, boolean permitido) {
        botones.get(operacion).setEnabled(permitido);
        if (operacion == Operacion.CONSULTAR) {
            abrirHistorial.setEnabled(permitido);
        }
    }

    public void alAbrirHistorial(Runnable accion) {
        abrirHistorial.addActionListener(evento -> accion.run());
    }

    public void abrirHistorial(List<Expediente> expedientes,
            java.util.function.IntFunction<Expediente> siguientePorArea) {
        var vista = new VistaHistorial();
        vista.cargar(expedientes, areaAtencion(), siguientePorArea);
        JOptionPane.showMessageDialog(this, vista,
                "Historial de expedientes", JOptionPane.PLAIN_MESSAGE);
    }

    public int rol() { return rol.getSelectedIndex(); }
    public String remitente() { return remitente.getText(); }
    public String asunto() { return asunto.getText(); }
    public int tipo() { return tipo.getSelectedIndex(); }
    public Prioridad prioridad() { return (Prioridad) prioridad.getSelectedItem(); }
    public int areaAtencion() { return areaAtencion.getSelectedIndex(); }
    public String codigo() { return codigo.getText(); }
    public int destino() { return destino.getSelectedIndex(); }
    public String observacion() { return observacion.getText(); }

    public void limpiarRegistro() {
        remitente.setText("");
        asunto.setText("");
        remitente.requestFocusInWindow();
    }

    public void limpiarObservacion() {
        observacion.setText("");
    }

    public void mostrarMensaje(String texto) {
        mensaje.setText(texto);
    }

    public void limpiarFicha() {
        detalle.setText("");
        movimientos.setRowCount(0);
    }

    public void mostrarExpediente(Expediente expediente) {
        codigo.setText(expediente.codigo());
        detalle.setText("""
                Código: %s
                Remitente: %s
                Asunto: %s
                Tipo de trámite: %s · Prioridad: %s
                Área actual: %s · Estado: %s
                """.formatted(expediente.codigo(), expediente.remitente(), expediente.asunto(),
                Catalogos.TIPOS_TRAMITE.get(expediente.idTipoTramite()), expediente.prioridad(),
                Catalogos.AREAS.get(expediente.idAreaActual()), expediente.consultarEstado()));
        detalle.setCaretPosition(0);
        cargarMovimientos(movimientos, expediente);
    }

    static void cargarMovimientos(DefaultTableModel movimientos, Expediente expediente) {
        movimientos.setRowCount(0);
        if (expediente == null) {
            return;
        }
        var formato = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss");
        for (var movimiento : expediente.recorrerHistorial()) {
            String origen = movimiento.idAreaOrigen() == null
                    ? "Ingreso" : Catalogos.AREAS.get(movimiento.idAreaOrigen());
            movimientos.addRow(new Object[]{movimiento.fechaHora().format(formato), origen,
                Catalogos.AREAS.get(movimiento.idAreaDestino()), movimiento.estadoResultante(),
                movimiento.observaciones()});
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titulo = new javax.swing.JLabel();
        etiquetaRol = new javax.swing.JLabel();
        tituloRegistro = new javax.swing.JLabel();
        etiquetaRemitente = new javax.swing.JLabel();
        etiquetaAsunto = new javax.swing.JLabel();
        etiquetaTipo = new javax.swing.JLabel();
        etiquetaPrioridad = new javax.swing.JLabel();
        tituloBandeja = new javax.swing.JLabel();
        etiquetaAtencion = new javax.swing.JLabel();
        tituloTramite = new javax.swing.JLabel();
        etiquetaCodigo = new javax.swing.JLabel();
        etiquetaDestino = new javax.swing.JLabel();
        etiquetaObservacion = new javax.swing.JLabel();
        tituloFicha = new javax.swing.JLabel();
        mensaje = new javax.swing.JLabel();
        rol = new javax.swing.JComboBox<>();
        tipo = new javax.swing.JComboBox<>();
        areaAtencion = new javax.swing.JComboBox<>();
        destino = new javax.swing.JComboBox<>();
        prioridad = new javax.swing.JComboBox<>();
        remitente = new javax.swing.JTextField();
        asunto = new javax.swing.JTextField();
        codigo = new javax.swing.JTextField();
        registrar = new javax.swing.JButton();
        tomar = new javax.swing.JButton();
        consultar = new javax.swing.JButton();
        derivar = new javax.swing.JButton();
        observar = new javax.swing.JButton();
        atender = new javax.swing.JButton();
        archivar = new javax.swing.JButton();
        abrirHistorial = new javax.swing.JButton();
        observacion = new javax.swing.JTextArea();
        detalle = new javax.swing.JTextArea();
        historial = new javax.swing.JTable();
        scrollObservacion = new javax.swing.JScrollPane();
        scrollDetalle = new javax.swing.JScrollPane();
        scrollHistorial = new javax.swing.JScrollPane();

        titulo.setText("Sistema de Mesa de Partes");
        etiquetaRol.setText("Rol de prueba");
        tituloRegistro.setText("Registrar expediente");
        etiquetaRemitente.setText("Remitente");
        etiquetaAsunto.setText("Asunto");
        etiquetaTipo.setText("Tipo de trámite");
        etiquetaPrioridad.setText("Prioridad");
        tituloBandeja.setText("Bandeja de pendientes");
        etiquetaAtencion.setText("Área de atención");
        tituloTramite.setText("Consultar o tramitar");
        etiquetaCodigo.setText("Código");
        etiquetaDestino.setText("Área de destino");
        etiquetaObservacion.setText("Observación");
        tituloFicha.setText("Expediente seleccionado e historial");
        mensaje.setText("Seleccione un rol para comenzar.");
        remitente.setColumns(16);
        asunto.setColumns(16);
        codigo.setColumns(16);
        registrar.setText("Registrar");
        tomar.setText("Tomar siguiente");
        consultar.setText("Consultar");
        derivar.setText("Derivar");
        observar.setText("Observar");
        atender.setText("Atender");
        archivar.setText("Archivar");
        abrirHistorial.setText("Historial de expedientes");
        observacion.setRows(3);
        observacion.setLineWrap(true);
        observacion.setWrapStyleWord(true);
        detalle.setRows(7);
        detalle.setLineWrap(true);
        detalle.setWrapStyleWord(true);
        detalle.setEditable(false);
        historial.setFillsViewportHeight(true);
        historial.setAutoResizeMode(0);
        scrollObservacion.setViewportView(observacion);
        scrollDetalle.setViewportView(detalle);
        scrollHistorial.setViewportView(historial);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(titulo, -2, -1, -2)
                        .addGap(8, 8, 8)
                        .addComponent(etiquetaRol, -2, -1, -2)
                        .addGap(8, 8, 8)
                        .addComponent(rol, -2, 150, -2)
                        .addGap(8, 8, 8)
                        .addComponent(abrirHistorial, -2, -1, -2))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(tituloRegistro, -2, -1, -2))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(etiquetaRemitente, -2, 122, -2)
                                .addGap(8, 8, 8)
                                .addComponent(remitente, 0, 215, 32767))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(etiquetaAsunto, -2, 122, -2)
                                .addGap(8, 8, 8)
                                .addComponent(asunto, 0, 215, 32767))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(etiquetaTipo, -2, 122, -2)
                                .addGap(8, 8, 8)
                                .addComponent(tipo, 0, 215, 32767))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(etiquetaPrioridad, -2, 122, -2)
                                .addGap(8, 8, 8)
                                .addComponent(prioridad, 0, 215, 32767))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(registrar, -2, -1, -2))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(tituloBandeja, -2, -1, -2))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(etiquetaAtencion, -2, 122, -2)
                                .addGap(8, 8, 8)
                                .addComponent(areaAtencion, 0, 215, 32767))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(tomar, -2, -1, -2))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(tituloTramite, -2, -1, -2))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(etiquetaCodigo, -2, 122, -2)
                                .addGap(8, 8, 8)
                                .addComponent(codigo, 0, 215, 32767))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(etiquetaDestino, -2, 122, -2)
                                .addGap(8, 8, 8)
                                .addComponent(destino, 0, 215, 32767))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(etiquetaObservacion, -2, 122, -2)
                                .addGap(8, 8, 8)
                                .addComponent(scrollObservacion, 0, 215, 32767))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(consultar, -2, -1, -2)
                                .addGap(8, 8, 8)
                                .addComponent(derivar, -2, -1, -2)
                                .addGap(8, 8, 8)
                                .addComponent(observar, -2, -1, -2))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(atender, -2, -1, -2)
                                .addGap(8, 8, 8)
                                .addComponent(archivar, -2, -1, -2)))
                        .addGap(16, 16, 16)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tituloFicha, -2, -1, -2)
                            .addComponent(scrollDetalle, 0, 630, 32767)
                            .addComponent(scrollHistorial, 0, 630, 32767)))
                    .addComponent(mensaje, 0, -1, 32767))
                .addGap(12, 12, 12)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(titulo, -2, -1, -2)
                        .addComponent(etiquetaRol, -2, -1, -2)
                        .addComponent(rol, -2, -1, -2)
                        .addComponent(abrirHistorial, -2, -1, -2)))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tituloRegistro, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(etiquetaRemitente, -2, -1, -2)
                            .addComponent(remitente, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(etiquetaAsunto, -2, -1, -2)
                            .addComponent(asunto, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(etiquetaTipo, -2, -1, -2)
                            .addComponent(tipo, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(etiquetaPrioridad, -2, -1, -2)
                            .addComponent(prioridad, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(registrar, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tituloBandeja, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(etiquetaAtencion, -2, -1, -2)
                            .addComponent(areaAtencion, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tomar, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tituloTramite, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(etiquetaCodigo, -2, -1, -2)
                            .addComponent(codigo, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(etiquetaDestino, -2, -1, -2)
                            .addComponent(destino, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(etiquetaObservacion, -2, -1, -2)
                            .addComponent(scrollObservacion, -2, 65, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(consultar, -2, -1, -2)
                            .addComponent(derivar, -2, -1, -2)
                            .addComponent(observar, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(atender, -2, -1, -2)
                            .addComponent(archivar, -2, -1, -2)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tituloFicha, -2, -1, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(scrollDetalle, -2, 135, -2))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(scrollHistorial, 0, 390, 32767))))
                .addGap(8, 8, 8)
                .addComponent(mensaje, -2, -1, -2)
                .addGap(12, 12, 12)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titulo;
    private javax.swing.JLabel etiquetaRol;
    private javax.swing.JLabel tituloRegistro;
    private javax.swing.JLabel etiquetaRemitente;
    private javax.swing.JLabel etiquetaAsunto;
    private javax.swing.JLabel etiquetaTipo;
    private javax.swing.JLabel etiquetaPrioridad;
    private javax.swing.JLabel tituloBandeja;
    private javax.swing.JLabel etiquetaAtencion;
    private javax.swing.JLabel tituloTramite;
    private javax.swing.JLabel etiquetaCodigo;
    private javax.swing.JLabel etiquetaDestino;
    private javax.swing.JLabel etiquetaObservacion;
    private javax.swing.JLabel tituloFicha;
    private javax.swing.JLabel mensaje;
    private javax.swing.JComboBox<String> rol;
    private javax.swing.JComboBox<String> tipo;
    private javax.swing.JComboBox<String> areaAtencion;
    private javax.swing.JComboBox<String> destino;
    private javax.swing.JComboBox<Prioridad> prioridad;
    private javax.swing.JTextField remitente;
    private javax.swing.JTextField asunto;
    private javax.swing.JTextField codigo;
    private javax.swing.JButton registrar;
    private javax.swing.JButton tomar;
    private javax.swing.JButton consultar;
    private javax.swing.JButton derivar;
    private javax.swing.JButton observar;
    private javax.swing.JButton atender;
    private javax.swing.JButton archivar;
    private javax.swing.JButton abrirHistorial;
    private javax.swing.JTextArea observacion;
    private javax.swing.JTextArea detalle;
    private javax.swing.JTable historial;
    private javax.swing.JScrollPane scrollObservacion;
    private javax.swing.JScrollPane scrollDetalle;
    private javax.swing.JScrollPane scrollHistorial;
    // End of variables declaration//GEN-END:variables
}
