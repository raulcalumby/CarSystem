package com.carsystem.controller;

import com.carsystem.dto.PecaInsumoRequest;
import com.carsystem.exception.ConflitoException;
import com.carsystem.exception.GlobalExceptionHandler;
import com.carsystem.exception.RecursoNaoEncontradoException;
import com.carsystem.model.PecaInsumo;
import com.carsystem.model.TipoItem;
import com.carsystem.service.PecaInsumoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PecaInsumoControllerTest {

    private static final String JSON_VALIDO =
            "{\"codigo\":\"FLT-001\",\"nome\":\"Filtro\",\"tipo\":\"PECA\",\"precoUnitario\":35.90,\"estoqueMinimo\":5}";

    @Mock
    private PecaInsumoService pecaInsumoService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PecaInsumoController(pecaInsumoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private PecaInsumo item(Long id) {
        PecaInsumo item = new PecaInsumo();
        item.setId(id);
        item.setCodigo("FLT-001");
        item.setNome("Filtro");
        item.setTipo(TipoItem.PECA);
        item.setPrecoUnitario(new BigDecimal("35.90"));
        item.setQuantidadeEstoque(2);
        item.setEstoqueMinimo(5);
        return item;
    }

    @Test
    void listarRepassaFiltros() throws Exception {
        when(pecaInsumoService.listar(true, TipoItem.PECA, true, PageRequest.of(0, 20, Sort.by("nome", "id"))))
                .thenReturn(new PageImpl<>(List.of(item(1L))));

        mockMvc.perform(get("/api/pecas-insumos").param("tipo", "PECA").param("estoqueBaixo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].codigo").value("FLT-001"))
                .andExpect(jsonPath("$.content[0].estoqueBaixo").value(true));
    }

    @Test
    void listarComTipoInvalidoRetorna400() throws Exception {
        mockMvc.perform(get("/api/pecas-insumos").param("tipo", "OUTRO")).andExpect(status().isBadRequest());
    }

    @Test
    void buscarPorIdRetorna200() throws Exception {
        when(pecaInsumoService.buscarPorId(1L)).thenReturn(item(1L));

        mockMvc.perform(get("/api/pecas-insumos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeEstoque").value(2))
                .andExpect(jsonPath("$.tipo").value("PECA"));
    }

    @Test
    void buscarPorIdInexistenteRetorna404() throws Exception {
        when(pecaInsumoService.buscarPorId(9L)).thenThrow(new RecursoNaoEncontradoException("não encontrado"));

        mockMvc.perform(get("/api/pecas-insumos/9")).andExpect(status().isNotFound());
    }

    @Test
    void cadastrarRetorna201ComLocation() throws Exception {
        when(pecaInsumoService.cadastrar(any(PecaInsumoRequest.class))).thenReturn(item(1L));

        mockMvc.perform(post("/api/pecas-insumos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/pecas-insumos/1"));
    }

    @Test
    void cadastrarComTipoInvalidoRetorna400() throws Exception {
        mockMvc.perform(post("/api/pecas-insumos").contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO.replace("PECA", "OUTRO")))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(pecaInsumoService);
    }

    @Test
    void cadastrarInvalidoRetorna400() throws Exception {
        mockMvc.perform(post("/api/pecas-insumos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"\",\"nome\":\"X\",\"precoUnitario\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.codigo").exists())
                .andExpect(jsonPath("$.erros.tipo").exists())
                .andExpect(jsonPath("$.erros.precoUnitario").exists())
                .andExpect(jsonPath("$.erros.estoqueMinimo").exists());
    }

    @Test
    void cadastrarDuplicadoRetorna409() throws Exception {
        when(pecaInsumoService.cadastrar(any(PecaInsumoRequest.class))).thenThrow(new ConflitoException("duplicado"));

        mockMvc.perform(post("/api/pecas-insumos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void atualizarRetorna200() throws Exception {
        when(pecaInsumoService.atualizar(eq(1L), any(PecaInsumoRequest.class))).thenReturn(item(1L));

        mockMvc.perform(put("/api/pecas-insumos/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk());
    }

    @Test
    void desativarRetorna204() throws Exception {
        mockMvc.perform(delete("/api/pecas-insumos/1")).andExpect(status().isNoContent());

        verify(pecaInsumoService).desativar(1L);
    }

    @Test
    void atualizarInexistenteRetorna404() throws Exception {
        when(pecaInsumoService.atualizar(eq(9L), any(PecaInsumoRequest.class)))
                .thenThrow(new RecursoNaoEncontradoException("não encontrado"));

        mockMvc.perform(put("/api/pecas-insumos/9").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void atualizarDuplicadoRetorna409() throws Exception {
        when(pecaInsumoService.atualizar(eq(1L), any(PecaInsumoRequest.class)))
                .thenThrow(new ConflitoException("duplicado"));

        mockMvc.perform(put("/api/pecas-insumos/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void atualizarInvalidoRetorna400() throws Exception {
        mockMvc.perform(put("/api/pecas-insumos/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"\",\"nome\":\"\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(pecaInsumoService);
    }

    @Test
    void desativarInexistenteRetorna404() throws Exception {
        doThrow(new RecursoNaoEncontradoException("não encontrado")).when(pecaInsumoService).desativar(9L);

        mockMvc.perform(delete("/api/pecas-insumos/9")).andExpect(status().isNotFound());
    }

    @Test
    void idInvalidoRetorna400() throws Exception {
        mockMvc.perform(get("/api/pecas-insumos/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void cadastrarComViolacaoDeIntegridadeNoBancoRetorna409() throws Exception {
        when(pecaInsumoService.cadastrar(any(PecaInsumoRequest.class)))
                .thenThrow(new DataIntegrityViolationException("unique constraint"));

        mockMvc.perform(post("/api/pecas-insumos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Registro duplicado ou inválido"));
    }
}
