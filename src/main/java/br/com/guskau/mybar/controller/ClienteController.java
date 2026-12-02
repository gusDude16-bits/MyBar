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
import org.springframework.web.bind.annotation.RestController;

import br.com.guskau.mybar.model.Cliente;
import br.com.guskau.mybar.service.ClienteService;

@RestController
@CrossOrigin("*")
@RequestMapping("/clientes")
public class ClienteController {
	
	private ClienteService clienteService;
	
	public ClienteController(ClienteService clienteService) {
		this.clienteService = clienteService;
	}
	
	@GetMapping
	public ResponseEntity<List<Cliente>> listarClientes() {
		return ResponseEntity.status(200).body(clienteService.listarClientes());
	}
	
	@PostMapping
	public ResponseEntity<Cliente> adicionarCliente(@RequestBody Cliente novo) {
		return ResponseEntity.status(201).body(clienteService.adicionarCliente(novo));
	}
	
	@PutMapping
	public ResponseEntity<Cliente> editarCliente(@RequestBody Cliente editado) {
		return ResponseEntity.status(200).body(clienteService.editarCliente(editado));
	}
	
	@DeleteMapping("/{cpf}")
	public ResponseEntity<?> deletarCliente(@PathVariable String cpf) {
		clienteService.deletarCliente(cpf);
		return ResponseEntity.status(204).build();
	}
}
