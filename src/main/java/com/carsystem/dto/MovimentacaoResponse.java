package com.carsystem.dto;

import com.carsystem.model.MovimentacaoEstoque;
import com.carsystem.model.TipoMovimentacao;

import java.time.LocalDateTime;

public record MovimentacaoResponse(
        Long id,
        Long pecaInsumoId,
        TipoMovimentacao tipo,
        int quantidade,
        String motivo,
        LocalDateTime criadoEm
) {
    public static MovimentacaoResponse from(MovimentacaoEstoque movimentacao) {
        return new MovimentacaoResponse(
                movimentacao.getId(),
                movimentacao.getPecaInsumoId(),
                movimentacao.getTipo(),
                movimentacao.getQuantidade(),
                movimentacao.getMotivo(),
                movimentacao.getCriadoEm());
    }
}
