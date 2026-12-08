const Idescricao = document.querySelector("#descricao");
const formPesquisa = document.querySelector("#form-pesquisa");
const corpoTabela = document.querySelector("#corpo-tabela");

function desenharTabela(tipos) {
    corpoTabela.replaceChildren();

    tipos.forEach(function (tipo) {
        const linha = document.createElement("tr");

        const colCodigo = document.createElement("td");
        colCodigo.textContent = tipo.codigo;

        const colDescricao = document.createElement("td");
        colDescricao.textContent = tipo.descricao;
        
        const colCozinha = document.createElement("td");
        colCozinha.textContent = tipo.cozinha ? "Sim" : "Não";

        const colGorjeta = document.createElement("td");
        colGorjeta.textContent = tipo.gorjeta + "%";

        const colComandos = document.createElement("td");
        colComandos.innerHTML = `
            <div class="d-flex flex-wrap gap-6 theme-warning">
            <a href="form.html?modo=visualizar&codigo=${tipo.codigo}" title="Visualizar">
                <img src="../../img/view.png" width="32">
            </a>
            <a href="form.html?modo=alterar&codigo=${tipo.codigo}" title="Alterar">
                <img src="../../img/edit.png" width="32">
            </a>
            <a href="javascript:void(0)" onclick="excluir(${tipo.codigo})" title="Remover">
                <img src="../../img/remove.png" width="32">
            </a>
            </div>`;

        linha.append(colCodigo, colDescricao, colCozinha, colGorjeta, colComandos);
        corpoTabela.append(linha);
    });
}

async function carregarTipos() {
    const descricao = Idescricao.value;
    const url = descricao 
        ? `http://localhost:8080/tipos-item?descricao=${encodeURIComponent(descricao)}` 
        : "http://localhost:8080/tipos-item";

    try {
        const resposta = await fetch(url);
        if (resposta.ok) {
            const tipos = await resposta.json();
            desenharTabela(tipos);
        } else {
            alert("Erro ao carregar a lista. Status: " + resposta.status);
        }
    } catch (erro) {
        console.error(erro);
    }
}

async function excluir(codigo) {
    if (!confirm(`Deseja realmente excluir o tipo de item ${codigo}?`)) return;

    try {
        const resposta = await fetch(`http://localhost:8080/tipos-item/${codigo}`, {
            method: "DELETE"
        });
        
        if (resposta.ok) {
            alert("Tipo de item excluído com sucesso!");
            carregarTipos(); 
        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            }); 
            alert(erro?.mensagem || "Erro. Status: " + resposta.status);
        }
    } catch (erro) {
        console.error(erro);
    }
}

formPesquisa.addEventListener("submit", function (evento) {
    evento.preventDefault();
    carregarTipos();
});

// Carrega a lista assim que a página abre
carregarTipos();