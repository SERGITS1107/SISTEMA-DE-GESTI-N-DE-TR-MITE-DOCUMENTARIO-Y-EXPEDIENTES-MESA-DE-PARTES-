package mesapartes.modelo;

import java.time.LocalDateTime;

public record Movimiento(LocalDateTime fechaHora, Integer idAreaOrigen,
        int idAreaDestino, EstadoExpediente estadoResultante, String observaciones) {
}
