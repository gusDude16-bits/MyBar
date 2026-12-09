const API_BASE = "http://localhost:8080";

const formPesquisa = document.querySelector("#form-pesquisa-entregas");
const inputFiltroConta = document.querySelector("#filtro-conta");
const inputFiltroCliente = document.querySelector("#filtro-cliente");
const btnLimpar = document.querySelector("#btn-limpar");
const tabelaPedidos = document.querySelector("#tabela-pedidos");

const cardRegistrarEntrega = document.querySelector("#card-registrar-entrega");
const infoItemSelecionado = document.querySelector("#info-item-selecionado");
const formRegistrarEntrega = document.querySelector("#form-registrar-entrega");
const inputItemContaId = document.querySelector("#item-conta-id-entrega");
const inputCodigoGarcom = document.querySelector("#codigo-garcom");
const inputNomeGarcom = document.querySelector("#nome-garcom");
const inputCodigoAtendente = document.querySelector("#codigo-atendente");
const inputSenhaAtendente = document.querySelector("#senha-atendente");
const btnCancelarEntrega = document.querySelector("#btn-cancelar-entrega");

let itensCache = [];

function formatarDataHora(isoString) {
    if (!isoString) return "-";
    const data = new Date(isoString);
    if (Number.isNaN(data.getTime())) return isoString;
    return data.toLocaleString("pt-BR", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit"
    });
}

function obterPerfilUsuario(usuario) {
    if (!usuario) return "";
    return String(
        usuario.perfil ?? usuario.perfil_usuario ?? usuario.tipo ?? ""
    ).toUpperCase();
}

function isItemCozinha(item) {
    return Boolean(item.itemCardapio?.tipoItem?.cozinha);
}

function obterStatusEComando(item) {
    const cozinha = isItemCozinha(item);

    if (cozinha) {
        if (!item.dataHoraRecebimentoCozinha) {
            return {
                status: "Aguardando cozinha",
                badge: "bg-secondary",
                acao: null
            };
        }
        if (!item.dataHoraEntregaCozinha) {
            return {
                status: "Em preparo na cozinha",
                badge: "bg-info text-dark",
                acao: null
            };
        }
        return {
            status: "Pronto na cozinha",
            badge: "bg-warning text-dark",
            acao: "ENTREGAR"
        };
    }

    // Item de bar / balcão
    if (!item.dataHoraRecebimentoBar) {
        return {
            status: "Solicitado (Bar)",
            badge: "bg-secondary",
            acao: "RECEBER_BAR"
        };
    }

    return {
        status: "Recebido no Bar",
        badge: "bg-warning text-dark",
        acao: "ENTREGAR"
    };
}

function desenharTabela(lista) {
    tabelaPedidos.replaceChildren();

    if (!lista || lista.length === 0) {
        tabelaPedidos.innerHTML = `
            <tr>
                <td colspan="6" class="text-center text-white-50">Nenhum pedido pendente de entrega encontrado.</td>
            </tr>
        `;
        return;
    }

    lista.forEach(item => {
        const tr = document.createElement("tr");

        const numeroConta = item.conta?.numero ?? item.conta?.id ?? "-";
        const nomeCliente = item.conta?.cliente_cpf?.nome || item.conta?.clienteCpf?.nome || "";
        const tipoDescricao = item.itemCardapio?.tipoItem?.descricao || "-";
        const qtd = item.quantidade ?? 1;
        const descricaoItem = `${qtd}x ${item.itemCardapio?.descricao || ""}`;
        const dataHora = formatarDataHora(
            item.dataHoraEntregaCozinha || item.dataHoraRecebimentoBar || item.dataHoraSolicitacao
        );

        const infoStatus = obterStatusEComando(item);

        const tdConta = document.createElement("td");
        tdConta.textContent = nomeCliente ? `#${numeroConta} (${nomeCliente})` : `#${numeroConta}`;

        const tdTipo = document.createElement("td");
        tdTipo.textContent = tipoDescricao;

        const tdDescricao = document.createElement("td");
        tdDescricao.textContent = descricaoItem;

        const tdDataHora = document.createElement("td");
        tdDataHora.textContent = dataHora;

        const tdStatus = document.createElement("td");
        tdStatus.innerHTML = `<span class="badge ${infoStatus.badge}">${infoStatus.status}</span>`;

        const tdComandos = document.createElement("td");
        if (infoStatus.acao === "RECEBER_BAR") {
            const btnReceber = document.createElement("button");
            btnReceber.type = "button";
            btnReceber.className = "btn btn-sm btn-outline-warning";
            btnReceber.textContent = "Receber no Bar";
            btnReceber.addEventListener("click", () => receberNoBar(item.id));
            tdComandos.append(btnReceber);
        } else if (infoStatus.acao === "ENTREGAR") {
            const btnEntregar = document.createElement("button");
            btnEntregar.type = "button";
            btnEntregar.className = "btn-solid theme-warning btn-sm";
            btnEntregar.textContent = "Entregar";
            btnEntregar.addEventListener("click", () => abrirFormularioEntrega(item));
            tdComandos.append(btnEntregar);
        } else {
            tdComandos.innerHTML = `<span class="text-white-50">Aguardando preparo</span>`;
        }

        tr.append(tdConta, tdTipo, tdDescricao, tdDataHora, tdStatus, tdComandos);
        tabelaPedidos.append(tr);
    });
}

function aplicarFiltros() {
    const filtroConta = inputFiltroConta.value.trim();
    const filtroCliente = inputFiltroCliente.value.trim().toLowerCase();

    const filtrados = itensCache.filter(item => {
        if (filtroConta) {
            const numConta = String(item.conta?.numero ?? item.conta?.id ?? "");
            if (numConta !== filtroConta) return false;
        }

        if (filtroCliente) {
            const nomeCliente = (
                item.conta?.cliente_cpf?.nome ||
                item.conta?.clienteCpf?.nome ||
                ""
            ).toLowerCase();
            if (!nomeCliente.includes(filtroCliente)) return false;
        }

        return true;
    });

    desenharTabela(filtrados);
}

async function carregarPedidos() {
    try {
        const resposta = await fetch(`${API_BASE}/itens-conta`);
        if (!resposta.ok) {
            alert("Erro ao carregar pedidos para entrega.");
            return;
        }

        const todosItens = await resposta.json();

        // Mantém apenas itens ativos de contas abertas ainda não entregues ao cliente
        itensCache = todosItens.filter(item => {
            const contaAberta = !item.conta?.status || item.conta.status === "ABERTA";
            const naoEntregue = !item.dataHoraEntregaBar;
            return item.ativo !== false && contaAberta && naoEntregue;
        });

        aplicarFiltros();
    } catch (erro) {
        console.error("Erro ao carregar pedidos:", erro);
        alert("Erro de conexão com o servidor.");
    }
}

async function receberNoBar(idItem) {
    try {
        const resposta = await fetch(`${API_BASE}/itens-conta/${idItem}/bar/receber`, {
            method: "PUT",
            headers: { "Accept": "application/json" }
        });

        if (resposta.ok) {
            alert("Pedido recebido no bar/balcão com sucesso!");
            await carregarPedidos();
        } else {
            const erro = await resposta.json().catch(() => null);
            alert(erro?.mensagem || "Não foi possível receber o pedido no bar.");
        }
    } catch (erro) {
        console.error("Erro ao receber pedido no bar:", erro);
        alert("Erro de conexão com o servidor.");
    }
}

function abrirFormularioEntrega(item) {
    const numeroConta = item.conta?.numero ?? item.conta?.id ?? "";
    const descricao = `${item.quantidade}x ${item.itemCardapio?.descricao || ""}`;

    formRegistrarEntrega.reset();
    inputItemContaId.value = item.id;
    infoItemSelecionado.textContent = `Conta #${numeroConta} — ${descricao}`;
    inputNomeGarcom.value = "";

    cardRegistrarEntrega.classList.remove("d-none");
    cardRegistrarEntrega.scrollIntoView({ behavior: "smooth" });
    inputCodigoGarcom.focus();
}

function fecharFormularioEntrega() {
    formRegistrarEntrega.reset();
    inputItemContaId.value = "";
    inputNomeGarcom.value = "";
    cardRegistrarEntrega.classList.add("d-none");
}

async function buscarNomeGarcom() {
    const codigo = inputCodigoGarcom.value.trim();
    inputNomeGarcom.value = "";

    if (!codigo) return;

    try {
        const resposta = await fetch(`${API_BASE}/usuarios/${encodeURIComponent(codigo)}`);
        if (resposta.ok) {
            const usuario = await resposta.json();
            if (usuario && usuario.ativo !== false) {
                inputNomeGarcom.value = usuario.nome || "";
            }
        }
    } catch (erro) {
        console.error("Erro ao buscar garçom:", erro);
    }
}

inputCodigoGarcom.addEventListener("change", buscarNomeGarcom);
inputCodigoGarcom.addEventListener("blur", buscarNomeGarcom);

formRegistrarEntrega.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    const idItem = inputItemContaId.value;
    const codGarcom = Number(inputCodigoGarcom.value);
    const codAtendente = Number(inputCodigoAtendente.value);
    const senhaAtendente = inputSenhaAtendente.value;

    if (!idItem) {
        alert("Nenhum pedido selecionado para entrega.");
        return;
    }

    if (!senhaAtendente || !senhaAtendente.trim()) {
        alert("Informe a senha do Atendente.");
        inputSenhaAtendente.focus();
        return;
    }

    try {
        // 1. Valida se o garçom existe e está ativo
        const respGarcom = await fetch(`${API_BASE}/usuarios/${encodeURIComponent(codGarcom)}`);
        if (!respGarcom.ok) {
            alert("Garçom não encontrado para o código informado.");
            inputCodigoGarcom.focus();
            return;
        }
        const garcom = await respGarcom.json();
        const perfilGarcom = obterPerfilUsuario(garcom);

        if (!garcom || garcom.ativo === false || perfilGarcom !== "GARCOM") {
            alert("O código informado não pertence a um Garçom ativo.");
            inputCodigoGarcom.focus();
            return;
        }
        inputNomeGarcom.value = garcom.nome || "";

        // 2. Valida se o atendente existe e está ativo
        const respAtendente = await fetch(`${API_BASE}/usuarios/${encodeURIComponent(codAtendente)}`);
        if (!respAtendente.ok) {
            alert("Atendente não encontrado para o código informado.");
            inputCodigoAtendente.focus();
            return;
        }
        const atendente = await respAtendente.json();
        const perfilAtendente = obterPerfilUsuario(atendente);

        if (!atendente || atendente.ativo === false || perfilAtendente !== "ATENDENTE_BALCAO") {
            alert("O código informado não pertence a um Atendente ativo.");
            inputCodigoAtendente.focus();
            return;
        }

        // 3. Registra a entrega no backend
        const query = new URLSearchParams({
            garcomCodigo: codGarcom,
            atendenteCodigo: codAtendente,
            atendenteSenha: senhaAtendente
        });

        const respEntrega = await fetch(`${API_BASE}/itens-conta/${idItem}/bar/entregar?${query.toString()}`, {
            method: "PUT",
            headers: { "Accept": "application/json" }
        });

        if (respEntrega.ok) {
            alert("Entrega registrada com sucesso!");
            fecharFormularioEntrega();
            await carregarPedidos();
        } else {
            const erro = await respEntrega.json().catch(() => null);
            alert(erro?.mensagem || "Não foi possível registrar a entrega.");
        }
    } catch (erro) {
        console.error("Erro ao registrar entrega:", erro);
        alert("Erro de conexão ao registrar a entrega.");
    }
});

btnCancelarEntrega.addEventListener("click", fecharFormularioEntrega);

formPesquisa.addEventListener("submit", function (evento) {
    evento.preventDefault();
    aplicarFiltros();
});

btnLimpar.addEventListener("click", function () {
    inputFiltroConta.value = "";
    inputFiltroCliente.value = "";
    aplicarFiltros();
});

carregarPedidos();