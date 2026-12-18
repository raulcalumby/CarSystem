package com.carsystem.service;

import com.carsystem.dto.ServicoRequest;
import com.carsystem.exception.ConflitoException;
import com.carsystem.exception.RecursoNaoEncontradoException;
import com.carsystem.model.Servico;
import com.carsystem.repository.ServicoRepository;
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
class ServicoServiceTest {

    @Mock
    private ServicoRepository servicoRepository;

    @InjectMocks
    private ServicoService servicoService;

    private final ServicoRequest request =
            new ServicoRequest(" Troca de óleo ", "Óleo 5W30", new BigDecimal("150.00"), 30);

    private Servico servico(Long id, String nome, boolean ativo) {
        Servico servico = new Servico();
        servico.setId(id);
        servico.setNome(nome);
        servico.setPreco(new BigDecimal("100.00"));
        servico.setTempoEstimadoMinutos(20);
        servico.setAtivo(ativo);
        return servico;
    }

    @Test
    void listarSemFiltroDeNomeRetornaTodosDaSituacao() {
        when(servicoRepository.findByAtivoOrderByNomeAsc(true))
                .thenReturn(List.of(servico(1L, "Alinhamento", true), servico(2L, "Troca de óleo", true)));

        assertThat(servicoService.listar(true, null)).hasSize(2);
    }

    @Test
    void listarFiltraPorNomeIgnorandoMaiusculas() {
        when(servicoRepository.findByAtivoOrderByNomeAsc(true))
                .thenReturn(List.of(servico(1L, "Alinhamento", true), servico(2L, "Troca de óleo", true)));

        List<Servico> resultado = servicoService.listar(true, "  ÓLEO ");

        assertThat(resultado).extracting(Servico::getNome).containsExactly("Troca de óleo");
    }

    @Test
    void buscarPorIdInexistenteLancaNaoEncontrado() {
        when(servicoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.buscarPorId(9L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void cadastrarSalvaServicoAtivoComNomeSemEspacos() {
        when(servicoRepository.existsByNomeIgnoreCase("Troca de óleo")).thenReturn(false);
        when(servicoRepository.save(any(Servico.class))).thenAnswer(inv -> inv.getArgument(0));

        Servico salvo = servicoService.cadastrar(request);

        assertThat(salvo.getNome()).isEqualTo("Troca de óleo");
        assertThat(salvo.getPreco()).isEqualByComparingTo("150.00");
        assertThat(salvo.getTempoEstimadoMinutos()).isEqualTo(30);
        assertThat(salvo.isAtivo()).isTrue();
    }

    @Test
    void cadastrarComNomeDuplicadoLancaConflito() {
        when(servicoRepository.existsByNomeIgnoreCase("Troca de óleo")).thenReturn(true);

        assertThatThrownBy(() -> servicoService.cadastrar(request)).isInstanceOf(ConflitoException.class);
        verify(servicoRepository, never()).save(any());
    }

    @Test
    void atualizarAlteraDadosSemMexerEmAtivo() {
        Servico existente = servico(1L, "Antigo", false);
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(servicoRepository.existsByNomeIgnoreCaseAndIdNot("Troca de óleo", 1L)).thenReturn(false);
        when(servicoRepository.save(existente)).thenReturn(existente);

        Servico atualizado = servicoService.atualizar(1L, request);

        assertThat(atualizado.getNome()).isEqualTo("Troca de óleo");
        assertThat(atualizado.getDescricao()).isEqualTo("Óleo 5W30");
        assertThat(atualizado.isAtivo()).isFalse();
    }

    @Test
    void atualizarComNomeDeOutroServicoLancaConflito() {
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico(1L, "Antigo", true)));
        when(servicoRepository.existsByNomeIgnoreCaseAndIdNot("Troca de óleo", 1L)).thenReturn(true);

        assertThatThrownBy(() -> servicoService.atualizar(1L, request)).isInstanceOf(ConflitoException.class);
        verify(servicoRepository, never()).save(any());
    }

    @Test
    void atualizarInexistenteLancaNaoEncontrado() {
        when(servicoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.atualizar(9L, request))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void desativarMarcaComoInativo() {
        Servico existente = servico(1L, "Alinhamento", true);
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(existente));

        servicoService.desativar(1L);

        assertThat(existente.isAtivo()).isFalse();
        verify(servicoRepository).save(existente);
    }

    @Test
    void desativarJaInativoNaoSalvaDeNovo() {
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico(1L, "Alinhamento", false)));

        servicoService.desativar(1L);

        verify(servicoRepository, never()).save(any());
    }

    @Test
    void buscarPorIdRetornaServico() {
        Servico existente = servico(1L, "Alinhamento", true);
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(existente));

        assertThat(servicoService.buscarPorId(1L)).isSameAs(existente);
    }

    @Test
    void desativarInexistenteLancaNaoEncontrado() {
        when(servicoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.desativar(9L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
