package com.carsystem.controller;

import com.carsystem.dto.ServicoRequest;
import com.carsystem.dto.ServicoResponse;
import com.carsystem.model.Servico;
import com.carsystem.service.ServicoService;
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
@RequestMapping("/api/servicos")
public class ServicoController {

    private final ServicoService servicoService;

    public ServicoController(ServicoService servicoService) {
        this.servicoService = servicoService;
    }

    @GetMapping
    public PagedModel<ServicoResponse> listar(@RequestParam(defaultValue = "true") boolean ativo,
                                              @RequestParam(defaultValue = "") String nome,
                                              @RequestParam(defaultValue = "0") @Min(0) @Max(1_000_000) int page,
                                              @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        PageRequest paginacao = PageRequest.of(page, size, Sort.by("nome"));
        return new PagedModel<>(servicoService.listar(ativo, nome, paginacao).map(ServicoResponse::from));
    }

    @GetMapping("/{id}")
    public ServicoResponse buscarPorId(@PathVariable Long id) {
        return ServicoResponse.from(servicoService.buscarPorId(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201", description = "Serviço cadastrado")
    public ResponseEntity<ServicoResponse> cadastrar(@Valid @RequestBody ServicoRequest request) {
        Servico servico = servicoService.cadastrar(request);
        return ResponseEntity.created(URI.create("/api/servicos/" + servico.getId()))
                .body(ServicoResponse.from(servico));
    }

    @PutMapping("/{id}")
    public ServicoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ServicoRequest request) {
        return ServicoResponse.from(servicoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204", description = "Serviço desativado")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        servicoService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
