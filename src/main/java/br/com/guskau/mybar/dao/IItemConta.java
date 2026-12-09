package br.com.guskau.mybar.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import br.com.guskau.mybar.model.ItemConta;

public interface IItemConta extends JpaRepository<ItemConta, Integer> {
    List<ItemConta> findByAtivoTrue();
    List<ItemConta> findByConta_IdAndAtivoTrue(Integer contaId);
}