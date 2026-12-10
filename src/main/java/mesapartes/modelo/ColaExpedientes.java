package mesapartes.modelo;

final class ColaExpedientes {
    private static final class NodoCola {
        private final Expediente expediente;
        private NodoCola siguiente;

        private NodoCola(Expediente expediente) {
            this.expediente = expediente;
        }
    }

    private NodoCola frente;
    private NodoCola finalCola;

    void encolarAlFinal(Expediente expediente) {
        var nodo = new NodoCola(expediente);
        if (estaVacia()) {
            frente = nodo;
        } else {
            finalCola.siguiente = nodo;
        }
        finalCola = nodo;
    }

    Expediente retirarDelFrente() {
        if (estaVacia()) {
            return null;
        }
        var expediente = frente.expediente;
        frente = frente.siguiente;
        if (estaVacia()) {
            finalCola = null;
        }
        return expediente;
    }

    Expediente consultarFrente() {
        return estaVacia() ? null : frente.expediente;
    }

    boolean estaVacia() {
        return frente == null;
    }
}
