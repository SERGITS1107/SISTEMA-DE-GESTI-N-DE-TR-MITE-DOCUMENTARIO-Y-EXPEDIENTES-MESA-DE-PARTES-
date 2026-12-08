package mesapartes.vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import mesapartes.modelo.Catalogos;
import mesapartes.modelo.Catalogos.Operacion;
import mesapartes.modelo.Expediente;
import mesapartes.modelo.Prioridad;

public final class MenuMesaPartes extends JPanel {
    private final JComboBox<String> rol = opciones(Catalogos.ROLES);
    private final JButton abrirHistorial = new JButton("Historial de expedientes");
    private final JTextField remitente = new JTextField(16);
    private final JTextField asunto = new JTextField(16);
    private final JComboBox<String> tipo = opciones(Catalogos.TIPOS_TRAMITE);
    private final JComboBox<Prioridad> prioridad = new JComboBox<>(Prioridad.values());
    private final JComboBox<String> areaAtencion = opciones(Catalogos.AREAS);
    private final JTextField codigo = new JTextField(14);
    private final JComboBox<String> destino = opciones(Catalogos.AREAS);
    private final JTextArea observacion = new JTextArea(3, 16);
    private final JLabel mensaje = new JLabel("Seleccione un rol para comenzar.");
    private final JTextArea detalle = new JTextArea(7, 32);
    private final DefaultTableModel movimientos = new DefaultTableModel(
            new String[]{"Fecha y hora", "Origen", "Destino", "Estado", "Observaciones"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable historial = new JTable(movimientos);
    private final Map<Operacion, JButton> botones = new EnumMap<>(Operacion.class);

    public MenuMesaPartes() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        var encabezado = new JPanel(new BorderLayout(12, 0));
        var titulo = new JLabel("Sistema de Mesa de Partes");
        titulo.setFont(titulo.getFont().deriveFont(22f));
        encabezado.add(titulo, BorderLayout.WEST);
        var seleccion = new JPanel(new BorderLayout(8, 0));
        var etiquetaRol = new JLabel("Rol de prueba");
        etiquetaRol.setLabelFor(rol);
        seleccion.add(etiquetaRol, BorderLayout.WEST);
        seleccion.add(rol, BorderLayout.CENTER);
        var opcionesEncabezado = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING, 10, 0));
        opcionesEncabezado.add(seleccion);
        opcionesEncabezado.add(abrirHistorial);
        encabezado.add(opcionesEncabezado, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);

        var acciones = new JPanel();
        acciones.setLayout(new BoxLayout(acciones, BoxLayout.Y_AXIS));
        acciones.add(formulario("Registrar expediente",
                new String[]{"Remitente", "Asunto", "Tipo de trámite", "Prioridad"},
                new JComponent[]{remitente, asunto, tipo, prioridad},
                boton(Operacion.REGISTRAR, "Registrar")));
        acciones.add(formulario("Bandeja de pendientes", new String[]{"Área de atención"},
                new JComponent[]{areaAtencion}, boton(Operacion.TOMAR, "Tomar siguiente")));
        observacion.setLineWrap(true);
        observacion.setWrapStyleWord(true);
        var consultar = boton(Operacion.CONSULTAR, "Consultar");
        codigo.addActionListener(evento -> consultar.doClick());
        acciones.add(formulario("Consultar o tramitar",
                new String[]{"Código", "Área de destino", "Observación"},
                new JComponent[]{codigo, destino, new JScrollPane(observacion)},
                consultar, boton(Operacion.DERIVAR, "Derivar"),
                boton(Operacion.OBSERVAR, "Observar"), boton(Operacion.ATENDER, "Atender"),
                boton(Operacion.ARCHIVAR, "Archivar")));

        detalle.setEditable(false);
        detalle.setLineWrap(true);
        detalle.setWrapStyleWord(true);
        var ficha = new JPanel(new BorderLayout(0, 5));
        ficha.setBorder(BorderFactory.createTitledBorder("Expediente seleccionado e historial"));
        ficha.add(new JScrollPane(detalle), BorderLayout.NORTH);
        historial.setFillsViewportHeight(true);
        historial.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] anchos = {145, 120, 120, 110, 330};
        for (int i = 0; i < anchos.length; i++) {
            historial.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        ficha.add(new JScrollPane(historial), BorderLayout.CENTER);

        var contenido = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(acciones), ficha);
        contenido.setPreferredSize(new Dimension(1040, 550));
        contenido.setDividerLocation(435);
        contenido.setBorder(null);
        add(contenido, BorderLayout.CENTER);
        mensaje.setBorder(BorderFactory.createEmptyBorder(5, 2, 2, 2));
        add(mensaje, BorderLayout.SOUTH);
    }

    private static JComboBox<String> opciones(java.util.List<String> valores) {
        return new JComboBox<>(valores.toArray(String[]::new));
    }

    private static JPanel formulario(String titulo, String[] etiquetas,
            JComponent[] campos, JButton... acciones) {
        var panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        var posicion = new GridBagConstraints();
        posicion.insets = new Insets(4, 6, 4, 6);
        posicion.anchor = GridBagConstraints.LINE_START;
        for (int i = 0; i < campos.length; i++) {
            posicion.gridy = i;
            posicion.gridx = 0;
            posicion.weightx = 0;
            posicion.fill = GridBagConstraints.NONE;
            var etiqueta = new JLabel(etiquetas[i]);
            etiqueta.setLabelFor(campos[i]);
            panel.add(etiqueta, posicion);
            posicion.gridx = 1;
            posicion.weightx = 1;
            posicion.fill = GridBagConstraints.HORIZONTAL;
            panel.add(campos[i], posicion);
        }
        for (int i = 0; i < acciones.length; i += 3) {
            var fila = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 4, 0));
            for (int j = i; j < Math.min(i + 3, acciones.length); j++) {
                fila.add(acciones[j]);
            }
            posicion.gridy = campos.length + i / 3;
            posicion.gridx = 0;
            posicion.gridwidth = 2;
            panel.add(fila, posicion);
        }
        return panel;
    }

    private JButton boton(Operacion operacion, String texto) {
        var boton = new JButton(texto);
        botones.put(operacion, boton);
        return boton;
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

    public void abrirHistorial(List<Expediente> expedientes) {
        JOptionPane.showMessageDialog(this, new VistaHistorial(expedientes),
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
}
