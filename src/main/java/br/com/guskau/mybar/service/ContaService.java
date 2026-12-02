package br.com.guskau.mybar.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.guskau.mybar.dao.IConta;
import br.com.guskau.mybar.dao.IUsuario;
import br.com.guskau.mybar.model.Conta;
import br.com.guskau.mybar.model.Usuario;
import br.com.guskau.mybar.model.enums.StatusConta;

@Service
public class ContaService {
	
	@Autowired
	public IConta dao;
	
	@Autowired
	public IUsuario userDao;
	
	public ContaService(IConta dao) {
		this.dao = dao;
	}
	
	public List<Conta> encontrarPorId(Integer id) {
		List<Conta> contas = new ArrayList<Conta>();
		Optional<Conta> temp = dao.findById(id);
		if (temp.isEmpty()) {
			return contas;
		}
		
		contas.add(temp.get());
		return contas;
	}
	
	public List<Conta> pesquisar(Integer numero, String cpf, String nome, StatusConta status) {
		String cpf_temp = (cpf != null && !cpf.isBlank()) ? cpf : null;
		String nome_temp = (nome != null && !nome.isBlank()) ? nome : null;
		return dao.buscaComFiltros(numero, cpf_temp, nome_temp, status);
	}
	
	public Conta salvarConta(Conta nova) {
		Integer codigoGarcom = nova.getGarcomAbertura().getCodigo();
		
		Optional<Usuario> optionalGarcom = userDao.findById(codigoGarcom);
		if (optionalGarcom.isEmpty()) {
			throw new RuntimeException("Garçom não encontrado com o código: " + codigoGarcom);
		}
		
		Usuario garcom = optionalGarcom.get();
		nova.setGarcomAbertura(garcom);
		
		Conta novaConta = dao.save(nova);
		return novaConta;
	}
	
	public Conta editarConta(Conta nova) {
		Conta contaEditada = dao.save(nova);
		return contaEditada;
	}
	
	public boolean deletarConta(Integer id) {
		dao.deleteById(id);
		return true;
	}
}
