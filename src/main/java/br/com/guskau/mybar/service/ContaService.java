package br.com.guskau.mybar.service;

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
import br.com.guskau.mybar.exception.NaoEncontradoException;
import br.com.guskau.mybar.exception.RequisicaoInvalidaException;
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

	@Autowired
	private ConfiguracaoService config;
	
	public ContaService(IConta dao) {
		this.dao = dao;
	}
	
	public Conta encontrarPorId(Integer id) {
		Optional<Conta> temp = dao.findById(id);
		if (temp.isEmpty()) {
			throw new NaoEncontradoException("Conta não encontrada.");
		}
		
		return temp.get();
	}
	
	public List<Conta> pesquisar(Integer numero, String cpf, String nome, StatusConta status) {
		String cpf_temp = (cpf != null && !cpf.isBlank()) ? cpf : null;
		String nome_temp = (nome != null && !nome.isBlank()) ? nome : null;
		return dao.buscaComFiltros(numero, cpf_temp, nome_temp, status);
	}
	
	@Transactional
	public Conta salvarConta(Conta nova) {
		config.exigirModoAtendimento();

		if (nova.getGarcomAbertura() == null || nova.getCliente_cpf() == null || nova.getNumero() == null) {
			throw new RequisicaoInvalidaException("Requisição Inválida ao servidor.");
		}
		
		Integer codigoGarcom = nova.getGarcomAbertura().getCodigo();
		
		Optional<Usuario> optionalGarcom = userDao.findById(codigoGarcom);
		
		if (optionalGarcom.isEmpty() || Boolean.FALSE.equals(optionalGarcom.get().isAtivo())) {
			throw new DadosInvalidosException("Senha e/ou código de usuário inválidos.");
		}
		
		Usuario garcom = optionalGarcom.get();

		String senhaInserida = nova.getGarcomAbertura().getSenha();
		String senhaReal = garcom.getSenha();
		
		if (!senhaReal.equals(senhaInserida)) {
			throw new DadosInvalidosException("Senha e/ou código de usuário inválidos.");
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
		
		return dao.save(nova);
	}
	
	@Transactional
	public Conta editarConta(Conta editada) {
		config.exigirModoAtendimento();

		if (editada.getId() == null || editada.getGarcomAbertura() == null || editada.getNumero() == null || editada.getCliente_cpf() == null) {
			throw new RequisicaoInvalidaException("Requisição Inválida ao servidor");
		}
		
		Conta contaEditada = encontrarPorId(editada.getId());
		
		if (contaEditada.getStatus().equals(StatusConta.FECHADA)) {
		    throw new DadosInvalidosException("Não é possível alterar uma conta que já foi fechada.");
		}
		
		Integer codigoGarcom = editada.getGarcomAbertura().getCodigo();
		Optional<Usuario> optionalGarcom = userDao.findById(codigoGarcom);
		
		if (optionalGarcom.isEmpty() || Boolean.FALSE.equals(optionalGarcom.get().isAtivo())) {
			throw new DadosInvalidosException("Senha e/ou código de usuário inválidos");
		}
		
		Usuario garcom = optionalGarcom.get();
		if (!garcom.getPerfil().equals(PerfilUsuario.GARCOM) && !garcom.getPerfil().equals(PerfilUsuario.ADMINISTRADOR)) {
			throw new DadosInvalidosException("Usuário informado não é garçom e/ou Administrador.");
		}
		
		String senhaInserida = editada.getGarcomAbertura().getSenha();
		
		if (!garcom.getSenha().equals(senhaInserida)) {
			throw new DadosInvalidosException("Senha e/ou código de usuário inválidos");
		}
		
		if (!contaEditada.getNumero().equals(editada.getNumero())) {
			if (dao.existsByNumeroAndStatus(editada.getNumero(), StatusConta.ABERTA)) {
				throw new JaExisteException("Número de conta já utilizado em outra conta aberta.");
			}
		}
		
		editada.getCliente_cpf().setCpf(contaEditada.getCliente_cpf().getCpf());
		Cliente clienteAtualizado = clienteDao.save(editada.getCliente_cpf());
		
		contaEditada.setCliente_cpf(clienteAtualizado);
		contaEditada.setGarcomAbertura(garcom);
		contaEditada.setData_abertura(editada.getData_abertura());
		contaEditada.setNumero(editada.getNumero());
		
		return dao.save(contaEditada);
	}
	
	@Transactional
	public boolean deletarConta(Integer id) {
		config.exigirModoAtendimento();

		Conta conta_deletada = encontrarPorId(id);
		
		if (conta_deletada.getStatus().equals(StatusConta.FECHADA)) {
			throw new DadosInvalidosException("Não é possível excluir uma conta fechada.");
		}
		
		dao.delete(conta_deletada);
		return true;
	}
}