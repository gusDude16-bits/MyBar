package br.com.guskau.mybar.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.guskau.mybar.dao.IConta;
import br.com.guskau.mybar.dao.IPagamento;
import br.com.guskau.mybar.dao.ITipoItem;
import br.com.guskau.mybar.exception.DadosInvalidosException;
import br.com.guskau.mybar.model.Conta;
import br.com.guskau.mybar.model.ItemTotalRelatorio;
import br.com.guskau.mybar.model.Pagamentos;
import br.com.guskau.mybar.model.RelatorioContasResponse;
import br.com.guskau.mybar.model.TipoItem;

@Service
public class RelatorioService {

    @Autowired
    private IConta contaDao;

    @Autowired
    private IPagamento pagamentoDao;

    @Autowired
    private ITipoItem tipoItemDao;

    public RelatorioContasResponse gerarRelatorioPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
    	LocalDateTime inicioPeriodo = dataInicio.atStartOfDay();
        LocalDateTime fimPeriodo = dataFim.atTime(LocalTime.MAX);
        
        if (dataInicio == null || dataFim == null) {
            throw new DadosInvalidosException("As datas inicial e final do período são obrigatórias.");
        }
        if (dataInicio.isAfter(dataFim)) {
            throw new DadosInvalidosException("A data inicial não pode ser posterior à data final.");
        }

        List<Conta> contas = contaDao.findContasFechadasPorPeriodo(inicioPeriodo, fimPeriodo);
        List<Pagamentos> pagamentos = pagamentoDao.findPagamentosAtivosPorPeriodo(inicioPeriodo, fimPeriodo);
        List<TipoItem> tiposItens = tipoItemDao.findAll();

        long totalContas = contas.size();
        BigDecimal faturamentoTotal = BigDecimal.ZERO;
        BigDecimal totalIngressos = BigDecimal.ZERO;
        BigDecimal totalGorjetas = BigDecimal.ZERO;

        for (Conta c : contas) {
            if (c.getValorTotal() != null) {
                faturamentoTotal = faturamentoTotal.add(c.getValorTotal());
            }
            if (c.getValorIngresso() != null) {
                totalIngressos = totalIngressos.add(c.getValorIngresso());
            }
            if (c.getValorGorjeta() != null) {
                totalGorjetas = totalGorjetas.add(c.getValorGorjeta());
            }
        }

        BigDecimal ticketMedio = totalContas > 0
                ? faturamentoTotal.divide(BigDecimal.valueOf(totalContas), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Lista com todos os Tipos de Itens cadastrados
        List<ItemTotalRelatorio> totaisPorTipoItem = new ArrayList<>();
        for (TipoItem tipo : tiposItens) {
            totaisPorTipoItem.add(new ItemTotalRelatorio(tipo.getDescricao(), BigDecimal.ZERO));
        }

        // TODO: Após merge de ItensConta, percorrer os itens ativos das contas fechadas no período
        // e somar (ic.quantidade * ic.item.valor) no ItemTotalRelatorio correspondente ao tipoItem.

        // Lista de formas de pagamento 
        List<ItemTotalRelatorio> totaisPorFormaPagamento = new ArrayList<>();
        ItemTotalRelatorio totalEspecie = new ItemTotalRelatorio("Dinheiro (Espécie)", BigDecimal.ZERO);
        ItemTotalRelatorio totalDebito = new ItemTotalRelatorio("Débito", BigDecimal.ZERO);
        ItemTotalRelatorio totalCredito = new ItemTotalRelatorio("Crédito", BigDecimal.ZERO);
        ItemTotalRelatorio totalPix = new ItemTotalRelatorio("Pix", BigDecimal.ZERO);

        for (Pagamentos p : pagamentos) {
            if (p.getForma() != null && p.getValor() != null) {
                switch (p.getForma().name()) {
                    case "ESPECIE":
                        totalEspecie.setValor(totalEspecie.getValor().add(p.getValor()));
                        break;
                    case "DEBITO":
                        totalDebito.setValor(totalDebito.getValor().add(p.getValor()));
                        break;
                    case "CREDITO":
                        totalCredito.setValor(totalCredito.getValor().add(p.getValor()));
                        break;
                    case "PIX":
                        totalPix.setValor(totalPix.getValor().add(p.getValor()));
                        break;
                    default:
                        break;
                }
            }
        }

        totaisPorFormaPagamento.add(totalEspecie);
        totaisPorFormaPagamento.add(totalDebito);
        totaisPorFormaPagamento.add(totalCredito);
        totaisPorFormaPagamento.add(totalPix);

        RelatorioContasResponse response = new RelatorioContasResponse();
        response.setDataInicio(inicioPeriodo);
        response.setDataFim(fimPeriodo);
        response.setTotalContas(totalContas);
        response.setTicketMedio(ticketMedio);
        response.setFaturamentoTotal(faturamentoTotal);
        response.setTotalIngressos(totalIngressos);
        response.setTotaisPorTipoItem(totaisPorTipoItem);
        response.setTotalGorjetas(totalGorjetas);
        response.setTotaisPorFormaPagamento(totaisPorFormaPagamento);

        return response;
    }
}