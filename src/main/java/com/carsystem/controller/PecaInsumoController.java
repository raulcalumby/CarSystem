package com.carsystem.controller;

import com.carsystem.dto.PecaInsumoRequest;
import com.carsystem.dto.PecaInsumoResponse;
import com.carsystem.model.PecaInsumo;
import com.carsystem.model.TipoItem;
import com.carsystem.service.PecaInsumoService;
import jakarta.validation.Valid;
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
import java.util.List;

@RestController
@RequestMapping("/api/pecas-insumos")
public class PecaInsumoController {

    private final PecaInsumoService pecaInsumoService;

    public PecaInsumoController(PecaInsumoService pecaInsumoService) {
        this.pecaInsumoService = pecaInsumoService;
    }

    @GetMapping
    public List<PecaInsumoResponse> listar(@RequestParam(defaultValue = "true") boolean ativo,
                                           @RequestParam(required = false) TipoItem tipo,
                                           @RequestParam(defaultValue = "false") boolean estoqueBaixo) {
        return pecaInsumoService.listar(ativo, tipo, estoqueBaixo).stream().map(PecaInsumoResponse::from).toList();
    }

    @GetMapping("/{id}")
    public PecaInsumoResponse buscarPorId(@PathVariable Long id) {
        return PecaInsumoResponse.from(pecaInsumoService.buscarPorId(id));
    }

    @PostMapping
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
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        pecaInsumoService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
