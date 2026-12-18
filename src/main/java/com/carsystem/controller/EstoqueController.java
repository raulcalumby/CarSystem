package com.carsystem.controller;

import com.carsystem.dto.MovimentacaoRequest;
import com.carsystem.dto.MovimentacaoResponse;
import com.carsystem.model.MovimentacaoEstoque;
import com.carsystem.service.EstoqueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pecas-insumos/{id}/movimentacoes")
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @GetMapping
    public List<MovimentacaoResponse> listar(@PathVariable Long id) {
        return estoqueService.listarMovimentacoes(id).stream().map(MovimentacaoResponse::from).toList();
    }

    @PostMapping
    public ResponseEntity<MovimentacaoResponse> movimentar(@PathVariable Long id,
                                                           @Valid @RequestBody MovimentacaoRequest request) {
        MovimentacaoEstoque movimentacao = estoqueService.movimentar(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(MovimentacaoResponse.from(movimentacao));
    }
}
