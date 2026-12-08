package br.com.guskau.mybar.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import br.com.guskau.mybar.model.Pagamentos;

public interface IPagamento extends JpaRepository<Pagamentos, Integer> {
    List<Pagamentos> findByConta_IdAndAtivoTrueOrderByIdAsc(Integer idConta);
    boolean existsByGarcomLancamento_CodigoOrAdministradorExclusao_Codigo(Integer codGarcom, Integer codAdmin);
}