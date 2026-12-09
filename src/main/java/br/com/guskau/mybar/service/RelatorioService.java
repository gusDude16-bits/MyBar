package br.com.guskau.mybar.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.guskau.mybar.dao.IConta;
import br.com.guskau.mybar.dao.IItemConta;
import br.com.guskau.mybar.dao.IPagamento;
import br.com.guskau.mybar.dao.ITipoItem;
import br.com.guskau.mybar.exception.DadosInvalidosException;
import br.com.guskau.mybar.model.Conta;
import br.com.guskau.mybar.model.ItemConta;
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

    @Autowired
    private IItemConta itemContaDao;

    public RelatorioContasResponse gerarRelatorioPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            throw new DadosInvalidosException("As datas inicial e final do período são obrigatórias.");
        }
        if (dataInicio.isAfter(dataFim)) {
            throw new DadosInvalidosException("A data inicial não pode ser posterior à data final.");
        }

        LocalDateTime inicioPeriodo = dataInicio.atStartOfDay();
        LocalDateTime fimPeriodo = dataFim.atTime(LocalTime.MAX);

        List<Conta> contas = contaDao.findContasFechadasPorPeriodo(inicioPeriodo, fimPeriodo);
        List<Pagamentos> pagamentos = pagamentoDao.findPagamentosAtivosPorPeriodo(inicioPeriodo, fimPeriodo);
        List<TipoItem> tiposItens = tipoItemDao.findAll();

        long totalContas = contas.size();
        BigDecimal faturamentoTotal = BigDecimal.ZERO;
        BigDecimal totalIngressos = BigDecimal.ZERO;
        BigDecimal totalGorjetas = BigDecimal.ZERO;

        // Mapa indexado pelo código do TipoItem para acumular os valores dos itens consumidos
        Map<Integer, ItemTotalRelatorio> mapaPorTipoItem = new LinkedHashMap<>();
        for (TipoItem tipo : tiposItens) {
            mapaPorTipoItem.put(tipo.getCodigo(), new ItemTotalRelatorio(tipo.getDescricao(), BigDecimal.ZERO));
        }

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

            List<ItemConta> itensAtivos = itemContaDao.findByConta_IdAndAtivoTrue(c.getId());
            for (ItemConta ic : itensAtivos) {
                if (ic.getItemCardapio() != null
                        && ic.getItemCardapio().getValor() != null
                        && ic.getQuantidade() != null
                        && ic.getItemCardapio().getTipoItem() != null) {

                    BigDecimal subtotalItem = ic.getItemCardapio().getValor()
                            .multiply(BigDecimal.valueOf(ic.getQuantidade()));

                    TipoItem tipo = ic.getItemCardapio().getTipoItem();
                    ItemTotalRelatorio linhaRelatorio = mapaPorTipoItem.computeIfAbsent(
                            tipo.getCodigo(),
                            k -> new ItemTotalRelatorio(tipo.getDescricao(), BigDecimal.ZERO)
                    );
                    linhaRelatorio.setValor(linhaRelatorio.getValor().add(subtotalItem));
                }
            }
        }

        BigDecimal ticketMedio = totalContas > 0
                ? faturamentoTotal.divide(BigDecimal.valueOf(totalContas), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        List<ItemTotalRelatorio> totaisPorTipoItem = new ArrayList<>(mapaPorTipoItem.values());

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