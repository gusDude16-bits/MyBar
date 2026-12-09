package br.com.guskau.mybar.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.guskau.mybar.model.ItemConta;
import br.com.guskau.mybar.service.ItemContaService;

@RestController
@CrossOrigin("*")
@RequestMapping("/itens-conta")
public class ItemContaController {

    private final ItemContaService itemContaService;

    public ItemContaController(ItemContaService itemContaService) {
        this.itemContaService = itemContaService;
    }

    @GetMapping
    public ResponseEntity<List<ItemConta>> listarItensConta(
            @RequestParam(required = false) Integer contaId) {
        return ResponseEntity.status(200).body(itemContaService.pesquisar(contaId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemConta> encontrarPorId(@PathVariable Integer id) {
        return ResponseEntity.status(200).body(itemContaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ItemConta> criarItemConta(@RequestBody ItemConta itemConta) {
        return ResponseEntity.status(201).body(itemContaService.incluir(itemConta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemConta> editarItemConta(
            @PathVariable Integer id,
            @RequestBody ItemConta itemConta,
            @RequestParam Integer adminCodigo,
            @RequestParam String adminSenha) {
        return ResponseEntity.status(200).body(itemContaService.alterar(id, itemConta, adminCodigo, adminSenha));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarItemConta(
            @PathVariable Integer id,
            @RequestParam Integer adminCodigo,
            @RequestParam String adminSenha) {
        itemContaService.excluir(id, adminCodigo, adminSenha);
        return ResponseEntity.status(204).build();
    }

    @PutMapping("/{id}/cozinha/receber")
    public ResponseEntity<ItemConta> receberCozinha(
            @PathVariable Integer id,
            @RequestParam Integer usuarioCodigo,
            @RequestParam String usuarioSenha) {
        
        ItemConta item = itemContaService.receberCozinha(id, usuarioCodigo, usuarioSenha);
        return ResponseEntity.ok(item);
    }

    @PutMapping("/{id}/cozinha/entregar")
    public ResponseEntity<ItemConta> entregarCozinha(
            @PathVariable Integer id,
            @RequestParam Integer usuarioCodigo,
            @RequestParam String usuarioSenha) {
        
        ItemConta item = itemContaService.entregarCozinha(id, usuarioCodigo, usuarioSenha);
        return ResponseEntity.ok(item);
    }
    
    @PutMapping("/{id}/bar/receber")
    public ResponseEntity<ItemConta> receberBar(@PathVariable Integer id) {
        return ResponseEntity.status(200).body(itemContaService.receberBar(id));
    }

    @PutMapping("/{id}/bar/entregar")
    public ResponseEntity<ItemConta> entregarBar(
            @PathVariable Integer id,
            @RequestParam Integer garcomCodigo,
            @RequestParam Integer atendenteCodigo,
            @RequestParam String atendenteSenha) {
        return ResponseEntity.status(200).body(itemContaService.entregarBar(id, garcomCodigo, atendenteCodigo, atendenteSenha));
    }
    
}