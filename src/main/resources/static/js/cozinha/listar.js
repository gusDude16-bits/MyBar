const API_BASE = "http://localhost:8080";

const alertContainer = document.querySelector("#alert-container");
const formPesquisa = document.querySelector("#form-pesquisa-cozinha");
const filtroConta = document.querySelector("#filtro-conta");
const filtroStatus = document.querySelector("#filtro-status");
const btnLimpar = document.querySelector("#btn-limpar");
const tabelaCozinha = document.querySelector("#tabela-cozinha");

// Adicionando as referências aos novos campos
const filtroUsuario = document.querySelector("#filtro-usuario");
const filtroSenha = document.querySelector("#filtro-senha");

let itensCozinha = [];

function mostrarAlerta(mensagem, tipo = "warning") {
    if (!alertContainer) {
        alert(mensagem);
        return;
    }
    alertContainer.innerHTML = `
        <div class="alert alert-${tipo} alert-dismissible fade show" role="alert">
            ${mensagem}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Fechar"></button>
        </div>
    `;
}

function formatarDataHora(valor) {
    if (!valor) return "-";
    const data = new Date(valor);
    if (Number.isNaN(data.getTime())) return String(valor);
    const dia = String(data.getDate()).padStart(2, "0");
    const mes = String(data.getMonth() + 1).padStart(2, "0");
    const ano = data.getFullYear();
    const hora = String(data.getHours()).padStart(2, "0");
    const min = String(data.getMinutes()).padStart(2, "0");
    return `${dia}/${mes}/${ano} ${hora}:${min}`;
}

function obterStatus(item) {
    if (item.dataHoraEntregaCozinha) return "Entregue";
    if (item.dataHoraRecebimentoCozinha) return "Recebido";
    return "Solicitado";
}

function obterDataHoraExibicao(item) {
    return (
        item.dataHoraEntregaCozinha ||
        item.dataHoraRecebimentoCozinha ||
        item.dataHoraSolicitacao
    );
}

function filtrarPedidos() {
    const numConta = filtroConta.value.trim();
    const statusSelecionado = filtroStatus.value;

    return itensCozinha.filter(item => {
        const contaObj = item.conta || {};
        const numeroExibido = String(contaObj.numero ?? contaObj.id ?? "");
        const statusItem = obterStatus(item);

        const bateConta = !numConta || numeroExibido === numConta;
        const bateStatus = !statusSelecionado || statusItem === statusSelecionado;

        return bateConta && bateStatus;
    });
}

async function acionarComando(idItem, comando) {
    // Pega os valores das credenciais
    const codigoUser = filtroUsuario.value;
    const senhaUser = filtroSenha.value;

    // Valida se o usuário preencheu antes de enviar
    if (!codigoUser || !senhaUser) {
        mostrarAlerta("Por favor, preencha seu código e senha antes de executar a ação.", "warning");
        return;
    }

    try {
        // Adiciona os parâmetros na URL
        const url = `${API_BASE}/itens-conta/${idItem}/cozinha/${comando}?usuarioCodigo=${codigoUser}&usuarioSenha=${senhaUser}`;

        const resp = await fetch(url, {
            method: "PUT",
            headers: { "Content-Type": "application/json" }
        });

        if (resp.ok) {
            const msg = comando === "receber"
                ? `Pedido #${idItem} marcado como Recebido.`
                : `Pedido #${idItem} marcado como Entregue.`;
            mostrarAlerta(msg, "success");
            await carregarPedidosCozinha();
        } else {
            const erro = await resp.json().catch(() => ({}));
            mostrarAlerta(erro.mensagem || `Não foi possível executar ${comando}.`, "danger");
        }
    } catch (e) {
        console.error(e);
        mostrarAlerta("Erro de conexão com o servidor.", "danger");
    }
}

function renderizarTabela() {
    const lista = filtrarPedidos();
    tabelaCozinha.replaceChildren();

    if (!lista.length) {
        const tr = document.createElement("tr");
        const td = document.createElement("td");
        td.colSpan = 6;
        td.className = "text-center text-white-50";
        td.textContent = "Nenhum pedido encontrado.";
        tr.append(td);
        tabelaCozinha.append(tr);
        return;
    }

    lista.forEach(item => {
        const tr = document.createElement("tr");
        const status = obterStatus(item);

        const tdConta = document.createElement("td");
        tdConta.textContent = item.conta?.numero ?? item.conta?.id ?? "-";

        const tdTipo = document.createElement("td");
        tdTipo.textContent = item.itemCardapio?.tipoItem?.descricao || item.itemCardapio?.tipoItem?.nome || "-";

        const tdDescricao = document.createElement("td");
        tdDescricao.textContent = item.itemCardapio?.descricao || "-";

        const tdDataHora = document.createElement("td");
        tdDataHora.textContent = formatarDataHora(obterDataHoraExibicao(item));

        const tdStatus = document.createElement("td");
        tdStatus.textContent = status;

        const tdComandos = document.createElement("td");
        tdComandos.className = "d-flex gap-2 flex-wrap";

        const btnReceber = document.createElement("button");
        btnReceber.type = "button";
        btnReceber.className = "btn btn-sm btn-outline-warning";
        btnReceber.textContent = "Receber";
        btnReceber.disabled = status !== "Solicitado";
        btnReceber.addEventListener("click", () => acionarComando(item.id, "receber"));

        const btnEntregar = document.createElement("button");
        btnEntregar.type = "button";
        btnEntregar.className = "btn btn-sm btn-warning";
        btnEntregar.textContent = "Entregar";
        btnEntregar.disabled = status !== "Recebido";
        btnEntregar.addEventListener("click", () => acionarComando(item.id, "entregar"));

        tdComandos.append(btnReceber, btnEntregar);
        tr.append(tdConta, tdTipo, tdDescricao, tdDataHora, tdStatus, tdComandos);
        tabelaCozinha.append(tr);
    });
}

async function carregarPedidosCozinha() {
    try {
        const resp = await fetch(`${API_BASE}/itens-conta`);
        if (resp.ok) {
            const todos = await resp.json();
            itensCozinha = todos.filter(
                item => item.itemCardapio?.tipoItem?.cozinha === true
            );
            renderizarTabela();
        } else {
            mostrarAlerta("Erro ao carregar pedidos da cozinha (status " + resp.status + ").", "danger");
        }
    } catch (e) {
        console.error(e);
        mostrarAlerta("Erro de conexão ao carregar pedidos da cozinha.", "danger");
    }
}

formPesquisa?.addEventListener("submit", (e) => {
    e.preventDefault();
    renderizarTabela();
});

btnLimpar?.addEventListener("click", () => {
    filtroConta.value = "";
    filtroStatus.value = "";
    // Limpa também os campos de login ao clicar em limpar
    filtroUsuario.value = "";
    filtroSenha.value = "";
    renderizarTabela();
});

carregarPedidosCozinha();