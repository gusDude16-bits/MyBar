const params = new URLSearchParams(window.location.search);
const idConta = params.get("id");

const tituloConta = document.querySelector("#titulo-conta");
const infoCliente = document.querySelector("#info-cliente");
const valIngresso = document.querySelector("#val-ingresso");
const valItens = document.querySelector("#val-itens");
const valGorjeta = document.querySelector("#val-gorjeta");
const valTotal = document.querySelector("#val-total");
const valPago = document.querySelector("#val-pago");
const valSaldo = document.querySelector("#val-saldo");
const corpoPagamentos = document.querySelector("#corpo-pagamentos");
const formPagamento = document.querySelector("#form-pagamento");
const btnConcluir = document.querySelector("#btn-concluir-fechamento");

const exibirSexo = {
    "MASCULINO": "Masculino",
    "FEMININO": "Feminino"
};

const exibirForma = {
    "ESPECIE": "Dinheiro (Espécie)",
    "DEBITO": "Débito",
    "CREDITO": "Crédito",
    "PIX": "Pix"
};

function formatarMoeda(valor) {
    return "R$ " + Number(valor ?? 0).toFixed(2).replace(".", ",");
}

function desenharPagamentos(pagamentos, contaFechada) {
    corpoPagamentos.replaceChildren();

    if (!pagamentos || pagamentos.length === 0) {
        const tr = document.createElement("tr");
        tr.innerHTML = `<td colspan="6" class="text-center text-white-50">Nenhum pagamento registrado.</td>`;
        corpoPagamentos.append(tr);
        return;
    }

    pagamentos.forEach(function (pag) {
        const tr = document.createElement("tr");

        const tdData = document.createElement("td");
        tdData.textContent = pag.data || "";

        const tdHora = document.createElement("td");
        tdHora.textContent = pag.hora || "";

        const tdForma = document.createElement("td");
        tdForma.textContent = exibirForma[pag.forma] || pag.forma || "-";

        const tdValor = document.createElement("td");
        tdValor.textContent = formatarMoeda(pag.valor);

        const tdGarcom = document.createElement("td");
        tdGarcom.textContent = pag.garcomLancamento
            ? `${pag.garcomLancamento.codigo} - ${pag.garcomLancamento.nome}`
            : "";

        const tdAcao = document.createElement("td");
        if (!contaFechada) {
            tdAcao.innerHTML = `
                <a href="javascript:void(0)" onclick="excluirPagamento(${pag.id})" title="Excluir Pagamento (Requer Administrador)">
                    <img src="../../img/remove.png" width="28">
                </a>
            `;
        } else {
            tdAcao.textContent = "-";
        }

        tr.append(tdData, tdHora, tdForma, tdValor, tdGarcom, tdAcao);
        corpoPagamentos.append(tr);
    });
}

async function carregarResumo() {
    if (!idConta) {
        alert("ID da conta não informado.");
        window.location.href = "index.html";
        return;
    }

    try {
        const resposta = await fetch(`http://localhost:8080/fechamento/${idConta}`);
        if (resposta.ok) {
            const dados = await resposta.json();
            const conta = dados.conta;
            const fechada = conta.status === "FECHADA";

            tituloConta.textContent = `Fechamento de Conta #${conta.numero} (${conta.status})`;
            if (conta.cliente_cpf) {
                infoCliente.textContent = `Cliente: ${conta.cliente_cpf.nome} | CPF: ${conta.cliente_cpf.cpf} | Sexo: ${exibirSexo[conta.cliente_cpf.sexo]}`;
            }

            valIngresso.textContent = formatarMoeda(dados.valorIngresso);
            valItens.textContent = formatarMoeda(dados.subtotalItens);
            valGorjeta.textContent = formatarMoeda(dados.valorGorjeta);
            valTotal.textContent = formatarMoeda(dados.valorTotal);
            valPago.textContent = formatarMoeda(dados.totalPago);
            valSaldo.textContent = formatarMoeda(dados.saldoRestante);

            desenharPagamentos(dados.pagamentos, fechada);

            if (fechada) {
                document.querySelector("#secao-lancar").style.display = "none";
                btnConcluir.style.display = "none";
            }
        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            });
            alert(erro?.mensagem || "Erro ao carregar fechamento.");
        }
    } catch (erro) {
        console.error(erro);
        alert("Erro de conexão com o servidor.");
    }
}

formPagamento.addEventListener("submit", async function (e) {
    e.preventDefault();

    const payload = {
        forma: document.querySelector("#forma-pagamento").value,
        valor: Number(document.querySelector("#valor-pagamento").value),
        garcomLancamento: {
            codigo: Number(document.querySelector("#cod-garcom").value)
        },
        senhaUsuario: document.querySelector("#senha-garcom").value
    };

    try {
        const resposta = await fetch(`http://localhost:8080/fechamento/${idConta}/pagamentos`, {
            method: "POST",
            headers: { "Accept": "application/json", "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        if (resposta.ok) {
            alert("Pagamento inserido com sucesso!");
            formPagamento.reset();
            carregarResumo();
        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            });
            alert(erro?.mensagem || "Erro ao inserir pagamento.");
        }
    } catch (erro) {
        console.error(erro);
        alert("Erro de conexão com o servidor.");
    }
});

async function excluirPagamento(idPagamento) {
    const codigoAdmin = prompt("Exclusão restrita a Administrador.\nInforme o código do Administrador:");
    if (!codigoAdmin) return;

    const senhaAdmin = prompt("Informe a senha do Administrador:");
    if (!senhaAdmin) return;

    try {
        const resposta = await fetch(`http://localhost:8080/fechamento/pagamentos/${idPagamento}`, {
            method: "DELETE",
            headers: { "Accept": "application/json", "Content-Type": "application/json" },
            body: JSON.stringify({
                codigo: Number(codigoAdmin),
                senha: senhaAdmin
            })
        });

        if (resposta.ok) {
            alert("Pagamento excluído com sucesso!");
            carregarResumo();
        } else {
            const erro = await resposta.json().catch(() => null);
            alert(erro?.mensagem || "Erro ao excluir pagamento.");
        }
    } catch (erro) {
        console.error(erro);
        alert("Erro de conexão com o servidor.");
    }
}

btnConcluir.addEventListener("click", async function () {
    const codigoGarcom = prompt("Para concluir o fechamento da conta, informe o código do Garçom:");
    if (!codigoGarcom) return;

    const senhaGarcom = prompt("Informe a senha do Garçom:");
    if (!senhaGarcom) return;

    try {
        const resposta = await fetch(`http://localhost:8080/fechamento/${idConta}/concluir`, {
            method: "PUT",
            headers: { "Accept": "application/json", "Content-Type": "application/json" },
            body: JSON.stringify({
                codigo: Number(codigoGarcom),
                senha: senhaGarcom
            })
        });

        if (resposta.ok) {
            alert("Conta fechada com sucesso!");
            window.location.href = "index.html";
        } else {
            const erro = await resposta.json().catch(() => null);
            alert(erro?.mensagem || "Não foi possível fechar a conta.");
        }
    } catch (erro) {
        console.error(erro);
        alert("Erro de conexão com o servidor.");
    }
});

carregarResumo();