package br.com.guskau.mybar.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.guskau.mybar.model.Configuracao;

public interface IConfiguracao extends JpaRepository<Configuracao, Integer> {
	
}