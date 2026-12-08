package br.com.guskau.mybar.model;

import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.math.BigDecimal;


@Entity 
@Table (name = "tipos_item")
public class TipoItem {
    
    @Id
	@Column(name = "codigo")
	private Integer codigo;

    @Column(name = "descricao", length = 255, nullable = false)
	private String descricao;

    @Column (name = "gorjeta", nullable = false, precision = 5, scale = 2)
    private BigDecimal gorjeta;

    @Column (name = "cozinha", nullable = false)
    private Boolean cozinha;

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

    public BigDecimal getGorjeta(){
        return this.gorjeta;
    }

    public void setGorjeta(BigDecimal gorjeta){
        this.gorjeta = gorjeta;
    }

    public Boolean getCozinha(){
        return this.cozinha;
    }

    public void setCozinha(Boolean cozinha){
        this.cozinha = cozinha;
    }

    public Boolean getAtivo(){
        return this.ativo;
    }

    public void setAtivo(Boolean ativo){
        this.ativo = ativo;
    }

}
