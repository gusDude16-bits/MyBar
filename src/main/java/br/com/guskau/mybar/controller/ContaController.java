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

import br.com.guskau.mybar.model.Conta;
import br.com.guskau.mybar.model.enums.StatusConta;
import br.com.guskau.mybar.service.ContaService;

@RestController
@CrossOrigin("*")
@RequestMapping("/contas")
public class ContaController {
	
	private ContaService contaService;
	
	public ContaController(ContaService contaService) {
		this.contaService = contaService;
	}
	
	@GetMapping
	public ResponseEntity<List<Conta>> encontrarContas(
			@RequestParam(required = false) Integer numero,
			@RequestParam(required = false) String cpf,
			@RequestParam(required = false) String nome,
			@RequestParam(required = false) StatusConta status) {
		return ResponseEntity.status(200).body(contaService.pesquisar(numero, cpf, nome, status));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Conta> encontrarContas(@PathVariable Integer id) {
		return ResponseEntity.status(200).body(contaService.encontrarPorId(id));
	}
	
	@PostMapping
	public ResponseEntity<Conta> adicionarConta(@RequestBody Conta novaConta) {
		return ResponseEntity.status(201).body(contaService.salvarConta(novaConta));
	}
	
	@PutMapping
	public ResponseEntity<Conta> editarConta(@RequestBody Conta contaEditada) {
		return ResponseEntity.status(200).body(contaService.editarConta(contaEditada));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?> deletarConta(@PathVariable Integer id) {
		contaService.deletarConta(id);
		return ResponseEntity.status(204).build();
	}
	
	
}
