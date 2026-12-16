package br.com.amasvisa.arborizacao.manutencao.service;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.amasvisa.arborizacao.auditoria.models.AcaoAuditoria;
import br.com.amasvisa.arborizacao.auditoria.models.TipoEntidadeAuditoria;
import br.com.amasvisa.arborizacao.auditoria.service.AuditoriaService;
import br.com.amasvisa.arborizacao.comum.PaginaResponse;
import br.com.amasvisa.arborizacao.manutencao.models.ManutencaoArvore;
import br.com.amasvisa.arborizacao.manutencao.models.ManutencaoArvoreRequest;
import br.com.amasvisa.arborizacao.manutencao.models.ManutencaoArvoreResponse;
import br.com.amasvisa.arborizacao.manutencao.repository.ManutencaoArvoreRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class ManutencaoArvoreService {

    private final ManutencaoArvoreRepository repository;
    private final AuditoriaService auditoriaService;

    public ManutencaoArvoreService(ManutencaoArvoreRepository repository, AuditoriaService auditoriaService) {
        this.repository = repository;
        this.auditoriaService = auditoriaService;
    }

    public ManutencaoArvoreResponse criar(ManutencaoArvoreRequest request) {
        ManutencaoArvore manutencao = new ManutencaoArvore();
        aplicarRequest(manutencao, request);
        ManutencaoArvoreResponse response = toResponse(repository.save(manutencao));
        auditoriaService.registrar(TipoEntidadeAuditoria.MANUTENCAO, response.id(), AcaoAuditoria.CRIACAO,
                "Manutenção criada: " + response.tipo());
        return response;
    }

    public PaginaResponse<ManutencaoArvoreResponse> listar(Pageable pageable) {
        return PaginaResponse.of(repository.findAll(pageable).map(this::toResponse));
    }

    public ManutencaoArvoreResponse buscarPorId(Long id) {
        return toResponse(obterEntidade(id));
    }

    public ManutencaoArvoreResponse atualizar(Long id, ManutencaoArvoreRequest request) {
        ManutencaoArvore manutencao = obterEntidade(id);
        aplicarRequest(manutencao, request);
        ManutencaoArvoreResponse response = toResponse(repository.save(manutencao));
        auditoriaService.registrar(TipoEntidadeAuditoria.MANUTENCAO, response.id(), AcaoAuditoria.EDICAO,
                "Manutenção atualizada: " + response.tipo());
        return response;
    }

    public void remover(Long id) {
        ManutencaoArvore manutencao = obterEntidade(id);
        repository.delete(manutencao);
        auditoriaService.registrar(TipoEntidadeAuditoria.MANUTENCAO, id, AcaoAuditoria.EXCLUSAO,
                "Manutenção excluída: " + manutencao.getTipo());
    }

    private void aplicarRequest(ManutencaoArvore manutencao, ManutencaoArvoreRequest request) {
        manutencao.setEndereco(request.endereco());
        manutencao.setTipo(request.tipo());
        manutencao.setPrioridade(request.prioridade());
        manutencao.setDataAgendada(request.dataAgendada());
        manutencao.setDataExecucao(request.dataExecucao());
        manutencao.setResponsavelExecucao(request.responsavelExecucao());
        manutencao.setObservacoes(request.observacoes());
        manutencao.setStatus(request.status());
        manutencao.prepararPersistencia();
    }

    private ManutencaoArvore obterEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Manutenção não encontrada: " + id));
    }

    private ManutencaoArvoreResponse toResponse(ManutencaoArvore m) {
        return new ManutencaoArvoreResponse(
                m.getId(),
                m.getEndereco(),
                m.getTipo(),
                m.getPrioridade(),
                m.getDataAgendada(),
                m.getDataExecucao(),
                m.getResponsavelExecucao(),
                m.getObservacoes(),
                m.getStatus(),
                m.getCriadoEm(),
                m.getAtualizadoEm()
        );
    }
}
