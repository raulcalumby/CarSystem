package com.carsystem.controller;

import com.carsystem.dto.ServicoRequest;
import com.carsystem.exception.ConflitoException;
import com.carsystem.exception.GlobalExceptionHandler;
import com.carsystem.exception.RecursoNaoEncontradoException;
import com.carsystem.model.Servico;
import com.carsystem.service.ServicoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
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
class ServicoControllerTest {

    private static final String JSON_VALIDO =
            "{\"nome\":\"Troca de óleo\",\"descricao\":\"5W30\",\"preco\":150.00,\"tempoEstimadoMinutos\":30}";

    @Mock
    private ServicoService servicoService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ServicoController(servicoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Servico servico(Long id) {
        Servico servico = new Servico();
        servico.setId(id);
        servico.setNome("Troca de óleo");
        servico.setPreco(new BigDecimal("150.00"));
        servico.setTempoEstimadoMinutos(30);
        return servico;
    }

    @Test
    void listarRepassaFiltrosEPaginacao() throws Exception {
        when(servicoService.listar(false, "óleo", PageRequest.of(1, 5, Sort.by("nome"))))
                .thenReturn(new PageImpl<>(List.of(servico(1L))));

        mockMvc.perform(get("/api/servicos").param("ativo", "false").param("nome", "óleo")
                        .param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].nome").value("Troca de óleo"));
    }

    @Test
    void listarUsaAtivoTrueEPrimeiraPaginaPorPadrao() throws Exception {
        PageRequest primeiraPagina = PageRequest.of(0, 20, Sort.by("nome"));
        when(servicoService.listar(true, "", primeiraPagina)).thenReturn(Page.empty());

        mockMvc.perform(get("/api/servicos")).andExpect(status().isOk());

        verify(servicoService).listar(true, "", primeiraPagina);
    }

    @Test
    void buscarPorIdRetorna200() throws Exception {
        when(servicoService.buscarPorId(1L)).thenReturn(servico(1L));

        mockMvc.perform(get("/api/servicos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preco").value(150.00))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void buscarPorIdInexistenteRetorna404() throws Exception {
        when(servicoService.buscarPorId(9L)).thenThrow(new RecursoNaoEncontradoException("não encontrado"));

        mockMvc.perform(get("/api/servicos/9")).andExpect(status().isNotFound());
    }

    @Test
    void cadastrarRetorna201ComLocation() throws Exception {
        when(servicoService.cadastrar(any(ServicoRequest.class))).thenReturn(servico(1L));

        mockMvc.perform(post("/api/servicos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/servicos/1"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void cadastrarInvalidoRetorna400() throws Exception {
        mockMvc.perform(post("/api/servicos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"preco\":0,\"tempoEstimadoMinutos\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").exists())
                .andExpect(jsonPath("$.erros.preco").exists())
                .andExpect(jsonPath("$.erros.tempoEstimadoMinutos").exists());

        verifyNoInteractions(servicoService);
    }

    @Test
    void cadastrarDuplicadoRetorna409() throws Exception {
        when(servicoService.cadastrar(any(ServicoRequest.class))).thenThrow(new ConflitoException("duplicado"));

        mockMvc.perform(post("/api/servicos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void atualizarRetorna200() throws Exception {
        when(servicoService.atualizar(eq(1L), any(ServicoRequest.class))).thenReturn(servico(1L));

        mockMvc.perform(put("/api/servicos/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void desativarRetorna204() throws Exception {
        mockMvc.perform(delete("/api/servicos/1")).andExpect(status().isNoContent());

        verify(servicoService).desativar(1L);
    }

    @Test
    void desativarInexistenteRetorna404() throws Exception {
        doThrow(new RecursoNaoEncontradoException("não encontrado")).when(servicoService).desativar(9L);

        mockMvc.perform(delete("/api/servicos/9")).andExpect(status().isNotFound());
    }

    @Test
    void idInvalidoRetorna400() throws Exception {
        mockMvc.perform(get("/api/servicos/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void atualizarInexistenteRetorna404() throws Exception {
        when(servicoService.atualizar(eq(9L), any(ServicoRequest.class)))
                .thenThrow(new RecursoNaoEncontradoException("não encontrado"));

        mockMvc.perform(put("/api/servicos/9").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void atualizarDuplicadoRetorna409() throws Exception {
        when(servicoService.atualizar(eq(1L), any(ServicoRequest.class)))
                .thenThrow(new ConflitoException("duplicado"));

        mockMvc.perform(put("/api/servicos/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void atualizarInvalidoRetorna400() throws Exception {
        mockMvc.perform(put("/api/servicos/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"preco\":-5}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(servicoService);
    }
}
