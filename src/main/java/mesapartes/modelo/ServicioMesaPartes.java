package mesapartes.modelo;

import java.util.List;
import java.util.Locale;

import static mesapartes.modelo.Catalogos.Operacion.*;
import static mesapartes.modelo.EstadoExpediente.*;

public final class ServicioMesaPartes {
    private final Catalogos catalogos = new Catalogos();
    private final BandejaArea[] bandejas = new BandejaArea[Catalogos.AREAS.size()];
    private final ArbolAVL indice = new ArbolAVL();
    private long secuencia = 1;

    public ServicioMesaPartes() {
        for (int idArea = 0; idArea < bandejas.length; idArea++) {
            bandejas[idArea] = new BandejaArea(idArea);
        }
    }

    public Expediente registrarExpediente(int idRol, String remitente, String asunto,
            int idTipoTramite, Prioridad prioridad) {
        exigirPermiso(idRol, REGISTRAR);
        validarTexto(remitente, "El remitente es obligatorio.");
        validarTexto(asunto, "El asunto es obligatorio.");
        if (idTipoTramite < 0 || idTipoTramite >= Catalogos.TIPOS_TRAMITE.size()) {
            throw new IllegalArgumentException("Seleccione un tipo de trámite válido.");
        }
        if (prioridad == null) {
            throw new IllegalArgumentException("Seleccione una prioridad.");
        }

        String codigo = String.format(Locale.ROOT, "EXP-%06d", secuencia);
        var expediente = new Expediente(codigo, remitente.strip(), asunto.strip(),
                idTipoTramite, Catalogos.MESA_DE_PARTES, prioridad);
        if (!indice.insertar(expediente)) {
            throw new IllegalStateException("El código del expediente ya existe.");
        }
        secuencia++;
        expediente.registrarIngreso();
        bandejas[Catalogos.MESA_DE_PARTES].encolar(expediente);
        return expediente;
    }

    public Expediente tomarSiguiente(int idRol, int idArea) {
        exigirPermiso(idRol, TOMAR);
        validarArea(idArea);
        var expediente = bandejas[idArea].retirarSiguiente();
        if (expediente != null) {
            expediente.registrarCambioEstado(EN_ATENCION, "Inicio de atención");
        }
        return expediente;
    }

    public boolean derivarExpediente(int idRol, String codigo, int idAreaDestino) {
        exigirPermiso(idRol, DERIVAR);
        validarArea(idAreaDestino);
        var expediente = buscarExistente(codigo);
        exigirEstado(expediente, EN_ATENCION);
        if (expediente.idAreaActual() == idAreaDestino) {
            throw new IllegalArgumentException("El destino debe ser distinto del área actual.");
        }
        expediente.registrarDerivacion(idAreaDestino);
        bandejas[idAreaDestino].encolar(expediente);
        return true;
    }

    public boolean observarExpediente(int idRol, String codigo, String observacion) {
        exigirPermiso(idRol, OBSERVAR);
        var expediente = buscarExistente(codigo);
        exigirEstado(expediente, EN_ATENCION);
        validarTexto(observacion, "Ingrese el motivo de la observación.");
        expediente.registrarCambioEstado(OBSERVADO, observacion.strip());
        return true;
    }

    public boolean atenderExpediente(int idRol, String codigo) {
        exigirPermiso(idRol, ATENDER);
        var expediente = buscarExistente(codigo);
        exigirEstado(expediente, EN_ATENCION, OBSERVADO);
        expediente.registrarCambioEstado(ATENDIDO, "Atención finalizada");
        return true;
    }

    public boolean archivarExpediente(int idRol, String codigo) {
        exigirPermiso(idRol, ARCHIVAR);
        var expediente = buscarExistente(codigo);
        exigirEstado(expediente, ATENDIDO);
        expediente.registrarCambioEstado(ARCHIVADO, "Expediente archivado");
        return true;
    }

    public Expediente consultarSiguiente(int idRol, int idArea) {
        exigirPermiso(idRol, CONSULTAR);
        validarArea(idArea);
        return bandejas[idArea].consultarSiguiente();
    }

    public List<Expediente> listarExpedientes(int idRol) {
        exigirPermiso(idRol, CONSULTAR);
        return indice.listar();
    }

    public Expediente consultarPorCodigo(int idRol, String codigo) {
        exigirPermiso(idRol, CONSULTAR);
        return buscar(codigo);
    }

    private Expediente buscar(String codigo) {
        validarTexto(codigo, "Ingrese el código del expediente.");
        return indice.buscar(codigo.strip().toUpperCase(Locale.ROOT));
    }

    private Expediente buscarExistente(String codigo) {
        var expediente = buscar(codigo);
        if (expediente == null) {
            throw new IllegalArgumentException("Expediente no encontrado.");
        }
        return expediente;
    }

    private void exigirPermiso(int idRol, Catalogos.Operacion operacion) {
        if (!catalogos.puedeEjecutar(idRol, operacion.ordinal())) {
            throw new IllegalStateException("Acceso denegado para esta operación.");
        }
    }

    private void validarArea(int idArea) {
        if (idArea < 0 || idArea >= bandejas.length) {
            throw new IllegalArgumentException("Seleccione un área válida.");
        }
    }

    private void validarTexto(String texto, String mensaje) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private void exigirEstado(Expediente expediente, EstadoExpediente... permitidos) {
        for (EstadoExpediente estado : permitidos) {
            if (expediente.consultarEstado() == estado) {
                return;
            }
        }
        throw new IllegalStateException(
                "La operación no está permitida en estado " + expediente.consultarEstado() + ".");
    }
}
