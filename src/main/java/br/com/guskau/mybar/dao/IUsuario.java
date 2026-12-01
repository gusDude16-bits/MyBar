package br.com.guskau.mybar.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.guskau.mybar.model.Usuario;

public interface IUsuario extends JpaRepository<Usuario, Integer> {

}