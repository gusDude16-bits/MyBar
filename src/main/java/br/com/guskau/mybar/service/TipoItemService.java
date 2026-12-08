package br.com.guskau.mybar.service; // ajuste para o pacote de services do projeto

import br.com.guskau.mybar.dao.IItemCardapio;
import br.com.guskau.mybar.dao.ITipoItem;
import br.com.guskau.mybar.model.TipoItem;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import br.com.guskau.mybar.exception.DadosInvalidosException;
import br.com.guskau.mybar.exception.JaExisteException;
import br.com.guskau.mybar.exception.NaoEncontradoException;

import java.util.List;

@Service
public class TipoItemService {

    private ITipoItem tipoItemRepository;
    private IItemCardapio itemCardapioRepository;
    private ConfiguracaoService config;

    public TipoItemService(ITipoItem tipoItemRepository, IItemCardapio itemCardapioRepository, ConfiguracaoService config) {
        this.tipoItemRepository = tipoItemRepository;
        this.itemCardapioRepository = itemCardapioRepository;
        this.config = config;
    }


    public List<TipoItem> pesquisar(String descricao) {
        if (descricao == null || descricao.trim().isEmpty()) {
            return tipoItemRepository.findByAtivoTrueOrderByDescricaoAsc();
        }
        return tipoItemRepository.findByAtivoTrueAndDescricaoContainingIgnoreCaseOrderByDescricaoAsc(descricao.trim());
    }

    public TipoItem buscarPorCodigo(Integer codigo) {
        if (codigo == null) {
            throw new DadosInvalidosException("Código não pode ser nulo");
        }

        return tipoItemRepository.findById(codigo)
                .orElseThrow(() -> new NaoEncontradoException(
                        "Tipo de item não encontrado para o código: " + codigo
                ));
    }

    @Transactional 
    public TipoItem incluir(TipoItem tipoItem) {
    	config.exigirModoGestao();
    	validarDados(tipoItem);
        if (tipoItemRepository.findById(tipoItem.getCodigo()).isPresent()) {
            throw new JaExisteException("Já existe Item com este código");
        }
        
        //Usuário não digita isso em tela, então apenas setar a variavel como true serve para evitar erro no sistema
        if (tipoItem.getAtivo() == null) {
            tipoItem.setAtivo(Boolean.TRUE);
        }
        
        tipoItem.setDescricao(tipoItem.getDescricao().trim());
        return tipoItemRepository.save(tipoItem);
    }

    @Transactional
    public TipoItem alterar(Integer codigo, TipoItem dadosAtualizados) {
    	config.exigirModoGestao();
        TipoItem existente = buscarPorCodigo(codigo);

        if (dadosAtualizados != null) {
            dadosAtualizados.setCodigo(codigo);
        }
        
        validarDados(dadosAtualizados);

        existente.setDescricao(dadosAtualizados.getDescricao().trim());
        existente.setGorjeta(dadosAtualizados.getGorjeta());
        existente.setCozinha(dadosAtualizados.getCozinha());

        if (dadosAtualizados.getAtivo() != null) {
            existente.setAtivo(dadosAtualizados.getAtivo());
        }

        return tipoItemRepository.save(existente);
    }

    private boolean possuiItemCardapioVinculado(Integer codigo) {
        if (codigo == null) {
            return false;
        }

        TipoItem tipoItem = tipoItemRepository.findById(codigo).orElse(null);
        if (tipoItem == null) {
            return false;
        }

        return itemCardapioRepository.existsByTipoItem(tipoItem);
    }


    @Transactional
    public void excluir(Integer codigo) {
    	config.exigirModoGestao();
        TipoItem tipoItem = buscarPorCodigo(codigo);

        if (possuiItemCardapioVinculado(codigo)) {
            tipoItem.setAtivo(Boolean.FALSE);
            tipoItemRepository.save(tipoItem);
        } else {
            tipoItemRepository.delete(tipoItem);
        }
    }

    private void validarDados(TipoItem tipoItem) {

        //VERIFICAÇÃO DE TIPOITEM
        if (tipoItem == null) {
            throw new DadosInvalidosException("Tipo de item não pode ser nulo");
        }

        Integer codigo = tipoItem.getCodigo();
        String descricao = tipoItem.getDescricao();
        BigDecimal gorjeta = tipoItem.getGorjeta();
        Boolean cozinha = tipoItem.getCozinha();


        //VERIFICAÇÃO DA DESCRIÇÃO
        if(descricao == null || descricao.trim().isEmpty()){
            throw new DadosInvalidosException("Campo descrição inválido");
        }
       
        if (descricao.trim().length() > 255) {
            throw new DadosInvalidosException("A descrição deve ter no máximo 255 caracteres");
        }

        //VERIFICAÇÃO DA GORJETA
        if (gorjeta == null) {
            throw new DadosInvalidosException("Gorjeta não pode ser nula");
        }

        if (gorjeta.compareTo(BigDecimal.ZERO) < 0 || gorjeta.compareTo(new BigDecimal("100")) > 0) {
            throw new DadosInvalidosException("Gorjeta deve estar entre 0% e 100%");
        }

        // Normaliza para remover zeros à direita sem perder a escala real (ex.: 12.50 -> 12.5)
        BigDecimal normalizada = gorjeta.stripTrailingZeros();

        // Se o número for inteiro (ex.: 100 -> scale < 0), ajusta scale para 0 para calcular precisão corretamente
        int scaleReal = normalizada.scale();
        int casasDecimais = Math.max(scaleReal, 0);
        int parteInteira = normalizada.precision() - scaleReal;

        if (casasDecimais > 2 || parteInteira > 3) {
            throw new DadosInvalidosException(
                    "Gorjeta deve ter no máximo 5 algarismos, sendo até 2 casas decimais"
            );
        }

        //VERIFICAÇÃO DA COZINHA
        if (cozinha == null){
            throw new DadosInvalidosException("Campo cozinha não pode ser nulo");
        }

        //VERIFICAÇÃO DE CÓDIGO
        if (codigo == null || codigo <= 0 || codigo > 9999) {
            throw new DadosInvalidosException("O código deve ser um número entre 1 e 9999");
        }
    }
}