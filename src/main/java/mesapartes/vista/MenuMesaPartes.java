package mesapartes.vista;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import mesapartes.modelo.Catalogos;
import mesapartes.modelo.Expediente;

public final class MenuMesaPartes {
    private final Scanner entrada;
    private final PrintStream salida;

    public MenuMesaPartes(Scanner entrada, PrintStream salida) {
        this.entrada = entrada;
        this.salida = salida;
    }

    public void mostrarMenu(String rol) {
        salida.printf("%nMesa de Partes | Rol: %s%n", rol);
        salida.println("""
                1. Registrar expediente
                2. Tomar siguiente pendiente
                3. Derivar expediente
                4. Observar expediente
                5. Marcar como atendido
                6. Archivar expediente
                7. Consultar expediente e historial
                8. Cambiar rol
                0. Salir""");
    }

    public String leer(String etiqueta) {
        salida.print(etiqueta + ": ");
        salida.flush();
        return entrada.nextLine().strip();
    }

    public int elegir(String etiqueta, List<String> opciones) {
        for (int i = 0; i < opciones.size(); i++) {
            salida.printf("%d. %s%n", i + 1, opciones.get(i));
        }
        int opcion = leerNumero(etiqueta);
        if (opcion < 1 || opcion > opciones.size()) {
            throw new IllegalArgumentException("Seleccione una opción válida (" + etiqueta + ").");
        }
        return opcion - 1;
    }

    public int leerNumero(String etiqueta) {
        try {
            return Integer.parseInt(leer(etiqueta));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingrese un número válido (" + etiqueta + ").");
        }
    }

    public void mostrarMensaje(String mensaje) {
        salida.println(mensaje);
    }

    public void mostrarExpediente(Expediente expediente) {
        salida.printf("""
                Código: %s
                Remitente: %s
                Asunto: %s
                Tipo de trámite: %s
                Prioridad: %s
                Área actual: %s
                Estado: %s
                Historial de movimientos:
                """, expediente.codigo(), expediente.remitente(), expediente.asunto(),
                Catalogos.TIPOS_TRAMITE.get(expediente.idTipoTramite()), expediente.prioridad(),
                Catalogos.AREAS.get(expediente.idAreaActual()), expediente.consultarEstado());

        var formato = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss");
        for (var movimiento : expediente.recorrerHistorial()) {
            String origen = movimiento.idAreaOrigen() == null
                    ? "Ingreso" : Catalogos.AREAS.get(movimiento.idAreaOrigen());
            salida.printf("  %s | %s → %s | %s | %s%n",
                    movimiento.fechaHora().format(formato), origen,
                    Catalogos.AREAS.get(movimiento.idAreaDestino()),
                    movimiento.estadoResultante(), movimiento.observaciones());
        }
    }
}
