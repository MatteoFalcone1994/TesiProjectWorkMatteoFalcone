package com.tesi.projectworkmatteofalcone.repository;

import com.tesi.projectworkmatteofalcone.entity.EventoEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EventoRepository extends JpaRepository<EventoEntity, Long> {

    /** Blocca la riga dell'evento fino a fine transazione, per evitare overbooking. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EventoEntity e where e.id = :id")
    Optional<EventoEntity> findByIdForUpdate(@Param("id") Long id);

    List<EventoEntity> findAllByOrderByDataEventoAsc();
}
