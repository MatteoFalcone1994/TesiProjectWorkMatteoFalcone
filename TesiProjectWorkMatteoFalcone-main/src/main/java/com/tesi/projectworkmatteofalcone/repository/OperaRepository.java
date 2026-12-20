package com.tesi.projectworkmatteofalcone.repository;

import com.tesi.projectworkmatteofalcone.entity.OperaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OperaRepository extends JpaRepository<OperaEntity, Long> {

    /** Ricerca per testo (titolo o autore, gia' in minuscolo con %) e categoria; entrambi i filtri sono opzionali. */
    @Query("""
            select o from OperaEntity o join fetch o.categoria c
            where (:categoriaId is null or c.id = :categoriaId)
              and (lower(o.titolo) like :testo or lower(o.autore) like :testo)
            order by o.titolo""")
    List<OperaEntity> cerca(@Param("categoriaId") Long categoriaId, @Param("testo") String testo);

    boolean existsByCategoriaId(Long categoriaId);
}
