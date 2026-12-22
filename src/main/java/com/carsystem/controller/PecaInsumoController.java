package com.carsystem.controller;

import com.carsystem.dto.PecaInsumoRequest;
import com.carsystem.dto.PecaInsumoResponse;
import com.carsystem.model.PecaInsumo;
import com.carsystem.model.TipoItem;
import com.carsystem.service.PecaInsumoService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/pecas-insumos")
public class PecaInsumoController {

    private final PecaInsumoService pecaInsumoService;

    public PecaInsumoController(PecaInsumoService pecaInsumoService) {
        this.pecaInsumoService = pecaInsumoService;
    }

    @GetMapping
    public PagedModel<PecaInsumoResponse> listar(@RequestParam(defaultValue = "true") boolean ativo,
                                                 @RequestParam(required = false) TipoItem tipo,
                                                 @RequestParam(defaultValue = "false") boolean estoqueBaixo,
                                                 @RequestParam(defaultValue = "0") @Min(0) @Max(1_000_000) int page,
                                                 @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        PageRequest paginacao = PageRequest.of(page, size, Sort.by("nome", "id"));
        return new PagedModel<>(pecaInsumoService.listar(ativo, tipo, estoqueBaixo, paginacao)
                .map(PecaInsumoResponse::from));
    }

    @GetMapping("/{id}")
    public PecaInsumoResponse buscarPorId(@PathVariable Long id) {
        return PecaInsumoResponse.from(pecaInsumoService.buscarPorId(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201", description = "Peça ou insumo cadastrado")
    public ResponseEntity<PecaInsumoResponse> cadastrar(@Valid @RequestBody PecaInsumoRequest request) {
        PecaInsumo item = pecaInsumoService.cadastrar(request);
        return ResponseEntity.created(URI.create("/api/pecas-insumos/" + item.getId()))
                .body(PecaInsumoResponse.from(item));
    }

    @PutMapping("/{id}")
    public PecaInsumoResponse atualizar(@PathVariable Long id, @Valid @RequestBody PecaInsumoRequest request) {
        return PecaInsumoResponse.from(pecaInsumoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204", description = "Peça ou insumo desativado")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        pecaInsumoService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
