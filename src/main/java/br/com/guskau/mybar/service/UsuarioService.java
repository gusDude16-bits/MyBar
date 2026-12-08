package br.com.guskau.mybar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.guskau.mybar.dao.IConta;
import br.com.guskau.mybar.dao.IPagamento;
import br.com.guskau.mybar.dao.IUsuario;
import br.com.guskau.mybar.exception.DadosInvalidosException;
import br.com.guskau.mybar.exception.JaExisteException;
import br.com.guskau.mybar.exception.NaoEncontradoException;
import br.com.guskau.mybar.model.Usuario;

@Service
public class UsuarioService {
	
	@Autowired
	private IUsuario dao;
	
	@Autowired
	private IConta contaDao;
	
	@Autowired
	private ConfiguracaoService config;
	
	@Autowired
	private IPagamento pagamentoDao;
	
	private void validarSenhaForte(String senha) {
		if (senha == null || senha.length() < 4) {
	        throw new DadosInvalidosException("A senha deve ter no mínimo 4 caracteres.");
	    }
		
		List<String> senhasFaceis = List.of("1234", "4321", "12345", "123456", "12345678", "abcd", "admin");
		
		// Isso é um RegEx em Java:
		if (senha.matches("^(.)\\1+$") || senhasFaceis.contains(senha)) {
			throw new DadosInvalidosException("Senha considerada muito fácil ou inválida. Tente novamente.");
		}
	}
	
	public UsuarioService(IUsuario dao) {
		this.dao = dao;
	}
	
	public List<Usuario> listarUsuario(String nome) {
		if (nome != null && !nome.isBlank()) {
			List<Usuario> lista = dao.findByNomeContainingIgnoreCaseAndAtivoTrueOrderByNomeAsc(nome);
			return lista;
		}
		
		List<Usuario> lista = dao.findByAtivoTrueOrderByNomeAsc();
		return lista;
	}
	
	public Usuario encontrarPorCodigo(Integer codigo) {
		Optional<Usuario> user = dao.findById(codigo);
		if (user.isEmpty()) {
			throw new NaoEncontradoException("Usuário não encontrado.");
		}
		
		Usuario userEncontrado = user.get();
		return userEncontrado;
	}
	
	public Usuario salvarUsuario(Usuario user) {
		config.exigirModoGestao();
		if (dao.existsById(user.getCodigo())) {
			throw new JaExisteException("Já existe um usuário cadastrado com o código informado.");
		}
		
		validarSenhaForte(user.getSenha());
		user.setAtivo(true);
		Usuario novoUser = dao.save(user);
		return novoUser;
	}
	
	public Usuario editarUsuario(Usuario user) {
		config.exigirModoGestao();
		Usuario existente = encontrarPorCodigo(user.getCodigo());
		validarSenhaForte(user.getSenha());
		
		existente.setNome(user.getNome());
		existente.setCodigo(user.getCodigo());
		existente.setEmail(user.getEmail());
		existente.setPerfil(user.getPerfil());
		existente.setSenha(user.getSenha());
		
		return dao.save(existente);
	}
	
	public boolean deletarUsuario(Integer codigo) {
		config.exigirModoGestao();
		Usuario user = encontrarPorCodigo(codigo);
		boolean possuiVinculo = contaDao.existsByGarcomAbertura_Codigo(codigo);
		boolean possuiPagamento = pagamentoDao.existsByGarcomLancamento_CodigoOrAdministradorExclusao_Codigo(codigo, codigo);
		
		if (possuiVinculo || possuiPagamento) {
			user.setAtivo(false);
			dao.save(user);
		} else {
			dao.delete(user);
		}
				
		return true;
	}
	
}
