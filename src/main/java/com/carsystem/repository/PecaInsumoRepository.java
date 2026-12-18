package com.carsystem.repository;

import com.carsystem.model.PecaInsumo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PecaInsumoRepository extends JpaRepository<PecaInsumo, Long> {

    List<PecaInsumo> findByAtivoOrderByNomeAsc(boolean ativo);

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
}
