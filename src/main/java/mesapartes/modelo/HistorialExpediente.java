package mesapartes.modelo;

import java.util.ArrayList;
import java.util.List;

final class HistorialExpediente {
    private static final class NodoMovimiento {
        private final Movimiento movimiento;
        private NodoMovimiento siguiente;

        private NodoMovimiento(Movimiento movimiento) {
            this.movimiento = movimiento;
        }
    }

    private NodoMovimiento primero;
    private NodoMovimiento ultimo;

    void agregar(Movimiento movimiento) {
        var nodo = new NodoMovimiento(movimiento);
        if (ultimo == null) {
            primero = nodo;
        } else {
            ultimo.siguiente = nodo;
        }
        ultimo = nodo;
    }

    List<Movimiento> recorrer() {
        List<Movimiento> movimientos = new ArrayList<>();
        for (var nodo = primero; nodo != null; nodo = nodo.siguiente) {
            movimientos.add(nodo.movimiento);
        }
        return List.copyOf(movimientos);
    }
}
