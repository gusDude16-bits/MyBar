package br.com.guskau.mybar.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.guskau.mybar.dao.ICliente;
import br.com.guskau.mybar.dao.IConta;
import br.com.guskau.mybar.dao.IUsuario;
import br.com.guskau.mybar.exception.DadosInvalidosException;
import br.com.guskau.mybar.exception.JaExisteException;
import br.com.guskau.mybar.model.Cliente;
import br.com.guskau.mybar.model.Conta;
import br.com.guskau.mybar.model.Usuario;
import br.com.guskau.mybar.model.enums.PerfilUsuario;
import br.com.guskau.mybar.model.enums.StatusConta;

@Service
public class ContaService {
	
	@Autowired
	public IConta dao;
	
	@Autowired
	public IUsuario userDao;
	
	@Autowired
	public ICliente clienteDao;
	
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
	
	@Transactional
	public Conta salvarConta(Conta nova) {
		if (nova.getGarcomAbertura() == null || nova.getCliente_cpf() == null || nova.getNumero() == null) {
			throw new DadosInvalidosException("Dados inválidos.");
		}
		
		Integer codigoGarcom = nova.getGarcomAbertura().getCodigo();
		
		Optional<Usuario> optionalGarcom = userDao.findById(codigoGarcom);
		
		if (optionalGarcom.isEmpty()) {
			throw new DadosInvalidosException("Senha e ou código de usuário inválidos.");
		}
		
		Usuario garcom = optionalGarcom.get();

		String senhaInserida = nova.getGarcomAbertura().getSenha();
		String senhaReal = garcom.getSenha();
		
		if (!senhaReal.equals(senhaInserida)) {
			throw new DadosInvalidosException("Senha e ou código de usuário inválidos.");
		}
		
		if (!garcom.getPerfil().equals(PerfilUsuario.GARCOM) && !garcom.getPerfil().equals(PerfilUsuario.ADMINISTRADOR)) {
			throw new DadosInvalidosException("Usuário informado não é Garçom ou Administrador.");
		}
		
		if (dao.existsByClienteCpf_CpfAndStatus(nova.getCliente_cpf().getCpf(), StatusConta.ABERTA)) {
			throw new JaExisteException("Já existe uma conta aberta para este CPF.");
		}
		
		if (dao.existsByNumeroAndStatus(nova.getNumero(), StatusConta.ABERTA)) {
			throw new JaExisteException("Número de conta já utilizado em conta aberta.");
		}
		
		Cliente cliente = clienteDao.save(nova.getCliente_cpf());

		nova.setCliente_cpf(cliente);
		nova.setGarcomAbertura(garcom);	
		nova.setStatus(StatusConta.ABERTA);
		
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
