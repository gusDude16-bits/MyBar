package br.com.guskau.mybar.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ContaControllerAdvice {
	
	@ExceptionHandler(DadosInvalidosException.class)
	public ResponseEntity<?> dadosInvalidos(DadosInvalidosException e) {
		return ResponseEntity.status(401).body(Map.of("mensagem", e.getMessage()));
	}
	
	@ExceptionHandler(JaExisteException.class)
	public ResponseEntity<?> jaExiste(JaExisteException e) {
		return ResponseEntity.status(409).body(Map.of("mensagem", e.getMessage()));
	}
	
	@ExceptionHandler(RequisicaoInvalidaException.class)
	public ResponseEntity<?> requisicaoInvalida(RequisicaoInvalidaException e) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensagem", e.getMessage()));
	}
}
