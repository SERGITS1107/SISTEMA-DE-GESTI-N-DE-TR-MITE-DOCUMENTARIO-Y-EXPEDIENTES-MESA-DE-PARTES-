package mesapartes;

import java.util.Scanner;
import mesapartes.controlador.ControladorMesaPartes;
import mesapartes.modelo.ServicioMesaPartes;
import mesapartes.vista.MenuMesaPartes;

public final class Aplicacion {
    private Aplicacion() {
    }

    public static void main(String[] args) {
        try (var entrada = new Scanner(System.in)) {
            var vista = new MenuMesaPartes(entrada, System.out);
            new ControladorMesaPartes(new ServicioMesaPartes(), vista).iniciar();
        }
    }
}
