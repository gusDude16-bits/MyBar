package br.com.guskau.mybar.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.guskau.mybar.dao.IConta;
import br.com.guskau.mybar.dao.IItemConta;
import br.com.guskau.mybar.dao.IPagamento;
import br.com.guskau.mybar.dao.IUsuario;
import br.com.guskau.mybar.exception.DadosInvalidosException;
import br.com.guskau.mybar.exception.NaoEncontradoException;
import br.com.guskau.mybar.model.Configuracao;
import br.com.guskau.mybar.model.Conta;
import br.com.guskau.mybar.model.ItemConta;
import br.com.guskau.mybar.model.Pagamentos;
import br.com.guskau.mybar.model.ResumoFechamento;
import br.com.guskau.mybar.model.Usuario;
import br.com.guskau.mybar.model.enums.PerfilUsuario;
import br.com.guskau.mybar.model.enums.SexoCliente;
import br.com.guskau.mybar.model.enums.StatusConta;

@Service
public class PagamentosService {

    @Autowired
    private IPagamento pagamentoDao;

    @Autowired
    private IConta contaDao;

    @Autowired
    private IItemConta itemContaDao;

    @Autowired
    private IUsuario usuarioDao;

    @Autowired
    private ConfiguracaoService config;

    private Conta buscarContaValida(Integer idConta) {
        return contaDao.findById(idConta)
                .orElseThrow(() -> new NaoEncontradoException("Conta não encontrada."));
    }

    private Usuario validarGarcomOuAdmin(Integer codigoUsuario, String senha) {
        if (codigoUsuario == null || senha == null || senha.isBlank()) {
            throw new DadosInvalidosException("Código e senha do usuário são obrigatórios.");
        }

        Usuario usuario = usuarioDao.findById(codigoUsuario)
                .orElseThrow(() -> new DadosInvalidosException("Código e/ou senha de usuário inválidos."));

        if (Boolean.FALSE.equals(usuario.isAtivo()) || !usuario.getSenha().equals(senha)) {
            throw new DadosInvalidosException("Código e/ou senha de usuário inválidos.");
        }

        if (usuario.getPerfil() != PerfilUsuario.GARCOM && usuario.getPerfil() != PerfilUsuario.ADMINISTRADOR) {
            throw new DadosInvalidosException("Operação permitida apenas para Garçom ou Administrador.");
        }

        return usuario;
    }

    private Usuario validarAdministrador(Integer codigoAdmin, String senha) {
        if (codigoAdmin == null || senha == null || senha.isBlank()) {
            throw new DadosInvalidosException("Código e senha do administrador são obrigatórios.");
        }

        Usuario admin = usuarioDao.findById(codigoAdmin)
                .orElseThrow(() -> new DadosInvalidosException("Código e/ou senha de administrador inválidos."));

        if (Boolean.FALSE.equals(admin.isAtivo()) || !admin.getSenha().equals(senha)) {
            throw new DadosInvalidosException("Código e/ou senha de administrador inválidos.");
        }

        if (admin.getPerfil() != PerfilUsuario.ADMINISTRADOR) {
            throw new DadosInvalidosException("Apenas um Administrador pode excluir pagamentos.");
        }

        return admin;
    }

    public ResumoFechamento obterResumoFechamento(Integer idConta) {
        Conta conta = buscarContaValida(idConta);
        Configuracao cfg = config.obterConfiguracao();

        BigDecimal valorIngresso = BigDecimal.ZERO;
        if (conta.getClienteCpf() != null && conta.getClienteCpf().getSexo() != null) {
            valorIngresso = (conta.getClienteCpf().getSexo() == SexoCliente.MASCULINO)
                    ? cfg.getValorIngressoMasc()
                    : cfg.getValorIngressoFemin();
        }

        List<ItemConta> itensAtivos = itemContaDao.findByConta_IdAndAtivoTrue(idConta);
        BigDecimal subtotalItens = BigDecimal.ZERO;
        BigDecimal valorGorjeta = BigDecimal.ZERO;

        for (ItemConta item : itensAtivos) {
            if (item.getItemCardapio() != null && item.getItemCardapio().getValor() != null && item.getQuantidade() != null) {
                BigDecimal qtd = BigDecimal.valueOf(item.getQuantidade());
                BigDecimal valorUnitario = item.getItemCardapio().getValor();
                BigDecimal totalItem = valorUnitario.multiply(qtd);

                subtotalItens = subtotalItens.add(totalItem);

                if (item.getItemCardapio().getTipoItem() != null
                        && item.getItemCardapio().getTipoItem().getGorjeta() != null) {
                    BigDecimal percentualGorjeta = item.getItemCardapio().getTipoItem().getGorjeta();
                    BigDecimal gorjetaItem = totalItem
                            .multiply(percentualGorjeta)
                            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                    valorGorjeta = valorGorjeta.add(gorjetaItem);
                }
            }
        }

        BigDecimal valorTotal = valorIngresso.add(subtotalItens).add(valorGorjeta);

        List<Pagamentos> pagamentosAtivos = pagamentoDao.findByConta_IdAndAtivoTrueOrderByIdAsc(idConta);
        BigDecimal totalPago = BigDecimal.ZERO;
        for (Pagamentos p : pagamentosAtivos) {
            totalPago = totalPago.add(p.getValor());
        }

        BigDecimal saldoRestante = valorTotal.subtract(totalPago);

        ResumoFechamento resumo = new ResumoFechamento();
        resumo.setConta(conta);
        resumo.setValorIngresso(valorIngresso);
        resumo.setSubtotalItens(subtotalItens);
        resumo.setValorGorjeta(valorGorjeta);
        resumo.setValorTotal(valorTotal);
        resumo.setTotalPago(totalPago);
        resumo.setSaldoRestante(saldoRestante);
        resumo.setPagamentos(pagamentosAtivos);
        return resumo;
    }

    @Transactional
    public Pagamentos lancarPagamento(Integer idConta, Pagamentos novoPagamento) {
        config.exigirModoAtendimento();

        Conta conta = buscarContaValida(idConta);
        if (conta.getStatus() == StatusConta.FECHADA) {
            throw new DadosInvalidosException("Não é possível lançar pagamento em uma conta já fechada.");
        }

        if (novoPagamento == null || novoPagamento.getValor() == null
                || novoPagamento.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new DadosInvalidosException("O valor do pagamento deve ser maior que zero.");
        }

        Integer codigoGarcom = (novoPagamento.getGarcomLancamento() != null) ? novoPagamento.getGarcomLancamento().getCodigo() : null;
        Usuario garcom = validarGarcomOuAdmin(codigoGarcom, novoPagamento.getSenhaUsuario());

        novoPagamento.setConta(conta);
        novoPagamento.setGarcomLancamento(garcom);
        novoPagamento.setData(LocalDate.now());
        novoPagamento.setHora(LocalTime.now().withSecond(0).withNano(0));
        novoPagamento.setAtivo(true);

        return pagamentoDao.save(novoPagamento);
    }

    @Transactional
    public void excluirPagamento(Integer idPagamento, Integer codigoAdmin, String senhaAdmin) {
        config.exigirModoAtendimento();

        Pagamentos pagamento = pagamentoDao.findById(idPagamento)
                .orElseThrow(() -> new NaoEncontradoException("Pagamento não encontrado."));

        if (pagamento.getConta().getStatus() == StatusConta.FECHADA) {
            throw new DadosInvalidosException("Não é possível excluir pagamentos de uma conta já fechada.");
        }

        Usuario admin = validarAdministrador(codigoAdmin, senhaAdmin);

        pagamento.setAtivo(false);
        pagamento.setAdministradorExclusao(admin);
        pagamentoDao.save(pagamento);
    }

    @Transactional
    public Conta concluirFechamento(Integer idConta, Integer codigoGarcom, String senhaGarcom) {
        config.exigirModoAtendimento();

        Conta conta = buscarContaValida(idConta);
        if (conta.getStatus() == StatusConta.FECHADA) {
            throw new DadosInvalidosException("Esta conta já está fechada.");
        }

        validarGarcomOuAdmin(codigoGarcom, senhaGarcom);

        ResumoFechamento resumo = obterResumoFechamento(idConta);
        BigDecimal valorTotal = resumo.getValorTotal();
        BigDecimal totalPago = resumo.getTotalPago();

        if (totalPago.compareTo(valorTotal) != 0) {
            throw new DadosInvalidosException(
                "O total pago (R$ " + totalPago + ") deve ser igual ao valor total da conta (R$ " + valorTotal + ")."
            );
        }

        conta.setStatus(StatusConta.FECHADA);
        conta.setDataFechamento(LocalDateTime.now().withSecond(0).withNano(0));
        conta.setValorIngresso(resumo.getValorIngresso());
        conta.setValorGorjeta(resumo.getValorGorjeta());
        conta.setValorTotal(resumo.getValorTotal());
        return contaDao.save(conta);
    }
}