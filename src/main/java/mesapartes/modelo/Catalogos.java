package mesapartes.modelo;

import java.util.List;

public final class Catalogos {
    public static final int MESA_DE_PARTES = 0;
    public static final List<String> AREAS = List.of(
            "Mesa de Partes", "Administración", "Asesoría Jurídica", "Archivo");
    public static final List<String> TIPOS_TRAMITE = List.of(
            "Solicitud", "Oficio", "Reclamo", "Otro");
    public static final List<String> ROLES = List.of(
            "Administrador", "Mesa de Partes", "Operador de área", "Consulta");

    public enum Operacion {
        REGISTRAR, TOMAR, DERIVAR, OBSERVAR, ATENDER, ARCHIVAR, CONSULTAR
    }

    private final boolean[][] permisos = {
        {true, true, true, true, true, true, true},
        {true, true, true, false, false, false, true},
        {false, true, true, true, true, true, true},
        {false, false, false, false, false, false, true}
    };

    public boolean puedeEjecutar(int idRol, int idOperacion) {
        return idRol >= 0 && idRol < permisos.length
                && idOperacion >= 0 && idOperacion < Operacion.values().length
                && permisos[idRol][idOperacion];
    }
}
