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

import br.com.guskau.mybar.model.Usuario;
import br.com.guskau.mybar.service.UsuarioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/usuarios")
public class UsuarioController {
	
	private UsuarioService usuarioService;
	
	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}
	
	@GetMapping	
	public ResponseEntity<List<Usuario>> listaUsuarios(@RequestParam(required = false) String nome) {
		return ResponseEntity.status(200).body(usuarioService.listarUsuario(nome));
	}
	
	@GetMapping("/{codigo}")
	public ResponseEntity<Usuario> encontrarPorCodigo(@PathVariable Integer codigo) {
		return ResponseEntity.status(200).body(usuarioService.encontrarPorCodigo(codigo));
	}
	
	@PostMapping
	public ResponseEntity<Usuario> criarUsuario(@RequestBody Usuario usuario) {
		return ResponseEntity.status(201).body(usuarioService.salvarUsuario(usuario));
	}
	
	@PutMapping
	public ResponseEntity<Usuario> editarUsuario(@RequestBody Usuario usuario) {
		return ResponseEntity.status(200).body(usuarioService.editarUsuario(usuario));
	}
	
	@DeleteMapping("/{codigo}")
	public ResponseEntity<?> deletarUsuario(@PathVariable Integer codigo) {
		usuarioService.deletarUsuario(codigo);
		return ResponseEntity.status(204).build();
	}
}
