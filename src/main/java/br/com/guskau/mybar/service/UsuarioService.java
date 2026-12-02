package br.com.guskau.mybar.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.guskau.mybar.dao.IUsuario;
import br.com.guskau.mybar.model.Usuario;

@Service
public class UsuarioService {
	
	private IUsuario dao;
	
	public UsuarioService(IUsuario dao) {
		this.dao = dao;
	}
	
	public List<Usuario> listarUsuario(String nome) {
		if (nome != null && !nome.isBlank()) {
			List<Usuario> lista = dao.findByNomeContaining(nome);
			return lista;
		}
		
		List<Usuario> lista = dao.findAll();
		return lista;
	}
	
	public Usuario encontrarPorCodigo(Integer codigo) {
		Usuario user = dao.findByCodigo(codigo);
		return user;
	}
	
	public Usuario criarUsuario(Usuario user) {
		Usuario userNovo = dao.save(user);
		return userNovo;
	}
	
	public Usuario editarUsuario(Usuario user) {
		Usuario userEditado = dao.save(user);
		return userEditado;
	}
	
	public boolean deletarUsuario(Integer codigo) {
		dao.deleteById(codigo);
		return true;
	}
	
}
