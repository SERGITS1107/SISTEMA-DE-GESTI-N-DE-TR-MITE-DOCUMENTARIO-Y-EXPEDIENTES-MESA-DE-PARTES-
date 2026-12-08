package mesapartes.modelo;

import java.time.LocalDateTime;
import java.util.List;

public final class Expediente {
    private final String codigo;
    private final String remitente;
    private final String asunto;
    private final int idTipoTramite;
    private final Prioridad prioridad;
    private final HistorialExpediente historial = new HistorialExpediente();
    private int idAreaActual;
    private EstadoExpediente estado = EstadoExpediente.REGISTRADO;

    Expediente(String codigo, String remitente, String asunto, int idTipoTramite,
            int idAreaActual, Prioridad prioridad) {
        this.codigo = codigo;
        this.remitente = remitente;
        this.asunto = asunto;
        this.idTipoTramite = idTipoTramite;
        this.idAreaActual = idAreaActual;
        this.prioridad = prioridad;
    }

    public String codigo() { return codigo; }
    public String remitente() { return remitente; }
    public String asunto() { return asunto; }
    public int idTipoTramite() { return idTipoTramite; }
    public int idAreaActual() { return idAreaActual; }
    public Prioridad prioridad() { return prioridad; }
    public EstadoExpediente consultarEstado() { return estado; }

    void registrarIngreso() {
        agregarMovimiento(null, "Registro en Mesa de Partes");
    }

    void registrarDerivacion(int idAreaDestino) {
        int origen = idAreaActual;
        idAreaActual = idAreaDestino;
        estado = EstadoExpediente.DERIVADO;
        agregarMovimiento(origen, "Derivación al área de destino");
    }

    void registrarCambioEstado(EstadoExpediente nuevoEstado, String observacion) {
        estado = nuevoEstado;
        agregarMovimiento(idAreaActual, observacion);
    }

    public List<Movimiento> recorrerHistorial() {
        return historial.recorrer();
    }

    private void agregarMovimiento(Integer origen, String observacion) {
        historial.agregar(new Movimiento(LocalDateTime.now(), origen, idAreaActual,
                estado, observacion));
    }
}
