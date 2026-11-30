package colaboradores.requisitos.service;

import colaboradores.requisitos.dto.ColaboradorPagamentoDto;
import colaboradores.requisitos.dto.FolhaResumoDto;
import colaboradores.requisitos.entity.*;
import colaboradores.requisitos.exception.ConflictException;
import colaboradores.requisitos.exception.ResourceNotFoundException;
import colaboradores.requisitos.exception.ValorInvalidoException;
import colaboradores.requisitos.repository.ColaboradorRepository;
import colaboradores.requisitos.repository.ComissaoRepository;
import colaboradores.requisitos.repository.ProducaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static colaboradores.requisitos.entity.TipoColaborador.*;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    @Autowired
    ComissaoRepository comissaoRepository;

    @Autowired
    ProducaoRepository producaoRepository;

    @Autowired
    ColaboradorService colaboradorService;

    @Autowired
    ColaboradorRepository colaboradorRepository;

    public Comissao postComissao(Comissao comissao){

        TipoColaborador tipo = tipoColaborador(comissao.getIdMatricula());

        if (tipo != COMISSIONADO) {

            throw new ConflictException("Colaborador não pertence a esta categoria");
        }

        if (comissao.getValorVendas() == null || comissao.getValorVendas().compareTo(BigDecimal.ZERO) <0){
            throw new ValorInvalidoException("Valor da Venda não pode ser menor que zero");
        }

        if (comissao.getPorcentagem() <0){
            throw new ValorInvalidoException("Porcentagem não pode ser menor que zero");
        }

        BigDecimal comissaoCalculada = comissao.getValorVendas()
                .multiply(BigDecimal.valueOf(comissao.getPorcentagem()))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        comissao.setComissao(comissaoCalculada);

        return comissaoRepository.save(comissao);
    }

    public Producao postProducao(Producao producao){

        TipoColaborador tipo = tipoColaborador(producao.getIdMatricula());

        if (tipo != PRODUCAO) {

                throw new ConflictException("Colaborador não pertence a esta categoria");
        }

        if (producao.getValorUnidade() == null || producao.getValorUnidade().compareTo(BigDecimal.ZERO) <0){
            throw new ValorInvalidoException("Valor por Unidade não pode ser menor que zero");
        }

        if (producao.getQuantidadeProduzida() < 0){
            throw new ValorInvalidoException("Valor por Unidade não pode ser menor que zero");
        }

        BigDecimal totalCalculado = producao.getValorUnidade()
                .multiply(BigDecimal.valueOf(producao.getQuantidadeProduzida()))
                .setScale(2, RoundingMode.HALF_UP);

        producao.setTotal(totalCalculado);

        return producaoRepository.save(producao);
    }

    public TipoColaborador tipoColaborador(String matricula){

        colaboradorService.matriculaNoExist(matricula);

        return colaboradorRepository.findTipoColaboradorByMatricula(matricula);
    }

    public List<ColaboradorPagamentoDto> folha (){

        return colaboradorRepository.findAll()
                .stream()
                .map(this::montarFolhaPagamento) // Reutiliza a mesma função para todos
                .collect(Collectors.toList());
    }

    public FolhaResumoDto folhaResumo() {
        FolhaResumoDto resumo = new FolhaResumoDto();

        resumo.setColaboradores(colaboradorRepository.count());
        resumo.setColaboradoresPadrao(colaboradorRepository.countByTipo(PADRAO));
        resumo.setColaboradoresComissionados(colaboradorRepository.countByTipo(COMISSIONADO));
        resumo.setColaboradoresProducao(colaboradorRepository.countByTipo(PRODUCAO));

        BigDecimal somaSalariosPadrao = valorOuZero(colaboradorRepository.sumSalarioByTipo(PADRAO));

        BigDecimal somaSalariosComissao = valorOuZero(colaboradorRepository.sumSalarioByTipo(COMISSIONADO))
                .add(valorOuZero(comissaoRepository.sumTotalComissoes()));

        BigDecimal somaSalariosProducao = valorOuZero(colaboradorRepository.sumSalarioByTipo(PRODUCAO))
                .add(valorOuZero(producaoRepository.sumTotalProducao()));

        resumo.setTotalPagamentoPadrao(somaSalariosPadrao);
        resumo.setTotalPagamentoComissao(somaSalariosComissao);
        resumo.setTotalPagamentoProducao(somaSalariosProducao);

        BigDecimal totalGeralColaboradores = somaSalariosPadrao
                .add(somaSalariosComissao)
                .add(somaSalariosProducao);

        resumo.setPagamentoTotal(totalGeralColaboradores);

        return resumo;
    }

    private BigDecimal valorOuZero(BigDecimal valor) {
        return Objects.requireNonNullElse(valor, BigDecimal.ZERO);
    }

    public ColaboradorPagamentoDto getFolhaByMatricula(String matricula){

        Colaborador colaborador = colaboradorRepository.findByMatricula(matricula)
                .orElseThrow(() -> new ResourceNotFoundException("Colaborador não encontrado com a matrícula: " + matricula));

        return montarFolhaPagamento(colaborador);
    }

    private ColaboradorPagamentoDto montarFolhaPagamento(Colaborador colaborador) {

        BigDecimal salario = Objects.requireNonNullElse(colaborador.getSalario(), BigDecimal.ZERO);

        BigDecimal adicional = calcularAdicional(colaborador);

        BigDecimal total = salario.add(adicional);

        return ColaboradorPagamentoDto.builder()
                .matricula(colaborador.getMatricula())
                .nome(colaborador.getNome())
                .tipoColaborador(colaborador.getTipo())
                .salario(salario)
                .adicional(adicional)
                .total(total)
                .build();
    }

    private BigDecimal calcularAdicional(Colaborador colaborador) {
        if (colaborador.getTipo() == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal adicional = switch (colaborador.getTipo()) {
            case COMISSIONADO -> comissaoRepository.sumComissaoByMatricula(colaborador.getMatricula());
            case PRODUCAO -> producaoRepository.sumValorByColaboradorId(colaborador.getMatricula());
            case PADRAO -> BigDecimal.ZERO;
        };

        return Objects.requireNonNullElse(adicional, BigDecimal.ZERO);
    }
}
