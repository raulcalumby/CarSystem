package com.carsystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.jdbc.JdbcTestUtils.countRowsInTableWhere;
import static org.springframework.test.jdbc.JdbcTestUtils.deleteFromTables;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ApiIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        deleteFromTables(jdbcTemplate, "movimentacao_estoque", "peca_insumo", "servico");
    }

    @Test
    void servicoEGravadoAtualizadoListadoEDesativadoSemSairDoBanco() throws Exception {
        String url = cadastrar("/api/servicos",
                "{\"nome\":\"Troca de óleo\",\"preco\":150.00,\"tempoEstimadoMinutos\":45}");
        cadastrar("/api/servicos", "{\"nome\":\"Alinhamento\",\"preco\":100.00,\"tempoEstimadoMinutos\":30}");

        mockMvc.perform(put(url).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Troca de óleo e filtro\",\"preco\":180.00,\"tempoEstimadoMinutos\":60}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/servicos").param("nome", "  ÓLEO  "))
                .andExpect(jsonPath("$.content[*].nome").value("Troca de óleo e filtro"));
        mockMvc.perform(get("/api/servicos").param("size", "1"))
                .andExpect(jsonPath("$.content[*].nome").value("Alinhamento"))
                .andExpect(jsonPath("$.page.totalElements").value(2));

        mockMvc.perform(delete(url)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/servicos")).andExpect(jsonPath("$.content[*].nome").value("Alinhamento"));
        assertThat(countRowsInTableWhere(jdbcTemplate, "servico",
                "nome = 'Troca de óleo e filtro' and preco = 180 and ativo = false and atualizado_em > criado_em"))
                .isEqualTo(1);
    }

    @Test
    void pecaInsumoEGravadoMovimentadoListadoEDesativadoSemSairDoBanco() throws Exception {
        String url = cadastrar("/api/pecas-insumos",
                "{\"codigo\":\"FLT-001\",\"nome\":\"Filtro\",\"tipo\":\"PECA\",\"precoUnitario\":35.90,\"estoqueMinimo\":5}");
        cadastrar("/api/pecas-insumos",
                "{\"codigo\":\"OLE-001\",\"nome\":\"Óleo\",\"tipo\":\"INSUMO\",\"precoUnitario\":39.90,\"estoqueMinimo\":0}");

        mockMvc.perform(get("/api/pecas-insumos")).andExpect(jsonPath("$.page.totalElements").value(2));
        mockMvc.perform(get("/api/pecas-insumos").param("tipo", "INSUMO"))
                .andExpect(jsonPath("$.content[*].codigo").value("OLE-001"));
        mockMvc.perform(get("/api/pecas-insumos").param("estoqueBaixo", "true"))
                .andExpect(jsonPath("$.content[*].codigo").value("FLT-001"));

        movimentar(url, "{\"tipo\":\"ENTRADA\",\"quantidade\":10}");
        movimentar(url, "{\"tipo\":\"SAIDA\",\"quantidade\":3}");
        mockMvc.perform(get(url + "/movimentacoes").param("size", "1"))
                .andExpect(jsonPath("$.content[*].tipo").value("SAIDA"))
                .andExpect(jsonPath("$.page.totalElements").value(2));

        mockMvc.perform(delete(url)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/pecas-insumos")).andExpect(jsonPath("$.content[*].codigo").value("OLE-001"));
        assertThat(countRowsInTableWhere(jdbcTemplate, "peca_insumo",
                "codigo = 'FLT-001' and quantidade_estoque = 7 and ativo = false and versao = 3")).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/servicos?page=-1", "/api/servicos?size=101",
            "/api/pecas-insumos?page=1000001", "/api/pecas-insumos?size=0",
            "/api/pecas-insumos/1/movimentacoes?page=-1", "/api/pecas-insumos/1/movimentacoes?size=101"})
    void paginacaoForaDosLimitesRetorna400(String url) throws Exception {
        mockMvc.perform(get(url)).andExpect(status().isBadRequest());
    }

    @Test
    void swaggerPublicaOsEndpointsComOsStatusReais() throws Exception {
        mockMvc.perform(get("/swagger-ui.html")).andExpect(redirectedUrl("/swagger-ui/index.html"));
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.paths['/api/servicos'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/servicos/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/pecas-insumos'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/pecas-insumos/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/pecas-insumos/{id}/movimentacoes'].post.responses['201']").exists());
    }

    private String cadastrar(String url, String json) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private void movimentar(String url, String json) throws Exception {
        mockMvc.perform(post(url + "/movimentacoes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }
}
