package br.com.guskau.mybar.model;

import java.time.LocalDateTime;

import br.com.guskau.mybar.model.enums.StatusConta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "contas")
public class Conta {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@Column(name = "numero")
	private Integer numero;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "status", length=20)
	private StatusConta status;
	
	@Column(name = "data_abertura")
	private LocalDateTime dataAbertura;
	
	@ManyToOne
	@JoinColumn(name = "cliente_cpf", referencedColumnName = "cpf", nullable = false)
	private Cliente clienteCpf;
	
	@ManyToOne
	@JoinColumn(name = "garcom_abertura_id", referencedColumnName = "codigo", nullable = false)
	private Usuario garcomAbertura;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getNumero() {
		return numero;
	}

	public void setNumero(Integer numero) {
		this.numero = numero;
	}

	public StatusConta getStatus() {
		return status;
	}

	public void setStatus(StatusConta status) {
		this.status = status;
	}

	public LocalDateTime getData_abertura() {
		return dataAbertura;
	}

	public void setData_abertura(LocalDateTime data_abertura) {
		this.dataAbertura = data_abertura;
	}

	public Cliente getCliente_cpf() {
		return clienteCpf;
	}

	public void setCliente_cpf(Cliente cliente_cpf) {
		this.clienteCpf = cliente_cpf;
	}

	public Usuario getGarcomAbertura() {
	    return garcomAbertura;
	}

	public void setGarcomAbertura(Usuario garcomAbertura) {
	    this.garcomAbertura = garcomAbertura;
	}
	
}
