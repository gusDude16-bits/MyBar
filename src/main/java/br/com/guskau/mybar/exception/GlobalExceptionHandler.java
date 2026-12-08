package br.com.guskau.mybar.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Trata erros de validação de dados (ex: campo vazio, gorjeta > 100)
    // Retorna o status 400 (Bad Request)
    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<Map<String, String>> dadosInvalidos(DadosInvalidosException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensagem", e.getMessage()));
    }

    // Trata tentativas de cadastrar algo que já existe (ex: código duplicado)
    // Retorna o status 409 (Conflict)
    @ExceptionHandler(JaExisteException.class)
    public ResponseEntity<Map<String, String>> jaExiste(JaExisteException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensagem", e.getMessage()));
    }

    // Trata buscas por itens que não estão no banco (ex: código 12 não existe)
    // Retorna o status 404 (Not Found)
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> recursoNaoEncontrado(RecursoNaoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensagem", e.getMessage()));
    }
}