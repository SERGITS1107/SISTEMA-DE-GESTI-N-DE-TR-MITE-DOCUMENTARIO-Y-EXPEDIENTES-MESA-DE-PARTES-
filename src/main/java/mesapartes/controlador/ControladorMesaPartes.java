package mesapartes.controlador;

import mesapartes.modelo.Catalogos;
import mesapartes.modelo.Catalogos.Operacion;
import mesapartes.modelo.ServicioMesaPartes;
import mesapartes.vista.MenuMesaPartes;

public final class ControladorMesaPartes {
    private final ServicioMesaPartes servicio;
    private final MenuMesaPartes vista;
    private final Catalogos catalogos = new Catalogos();

    public ControladorMesaPartes(ServicioMesaPartes servicio, MenuMesaPartes vista) {
        this.servicio = servicio;
        this.vista = vista;
    }

    public void iniciar() {
        conectar(Operacion.REGISTRAR, this::registrar);
        conectar(Operacion.TOMAR, this::tomar);
        conectar(Operacion.CONSULTAR, this::consultar);
        conectar(Operacion.DERIVAR, () -> {
            servicio.derivarExpediente(vista.rol(), vista.codigo(), vista.destino());
            actualizarFicha("Expediente derivado.");
        });
        conectar(Operacion.OBSERVAR, () -> {
            servicio.observarExpediente(vista.rol(), vista.codigo(), vista.observacion());
            vista.limpiarObservacion();
            actualizarFicha("Observación registrada.");
        });
        conectar(Operacion.ATENDER, () -> {
            servicio.atenderExpediente(vista.rol(), vista.codigo());
            actualizarFicha("Expediente atendido.");
        });
        conectar(Operacion.ARCHIVAR, () -> {
            servicio.archivarExpediente(vista.rol(), vista.codigo());
            actualizarFicha("Expediente archivado.");
        });
        vista.alAbrirHistorial(this::abrirHistorial);
        vista.alCambiarRol(this::actualizarPermisos);
        actualizarPermisos();
    }

    private void conectar(Operacion operacion, Runnable accion) {
        vista.alEjecutar(operacion, () -> {
            try {
                accion.run();
            } catch (IllegalArgumentException | IllegalStateException e) {
                vista.mostrarMensaje(e.getMessage());
            }
        });
    }

    private void actualizarPermisos() {
        int rol = vista.rol();
        for (Operacion operacion : Operacion.values()) {
            vista.habilitar(operacion, catalogos.puedeEjecutar(rol, operacion.ordinal()));
        }
        vista.mostrarMensaje("Rol activo: " + Catalogos.ROLES.get(rol));
    }

    private void registrar() {
        var expediente = servicio.registrarExpediente(vista.rol(), vista.remitente(), vista.asunto(),
                vista.tipo(), vista.prioridad());
        vista.limpiarRegistro();
        vista.mostrarExpediente(expediente);
        vista.mostrarMensaje("Expediente registrado: " + expediente.codigo());
    }

    private void tomar() {
        var expediente = servicio.tomarSiguiente(vista.rol(), vista.areaAtencion());
        if (expediente == null) {
            vista.mostrarMensaje("La bandeja está vacía.");
            return;
        }
        vista.mostrarExpediente(expediente);
        vista.mostrarMensaje("Expediente tomado: " + expediente.codigo());
    }

    private void abrirHistorial() {
        int rol = vista.rol();
        var expedientes = servicio.listarExpedientes(rol);
        vista.abrirHistorial(expedientes, area -> servicio.consultarSiguiente(rol, area));
    }

    private void consultar() {
        var expediente = servicio.consultarPorCodigo(vista.rol(), vista.codigo());
        if (expediente == null) {
            vista.limpiarFicha();
            vista.mostrarMensaje("Expediente no encontrado.");
            return;
        }
        vista.mostrarExpediente(expediente);
        vista.mostrarMensaje("Expediente encontrado.");
    }

    private void actualizarFicha(String mensaje) {
        vista.mostrarExpediente(servicio.consultarPorCodigo(vista.rol(), vista.codigo()));
        vista.mostrarMensaje(mensaje);
    }
}
