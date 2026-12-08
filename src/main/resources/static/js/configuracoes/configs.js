const IingressoMasc = document.querySelector("#ingresso_masc");
const IingressoFemin = document.querySelector("#ingresso_femin");
const IdataLiberar = document.querySelector("#data_liberar");
const IhoraLiberar = document.querySelector("#hora_liberar");
const IdataFechar = document.querySelector("#data_fechar");
const IhoraFechar = document.querySelector("#hora_fechar");
const badgeModo = document.querySelector("#badge-modo");
const btnLiberar = document.querySelector("#btn-liberar");
const btnFechar = document.querySelector("#btn-fechar");

function preencherDataHoraAtual() {
    const agora = new Date();
    const dataHoje = agora.toLocaleDateString("en-CA");
    const horaAtual = agora.toTimeString().slice(0, 5);

    IdataLiberar.value = dataHoje;
    IhoraLiberar.value = horaAtual;
    IdataFechar.value = dataHoje;
    IhoraFechar.value = horaAtual;
}

function atualizarInterface(config) {
    IingressoMasc.value = config.valorIngressoMasc ?? 0;
    IingressoFemin.value = config.valorIngressoFemin ?? 0;

    if (config.modoOperacao === "ATENDIMENTO") {
        badgeModo.textContent = "Modo Atual: ATENDIMENTO";
        badgeModo.className = "badge bg-success fs-6 px-3 py-2";
        btnLiberar.disabled = true;
        btnFechar.disabled = false;
    } else {
        badgeModo.textContent = "Modo Atual: GESTÃO";
        badgeModo.className = "badge bg-warning text-dark fs-6 px-3 py-2";
        btnLiberar.disabled = false;
        btnFechar.disabled = true;
    }
}

async function carregarConfiguracoes() {
    try {
        const resposta = await fetch("http://localhost:8080/configuracoes");
        if (resposta.ok) {
            const config = await resposta.json();
            atualizarInterface(config);
        } else {
            const erro = await resposta.json().catch((function () {
                return null;
            });
            alert(erro?.mensagem || "Erro ao carregar configurações. Status: " + resposta.status);
        }
    } catch (erro) {
        console.error(erro);
    }
}

document.querySelector("#form-ingressos").addEventListener("submit", async function (e) {
    e.preventDefault();
    try {
        const resposta = await fetch("http://localhost:8080/configuracoes/ingressos", {
            method: "PUT",
            headers: { "Accept": "application/json", "Content-Type": "application/json" },
            body: JSON.stringify({
                valorIngressoMasc: Number(IingressoMasc.value),
                valorIngressoFemin: Number(IingressoFemin.value)
            })
        });

        if (resposta.ok) {
            const config = await resposta.json();
            atualizarInterface(config);
            alert("Valores de ingresso salvos com sucesso!");
        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            });
            alert(erro?.mensagem || "Erro ao salvar ingressos.");
        }
    } catch (erro) {
        console.error(erro);
    }
});

document.querySelector("#form-liberar").addEventListener("submit", async function (e) {
    e.preventDefault();
    try {
        const resposta = await fetch("http://localhost:8080/configuracoes/liberar-atendimentos", {
            method: "PUT",
            headers: { "Accept": "application/json", "Content-Type": "application/json" },
            body: JSON.stringify({
                data: IdataLiberar.value,
                hora: IhoraLiberar.value
            })
        });

        if (resposta.ok) {
            const config = await resposta.json();
            atualizarInterface(config);
            alert("Atendimentos liberados! Sistema em modo Atendimento.");
        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            });
            alert(erro?.mensagem || "Erro ao liberar atendimentos.");
        }
    } catch (erro) {
        console.error(erro);
    }
});

document.querySelector("#form-fechar").addEventListener("submit", async function (e) {
    e.preventDefault();
    try {
        const resposta = await fetch("http://localhost:8080/configuracoes/fechar-atendimentos", {
            method: "PUT",
            headers: { "Accept": "application/json", "Content-Type": "application/json" },
            body: JSON.stringify({
                data: IdataFechar.value,
                hora: IhoraFechar.value
            })
        });

        if (resposta.ok) {
            const config = await resposta.json();
            atualizarInterface(config);
            alert("Atendimentos fechados! Sistema em modo Gestão.");
        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            });
            alert(erro?.mensagem || "Erro ao fechar atendimentos.");
        }
    } catch (erro) {
        console.error(erro);
    }
});

preencherDataHoraAtual();
carregarConfiguracoes();