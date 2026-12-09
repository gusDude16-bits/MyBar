const API_BASE = window.location.port === '8080' ? '' : 'http://localhost:8080';
const API_RELATORIO = `${API_BASE}/relatorios/contas`;

document.addEventListener('DOMContentLoaded', () => {
    const hoje = new Date().toISOString().split('T')[0];
    document.getElementById('data-inicio').value = hoje;
    document.getElementById('data-fim').value = hoje;

    document.getElementById('form-filtro-relatorio').addEventListener('submit', async (e) => {
        e.preventDefault();
        await gerarRelatorio();
    });
});

async function gerarRelatorio() {
    const dataInicio = document.getElementById('data-inicio').value;
    const dataFim = document.getElementById('data-fim').value;

    try {
        const resp = await fetch(`${API_RELATORIO}?dataInicio=${dataInicio}&dataFim=${dataFim}`);
        const contentType = resp.headers.get('content-type') || '';

        if (!resp.ok) {
            if (contentType.includes('application/json')) {
                const err = await resp.json();
                throw new Error(err.message || err.erro || `Erro ${resp.status} ao gerar relatório.`);
            }
            const textoErro = await resp.text();
            console.error('Resposta não-JSON do servidor:', textoErro);
            throw new Error(`Erro HTTP ${resp.status} em ${API_RELATORIO}. Verifique o console.`);
        }

        if (!contentType.includes('application/json')) {
            throw new Error('O servidor retornou HTML em vez de JSON. Verifique se a API está rodando na porta 8080.');
        }

        const dados = await resp.json();
        renderizarRelatorio(dados);
        document.getElementById('alert-container').innerHTML = '';
    } catch (error) {
        exibirAlerta(error.message, 'danger');
    }
}

function renderizarRelatorio(dados) {
    document.getElementById('painel-resultado').classList.remove('d-none');
    document.getElementById('btn-imprimir').disabled = false;

    document.getElementById('res-total-contas').textContent = dados.totalContas ?? 0;
    document.getElementById('res-ticket-medio').textContent = formatarMoeda(dados.ticketMedio);
    document.getElementById('res-faturamento-total').textContent = formatarMoeda(dados.faturamentoTotal);

    const tbodyDetalhamento = document.getElementById('tabela-detalhamento');
    let linhasDetalhamento = `
        <tr>
            <td>Entrada (ingressos)</td>
            <td class="text-end">${formatarMoeda(dados.totalIngressos)}</td>
        </tr>
    `;

    if (dados.totaisPorTipoItem) {
        dados.totaisPorTipoItem.forEach(item => {
            linhasDetalhamento += `
                <tr>
                    <td>${item.descricao}</td>
                    <td class="text-end">${formatarMoeda(item.valor)}</td>
                </tr>
            `;
        });
    }

    linhasDetalhamento += `
        <tr>
            <td>Gorjetas</td>
            <td class="text-end">${formatarMoeda(dados.totalGorjetas)}</td>
        </tr>
    `;
    tbodyDetalhamento.innerHTML = linhasDetalhamento;

    const tbodyPagamentos = document.getElementById('tabela-pagamentos');
    let linhasPagamentos = '';

    if (dados.totaisPorFormaPagamento) {
        dados.totaisPorFormaPagamento.forEach(pg => {
            linhasPagamentos += `
                <tr>
                    <td>${pg.descricao}</td>
                    <td class="text-end">${formatarMoeda(pg.valor)}</td>
                </tr>
            `;
        });
    }
    tbodyPagamentos.innerHTML = linhasPagamentos;
}

function formatarMoeda(valor) {
    const numero = Number(valor ?? 0);
    return numero.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

function exibirAlerta(mensagem, tipo = 'info') {
    document.getElementById('alert-container').innerHTML = `
        <div class="alert alert-${tipo} mb-5" role="alert">
            ${mensagem}
        </div>
    `;
}