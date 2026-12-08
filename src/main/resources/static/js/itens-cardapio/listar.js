const Icodigo = document.querySelector("#codigo");
const Idescricao = document.querySelector("#descricao");
const ItipoItem = document.querySelector("#tipo-item");
const formPesquisa = document.querySelector("#form-pesquisa");
const corpoTabela = document.querySelector("#corpo-tabela");

async function carregarTiposSelect() {
    try {
        const resposta = await fetch("http://localhost:8080/tipos-item");
        if (resposta.ok) {
            const tipos = await resposta.json();
            tipos.forEach(function (tipo) {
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

function desenharTabela(itens) {
    corpoTabela.replaceChildren();

    const itensOrdenados = [...itens].sort(function (a, b) {
        return (a.descricao || "").localeCompare(b.descricao || "", "pt-BR", { sensitivity: "base" });
    });

    itensOrdenados.forEach(function (item) {
        const linha = document.createElement("tr");

        const colCodigo = document.createElement("td");
        colCodigo.textContent = item.codigo;

        const colDescricao = document.createElement("td");
        colDescricao.textContent = item.descricao;

        const colTipo = document.createElement("td");
        colTipo.textContent = item.tipoItem ? item.tipoItem.descricao : "";

        const colValor = document.createElement("td");
        const valorNum = Number(item.valor ?? 0);
        colValor.textContent = "R$ " + valorNum.toFixed(2).replace(".", ",");

        const colGorjeta = document.createElement("td");
        const gorjetaVal = item.tipoItem && item.tipoItem.gorjeta != null ? item.tipoItem.gorjeta : 0;
        colGorjeta.textContent = gorjetaVal + "%";

        const colComandos = document.createElement("td");
        colComandos.innerHTML = `
            <div class="d-flex flex-wrap gap-6 theme-warning">
            <a href="form.html?modo=visualizar&codigo=${item.codigo}" title="Visualizar">
                <img src="../../img/view.png" width="32">
            </a>
            <a href="form.html?modo=alterar&codigo=${item.codigo}" title="Editar">
                <img src="../../img/edit.png" width="32">
            </a>
            <a href="javascript:void(0)" onclick="excluir(${item.codigo})" title="Excluir">
                <img src="../../img/remove.png" width="32">
            </a>
            </div>
        `;

        linha.append(colCodigo, colDescricao, colTipo, colValor, colGorjeta, colComandos);
        corpoTabela.append(linha);
    });
}

async function carregarItens() {
    const params = new URLSearchParams();

    if (Icodigo.value) {
        params.append("codigo", Icodigo.value);
    }
    if (Idescricao.value && Idescricao.value.trim() !== "") {
        params.append("descricao", Idescricao.value.trim());
    }
    if (ItipoItem.value) {
        params.append("tipoItem", ItipoItem.value);
    }

    const queryString = params.toString();
    const url = queryString
        ? `http://localhost:8080/itens-cardapio?${queryString}`
        : "http://localhost:8080/itens-cardapio";

    try {
        const resposta = await fetch(url);
        if (resposta.ok) {
            const itens = await resposta.json();
            desenharTabela(itens);
        } else {
            const erro = await resposta.json.catch(function () {
                return null;
            });
            alert(erro?.mensagem || "Erro ao carregar a lista. Status: " + resposta.status);
        }
    } catch (erro) {
        console.error(erro);
    }
}

async function excluir(codigo) {
    if (!confirm(`Deseja realmente excluir o item do cardápio ${codigo}?`)) return;

    try {
        const resposta = await fetch(`http://localhost:8080/itens-cardapio/${codigo}`, {
            method: "DELETE"
        });

        if (resposta.ok) {
            alert("Item do cardápio excluído com sucesso!");
            carregarItens();
        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            });
            alert(erro?.mensagem || "Erro ao excluir.");
        }
    } catch (erro) {
        console.error(erro);
    }
}

formPesquisa.addEventListener("submit", function (evento) {
    evento.preventDefault();
    carregarItens();
});

carregarTiposSelect();
carregarItens();