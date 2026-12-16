package br.com.amasvisa.arborizacao.placar.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import br.com.amasvisa.arborizacao.area.repository.AreaArborizadaRepository;
import br.com.amasvisa.arborizacao.arvore.models.Arvore;
import br.com.amasvisa.arborizacao.arvore.models.OrigemArvore;
import br.com.amasvisa.arborizacao.arvore.models.PorteArvore;
import br.com.amasvisa.arborizacao.arvore.models.StatusArvore;
import br.com.amasvisa.arborizacao.arvore.repository.ArvoreRepository;
import br.com.amasvisa.arborizacao.arvore.repository.EspecieArvoreRepository;
import br.com.amasvisa.arborizacao.doacao.models.DoacaoArvore;
import br.com.amasvisa.arborizacao.doacao.repository.DoacaoArvoreRepository;
import br.com.amasvisa.arborizacao.placar.models.ArvoreRecenteResponse;
import br.com.amasvisa.arborizacao.placar.models.DoacaoRecenteResponse;
import br.com.amasvisa.arborizacao.placar.models.PlacarArborizacaoResponse;

@Service
public class PlacarService {

    private final ArvoreRepository arvoreRepository;
    private final DoacaoArvoreRepository doacaoRepository;
    private final AreaArborizadaRepository areaRepository;
    private final EspecieArvoreRepository especieRepository;

    public PlacarService(ArvoreRepository arvoreRepository, DoacaoArvoreRepository doacaoRepository,
            AreaArborizadaRepository areaRepository, EspecieArvoreRepository especieRepository) {
        this.arvoreRepository = arvoreRepository;
        this.doacaoRepository = doacaoRepository;
        this.areaRepository = areaRepository;
        this.especieRepository = especieRepository;
    }

    public PlacarArborizacaoResponse obter() {
        Map<String, Long> porPorte = agrupar(PorteArvore.class, arvoreRepository.contarPorPorte());
        Map<String, Long> porOrigem = agrupar(OrigemArvore.class, arvoreRepository.contarPorOrigem());
        Map<String, Long> porStatus = agrupar(StatusArvore.class, arvoreRepository.contarPorStatus());

        List<DoacaoRecenteResponse> recentes = doacaoRepository.findTop12ByDataDoacaoIsNotNullOrderByDataDoacaoDesc()
                .stream()
                .map(this::toDoacaoRecente)
                .toList();

        List<ArvoreRecenteResponse> arvoresRecentes = arvoreRepository.findTop12ByOrderByCriadoEmDesc()
                .stream()
                .map(this::toArvoreRecente)
                .toList();

        return new PlacarArborizacaoResponse(
                arvoreRepository.count(),
                porOrigem.getOrDefault(OrigemArvore.DOACAO.name(), 0L),
                doacaoRepository.count(),
                doacaoRepository.sumQuantidade(),
                areaRepository.count(),
                especieRepository.count(),
                porPorte,
                porOrigem,
                porStatus,
                recentes,
                arvoresRecentes,
                LocalDateTime.now());
    }

    @SuppressWarnings("unchecked")
    private <E extends Enum<E>> Map<String, Long> agrupar(Class<E> tipo, List<Object[]> linhas) {
        Map<String, Long> resultado = new LinkedHashMap<>();
        for (E valor : tipo.getEnumConstants()) {
            resultado.put(valor.name(), 0L);
        }
        for (Object[] linha : linhas) {
            if (linha[0] != null) {
                resultado.put(((E) linha[0]).name(), ((Number) linha[1]).longValue());
            }
        }
        return resultado;
    }

    private DoacaoRecenteResponse toDoacaoRecente(DoacaoArvore doacao) {
        return new DoacaoRecenteResponse(
                doacao.getId(),
                null,
                null,
                doacao.getQuantidade(),
                doacao.getDataDoacao(),
                doacao.getArvore() != null && doacao.getArvore().getEspecie() != null
                        ? doacao.getArvore().getEspecie().getNomePopular()
                        : null);
    }

    private ArvoreRecenteResponse toArvoreRecente(Arvore arvore) {
        return new ArvoreRecenteResponse(
                arvore.getId(),
                arvore.getNome(),
                arvore.getEspecie() != null ? arvore.getEspecie().getNomePopular() : null,
                arvore.getPorte() != null ? arvore.getPorte().name() : null,
                arvore.getOrigem() != null ? arvore.getOrigem().name() : null,
                arvore.getDataPlantio(),
                arvore.getCriadoEm());
    }
}