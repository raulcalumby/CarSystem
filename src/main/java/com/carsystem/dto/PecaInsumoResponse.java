package com.carsystem.dto;

import com.carsystem.model.PecaInsumo;
import com.carsystem.model.TipoItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PecaInsumoResponse(
        Long id,
        String codigo,
        String nome,
        TipoItem tipo,
        BigDecimal precoUnitario,
        int quantidadeEstoque,
        int estoqueMinimo,
        boolean estoqueBaixo,
        boolean ativo,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
    public static PecaInsumoResponse from(PecaInsumo item) {
        return new PecaInsumoResponse(
                item.getId(),
                item.getCodigo(),
                item.getNome(),
                item.getTipo(),
                item.getPrecoUnitario(),
                item.getQuantidadeEstoque(),
                item.getEstoqueMinimo(),
                item.isEstoqueBaixo(),
                item.isAtivo(),
                item.getCriadoEm(),
                item.getAtualizadoEm());
    }
}
