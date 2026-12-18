package com.carsystem.dto;

import com.carsystem.model.TipoMovimentacao;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MovimentacaoRequest(
        @NotNull TipoMovimentacao tipo,
        @NotNull @Positive @Max(1_000_000) Integer quantidade,
        @Size(max = 255) String motivo
) {
}
