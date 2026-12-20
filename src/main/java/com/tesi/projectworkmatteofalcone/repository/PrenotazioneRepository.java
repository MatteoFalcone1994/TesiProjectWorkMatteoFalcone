package com.tesi.projectworkmatteofalcone.repository;

import com.tesi.projectworkmatteofalcone.entity.PrenotazioneEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PrenotazioneRepository extends JpaRepository<PrenotazioneEntity, Long> {

    @Query("select coalesce(sum(p.numeroPosti), 0) from PrenotazioneEntity p where p.evento.id = :eventoId")
    int postiPrenotati(@Param("eventoId") Long eventoId);

    @Query("select coalesce(sum(p.numeroPosti), 0) from PrenotazioneEntity p")
    int totalePostiPrenotati();

    /** Posti prenotati per ciascun evento: righe [eventoId, posti]. */
    @Query("select p.evento.id, sum(p.numeroPosti) from PrenotazioneEntity p group by p.evento.id")
    List<Object[]> postiPerEvento();

    /** Serie giornaliera: righe [giorno, numero prenotazioni, posti]. */
    @Query("""
            select cast(p.creataIl as date), count(p), sum(p.numeroPosti) from PrenotazioneEntity p
            group by cast(p.creataIl as date) order by cast(p.creataIl as date)""")
    List<Object[]> serieGiornaliera();

    @Query("select p from PrenotazioneEntity p join fetch p.evento join fetch p.utente order by p.creataIl desc, p.id desc")
    List<PrenotazioneEntity> tutte();

    @Query("""
            select p from PrenotazioneEntity p join fetch p.evento join fetch p.utente
            where p.utente.id = :utenteId order by p.creataIl desc, p.id desc""")
    List<PrenotazioneEntity> perUtente(@Param("utenteId") Long utenteId);

    @Query("""
            select p from PrenotazioneEntity p join fetch p.evento join fetch p.utente
            where p.id = :id""")
    java.util.Optional<PrenotazioneEntity> trova(@Param("id") Long id);

    boolean existsByEventoId(Long eventoId);

    boolean existsByUtenteId(Long utenteId);
}
