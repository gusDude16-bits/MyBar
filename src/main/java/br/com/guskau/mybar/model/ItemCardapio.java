package br.com.guskau.mybar.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "item_cardapio")
public class ItemCardapio {

    @Id 
    @Column(name = "codigo") //devo botar o limite de quatro digitos aqui ou eu deixo isso pra service mesmo? se sim, devo mudar no tipo item tbm?
    private Integer codigo;

    @Column(name = "descricao", nullable = false, length = 255)
    private String descricao;

    @Column(name = "valor", nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @ManyToOne
    @JoinColumn(name = "codigo_tipo_item", nullable = false)
    private TipoItem tipoItem;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    public Integer getCodigo(){
        return this.codigo;
    }

    public void setCodigo(Integer codigo){
        this.codigo = codigo;
    }

    public String getDescricao(){
        return this.descricao;
    }

    public void setDescricao(String descricao){
        this.descricao = descricao;
    }
    
    public BigDecimal getValor(){
        return this.valor;
    }

    public void setValor(BigDecimal valor){
        this.valor = valor;
    }

    public TipoItem getTipoItem(){
        return this.tipoItem;
    }

    public void setTipoItem(TipoItem tipoItem){
        this.tipoItem = tipoItem;
    }

    public Boolean getAtivo(){
        return this.ativo;
    }

    public void setAtivo(Boolean ativo){
        this.ativo = ativo;
    }
}