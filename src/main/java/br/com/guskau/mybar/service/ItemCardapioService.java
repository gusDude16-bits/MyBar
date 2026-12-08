package br.com.guskau.mybar.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.guskau.mybar.dao.IItemCardapio;
import br.com.guskau.mybar.dao.ITipoItem;
import br.com.guskau.mybar.exception.DadosInvalidosException;
import br.com.guskau.mybar.exception.JaExisteException;
import br.com.guskau.mybar.exception.NaoEncontradoException;
import br.com.guskau.mybar.model.ItemCardapio;
import br.com.guskau.mybar.model.TipoItem;

@Service
public class ItemCardapioService {

    private IItemCardapio itemCardapioRepository;
    private ITipoItem tipoItemRepository;
    private ConfiguracaoService config;

    public ItemCardapioService(IItemCardapio itemCardapioRepository, ITipoItem tipoItemRepository, ConfiguracaoService config) {
        this.itemCardapioRepository = itemCardapioRepository;
        this.tipoItemRepository = tipoItemRepository;
        this.config = config;
    }

    public List<ItemCardapio> pesquisar(Integer codigo, String descricao, TipoItem tipoItem) {
        String descricaoFiltro = null;
        if (descricao != null && !descricao.trim().isEmpty()) {
            descricaoFiltro = descricao.trim();
        }

        TipoItem tipoItemFiltro = tipoItem;
        if (tipoItem != null && tipoItem.getCodigo() != null) {
            tipoItemFiltro = tipoItemRepository.findById(tipoItem.getCodigo()).orElse(tipoItem);
        }

        return itemCardapioRepository.buscaComFiltros(codigo, descricaoFiltro, tipoItemFiltro);
    }

    public ItemCardapio buscarPorCodigo(Integer codigo) {
        if (codigo == null) {
            throw new DadosInvalidosException("Código não pode ser nulo");
        }

        return itemCardapioRepository.findById(codigo)
                .orElseThrow(() -> new NaoEncontradoException(
                        "Item do cardápio não encontrado para o código: " + codigo
                ));
    }

    private TipoItem buscarTipoItemAtivo(TipoItem tipoItem) {
        Integer codigoTipo = tipoItem.getCodigo();
        if (codigoTipo == null) {
            throw new DadosInvalidosException("Código do tipo de item não pode ser nulo");
        }

        TipoItem tipoPersistido = tipoItemRepository.findById(codigoTipo)
                .orElseThrow(() -> new NaoEncontradoException(
                        "Tipo de item não encontrado para o código: " + codigoTipo
                ));

        if (Boolean.FALSE.equals(tipoPersistido.getAtivo())) {
            throw new DadosInvalidosException("Tipo de item está inativo");
        }

        return tipoPersistido;
    }

    @Transactional
    public ItemCardapio incluir(ItemCardapio itemCardapio) {
    	config.exigirModoGestao();
        validarDados(itemCardapio);

        if (itemCardapioRepository.findById(itemCardapio.getCodigo()).isPresent()) {
            throw new JaExisteException("Já existe Item do Cardápio com este código");
        }

        TipoItem tipoItemPersistido = buscarTipoItemAtivo(itemCardapio.getTipoItem());

        if (itemCardapio.getAtivo() == null) {
            itemCardapio.setAtivo(Boolean.TRUE);
        }

        itemCardapio.setDescricao(itemCardapio.getDescricao().trim());
        itemCardapio.setTipoItem(tipoItemPersistido);

        return itemCardapioRepository.save(itemCardapio);
    }

    @Transactional
    public ItemCardapio alterar(Integer codigo, ItemCardapio dadosAtualizados) {
    	config.exigirModoGestao();
        ItemCardapio existente = buscarPorCodigo(codigo);

        if (dadosAtualizados != null) {
            dadosAtualizados.setCodigo(codigo);
        }

        validarDados(dadosAtualizados);
        TipoItem tipoItemPersistido = buscarTipoItemAtivo(dadosAtualizados.getTipoItem());

        existente.setDescricao(dadosAtualizados.getDescricao().trim());
        existente.setValor(dadosAtualizados.getValor());
        existente.setTipoItem(tipoItemPersistido);

        if (dadosAtualizados.getAtivo() != null) {
            existente.setAtivo(dadosAtualizados.getAtivo());
        }

        return itemCardapioRepository.save(existente);
    }

    private boolean possuiContaVinculada(Integer codigo) {
        // TODO: plugar consulta do repositório de itens de conta quando estiver pronto
        return false;
    }

    @Transactional
    public void excluir(Integer codigo) {
    	config.exigirModoGestao();
        ItemCardapio itemCardapio = buscarPorCodigo(codigo);

        if (possuiContaVinculada(codigo)) {
            itemCardapio.setAtivo(Boolean.FALSE);
            itemCardapioRepository.save(itemCardapio);
        } else {
            itemCardapioRepository.delete(itemCardapio);
        }
    }

    private void validarDados(ItemCardapio itemCardapio) {
        // VERIFICAÇÃO DE ITEMCARDAPIO
        if (itemCardapio == null) {
            throw new DadosInvalidosException("Item do cardápio não pode ser nulo");
        }

        Integer codigo = itemCardapio.getCodigo();
        String descricao = itemCardapio.getDescricao();
        BigDecimal valor = itemCardapio.getValor();
        TipoItem tipoItem = itemCardapio.getTipoItem();

        // VERIFICAÇÃO DO CÓDIGO
        if (codigo == null || codigo <= 0 || codigo > 9999) {
            throw new DadosInvalidosException("O código deve ser um número entre 1 e 9999");
        }

        // VERIFICAÇÃO DA DESCRIÇÃO
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new DadosInvalidosException("Campo descrição inválido");
        }

        if (descricao.trim().length() > 255) {
            throw new DadosInvalidosException("A descrição deve ter no máximo 255 caracteres");
        }

        // VERIFICAÇÃO DO TIPO DE ITEM
        if (tipoItem == null) {
            throw new DadosInvalidosException("Tipo de item não pode ser nulo");
        }

        // VERIFICAÇÃO DO VALOR
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DadosInvalidosException("Valor deve ser maior que zero");
        }
    }
}