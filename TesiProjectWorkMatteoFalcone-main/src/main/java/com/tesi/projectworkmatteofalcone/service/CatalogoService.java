package com.tesi.projectworkmatteofalcone.service;

import com.tesi.projectworkmatteofalcone.entity.CategoriaEntity;
import com.tesi.projectworkmatteofalcone.entity.OperaEntity;
import com.tesi.projectworkmatteofalcone.exception.ConflittoException;
import com.tesi.projectworkmatteofalcone.model.*;
import com.tesi.projectworkmatteofalcone.repository.CategoriaRepository;
import com.tesi.projectworkmatteofalcone.repository.OperaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

/** Gestione del catalogo digitale: opere e categorie. */
@Service
public class CatalogoService {

    private final OperaRepository operaRepo;
    private final CategoriaRepository categoriaRepo;

    public CatalogoService(OperaRepository operaRepo, CategoriaRepository categoriaRepo) {
        this.operaRepo = operaRepo;
        this.categoriaRepo = categoriaRepo;
    }

    @Transactional(readOnly = true)
    public List<Opera> cercaOpere(Long categoriaId, String testo) {
        String pattern = "%" + (testo == null ? "" : testo.trim().toLowerCase(Locale.ROOT)) + "%";
        return operaRepo.cerca(categoriaId, pattern).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Opera getOpera(Long id) {
        return toDto(trovaOpera(id));
    }

    @Transactional
    public Opera creaOpera(OperaRequest r) {
        OperaEntity o = new OperaEntity();
        applica(o, r);
        return toDto(operaRepo.save(o));
    }

    @Transactional
    public Opera aggiornaOpera(Long id, OperaRequest r) {
        OperaEntity o = trovaOpera(id);
        applica(o, r);
        return toDto(o);
    }

    @Transactional
    public void eliminaOpera(Long id) {
        operaRepo.delete(trovaOpera(id));
    }

    @Transactional(readOnly = true)
    public List<Categoria> getCategorie() {
        return categoriaRepo.findAllByOrderByNomeAsc().stream().map(c -> new Categoria(c.getId(), c.getNome())).toList();
    }

    @Transactional
    public Categoria creaCategoria(CategoriaRequest r) {
        String nome = r.nome().trim();
        if (categoriaRepo.existsByNomeIgnoreCase(nome)) {
            throw new ConflittoException("Esiste gia' una categoria con questo nome");
        }
        CategoriaEntity c = new CategoriaEntity();
        c.setNome(nome);
        c = categoriaRepo.save(c);
        return new Categoria(c.getId(), c.getNome());
    }

    @Transactional
    public Categoria aggiornaCategoria(Long id, CategoriaRequest r) {
        CategoriaEntity c = categoriaRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Categoria non trovata"));
        String nome = r.nome().trim();
        if (categoriaRepo.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ConflittoException("Esiste gia' una categoria con questo nome");
        }
        c.setNome(nome);
        return new Categoria(c.getId(), c.getNome());
    }

    @Transactional
    public void eliminaCategoria(Long id) {
        CategoriaEntity c = categoriaRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Categoria non trovata"));
        if (operaRepo.existsByCategoriaId(id)) {
            throw new ConflittoException("La categoria contiene ancora delle opere");
        }
        categoriaRepo.delete(c);
    }

    private OperaEntity trovaOpera(Long id) {
        return operaRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Opera non trovata"));
    }

    private void applica(OperaEntity o, OperaRequest r) {
        o.setTitolo(r.titolo().trim());
        o.setAutore(r.autore().trim());
        o.setAnno(r.anno());
        o.setDescrizione(r.descrizione());
        o.setCategoria(categoriaRepo.findById(r.categoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria inesistente")));
    }

    private Opera toDto(OperaEntity o) {
        return new Opera(o.getId(), o.getTitolo(), o.getAutore(), o.getAnno(), o.getDescrizione(),
                o.getCategoria().getId(), o.getCategoria().getNome());
    }
}
