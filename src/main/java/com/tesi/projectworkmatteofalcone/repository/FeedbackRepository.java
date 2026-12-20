package com.tesi.projectworkmatteofalcone.repository;

import com.tesi.projectworkmatteofalcone.entity.FeedbackEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<FeedbackEntity, Long> {
    @Query("select coalesce(avg(f.voto), 0) from FeedbackEntity f")
    double votoMedio();

    /** Distribuzione dei voti: righe [voto, conteggio]. */
    @Query("select f.voto, count(f) from FeedbackEntity f group by f.voto")
    List<Object[]> distribuzioneVoti();

    /** Voto medio e conteggio per evento: righe [eventoId, media, conteggio]. */
    @Query("select f.evento.id, avg(f.voto), count(f) from FeedbackEntity f where f.evento is not null group by f.evento.id")
    List<Object[]> votiPerEvento();

    @Query("select f from FeedbackEntity f left join fetch f.evento order by f.creatoIl desc, f.id desc")
    List<FeedbackEntity> tutti();
}
