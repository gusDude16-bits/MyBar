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

import br.com.guskau.mybar.model.TipoItem;
import br.com.guskau.mybar.service.TipoItemService;

@RestController
@CrossOrigin("*")
@RequestMapping("/tipos-item")
public class TipoItemController {

    private TipoItemService tipoItemService;

    public TipoItemController(TipoItemService tipoItemService) {
        this.tipoItemService = tipoItemService;
    }

    @GetMapping
    public ResponseEntity<List<TipoItem>> listarTipoItens(@RequestParam(required = false) String descricao) {
        return ResponseEntity.status(200).body(tipoItemService.pesquisar(descricao));
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<TipoItem> encontrarPorCodigo(@PathVariable Integer codigo) {
        return ResponseEntity.status(200).body(tipoItemService.buscarPorCodigo(codigo));
    }

    @PostMapping
    public ResponseEntity<TipoItem> criarTipoItem(@RequestBody TipoItem tipoItem) {
        return ResponseEntity.status(201).body(tipoItemService.incluir(tipoItem));
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<TipoItem> editarTipoItem(@PathVariable Integer codigo, @RequestBody TipoItem tipoItem) {
        return ResponseEntity.status(200).body(tipoItemService.alterar(codigo, tipoItem));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<?> deletarTipoItem(@PathVariable Integer codigo) {
        tipoItemService.excluir(codigo);
        return ResponseEntity.status(204).build();
    }
}