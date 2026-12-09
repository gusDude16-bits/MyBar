package br.com.guskau.mybar.model;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "itens_conta")
public class ItemConta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    
    @Column(name = "data_hora_solicitacao", nullable = false)
    private LocalDateTime dataHoraSolicitacao;

    @Column(name = "data_hora_recebimento_cozinha")
    private LocalDateTime dataHoraRecebimentoCozinha;

    @Column(name = "data_hora_entrega_cozinha")
    private LocalDateTime dataHoraEntregaCozinha;

    @Column(name = "data_hora_recebimento_bar")
    private LocalDateTime dataHoraRecebimentoBar;

    @Column(name = "data_hora_entrega_bar")
    private LocalDateTime dataHoraEntregaBar;


    @ManyToOne
    @JoinColumn(name = "conta_id", nullable = false)
    private Conta conta;

    @ManyToOne
    @JoinColumn(name = "item_cardapio_codigo", nullable = false)
    private ItemCardapio itemCardapio;

    @ManyToOne
    @JoinColumn(name = "quem_lancou_codigo", nullable = false)
    private Usuario quemLancou;

    // O 'quem removeu' fica nulo por padrão, só é preenchido se o item for excluído
    @ManyToOne
    @JoinColumn(name = "quem_removeu_codigo")
    private Usuario quemRemoveu;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataHoraSolicitacao() {
        return dataHoraSolicitacao;
    }

    public void setDataHoraSolicitacao(LocalDateTime dataHoraSolicitacao) {
        this.dataHoraSolicitacao = dataHoraSolicitacao;
    }

    public LocalDateTime getDataHoraRecebimentoCozinha() {
        return dataHoraRecebimentoCozinha;
    }

    public void setDataHoraRecebimentoCozinha(LocalDateTime dataHoraRecebimentoCozinha) {
        this.dataHoraRecebimentoCozinha = dataHoraRecebimentoCozinha;
    }

    public LocalDateTime getDataHoraEntregaCozinha() {
        return dataHoraEntregaCozinha;
    }

    public void setDataHoraEntregaCozinha(LocalDateTime dataHoraEntregaCozinha) {
        this.dataHoraEntregaCozinha = dataHoraEntregaCozinha;
    }

    public LocalDateTime getDataHoraRecebimentoBar() {
        return dataHoraRecebimentoBar;
    }

    public void setDataHoraRecebimentoBar(LocalDateTime dataHoraRecebimentoBar) {
        this.dataHoraRecebimentoBar = dataHoraRecebimentoBar;
    }

    public LocalDateTime getDataHoraEntregaBar() {
        return dataHoraEntregaBar;
    }

    public void setDataHoraEntregaBar(LocalDateTime dataHoraEntregaBar) {
        this.dataHoraEntregaBar = dataHoraEntregaBar;
    }

    public Conta getConta() {
        return conta;
    }

    public void setConta(Conta conta) {
        this.conta = conta;
    }

    public ItemCardapio getItemCardapio() {
        return itemCardapio;
    }

    public void setItemCardapio(ItemCardapio itemCardapio) {
        this.itemCardapio = itemCardapio;
    }

    public Usuario getQuemLancou() {
        return quemLancou;
    }

    public void setQuemLancou(Usuario quemLancou) {
        this.quemLancou = quemLancou;
    }

    public Usuario getQuemRemoveu() {
        return quemRemoveu;
    }

    public void setQuemRemoveu(Usuario quemRemoveu) {
        this.quemRemoveu = quemRemoveu;
    }
}