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

import br.com.guskau.mybar.model.ItemCardapio;
import br.com.guskau.mybar.model.TipoItem;
import br.com.guskau.mybar.service.ItemCardapioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/itens-cardapio")
public class ItemCardapioController {

    private ItemCardapioService itemCardapioService;

    public ItemCardapioController(ItemCardapioService itemCardapioService) {
        this.itemCardapioService = itemCardapioService;
    }

    @GetMapping
    public ResponseEntity<List<ItemCardapio>> listarItensCardapio(
            @RequestParam(required = false) Integer codigo,
            @RequestParam(required = false) String descricao,
            @RequestParam(required = false) Integer tipoItem
    ) {
    		
    		TipoItem filtroItem = null;
    		if (tipoItem != null) {
    			filtroItem = new TipoItem();
    			filtroItem.setCodigo(tipoItem);
    		}
        return ResponseEntity.status(200).body(itemCardapioService.pesquisar(codigo, descricao, filtroItem));
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<ItemCardapio> encontrarPorCodigo(@PathVariable Integer codigo) {
        return ResponseEntity.status(200).body(itemCardapioService.buscarPorCodigo(codigo));
    }

    @PostMapping
    public ResponseEntity<ItemCardapio> criarItemCardapio(@RequestBody ItemCardapio itemCardapio) {
        return ResponseEntity.status(201).body(itemCardapioService.incluir(itemCardapio));
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<ItemCardapio> editarItemCardapio(
            @PathVariable Integer codigo,
            @RequestBody ItemCardapio itemCardapio) {
        return ResponseEntity.status(200).body(itemCardapioService.alterar(codigo, itemCardapio));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<?> deletarItemCardapio(@PathVariable Integer codigo) {
        itemCardapioService.excluir(codigo);
        return ResponseEntity.status(204).build();
    }
}