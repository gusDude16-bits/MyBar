package br.com.guskau.mybar.dao;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.guskau.mybar.model.Conta;
import br.com.guskau.mybar.model.enums.StatusConta;

public interface IConta extends JpaRepository<Conta, Integer> {

	@Query("SELECT c FROM Conta c WHERE " +
			"(:numero IS NULL OR c.numero = :numero) AND " +
			"(:cpf IS NULL OR c.clienteCpf.cpf LIKE CONCAT('%', :cpf, '%')) AND " +
			"(:nome IS NULL OR LOWER(c.clienteCpf.nome) LIKE LOWER(CONCAT('%', :nome, '%'))) AND " +
			"(:status IS NULL OR c.status = :status) " +
			"ORDER BY c.clienteCpf.nome"
	)
	List <Conta> buscaComFiltros(
			@Param("numero") Integer numero, 
			@Param("cpf") String cpf, 
			@Param("nome") String nome, 
			@Param("status") StatusConta status
	);
	
	@Query("SELECT c FROM Conta c WHERE c.status = br.com.guskau.mybar.model.enums.StatusConta.FECHADA AND c.dataFechamento BETWEEN :dataInicio AND :dataFim")
	List<Conta> findContasFechadasPorPeriodo(
	    @Param("dataInicio") LocalDateTime dataInicio,
	    @Param("dataFim") LocalDateTime dataFim
	);
	
	boolean existsByNumeroAndStatus(Integer numero, StatusConta status);
	
	boolean existsByClienteCpf_CpfAndStatus(String cpf, StatusConta status);

	boolean existsByGarcomAbertura_Codigo(Integer codigo);
	
}
