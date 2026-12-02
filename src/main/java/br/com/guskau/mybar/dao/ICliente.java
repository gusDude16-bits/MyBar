package br.com.guskau.mybar.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.guskau.mybar.model.Cliente;

public interface ICliente extends JpaRepository<Cliente, String> {
	
}
