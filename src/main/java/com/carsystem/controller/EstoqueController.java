package com.carsystem.controller;

import com.carsystem.dto.MovimentacaoRequest;
import com.carsystem.dto.MovimentacaoResponse;
import com.carsystem.model.MovimentacaoEstoque;
import com.carsystem.service.EstoqueService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pecas-insumos/{id}/movimentacoes")
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @GetMapping
    public PagedModel<MovimentacaoResponse> listar(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") @Min(0) @Max(1_000_000) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        PageRequest paginacao = PageRequest.of(page, size, Sort.by("criadoEm", "id").descending());
        return new PagedModel<>(estoqueService.listarMovimentacoes(id, paginacao).map(MovimentacaoResponse::from));
    }

    @PostMapping
    @ApiResponse(responseCode = "201", description = "Movimentação registrada")
    public ResponseEntity<MovimentacaoResponse> movimentar(@PathVariable Long id,
                                                           @Valid @RequestBody MovimentacaoRequest request) {
        MovimentacaoEstoque movimentacao = estoqueService.movimentar(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(MovimentacaoResponse.from(movimentacao));
    }
}
