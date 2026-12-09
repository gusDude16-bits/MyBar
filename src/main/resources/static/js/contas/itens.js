const params = new URLSearchParams(window.location.search);
const contaId = params.get("id") || params.get("contaId");

const tituloConta = document.querySelector("#titulo-conta");
const infoCliente = document.querySelector("#info-cliente");
const secaoLancarItem = document.querySelector("#secao-lancar-item");
const formItemConta = document.querySelector("#form-item-conta");
const inputCodigoItem = document.querySelector("#codigo-item");
const inputDescricaoItem = document.querySelector("#descricao-item");
const inputValorUnitarioItem = document.querySelector("#valor-unitario-item");
const inputQuantidade = document.querySelector("#quantidade-item");
const inputCodGarcom = document.querySelector("#cod-garcom-item");
const inputSenhaGarcom = document.querySelector("#senha-garcom-item");
const subtotalConsumo = document.querySelector("#subtotal-consumo");
const corpoItensConta = document.querySelector("#corpo-itens-conta");

const API_BASE = "http://localhost:8080";
let itensCardapioCache = [];

function formatarMoeda(valor) {
    const num = Number(valor ?? 0);
    return "R$ " + num.toFixed(2).replace(".", ",");
}

function obterStatusItem(item) {
    if (item.dataHoraEntregaBar) return "Entregue";
    if (item.dataHoraEntregaCozinha) return "Pronto / Entregue Cozinha";
    if (item.dataHoraRecebimentoCozinha || item.dataHoraRecebimentoBar) return "Recebido";
    return "Solicitado";
}

function preencherDadosItemPorCodigo() {
    const codigoDigitado = Number(inputCodigoItem.value);

    if (!codigoDigitado) {
        inputDescricaoItem.value = "";
        inputValorUnitarioItem.value = "";
        return;
    }

    const itemEncontrado = itensCardapioCache.find(
        item => Number(item.codigo) === codigoDigitado && item.ativo !== false
    );

    if (itemEncontrado) {
        inputDescricaoItem.value = itemEncontrado.descricao || "";
        inputValorUnitarioItem.value = formatarMoeda(itemEncontrado.valor);
    } else {
        inputDescricaoItem.value = "";
        inputValorUnitarioItem.value = "";
    }
}

inputCodigoItem.addEventListener("input", preencherDadosItemPorCodigo);
inputCodigoItem.addEventListener("change", preencherDadosItemPorCodigo);

async function carregarConta() {
    if (!contaId) {
        tituloConta.textContent = "Itens da Conta";
        infoCliente.textContent = "Conta não informada na URL (?id=...).";
        if (secaoLancarItem) secaoLancarItem.style.display = "none";
        return;
    }

    try {
        const resposta = await fetch(`${API_BASE}/contas/${contaId}`);
        if (!resposta.ok) {
            infoCliente.textContent = "Não foi possível carregar os dados da conta.";
            return;
        }

        const conta = await resposta.json();
        const numeroConta = conta.numero ?? conta.id;
        const nomeCliente = conta.cliente_cpf?.nome || conta.clienteCpf?.nome || "Cliente";
        const cpfCliente = conta.cliente_cpf?.cpf || conta.clienteCpf?.cpf || "";

        tituloConta.textContent = `Itens da Conta #${numeroConta}`;
        infoCliente.textContent = `Cliente: ${nomeCliente}${cpfCliente ? ` — CPF: ${cpfCliente}` : ""} — Status: ${conta.status || ""}`;

        if (conta.status && conta.status !== "ABERTA" && secaoLancarItem) {
            secaoLancarItem.style.display = "none";
        }
    } catch (erro) {
        console.error("Erro ao carregar conta:", erro);
        infoCliente.textContent = "Erro de conexão ao carregar a conta.";
    }
}

async function carregarCardapio() {
    try {
        const resposta = await fetch(`${API_BASE}/itens-cardapio`);
        if (resposta.ok) {
            itensCardapioCache = await resposta.json();
        }
    } catch (erro) {
        console.error("Erro ao carregar itens do cardápio:", erro);
    }
}

function desenharTabelaItens(itens) {
    corpoItensConta.replaceChildren();
    let totalGeral = 0;

    itens.forEach(item => {
        const tr = document.createElement("tr");

        const descricaoItem = item.itemCardapio?.descricao || `Item #${item.itemCardapio?.codigo ?? ""}`;
        const qtd = Number(item.quantidade ?? 0);
        const valorUnit = Number(item.itemCardapio?.valor ?? 0);
        const subtotalItem = qtd * valorUnit;
        totalGeral += subtotalItem;

        const nomeGarcom = item.quemLancou?.nome || item.quemLancou?.codigo || "-";
        const statusTexto = obterStatusItem(item);

        const tdItem = document.createElement("td");
        tdItem.textContent = descricaoItem;

        const tdQtd = document.createElement("td");
        tdQtd.textContent = qtd;

        const tdValorUnit = document.createElement("td");
        tdValorUnit.textContent = formatarMoeda(valorUnit);

        const tdSubtotal = document.createElement("td");
        tdSubtotal.textContent = formatarMoeda(subtotalItem);

        const tdStatus = document.createElement("td");
        tdStatus.textContent = statusTexto;

        const tdGarcom = document.createElement("td");
        tdGarcom.textContent = nomeGarcom;

        const tdCancelar = document.createElement("td");
        const btnCancelar = document.createElement("button");
        btnCancelar.type = "button";
        btnCancelar.className = "btn btn-sm btn-outline-warning";
        btnCancelar.textContent = "Cancelar";
        btnCancelar.addEventListener("click", () => cancelarItem(item.id));
        tdCancelar.append(btnCancelar);

        tr.append(tdItem, tdQtd, tdValorUnit, tdSubtotal, tdStatus, tdGarcom, tdCancelar);
        corpoItensConta.append(tr);
    });

    if (subtotalConsumo) {
        subtotalConsumo.textContent = `Subtotal: ${formatarMoeda(totalGeral)}`;
    }
}

async function carregarItensConta() {
    if (!contaId) return;

    try {
        const resposta = await fetch(`${API_BASE}/itens-conta?contaId=${encodeURIComponent(contaId)}`);
        if (resposta.ok) {
            const itens = await resposta.json();
            desenharTabelaItens(itens);
        } else {
            alert("Erro ao carregar itens da conta. Status: " + resposta.status);
        }
    } catch (erro) {
        console.error("Erro ao carregar itens da conta:", erro);
    }
}

async function cancelarItem(idItem) {
    if (!confirm("Deseja realmente cancelar/remover este item da conta?")) return;

    const adminCodigo = prompt("Informe o código do Administrador:");
    if (!adminCodigo) return;

    const adminSenha = prompt("Informe a senha do Administrador:");
    if (!adminSenha) return;

    try {
        const query = new URLSearchParams({
            adminCodigo: adminCodigo.trim(),
            adminSenha: adminSenha
        });

        const resposta = await fetch(`${API_BASE}/itens-conta/${idItem}?${query.toString()}`, {
            method: "DELETE"
        });

        if (resposta.ok || resposta.status === 204) {
            alert("Item removido com sucesso!");
            carregarItensConta();
        } else {
            const erro = await resposta.json().catch(() => ({}));
            alert(erro.mensagem || "Erro ao remover o item.");
        }
    } catch (erro) {
        console.error("Erro ao remover item:", erro);
        alert("Erro de conexão ao remover o item.");
    }
}

formItemConta.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    if (!formItemConta.checkValidity()) {
        formItemConta.reportValidity();
        return;
    }

    const codigoItem = Number(inputCodigoItem.value);
    const itemValido = itensCardapioCache.find(
        item => Number(item.codigo) === codigoItem && item.ativo !== false
    );

    if (!itemValido) {
        alert("Item do cardápio não encontrado ou inativo para o código informado.");
        inputCodigoItem.focus();
        return;
    }

    const payload = {
        conta: { id: Number(contaId) },
        itemCardapio: { codigo: codigoItem },
        quantidade: Number(inputQuantidade.value),
        quemLancou: {
            codigo: Number(inputCodGarcom.value),
            senha: inputSenhaGarcom.value
        }
    };

    try {
        const resposta = await fetch(`${API_BASE}/itens-conta`, {
            method: "POST",
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify(payload)
        });

        if (resposta.ok) {
            alert("Item lançado na conta com sucesso!");
            inputCodigoItem.value = "";
            inputDescricaoItem.value = "";
            inputValorUnitarioItem.value = "";
            inputQuantidade.value = "1";
            inputSenhaGarcom.value = "";
            carregarItensConta();
        } else {
            const erro = await resposta.json().catch(() => ({}));
            alert(erro.mensagem || "Erro ao lançar item na conta.");
        }
    } catch (erro) {
        console.error("Erro ao lançar item:", erro);
        alert("Erro de conexão com o servidor.");
    }
});

(async function inicializar() {
    await carregarConta();
    await carregarCardapio();
    await carregarItensConta();
})();