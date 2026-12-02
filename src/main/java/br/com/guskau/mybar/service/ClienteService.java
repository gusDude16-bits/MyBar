package br.com.guskau.mybar.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.guskau.mybar.dao.ICliente;
import br.com.guskau.mybar.model.Cliente;

@Service
public class ClienteService {
	
	private ICliente dao;
	
	public ClienteService(ICliente dao) {
		this.dao = dao;
	}
	
	public List<Cliente> listarClientes() {
		List<Cliente> lista = dao.findAll();
		return lista;
	}
	
	public Cliente adicionarCliente(Cliente cliente) {
		Cliente novoCliente = dao.save(cliente);
		return novoCliente;
	}
	
	public Cliente editarCliente(Cliente cliente) {
		Cliente clienteEditado = dao.save(cliente);
		return clienteEditado;
	}
	
	public boolean deletarCliente(String cpf) {
		dao.deleteById(cpf);
		return true;
	}
}
