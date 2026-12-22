package com.carsystem.service;

import com.carsystem.dto.ServicoRequest;
import com.carsystem.exception.ConflitoException;
import com.carsystem.exception.RecursoNaoEncontradoException;
import com.carsystem.model.Servico;
import com.carsystem.repository.ServicoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicoService {

    private final ServicoRepository servicoRepository;

    public ServicoService(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    @Transactional(readOnly = true)
    public Page<Servico> listar(boolean ativo, String nome, Pageable paginacao) {
        return servicoRepository.findByAtivoAndNomeContainingIgnoreCase(ativo, nome.trim(), paginacao);
    }

    @Transactional(readOnly = true)
    public Servico buscarPorId(Long id) {
        return servicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Serviço " + id + " não encontrado"));
    }

    @Transactional
    public Servico cadastrar(ServicoRequest request) {
        String nome = request.nome().trim();
        if (servicoRepository.existsByNomeIgnoreCase(nome)) {
            throw new ConflitoException("Já existe um serviço com o nome " + nome + " (pode estar desativado)");
        }
        Servico servico = new Servico();
        preencher(servico, request);
        return servicoRepository.save(servico);
    }

    @Transactional
    public Servico atualizar(Long id, ServicoRequest request) {
        Servico servico = buscarPorId(id);
        String nome = request.nome().trim();
        if (servicoRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ConflitoException("Já existe um serviço com o nome " + nome + " (pode estar desativado)");
        }
        preencher(servico, request);
        return servicoRepository.save(servico);
    }

    @Transactional
    public void desativar(Long id) {
        Servico servico = buscarPorId(id);
        if (servico.isAtivo()) {
            servico.setAtivo(false);
            servicoRepository.save(servico);
        }
    }

    private void preencher(Servico servico, ServicoRequest request) {
        servico.setNome(request.nome().trim());
        servico.setDescricao(request.descricao());
        servico.setPreco(request.preco());
        servico.setTempoEstimadoMinutos(request.tempoEstimadoMinutos());
    }
}
