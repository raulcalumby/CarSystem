package com.carsystem.repository;

import com.carsystem.model.PecaInsumo;
import com.carsystem.model.TipoItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PecaInsumoRepository extends JpaRepository<PecaInsumo, Long> {

    @Query("""
            select p from PecaInsumo p
            where p.ativo = :ativo
              and (:tipo is null or p.tipo = :tipo)
              and (:estoqueBaixo = false or p.quantidadeEstoque < p.estoqueMinimo)
            """)
    Page<PecaInsumo> listar(boolean ativo, TipoItem tipo, boolean estoqueBaixo, Pageable paginacao);

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
}
