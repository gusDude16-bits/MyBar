const param = new URLSearchParams(window.location.search);
const modo = param.get("modo");
const codigoParam = param.get("codigo");

const Icodigo = document.querySelector("#codigo");
const Idescricao = document.querySelector("#descricao");
const ItipoItem = document.querySelector("#tipo-item");
const Ivalor = document.querySelector("#valor");
const Igorjeta = document.querySelector("#gorjeta");
const formItem = document.querySelector("#form-item");
const tituloTela = document.querySelector("#titulo-tela");
const btnSalvar = document.querySelector("#btn-salvar");

let tiposCache = [];

function atualizarGorjetaPorTipo() {
    const tipoSelecionado = tiposCache.find(function (t) {
        return String(t.codigo) === String(ItipoItem.value);
    });

    if (tipoSelecionado && tipoSelecionado.gorjeta != null) {
        Igorjeta.value = tipoSelecionado.gorjeta + "%";
    } else {
        Igorjeta.value = "";
    }
}

async function carregarTiposItem() {
    try {
        const resposta = await fetch("http://localhost:8080/tipos-item");
        if (resposta.ok) {
            tiposCache = await resposta.json();
            tiposCache.forEach(function (tipo) {
                const option = document.createElement("option");
                option.value = tipo.codigo;
                option.textContent = tipo.descricao;
                ItipoItem.append(option);
            });
        }
    } catch (erro) {
        console.error("Erro ao carregar tipos de item:", erro);
    }
}

async function carregarDados() {
    try {
        const resposta = await fetch(`http://localhost:8080/itens-cardapio/${codigoParam}`);
        if (resposta.ok) {
            const dados = await resposta.json();
            Icodigo.value = dados.codigo;
            Idescricao.value = dados.descricao;
            Ivalor.value = dados.valor;

            if (dados.tipoItem) {
                ItipoItem.value = dados.tipoItem.codigo;
                if (dados.tipoItem.gorjeta != null) {
                    Igorjeta.value = dados.tipoItem.gorjeta + "%";
                } else {
                    atualizarGorjetaPorTipo();
                }
            }
        } else {
            alert("Erro ao carregar os dados do item.");
        }
    } catch (erro) {
        console.error(erro);
    }
}

function aplicarModoTela() {
    if (modo === "alterar" && codigoParam) {
        tituloTela.textContent = "Alterar Item do Cardápio";
        Icodigo.readOnly = true;
    } else if (modo === "visualizar" && codigoParam) {
        tituloTela.textContent = "Visualizar Item do Cardápio";

        const todosCampos = document.querySelectorAll("input, select, button");
        todosCampos.forEach(function (campo) {
            if (campo.id !== "btn-voltar") {
                campo.disabled = true;
            }
        });

        if (btnSalvar) {
            btnSalvar.style.display = "none";
        }
    }
}

ItipoItem.addEventListener("change", atualizarGorjetaPorTipo);

formItem.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    if (modo === "visualizar") {
        return;
    }

    if (!formItem.checkValidity()) {
        formItem.reportValidity();
        return;
    }

    const itemCardapio = {
        codigo: Number(Icodigo.value),
        descricao: Idescricao.value,
        valor: Number(Ivalor.value),
        tipoItem: {
            codigo: Number(ItipoItem.value)
        },
        ativo: true
    };

    let url = "http://localhost:8080/itens-cardapio";
    let metodo = "POST";

    if (modo === "alterar" && codigoParam) {
        url = `http://localhost:8080/itens-cardapio/${codigoParam}`;
        metodo = "PUT";
    }

    try {
        const resposta = await fetch(url, {
            method: metodo,
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify(itemCardapio)
        });

        if (resposta.ok) {
            alert("Item do cardápio salvo com sucesso!");
            window.location.href = "index.html";
        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            });
            alert(erro?.mensagem || "Erro ao salvar os dados.");
        }
    } catch (erro) {
        console.error(erro);
        alert("Erro de conexão com o servidor. O Spring Boot está rodando?");
    }
});

(async function inicializar() {
    await carregarTiposItem();
    aplicarModoTela();
    if ((modo === "alterar" || modo === "visualizar") && codigoParam) {
        await carregarDados();
    }
})();