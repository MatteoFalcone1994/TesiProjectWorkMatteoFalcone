package com.tesi.projectworkmatteofalcone.model;

import java.time.LocalDateTime;

public record Feedback(Long id, String nome, int voto, String commento, Long eventoId, String eventoTitolo,
                       LocalDateTime creatoIl) {
}
