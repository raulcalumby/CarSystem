package com.carsystem.controller;

import com.carsystem.dto.MovimentacaoRequest;
import com.carsystem.exception.GlobalExceptionHandler;
import com.carsystem.exception.RecursoNaoEncontradoException;
import com.carsystem.exception.RegraNegocioException;
import com.carsystem.model.MovimentacaoEstoque;
import com.carsystem.model.TipoMovimentacao;
import com.carsystem.service.EstoqueService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class EstoqueControllerTest {

    @Mock
    private EstoqueService estoqueService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EstoqueController(estoqueService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listarRetornaHistorico() throws Exception {
        when(estoqueService.listarMovimentacoes(1L, PageRequest.of(0, 20, Sort.by("criadoEm", "id").descending())))
                .thenReturn(new PageImpl<>(List.of(new MovimentacaoEstoque(1L, TipoMovimentacao.ENTRADA, 10, "Compra"))));

        mockMvc.perform(get("/api/pecas-insumos/1/movimentacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tipo").value("ENTRADA"))
                .andExpect(jsonPath("$.content[0].quantidade").value(10));
    }

    @Test
    void listarDeItemInexistenteRetorna404() throws Exception {
        when(estoqueService.listarMovimentacoes(eq(9L), any(Pageable.class)))
                .thenThrow(new RecursoNaoEncontradoException("não encontrado"));

        mockMvc.perform(get("/api/pecas-insumos/9/movimentacoes")).andExpect(status().isNotFound());
    }

    @Test
    void movimentarRetorna201() throws Exception {
        when(estoqueService.movimentar(eq(1L), any(MovimentacaoRequest.class)))
                .thenReturn(new MovimentacaoEstoque(1L, TipoMovimentacao.SAIDA, 3, "OS 1"));

        mockMvc.perform(post("/api/pecas-insumos/1/movimentacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"SAIDA\",\"quantidade\":3,\"motivo\":\"OS 1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("SAIDA"))
                .andExpect(jsonPath("$.pecaInsumoId").value(1));
    }

    @Test
    void movimentarComSaldoInsuficienteRetorna422() throws Exception {
        when(estoqueService.movimentar(eq(1L), any(MovimentacaoRequest.class)))
                .thenThrow(new RegraNegocioException("Saldo insuficiente"));

        mockMvc.perform(post("/api/pecas-insumos/1/movimentacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"SAIDA\",\"quantidade\":99}"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void movimentarComQuantidadeInvalidaRetorna400() throws Exception {
        mockMvc.perform(post("/api/pecas-insumos/1/movimentacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"ENTRADA\",\"quantidade\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.quantidade").exists());

        verifyNoInteractions(estoqueService);
    }

    @Test
    void movimentarComQuantidadeAcimaDoLimiteRetorna400() throws Exception {
        mockMvc.perform(post("/api/pecas-insumos/1/movimentacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"ENTRADA\",\"quantidade\":2147483647}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.quantidade").exists());

        verifyNoInteractions(estoqueService);
    }

    @Test
    void movimentarComAlteracaoSimultaneaRetorna409() throws Exception {
        when(estoqueService.movimentar(eq(1L), any(MovimentacaoRequest.class)))
                .thenThrow(new OptimisticLockingFailureException("versao desatualizada"));

        mockMvc.perform(post("/api/pecas-insumos/1/movimentacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"SAIDA\",\"quantidade\":3}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("O registro foi alterado por outra operação. Tente novamente"));
    }
}
