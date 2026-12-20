package com.tesi.projectworkmatteofalcone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "prenotazione")
@Getter @Setter @NoArgsConstructor
public class PrenotazioneEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id")
    private EventoEntity evento;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utente_id")
    private UtenteEntity utente;
    @Column(name = "numero_posti")
    private int numeroPosti;
    @Column(name = "creata_il")
    private LocalDateTime creataIl;

    @PrePersist
    void prePersist() {
        if (creataIl == null) {
            creataIl = LocalDateTime.now();
        }
    }
}
