package br.com.guskau.mybar.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.guskau.mybar.model.ItemCardapio;
import br.com.guskau.mybar.model.TipoItem;

public interface IItemCardapio extends JpaRepository<ItemCardapio, Integer> {

	@Query("SELECT i FROM ItemCardapio i WHERE " +
			"i.ativo = true AND " +
			"(:codigo IS NULL OR i.codigo = :codigo) AND " +
			"(:descricao IS NULL OR LOWER(i.descricao) LIKE LOWER(CONCAT('%', :descricao, '%'))) AND " +
			"(:tipoItem IS NULL OR i.tipoItem = :tipoItem) " +
			"ORDER BY i.descricao ASC"
	)
	List<ItemCardapio> buscaComFiltros(
			@Param("codigo") Integer codigo,
			@Param("descricao") String descricao,
			@Param("tipoItem") TipoItem tipoItem
	);

	boolean existsByTipoItem(TipoItem tipoItem);
	boolean existsByTipoItem_Codigo(Integer codigo);

}