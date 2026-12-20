package com.tesi.projectworkmatteofalcone.model;

import java.time.LocalDateTime;

public record Prenotazione(Long id, Long eventoId, String eventoTitolo, String nome, String email,
                           int numeroPosti, LocalDateTime creataIl) {
}
