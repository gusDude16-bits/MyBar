package br.com.guskau.mybar.model;

import java.math.BigDecimal;
import java.util.List;

public class ResumoFechamento {

    private Conta conta;
    private BigDecimal valorIngresso;
    private BigDecimal subtotalItens;
    private BigDecimal valorGorjeta;
    private BigDecimal valorTotal;
    private BigDecimal totalPago;
    private BigDecimal saldoRestante;
    private List<Pagamentos> pagamentos;

    public Conta getConta() {
        return conta;
    }

    public void setConta(Conta conta) {
        this.conta = conta;
    }

    public BigDecimal getValorIngresso() {
        return valorIngresso;
    }

    public void setValorIngresso(BigDecimal valorIngresso) {
        this.valorIngresso = valorIngresso;
    }

    public BigDecimal getSubtotalItens() {
        return subtotalItens;
    }

    public void setSubtotalItens(BigDecimal subtotalItens) {
        this.subtotalItens = subtotalItens;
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

    public BigDecimal getTotalPago() {
        return totalPago;
    }

    public void setTotalPago(BigDecimal totalPago) {
        this.totalPago = totalPago;
    }

    public BigDecimal getSaldoRestante() {
        return saldoRestante;
    }

    public void setSaldoRestante(BigDecimal saldoRestante) {
        this.saldoRestante = saldoRestante;
    }

    public List<Pagamentos> getPagamentos() {
        return pagamentos;
    }

    public void setPagamentos(List<Pagamentos> pagamentos) {
        this.pagamentos = pagamentos;
    }
}