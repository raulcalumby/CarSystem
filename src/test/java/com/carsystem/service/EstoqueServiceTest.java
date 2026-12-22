package com.carsystem.service;

import com.carsystem.dto.MovimentacaoRequest;
import com.carsystem.exception.RecursoNaoEncontradoException;
import com.carsystem.exception.RegraNegocioException;
import com.carsystem.model.MovimentacaoEstoque;
import com.carsystem.model.PecaInsumo;
import com.carsystem.model.TipoMovimentacao;
import com.carsystem.repository.MovimentacaoEstoqueRepository;
import com.carsystem.repository.PecaInsumoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstoqueServiceTest {

    @Mock
    private PecaInsumoRepository pecaInsumoRepository;

    @Mock
    private MovimentacaoEstoqueRepository movimentacaoRepository;

    @InjectMocks
    private EstoqueService estoqueService;

    private PecaInsumo item(int saldo, boolean ativo) {
        PecaInsumo item = new PecaInsumo();
        item.setId(1L);
        item.setQuantidadeEstoque(saldo);
        item.setAtivo(ativo);
        return item;
    }

    @Test
    void entradaSomaNoSaldoEGravaHistorico() {
        PecaInsumo item = item(5, true);
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(item));
        when(movimentacaoRepository.save(any(MovimentacaoEstoque.class))).thenAnswer(inv -> inv.getArgument(0));

        MovimentacaoEstoque mov = estoqueService.movimentar(1L,
                new MovimentacaoRequest(TipoMovimentacao.ENTRADA, 10, "Compra"));

        assertThat(item.getQuantidadeEstoque()).isEqualTo(15);
        assertThat(mov.getPecaInsumoId()).isEqualTo(1L);
        assertThat(mov.getTipo()).isEqualTo(TipoMovimentacao.ENTRADA);
        assertThat(mov.getQuantidade()).isEqualTo(10);
        assertThat(mov.getMotivo()).isEqualTo("Compra");
        verify(pecaInsumoRepository).save(item);
    }

    @Test
    void saidaSubtraiDoSaldo() {
        PecaInsumo item = item(5, true);
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(item));
        when(movimentacaoRepository.save(any(MovimentacaoEstoque.class))).thenAnswer(inv -> inv.getArgument(0));

        estoqueService.movimentar(1L, new MovimentacaoRequest(TipoMovimentacao.SAIDA, 5, null));

        assertThat(item.getQuantidadeEstoque()).isZero();
    }

    @Test
    void saidaMaiorQueSaldoLancaRegraNegocio() {
        PecaInsumo item = item(3, true);
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(item));

        assertThatThrownBy(() -> estoqueService.movimentar(1L,
                new MovimentacaoRequest(TipoMovimentacao.SAIDA, 4, null)))
                .isInstanceOf(RegraNegocioException.class);
        assertThat(item.getQuantidadeEstoque()).isEqualTo(3);
        verify(movimentacaoRepository, never()).save(any());
    }

    @Test
    void movimentarItemInativoLancaRegraNegocio() {
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(item(10, false)));

        assertThatThrownBy(() -> estoqueService.movimentar(1L,
                new MovimentacaoRequest(TipoMovimentacao.ENTRADA, 1, null)))
                .isInstanceOf(RegraNegocioException.class);
        verify(movimentacaoRepository, never()).save(any());
    }

    @Test
    void movimentarItemInexistenteLancaNaoEncontrado() {
        when(pecaInsumoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> estoqueService.movimentar(9L,
                new MovimentacaoRequest(TipoMovimentacao.ENTRADA, 1, null)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void listarMovimentacoesDoItem() {
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(item(0, true)));
        MovimentacaoEstoque mov = new MovimentacaoEstoque(1L, TipoMovimentacao.ENTRADA, 2, null);
        when(movimentacaoRepository.findByPecaInsumoId(1L, Pageable.unpaged())).thenReturn(new PageImpl<>(List.of(mov)));

        assertThat(estoqueService.listarMovimentacoes(1L, Pageable.unpaged())).containsExactly(mov);
    }

    @Test
    void listarMovimentacoesDeItemInexistenteLancaNaoEncontrado() {
        when(pecaInsumoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> estoqueService.listarMovimentacoes(9L, Pageable.unpaged()))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void entradaQueEstouraOLimiteLancaRegraNegocio() {
        PecaInsumo item = item(Integer.MAX_VALUE - 1, true);
        when(pecaInsumoRepository.findById(1L)).thenReturn(Optional.of(item));

        assertThatThrownBy(() -> estoqueService.movimentar(1L,
                new MovimentacaoRequest(TipoMovimentacao.ENTRADA, 2, null)))
                .isInstanceOf(RegraNegocioException.class);
        assertThat(item.getQuantidadeEstoque()).isEqualTo(Integer.MAX_VALUE - 1);
        verify(movimentacaoRepository, never()).save(any());
    }
}
