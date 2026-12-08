package br.com.guskau.mybar.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import br.com.guskau.mybar.model.TipoItem;

public interface ITipoItem extends JpaRepository<TipoItem, Integer> {
	List<TipoItem> findByAtivoTrueOrderByDescricaoAsc();

    // Busca por trecho da descrição (ignorando maiúsculas/minúsculas), apenas ativos, ordenado por descrição (A -> Z)
    List<TipoItem> findByAtivoTrueAndDescricaoContainingIgnoreCaseOrderByDescricaoAsc(String descricao);
}
