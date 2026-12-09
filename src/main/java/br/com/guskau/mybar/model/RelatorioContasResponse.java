package br.com.guskau.mybar.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RelatorioContasResponse {

    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;
    private Long totalContas;
    private BigDecimal ticketMedio;
    private BigDecimal faturamentoTotal;

    private BigDecimal totalIngressos;
    private List<ItemTotalRelatorio> totaisPorTipoItem = new ArrayList<>();
    private BigDecimal totalGorjetas;

    private List<ItemTotalRelatorio> totaisPorFormaPagamento = new ArrayList<>();

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDateTime dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDateTime getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDateTime dataFim) {
        this.dataFim = dataFim;
    }

    public Long getTotalContas() {
        return totalContas;
    }

    public void setTotalContas(Long totalContas) {
        this.totalContas = totalContas;
    }

    public BigDecimal getTicketMedio() {
        return ticketMedio;
    }

    public void setTicketMedio(BigDecimal ticketMedio) {
        this.ticketMedio = ticketMedio;
    }

    public BigDecimal getFaturamentoTotal() {
        return faturamentoTotal;
    }

    public void setFaturamentoTotal(BigDecimal faturamentoTotal) {
        this.faturamentoTotal = faturamentoTotal;
    }

    public BigDecimal getTotalIngressos() {
        return totalIngressos;
    }

    public void setTotalIngressos(BigDecimal totalIngressos) {
        this.totalIngressos = totalIngressos;
    }

    public List<ItemTotalRelatorio> getTotaisPorTipoItem() {
        return totaisPorTipoItem;
    }

    public void setTotaisPorTipoItem(List<ItemTotalRelatorio> totaisPorTipoItem) {
        this.totaisPorTipoItem = totaisPorTipoItem;
    }

    public BigDecimal getTotalGorjetas() {
        return totalGorjetas;
    }

    public void setTotalGorjetas(BigDecimal totalGorjetas) {
        this.totalGorjetas = totalGorjetas;
    }

    public List<ItemTotalRelatorio> getTotaisPorFormaPagamento() {
        return totaisPorFormaPagamento;
    }

    public void setTotaisPorFormaPagamento(List<ItemTotalRelatorio> totaisPorFormaPagamento) {
        this.totaisPorFormaPagamento = totaisPorFormaPagamento;
    }
}