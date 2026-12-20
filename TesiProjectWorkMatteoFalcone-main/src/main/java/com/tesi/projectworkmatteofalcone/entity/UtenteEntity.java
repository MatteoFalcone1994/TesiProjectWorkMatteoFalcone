package com.tesi.projectworkmatteofalcone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "utente")
@Getter @Setter @NoArgsConstructor
public class UtenteEntity {
    public static final String VISITATORE = "VISITATORE";
    public static final String ADMIN = "ADMIN";

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String email;
    private String ruolo = VISITATORE;
    /** Hash BCrypt; null per gli utenti che non possono accedere. */
    private String password;
}
