package com.carsystem.service;

import com.carsystem.dto.MovimentacaoRequest;
import com.carsystem.exception.RecursoNaoEncontradoException;
import com.carsystem.exception.RegraNegocioException;
import com.carsystem.model.MovimentacaoEstoque;
import com.carsystem.model.PecaInsumo;
import com.carsystem.model.TipoMovimentacao;
import com.carsystem.repository.MovimentacaoEstoqueRepository;
import com.carsystem.repository.PecaInsumoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstoqueService {

    private final PecaInsumoRepository pecaInsumoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;

    public EstoqueService(PecaInsumoRepository pecaInsumoRepository,
                          MovimentacaoEstoqueRepository movimentacaoRepository) {
        this.pecaInsumoRepository = pecaInsumoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional(readOnly = true)
    public Page<MovimentacaoEstoque> listarMovimentacoes(Long pecaInsumoId, Pageable paginacao) {
        buscarItem(pecaInsumoId);
        return movimentacaoRepository.findByPecaInsumoId(pecaInsumoId, paginacao);
    }

    @Transactional
    public MovimentacaoEstoque movimentar(Long pecaInsumoId, MovimentacaoRequest request) {
        PecaInsumo item = buscarItem(pecaInsumoId);
        if (!item.isAtivo()) {
            throw new RegraNegocioException("Peça/insumo " + pecaInsumoId + " está inativo");
        }

        int quantidade = request.quantidade();
        if (request.tipo() == TipoMovimentacao.ENTRADA) {
            if (quantidade > Integer.MAX_VALUE - item.getQuantidadeEstoque()) {
                throw new RegraNegocioException("Quantidade excede o limite de estoque do item");
            }
            item.setQuantidadeEstoque(item.getQuantidadeEstoque() + quantidade);
        } else {
            if (quantidade > item.getQuantidadeEstoque()) {
                throw new RegraNegocioException("Saldo insuficiente: disponível "
                        + item.getQuantidadeEstoque() + ", solicitado " + quantidade);
            }
            item.setQuantidadeEstoque(item.getQuantidadeEstoque() - quantidade);
        }

        pecaInsumoRepository.save(item);
        return movimentacaoRepository.save(
                new MovimentacaoEstoque(pecaInsumoId, request.tipo(), quantidade, request.motivo()));
    }

    private PecaInsumo buscarItem(Long id) {
        return pecaInsumoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça/insumo " + id + " não encontrado"));
    }
}
