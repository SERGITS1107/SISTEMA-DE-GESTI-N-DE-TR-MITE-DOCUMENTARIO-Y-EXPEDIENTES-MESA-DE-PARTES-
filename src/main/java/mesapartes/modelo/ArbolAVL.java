package mesapartes.modelo;

import java.util.ArrayList;
import java.util.List;

final class ArbolAVL {
    private static final class NodoAVL {
        private final String clave;
        private final Expediente expediente;
        private NodoAVL izquierdo;
        private NodoAVL derecho;
        private int altura = 1;

        private NodoAVL(Expediente expediente) {
            this.clave = expediente.codigo();
            this.expediente = expediente;
        }
    }

    private NodoAVL raiz;

    boolean insertar(Expediente expediente) {
        if (buscar(expediente.codigo()) != null) {
            return false;
        }
        raiz = insertar(raiz, expediente);
        return true;
    }

    List<Expediente> listar() {
        var expedientes = new ArrayList<Expediente>();
        recorrerEnOrden(raiz, expedientes);
        return List.copyOf(expedientes);
    }

    private void recorrerEnOrden(NodoAVL nodo, List<Expediente> expedientes) {
        if (nodo == null) {
            return;
        }
        recorrerEnOrden(nodo.izquierdo, expedientes);
        expedientes.add(nodo.expediente);
        recorrerEnOrden(nodo.derecho, expedientes);
    }

    Expediente buscar(String codigo) {
        var nodo = raiz;
        while (nodo != null) {
            int comparacion = codigo.compareTo(nodo.clave);
            if (comparacion == 0) {
                return nodo.expediente;
            }
            nodo = comparacion < 0 ? nodo.izquierdo : nodo.derecho;
        }
        return null;
    }

    private NodoAVL insertar(NodoAVL nodo, Expediente expediente) {
        if (nodo == null) {
            return new NodoAVL(expediente);
        }
        if (expediente.codigo().compareTo(nodo.clave) < 0) {
            nodo.izquierdo = insertar(nodo.izquierdo, expediente);
        } else {
            nodo.derecho = insertar(nodo.derecho, expediente);
        }
        actualizarAltura(nodo);
        return balancear(nodo);
    }

    private NodoAVL balancear(NodoAVL nodo) {
        int factor = balance(nodo);
        if (factor > 1) {
            if (balance(nodo.izquierdo) < 0) {
                nodo.izquierdo = rotarIzquierda(nodo.izquierdo);
            }
            return rotarDerecha(nodo);
        }
        if (factor < -1) {
            if (balance(nodo.derecho) > 0) {
                nodo.derecho = rotarDerecha(nodo.derecho);
            }
            return rotarIzquierda(nodo);
        }
        return nodo;
    }

    private NodoAVL rotarIzquierda(NodoAVL nodo) {
        var nuevaRaiz = nodo.derecho;
        nodo.derecho = nuevaRaiz.izquierdo;
        nuevaRaiz.izquierdo = nodo;
        actualizarAltura(nodo);
        actualizarAltura(nuevaRaiz);
        return nuevaRaiz;
    }

    private NodoAVL rotarDerecha(NodoAVL nodo) {
        var nuevaRaiz = nodo.izquierdo;
        nodo.izquierdo = nuevaRaiz.derecho;
        nuevaRaiz.derecho = nodo;
        actualizarAltura(nodo);
        actualizarAltura(nuevaRaiz);
        return nuevaRaiz;
    }

    private int altura(NodoAVL nodo) {
        return nodo == null ? 0 : nodo.altura;
    }

    private int balance(NodoAVL nodo) {
        return altura(nodo.izquierdo) - altura(nodo.derecho);
    }

    private void actualizarAltura(NodoAVL nodo) {
        nodo.altura = 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));
    }
}
