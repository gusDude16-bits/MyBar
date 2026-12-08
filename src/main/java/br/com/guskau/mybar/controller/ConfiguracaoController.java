package br.com.guskau.mybar.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.guskau.mybar.model.Configuracao;
import br.com.guskau.mybar.service.ConfiguracaoService;

@RestController
@CrossOrigin("*")
@RequestMapping("/configuracoes")
public class ConfiguracaoController {

    private final ConfiguracaoService configuracaoService;

    public ConfiguracaoController(ConfiguracaoService configuracaoService) {
        this.configuracaoService = configuracaoService;
    }

    @GetMapping
    public ResponseEntity<Configuracao> obterConfiguracao() {
        return ResponseEntity.status(200).body(configuracaoService.obterConfiguracao());
    }

    @PutMapping("/ingressos")
    public ResponseEntity<Configuracao> salvarIngressos(@RequestBody Configuracao dados) {
        return ResponseEntity.status(200).body(
            configuracaoService.salvarValoresIngresso(dados.getValorIngressoMasc(), dados.getValorIngressoFemin())
        );
    }

    @PutMapping("/liberar-atendimentos")
    public ResponseEntity<Configuracao> liberarAtendimentos(@RequestBody Configuracao dados) {
        return ResponseEntity.status(200).body(
            configuracaoService.liberarAtendimentos(dados.getData(), dados.getHora())
        );
    }

    @PutMapping("/fechar-atendimentos")
    public ResponseEntity<Configuracao> fecharAtendimentos(@RequestBody Configuracao dados) {
        return ResponseEntity.status(200).body(
            configuracaoService.fecharAtendimentos(dados.getData(), dados.getHora())
        );
    }
}