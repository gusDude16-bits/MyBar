package br.com.guskau.mybar.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.guskau.mybar.model.Usuario;

public interface IUsuario extends JpaRepository<Usuario, Integer> {
	List<Usuario> findByAtivoTrueOrderByNomeAsc();
	
	List<Usuario> findByNomeContainingIgnoreCaseAndAtivoTrueOrderByNomeAsc(String nome);
}