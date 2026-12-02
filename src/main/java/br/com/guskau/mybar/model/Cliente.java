package br.com.guskau.mybar.model;

import br.com.guskau.mybar.model.enums.SexoCliente;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@Table(name="clientes")
public class Cliente {
	
	@Id
	@Column(name = "cpf", length=14)
	private String cpf;
	
	@Column(name = "nome", length=255, nullable=false)
	private String nome;
	
	@Column(name = "celular", length=20, nullable=false)
	private String celular;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "sexo")
	private SexoCliente sexo;

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCelular() {
		return celular;
	}

	public void setCelular(String celular) {
		this.celular = celular;
	}

	public SexoCliente getSexo() {
		return sexo;
	}

	public void setSexo(SexoCliente sexo) {
		this.sexo = sexo;
	}
	
	
}
