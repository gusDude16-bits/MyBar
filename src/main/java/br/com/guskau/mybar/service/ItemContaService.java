package br.com.guskau.mybar.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.guskau.mybar.dao.IConta;
import br.com.guskau.mybar.dao.IItemCardapio;
import br.com.guskau.mybar.dao.IItemConta;
import br.com.guskau.mybar.dao.IUsuario;
import br.com.guskau.mybar.exception.DadosInvalidosException;
import br.com.guskau.mybar.exception.NaoEncontradoException;
import br.com.guskau.mybar.exception.RequisicaoInvalidaException;
import br.com.guskau.mybar.model.Conta;
import br.com.guskau.mybar.model.ItemCardapio;
import br.com.guskau.mybar.model.ItemConta;
import br.com.guskau.mybar.model.Usuario;
import br.com.guskau.mybar.model.enums.PerfilUsuario;
import br.com.guskau.mybar.model.enums.StatusConta;

@Service
public class ItemContaService {

    private final IItemConta itemContaRepository;
    private final IConta contaRepository;
    private final IItemCardapio itemCardapioRepository;
    private final IUsuario usuarioRepository;

    public ItemContaService(
            IItemConta itemContaRepository,
            IConta contaRepository,
            IItemCardapio itemCardapioRepository,
            IUsuario usuarioRepository) {
        this.itemContaRepository = itemContaRepository;
        this.contaRepository = contaRepository;
        this.itemCardapioRepository = itemCardapioRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<ItemConta> pesquisar(Integer contaId) {
        if (contaId == null) {
            return itemContaRepository.findByAtivoTrue();
        }
        return itemContaRepository.findByConta_IdAndAtivoTrue(contaId);
    }

    public ItemConta buscarPorId(Integer id) {
        if (id == null) {
            throw new DadosInvalidosException("ID do item da conta não pode ser nulo");
        }

        return itemContaRepository.findById(id)
                .filter(item -> Boolean.TRUE.equals(item.getAtivo()))
                .orElseThrow(() -> new NaoEncontradoException(
                        "Item da conta não encontrado para o ID: " + id
                ));
    }

    private Conta buscarContaAberta(Conta conta) {
        if (conta == null || conta.getId() == null) {
            throw new DadosInvalidosException("ID da conta não pode ser nulo");
        }

        Conta contaPersistida = contaRepository.findById(conta.getId())
                .orElseThrow(() -> new NaoEncontradoException(
                        "Conta não encontrada para o ID: " + conta.getId()
                ));

        if (contaPersistida.getStatus() != StatusConta.ABERTA) {
            throw new RequisicaoInvalidaException("Conta não está aberta");
        }

        return contaPersistida;
    }

    private ItemCardapio buscarItemCardapioAtivo(ItemCardapio itemCardapio) {
        if (itemCardapio == null || itemCardapio.getCodigo() == null) {
            throw new DadosInvalidosException("Código do item do cardápio não pode ser nulo");
        }

        ItemCardapio itemPersistido = itemCardapioRepository.findById(itemCardapio.getCodigo())
                .orElseThrow(() -> new NaoEncontradoException(
                        "Item do cardápio não encontrado para o código: " + itemCardapio.getCodigo()
                ));

        if (Boolean.FALSE.equals(itemPersistido.getAtivo())) {
            throw new DadosInvalidosException("Item do cardápio está inativo");
        }

        return itemPersistido;
    }

    private Usuario validarUsuarioComSenha(Usuario usuarioInformado, String mensagemErroUsuario) {
        if (usuarioInformado == null || usuarioInformado.getCodigo() == null) {
            throw new DadosInvalidosException("Código do usuário não pode ser nulo");
        }

        if (usuarioInformado.getSenha() == null || usuarioInformado.getSenha().isBlank()) {
            throw new DadosInvalidosException("Senha do usuário é obrigatória");
        }

        Usuario usuarioPersistido = usuarioRepository.findById(usuarioInformado.getCodigo())
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new NaoEncontradoException(mensagemErroUsuario));

        if (!usuarioPersistido.getSenha().equals(usuarioInformado.getSenha())) {
            throw new DadosInvalidosException("Senha inválida");
        }

        return usuarioPersistido;
    }

    private Usuario validarAdministrador(Integer adminCodigo, String adminSenha) {
        Usuario adminInformado = new Usuario();
        adminInformado.setCodigo(adminCodigo);
        adminInformado.setSenha(adminSenha);

        Usuario adminPersistido = validarUsuarioComSenha(
                adminInformado,
                "Administrador não encontrado ou inativo"
        );

        if (adminPersistido.getPerfil() != PerfilUsuario.ADMINISTRADOR) {
            throw new RequisicaoInvalidaException("Apenas administrador pode realizar esta operação");
        }

        return adminPersistido;
    }

    private void validarQuantidade(Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new DadosInvalidosException("Quantidade deve ser maior que zero");
        }
    }

    @Transactional
    public ItemConta incluir(ItemConta itemConta) {
        if (itemConta == null) {
            throw new DadosInvalidosException("Item da conta não pode ser nulo");
        }

        validarQuantidade(itemConta.getQuantidade());
        Conta contaPersistida = buscarContaAberta(itemConta.getConta());
        ItemCardapio itemPersistido = buscarItemCardapioAtivo(itemConta.getItemCardapio());
        Usuario garcomPersistido = validarUsuarioComSenha(
                itemConta.getQuemLancou(),
                "Garçom não encontrado ou inativo"
        );

        itemConta.setId(null);
        itemConta.setConta(contaPersistida);
        itemConta.setItemCardapio(itemPersistido);
        itemConta.setQuemLancou(garcomPersistido);
        itemConta.setQuemRemoveu(null);
        itemConta.setAtivo(Boolean.TRUE);
        itemConta.setDataHoraSolicitacao(LocalDateTime.now());
        itemConta.setDataHoraRecebimentoCozinha(null);
        itemConta.setDataHoraEntregaCozinha(null);
        itemConta.setDataHoraRecebimentoBar(null);
        itemConta.setDataHoraEntregaBar(null);

        return itemContaRepository.save(itemConta);
    }

    @Transactional
    public ItemConta alterar(Integer id, ItemConta dadosAtualizados, Integer adminCodigo, String adminSenha) {
        if (dadosAtualizados == null) {
            throw new DadosInvalidosException("Dados do item da conta não podem ser nulos");
        }

        validarQuantidade(dadosAtualizados.getQuantidade());
        ItemConta existente = buscarPorId(id);

        if (existente.getConta().getStatus() != StatusConta.ABERTA) {
            throw new RequisicaoInvalidaException("Não é possível alterar item de conta fechada");
        }

        validarAdministrador(adminCodigo, adminSenha);

        existente.setQuantidade(dadosAtualizados.getQuantidade());
        return itemContaRepository.save(existente);
    }

    @Transactional
    public void excluir(Integer id, Integer adminCodigo, String adminSenha) {
        ItemConta existente = buscarPorId(id);

        if (existente.getConta().getStatus() != StatusConta.ABERTA) {
            throw new RequisicaoInvalidaException("Não é possível remover item de conta fechada");
        }

        Usuario adminPersistido = validarAdministrador(adminCodigo, adminSenha);

        existente.setQuemRemoveu(adminPersistido);
        existente.setAtivo(Boolean.FALSE);
        itemContaRepository.save(existente);
    }

    @Transactional
    public ItemConta receberCozinha(Integer id, Integer usuarioCodigo, String usuarioSenha) {
        ItemConta item = buscarPorId(id);

        Usuario usuarioInformado = new Usuario();
        usuarioInformado.setCodigo(usuarioCodigo);
        usuarioInformado.setSenha(usuarioSenha);
        Usuario cozinheiro = validarUsuarioComSenha(usuarioInformado, "Usuário da cozinha não encontrado ou inativo");

        if (cozinheiro.getPerfil() != PerfilUsuario.COZINHA) {
            throw new RequisicaoInvalidaException("Apenas funcionários da cozinha podem executar esta ação.");
        }

        if (item.getItemCardapio().getTipoItem() == null
                || !Boolean.TRUE.equals(item.getItemCardapio().getTipoItem().getCozinha())) {
            throw new RequisicaoInvalidaException("Item não é de cozinha");
        }

        if (item.getDataHoraRecebimentoCozinha() != null) {
            throw new RequisicaoInvalidaException("Item já recebido pela cozinha");
        }

        item.setDataHoraRecebimentoCozinha(LocalDateTime.now());
        return itemContaRepository.save(item);
    }

    @Transactional
    public ItemConta entregarCozinha(Integer id, Integer usuarioCodigo, String usuarioSenha) {
        ItemConta item = buscarPorId(id);

        Usuario usuarioInformado = new Usuario();
        usuarioInformado.setCodigo(usuarioCodigo);
        usuarioInformado.setSenha(usuarioSenha);
        
        Usuario cozinheiro = validarUsuarioComSenha(usuarioInformado, "Usuário da cozinha não encontrado ou inativo");

        if (cozinheiro.getPerfil() != PerfilUsuario.COZINHA) {
            throw new RequisicaoInvalidaException("Apenas funcionários da cozinha podem executar esta ação.");
        }

        if (item.getDataHoraRecebimentoCozinha() == null) {
            throw new RequisicaoInvalidaException("Item ainda não foi recebido pela cozinha");
        }

        if (item.getDataHoraEntregaCozinha() != null) {
            throw new RequisicaoInvalidaException("Item já entregue pela cozinha");
        }

        item.setDataHoraEntregaCozinha(LocalDateTime.now());
        return itemContaRepository.save(item);
    }

    @Transactional
    public ItemConta receberBar(Integer id) {
        ItemConta item = buscarPorId(id);

        if (item.getItemCardapio().getTipoItem() != null
                && Boolean.TRUE.equals(item.getItemCardapio().getTipoItem().getCozinha())) {
            throw new RequisicaoInvalidaException("Item pertence à cozinha");
        }

        if (item.getDataHoraRecebimentoBar() != null) {
            throw new RequisicaoInvalidaException("Item já recebido no bar/balcão");
        }

        item.setDataHoraRecebimentoBar(LocalDateTime.now());
        return itemContaRepository.save(item);
    }

    @Transactional
    public ItemConta entregarBar(Integer id, Integer garcomCodigo, Integer atendenteCodigo, String atendenteSenha) {
        ItemConta item = buscarPorId(id);

        boolean isCozinha = item.getItemCardapio().getTipoItem() != null
                && Boolean.TRUE.equals(item.getItemCardapio().getTipoItem().getCozinha());

        if (isCozinha && item.getDataHoraEntregaCozinha() == null) {
            throw new RequisicaoInvalidaException("Item da cozinha ainda não foi entregue para retirada");
        }

        if (!isCozinha && item.getDataHoraRecebimentoBar() == null) {
            throw new RequisicaoInvalidaException("Item ainda não foi recebido no bar/balcão");
        }

        if (item.getDataHoraEntregaBar() != null) {
            throw new RequisicaoInvalidaException("Item já entregue");
        }

        if (garcomCodigo == null) {
            throw new DadosInvalidosException("Código do garçom é obrigatório");
        }

        Usuario garcom = usuarioRepository.findById(garcomCodigo)
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new NaoEncontradoException("Garçom não encontrado ou inativo"));

        if (garcom.getPerfil() != PerfilUsuario.GARCOM) {
            throw new RequisicaoInvalidaException("Usuário informado não possui perfil de Garçom");
        }

        Usuario atendenteInformado = new Usuario();
        atendenteInformado.setCodigo(atendenteCodigo);
        atendenteInformado.setSenha(atendenteSenha);

        Usuario atendente = validarUsuarioComSenha(
                atendenteInformado,
                "Atendente não encontrado ou inativo"
        );

        if (atendente.getPerfil() != PerfilUsuario.ATENDENTE_BALCAO) {
            throw new RequisicaoInvalidaException("Usuário informado não possui perfil de Atendente");
        }

        item.setDataHoraEntregaBar(LocalDateTime.now());
        return itemContaRepository.save(item);
    }
}