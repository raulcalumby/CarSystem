package com.carsystem.repository;

import com.carsystem.model.MovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    List<MovimentacaoEstoque> findByPecaInsumoIdOrderByCriadoEmDescIdDesc(Long pecaInsumoId);
}
