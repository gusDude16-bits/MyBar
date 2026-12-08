package br.com.guskau.mybar.model;

import java.math.BigDecimal;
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
	
	@Column(name = "data_fechamento")
	private LocalDateTime dataFechamento;

	@Column(name = "valor_ingresso", precision = 10, scale = 2)
	private BigDecimal valorIngresso;

	@Column(name = "valor_gorjeta", precision = 10, scale = 2)
	private BigDecimal valorGorjeta;

	@Column(name = "valor_total", precision = 10, scale = 2)
	private BigDecimal valorTotal;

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

	public LocalDateTime getDataAbertura() {
		return dataAbertura;
	}

	public void setDataAbertura(LocalDateTime dataAbertura) {
		this.dataAbertura = dataAbertura;
	}

	public Cliente getClienteCpf() {
		return clienteCpf;
	}

	public void setClienteCpf(Cliente clienteCpf) {
		this.clienteCpf = clienteCpf;
	}

	public LocalDateTime getDataFechamento() {
		return dataFechamento;
	}

	public void setDataFechamento(LocalDateTime dataFechamento) {
		this.dataFechamento = dataFechamento;
	}

	public BigDecimal getValorIngresso() {
		return valorIngresso;
	}

	public void setValorIngresso(BigDecimal valorIngresso) {
		this.valorIngresso = valorIngresso;
	}

	public BigDecimal getValorGorjeta() {
		return valorGorjeta;
	}

	public void setValorGorjeta(BigDecimal valorGorjeta) {
		this.valorGorjeta = valorGorjeta;
	}

	public BigDecimal getValorTotal() {
		return valorTotal;
	}

	public void setValorTotal(BigDecimal valorTotal) {
		this.valorTotal = valorTotal;
	}
	
	
	
}
