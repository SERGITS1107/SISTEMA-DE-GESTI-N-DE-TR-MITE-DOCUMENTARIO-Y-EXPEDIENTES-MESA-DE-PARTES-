package mesapartes.modelo;

final class BandejaArea {
    private final int idArea;
    private final ColaExpedientes[] colas = {
        new ColaExpedientes(), new ColaExpedientes(), new ColaExpedientes()
    };

    BandejaArea(int idArea) {
        this.idArea = idArea;
    }

    void encolar(Expediente expediente) {
        if (expediente.idAreaActual() != idArea) {
            throw new IllegalArgumentException("El expediente pertenece a otra área.");
        }
        colas[expediente.prioridad().ordinal()].encolarAlFinal(expediente);
    }

    Expediente retirarSiguiente() {
        for (ColaExpedientes cola : colas) {
            if (!cola.estaVacia()) {
                return cola.retirarDelFrente();
            }
        }
        return null;
    }
}
