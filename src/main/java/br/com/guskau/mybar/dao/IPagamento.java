package br.com.guskau.mybar.dao;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.guskau.mybar.model.Pagamentos;

public interface IPagamento extends JpaRepository<Pagamentos, Integer> {
    List<Pagamentos> findByConta_IdAndAtivoTrueOrderByIdAsc(Integer idConta);
    boolean existsByGarcomLancamento_CodigoOrAdministradorExclusao_Codigo(Integer codGarcom, Integer codAdmin);
    
    @Query("""
    	    SELECT p FROM Pagamentos p
    	    WHERE p.ativo = true
    	      AND p.conta.status = br.com.guskau.mybar.model.enums.StatusConta.FECHADA
    	      AND p.conta.dataFechamento BETWEEN :dataInicio AND :dataFim
    	""")
    	List<Pagamentos> findPagamentosAtivosPorPeriodo(
    	    @Param("dataInicio") LocalDateTime dataInicio,
    	    @Param("dataFim") LocalDateTime dataFim
    	);
}