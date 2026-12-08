package br.com.guskau.mybar.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.guskau.mybar.dao.IConfiguracao;
import br.com.guskau.mybar.exception.DadosInvalidosException;
import br.com.guskau.mybar.model.Configuracao;
import br.com.guskau.mybar.model.enums.ModoOperacao;

@Service
public class ConfiguracaoService {

    private IConfiguracao configuracaoDao;

    public ConfiguracaoService(IConfiguracao configuracaoDao) {
        this.configuracaoDao = configuracaoDao;
    }

    public Configuracao obterConfiguracao() {
        return configuracaoDao.findById(1).orElseGet(() -> {
            Configuracao padrao = new Configuracao();
            padrao.setId(1);
            padrao.setValorIngressoMasc(BigDecimal.ZERO);
            padrao.setValorIngressoFemin(BigDecimal.ZERO);
            padrao.setModoOperacao(ModoOperacao.GESTAO);
            padrao.setData(LocalDate.now());
            padrao.setHora(LocalTime.now().withSecond(0).withNano(0));
            return configuracaoDao.save(padrao);
        });
    }

    @Transactional
    public Configuracao salvarValoresIngresso(BigDecimal valorMasc, BigDecimal valorFemin) {
        if (valorMasc == null || valorMasc.compareTo(BigDecimal.ZERO) < 0) {
            throw new DadosInvalidosException("O valor do ingresso masculino deve ser maior ou igual a zero.");
        }
        if (valorFemin == null || valorFemin.compareTo(BigDecimal.ZERO) < 0) {
            throw new DadosInvalidosException("O valor do ingresso feminino deve ser maior ou igual a zero.");
        }

        Configuracao config = obterConfiguracao();
        config.setValorIngressoMasc(valorMasc);
        config.setValorIngressoFemin(valorFemin);
        return configuracaoDao.save(config);
    }

    @Transactional
    public Configuracao liberarAtendimentos(LocalDate data, LocalTime hora) {
        if (data == null || hora == null) {
            throw new DadosInvalidosException("Data e hora são obrigatórias para liberar atendimentos.");
        }

        Configuracao config = obterConfiguracao();
        if (config.getModoOperacao() == ModoOperacao.ATENDIMENTO) {
            throw new DadosInvalidosException("O sistema já está no modo Atendimento.");
        }

        config.setData(data);
        config.setHora(hora);
        config.setModoOperacao(ModoOperacao.ATENDIMENTO);
        return configuracaoDao.save(config);
    }

    @Transactional
    public Configuracao fecharAtendimentos(LocalDate data, LocalTime hora) {
        if (data == null || hora == null) {
            throw new DadosInvalidosException("Data e hora são obrigatórias para fechar atendimentos.");
        }

        Configuracao config = obterConfiguracao();
        if (config.getModoOperacao() == ModoOperacao.GESTAO) {
            throw new DadosInvalidosException("O sistema já está no modo Gestão.");
        }

        config.setData(data);
        config.setHora(hora);
        config.setModoOperacao(ModoOperacao.GESTAO);
        return configuracaoDao.save(config);
    }

    // Métodos pra usar nos outros services
    public void exigirModoAtendimento() {
        if (obterConfiguracao().getModoOperacao() != ModoOperacao.ATENDIMENTO) {
            throw new DadosInvalidosException("Operação permitida apenas quando o MyBar está no modo Atendimento.");
        }
    }

    public void exigirModoGestao() {
        if (obterConfiguracao().getModoOperacao() != ModoOperacao.GESTAO) {
            throw new DadosInvalidosException("Operação permitida apenas quando o MyBar está no modo Gestão.");
        }
    }
}