package br.com.guskau.mybar.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import br.com.guskau.mybar.model.enums.ModoOperacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "configuracao")
public class Configuracao {

    @Id
    @Column(name = "id")
    private Integer id = 1; // Só tem uma configuração no sistema

    @Column(name = "valor_ingresso_masc", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorIngressoMasc;

    @Column(name = "valor_ingresso_femin", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorIngressoFemin;

    @Enumerated(EnumType.STRING)
    @Column(name = "modo_operacao", nullable = false, length = 20)
    private ModoOperacao modoOperacao;

    @Column(name = "data")
    private LocalDate data;

    @Column(name = "hora")
    private LocalTime hora;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public BigDecimal getValorIngressoMasc() {
        return valorIngressoMasc;
    }

    public void setValorIngressoMasc(BigDecimal valorIngressoMasc) {
        this.valorIngressoMasc = valorIngressoMasc;
    }

    public BigDecimal getValorIngressoFemin() {
        return valorIngressoFemin;
    }

    public void setValorIngressoFemin(BigDecimal valorIngressoFemin) {
        this.valorIngressoFemin = valorIngressoFemin;
    }

    public ModoOperacao getModoOperacao() {
        return modoOperacao;
    }

    public void setModoOperacao(ModoOperacao modoOperacao) {
        this.modoOperacao = modoOperacao;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }
}