package br.com.guskau.mybar.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.guskau.mybar.model.Conta;
import br.com.guskau.mybar.model.Pagamentos;
import br.com.guskau.mybar.model.ResumoFechamento;
import br.com.guskau.mybar.model.Usuario;
import br.com.guskau.mybar.service.PagamentosService;

@RestController
@CrossOrigin("*")
@RequestMapping("/fechamento")
public class PagamentoController {

    @Autowired
    private PagamentosService service;

    @GetMapping("/{idConta}")
    public ResponseEntity<ResumoFechamento> obterResumo(@PathVariable Integer idConta) {
        return ResponseEntity.status(200).body(service.obterResumoFechamento(idConta));
    }

    @PostMapping("/{idConta}/pagamentos")
    public ResponseEntity<Pagamentos> lancarPagamento(
            @PathVariable Integer idConta,
            @RequestBody Pagamentos pagamento) {
        return ResponseEntity.status(201).body(service.lancarPagamento(idConta, pagamento));
    }

    @DeleteMapping("/pagamentos/{idPagamento}")
    public ResponseEntity<?> excluirPagamento(
            @PathVariable Integer idPagamento,
            @RequestBody Usuario admin
    	) {
        service.excluirPagamento(idPagamento, admin.getCodigo(), admin.getSenha());
        return ResponseEntity.status(204).build();
    }

    @PutMapping("/{idConta}/concluir")
    public ResponseEntity<Conta> concluirFechamento(
            @PathVariable Integer idConta,
            @RequestBody Usuario admin
    	){
        return ResponseEntity.status(200).body(service.concluirFechamento(idConta, admin.getCodigo(), admin.getSenha()));
    }
}