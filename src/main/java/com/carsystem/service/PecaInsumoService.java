package com.carsystem.service;

import com.carsystem.dto.PecaInsumoRequest;
import com.carsystem.exception.ConflitoException;
import com.carsystem.exception.RecursoNaoEncontradoException;
import com.carsystem.model.PecaInsumo;
import com.carsystem.model.TipoItem;
import com.carsystem.repository.PecaInsumoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PecaInsumoService {

    private final PecaInsumoRepository pecaInsumoRepository;

    public PecaInsumoService(PecaInsumoRepository pecaInsumoRepository) {
        this.pecaInsumoRepository = pecaInsumoRepository;
    }

    @Transactional(readOnly = true)
    public List<PecaInsumo> listar(boolean ativo, TipoItem tipo, boolean estoqueBaixo) {
        return pecaInsumoRepository.findByAtivoOrderByNomeAsc(ativo).stream()
                .filter(item -> tipo == null || item.getTipo() == tipo)
                .filter(item -> !estoqueBaixo || item.isEstoqueBaixo())
                .toList();
    }

    @Transactional(readOnly = true)
    public PecaInsumo buscarPorId(Long id) {
        return pecaInsumoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça/insumo " + id + " não encontrado"));
    }

    @Transactional
    public PecaInsumo cadastrar(PecaInsumoRequest request) {
        String codigo = request.codigo().trim();
        if (pecaInsumoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new ConflitoException("Já existe uma peça/insumo com o código " + codigo + " (pode estar desativado)");
        }
        PecaInsumo item = new PecaInsumo();
        preencher(item, request);
        item.setQuantidadeEstoque(0);
        return pecaInsumoRepository.save(item);
    }

    @Transactional
    public PecaInsumo atualizar(Long id, PecaInsumoRequest request) {
        PecaInsumo item = buscarPorId(id);
        String codigo = request.codigo().trim();
        if (pecaInsumoRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new ConflitoException("Já existe uma peça/insumo com o código " + codigo + " (pode estar desativado)");
        }
        preencher(item, request);
        return pecaInsumoRepository.save(item);
    }

    @Transactional
    public void desativar(Long id) {
        PecaInsumo item = buscarPorId(id);
        if (item.isAtivo()) {
            item.setAtivo(false);
            pecaInsumoRepository.save(item);
        }
    }

    private void preencher(PecaInsumo item, PecaInsumoRequest request) {
        item.setCodigo(request.codigo().trim());
        item.setNome(request.nome().trim());
        item.setTipo(request.tipo());
        item.setPrecoUnitario(request.precoUnitario());
        item.setEstoqueMinimo(request.estoqueMinimo());
    }
}
