package com.carsystem.service;

import com.carsystem.dto.PecaInsumoRequest;
import com.carsystem.exception.ConflitoException;
import com.carsystem.exception.RecursoNaoEncontradoException;
import com.carsystem.model.PecaInsumo;
import com.carsystem.model.TipoItem;
import com.carsystem.repository.PecaInsumoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PecaInsumoServiceTest {

    @Mock
    private PecaInsumoRepository pecaInsumoRepository;

    @InjectMocks
    private PecaInsumoService pecaInsumoService;

    private final PecaInsumoRequest request =
            new PecaInsumoRequest(" FLT-001 ", " Filtro de óleo ", TipoItem.PECA, new BigDecimal("35.90"), 5);

    private PecaInsumo item(Long id, TipoItem tipo, int saldo, int minimo, boolean ativo) {
        PecaInsumo item = new PecaInsumo();
        item.setId(id);
        item.setCodigo("COD-" + id);
        item.setNome("Item " + id);
        item.setTipo(tipo);
        item.setPrecoUnitario(BigDecimal.TEN);
        item.setQuantidadeEstoque(saldo);
        item.setEstoqueMinimo(minimo);
        item.setAtivo(ativo);
        return item;
    }

    @Test
    void listarFiltraPorTipo() {
        when(pecaInsumoRepository.findByAtivoOrderByNomeAsc(true))
                .thenReturn(List.of(item(1L, TipoItem.PECA, 10, 1, true), item(2L, TipoItem.INSUMO, 10, 1, true)));

        assertThat(pecaInsumoService.listar(true, TipoItem.INSUMO, false))
                .extracting(PecaInsumo::getId).containsExactly(2L);
    }

    @Test
    void listarFiltraEstoqueBaixo() {
        when(pecaInsumoRepository.findByAtivoOrderByNomeAsc(true))
                .thenReturn(List.of(item(1L, TipoItem.PECA, 2, 5, true), item(2L, TipoItem.PECA, 10, 5, true)));

        assertThat(pecaInsumoService.listar(true, null, true))
                .extracting(PecaInsumo::getId).containsExactly(1L);
    }

    @Test
    void listarSemFiltrosRetornaTodos() {
        when(pecaInsumoRepository.findByAtivoOrderByNomeAsc(false))
                .thenReturn(List.of(item(1L, TipoItem.PECA, 0, 0, false)));

        assertThat(pecaInsumoService.listar(false, null, false)).hasSize(1);
    }

    @Test
    void buscarPorIdInexistenteLancaNaoEncontrado() {
        when(pecaInsumoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pecaInsumoService.buscarPorId(9L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void cadastrarCriaItemAtivoComSaldoZero() {
        when(pecaInsumoRepository.existsByCodigoIgnoreCase("FLT-001")).thenReturn(false);
        when(pecaInsumoRepository.save(any(PecaInsumo.class))).thenAnswer(inv -> inv.getArgument(0));

        PecaInsumo salvo = pecaInsumoService.cadastrar(request);

        assertThat(salvo.getCodigo()).isEqualTo("FLT-001");
        assertThat(salvo.getNome()).isEqualTo("Filtro de óleo");
        assertThat(salvo.getTipo()).isEqualTo(TipoItem.PECA);
        assertThat(salvo.getQuantidadeEstoque()).isZero();
        assertThat(salvo.getEstoqueMinimo()).isEqualTo(5);
        assertThat(salvo.isAtivo()).isTrue();
    }

    @Test
    void cadastrarComCodigoDuplicadoLancaConflito() {
        when(pecaInsumoRepository.existsByCodigoIgnoreCase("FLT-001")).thenReturn(true);

        assertThatThrownBy(() -> pecaInsumoService.cadastrar(request)).isInstanceOf(ConflitoException.class);
        verify(pecaInsumoRepository, never()).save(any());
    }

    @Test
    void atualizarNaoAlteraSaldoNemAtivo() {
        PecaInsumo existente = item(1L, TipoItem.INSUMO, 7, 1, true);
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(pecaInsumoRepository.existsByCodigoIgnoreCaseAndIdNot("FLT-001", 1L)).thenReturn(false);
        when(pecaInsumoRepository.save(existente)).thenReturn(existente);

        PecaInsumo atualizado = pecaInsumoService.atualizar(1L, request);

        assertThat(atualizado.getNome()).isEqualTo("Filtro de óleo");
        assertThat(atualizado.getTipo()).isEqualTo(TipoItem.PECA);
        assertThat(atualizado.getQuantidadeEstoque()).isEqualTo(7);
        assertThat(atualizado.isAtivo()).isTrue();
    }

    @Test
    void atualizarComCodigoDeOutroItemLancaConflito() {
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(item(1L, TipoItem.PECA, 0, 0, true)));
        when(pecaInsumoRepository.existsByCodigoIgnoreCaseAndIdNot("FLT-001", 1L)).thenReturn(true);

        assertThatThrownBy(() -> pecaInsumoService.atualizar(1L, request)).isInstanceOf(ConflitoException.class);
    }

    @Test
    void desativarMarcaComoInativo() {
        PecaInsumo existente = item(1L, TipoItem.PECA, 0, 0, true);
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(existente));

        pecaInsumoService.desativar(1L);

        assertThat(existente.isAtivo()).isFalse();
        verify(pecaInsumoRepository).save(existente);
    }

    @Test
    void desativarJaInativoNaoSalvaDeNovo() {
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(item(1L, TipoItem.PECA, 0, 0, false)));

        pecaInsumoService.desativar(1L);

        verify(pecaInsumoRepository, never()).save(any());
    }

    @Test
    void desativarInexistenteLancaNaoEncontrado() {
        when(pecaInsumoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pecaInsumoService.desativar(9L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void buscarPorIdRetornaItem() {
        PecaInsumo existente = item(1L, TipoItem.PECA, 0, 0, true);
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(existente));

        assertThat(pecaInsumoService.buscarPorId(1L)).isSameAs(existente);
    }

    @Test
    void atualizarInexistenteLancaNaoEncontrado() {
        when(pecaInsumoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pecaInsumoService.atualizar(9L, request))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
