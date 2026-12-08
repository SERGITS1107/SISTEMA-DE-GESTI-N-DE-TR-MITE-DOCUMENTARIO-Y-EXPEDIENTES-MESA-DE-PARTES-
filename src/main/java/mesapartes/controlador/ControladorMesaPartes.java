package mesapartes.controlador;

import java.util.Arrays;
import java.util.NoSuchElementException;
import mesapartes.modelo.Catalogos;
import mesapartes.modelo.Prioridad;
import mesapartes.modelo.ServicioMesaPartes;
import mesapartes.vista.MenuMesaPartes;

public final class ControladorMesaPartes {
    private final ServicioMesaPartes servicio;
    private final MenuMesaPartes vista;

    public ControladorMesaPartes(ServicioMesaPartes servicio, MenuMesaPartes vista) {
        this.servicio = servicio;
        this.vista = vista;
    }

    public void iniciar() {
        try {
            int rol = seleccionarRol();
            while (true) {
                vista.mostrarMenu(Catalogos.ROLES.get(rol));
                try {
                    int opcion = vista.leerNumero("Opción");
                    switch (opcion) {
                        case 0 -> { return; }
                        case 1 -> registrar(rol);
                        case 2 -> tomar(rol);
                        case 3 -> derivar(rol);
                        case 4 -> {
                            servicio.observarExpediente(rol, leerCodigo(), vista.leer("Observación"));
                            vista.mostrarMensaje("Observación registrada.");
                        }
                        case 5 -> {
                            servicio.atenderExpediente(rol, leerCodigo());
                            vista.mostrarMensaje("Expediente atendido.");
                        }
                        case 6 -> {
                            servicio.archivarExpediente(rol, leerCodigo());
                            vista.mostrarMensaje("Expediente archivado.");
                        }
                        case 7 -> consultar(rol);
                        case 8 -> rol = seleccionarRol();
                        default -> vista.mostrarMensaje("Seleccione una opción válida.");
                    }
                } catch (IllegalArgumentException | IllegalStateException e) {
                    vista.mostrarMensaje(e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            vista.mostrarMensaje("Fin de la entrada.");
        }
    }

    private int seleccionarRol() {
        while (true) {
            try {
                return vista.elegir("Seleccione un rol", Catalogos.ROLES);
            } catch (IllegalArgumentException e) {
                vista.mostrarMensaje(e.getMessage());
            }
        }
    }

    private void registrar(int rol) {
        String remitente = vista.leer("Remitente");
        String asunto = vista.leer("Asunto");
        int tipo = vista.elegir("Tipo de trámite", Catalogos.TIPOS_TRAMITE);
        int prioridad = vista.elegir("Prioridad",
                Arrays.stream(Prioridad.values()).map(Enum::name).toList());
        var expediente = servicio.registrarExpediente(rol, remitente, asunto, tipo,
                Prioridad.values()[prioridad]);
        vista.mostrarMensaje("Expediente registrado: " + expediente.codigo());
    }

    private void tomar(int rol) {
        int area = vista.elegir("Área de atención", Catalogos.AREAS);
        var expediente = servicio.tomarSiguiente(rol, area);
        if (expediente == null) {
            vista.mostrarMensaje("La bandeja está vacía.");
        } else {
            vista.mostrarMensaje("Expediente tomado: " + expediente.codigo());
            vista.mostrarExpediente(expediente);
        }
    }

    private void derivar(int rol) {
        String codigo = leerCodigo();
        int destino = vista.elegir("Área de destino", Catalogos.AREAS);
        servicio.derivarExpediente(rol, codigo, destino);
        vista.mostrarMensaje("Expediente derivado a " + Catalogos.AREAS.get(destino) + ".");
    }

    private void consultar(int rol) {
        var expediente = servicio.consultarPorCodigo(rol, leerCodigo());
        if (expediente == null) {
            vista.mostrarMensaje("Expediente no encontrado.");
        } else {
            vista.mostrarExpediente(expediente);
        }
    }

    private String leerCodigo() {
        return vista.leer("Código del expediente");
    }
}
