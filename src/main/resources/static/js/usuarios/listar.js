const nome = document.querySelector("#nome");
const formulario = document.querySelector("form"); 
const corpoTabela = document.querySelector("#tabela-usuarios")
const nomesPefil = {
    ADMINISTRADOR : "Administrador",
    COZINHA : "Cozinha",
    GARCOM : "Garçom",
    ATENDENTE_BALCAO : "Atendente Balcão",
}

function desenharTabela(usuarios) {
    corpoTabela.replaceChildren();

    usuarios.forEach(function (usuario) {
        const linha = document.createElement("tr");

        const colCodigo = document.createElement("td");
        colCodigo.textContent = usuario.codigo;

        const colNome = document.createElement("td");
        colNome.textContent = usuario.nome;

        const colTipo = document.createElement("td");
        colTipo.textContent = nomesPefil[usuario.perfil];

        const colComandos = document.createElement("td");
        colComandos.innerHTML = 
            `<div class="d-flex flex-wrap gap-6 theme-warning">
                <a href="form.html?modo=visualizar&codigo=${usuario.codigo}" title="Visualizar Usuário">
                    <img src="../../img/view.png" width="32">
                </a>
                <a href="form.html?modo=alterar&codigo=${usuario.codigo}" title="Editar Usuário">
                    <img src="../../img/edit.png" width="32">
                </a>
                <a href="#" onclick="excluirUsuario(${usuario.codigo})" title="Excluir Usuário">
                    <img src="../../img/remove.png" width="32">
                </a>
            </div>`;


        linha.append(colCodigo, colNome, colTipo, colComandos);
        corpoTabela.append(linha);
    });

}

async function excluirUsuario(codigo) {
    if (!confirm("Deseja realmente excluir este usuário?")) return;

    const resposta = await fetch("http://localhost:8080/usuarios/" + codigo, {
        method: "DELETE"
    });

    if (resposta.ok) {
        alert("Operação realizada com sucesso!");
        carregarUsuarios();
    } else {
        const erro = await resposta.json().catch(function () {
            return null;
        }); 
        alert(erro?.mensagem || "Erro. Status: " + resposta.status);
    }
}

async function carregarUsuarios() {
    try {
        const resposta =  await fetch("http://localhost:8080/usuarios?nome=" + nome.value);

        if (resposta.ok) {
            const usuarios = await resposta.json();
            desenharTabela(usuarios);
        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            }); 
            alert(erro?.mensagem || "Erro. Status: " + resposta.status);
        }
 
    } catch (erro) {
        console.log(erro);
    }
}

formulario.addEventListener("submit", function (evento) {
    evento.preventDefault();
    carregarUsuarios();
});

carregarUsuarios();


// nome.addEventListener("input", function (evento) {
// evento.preventDefault();
// carregarUsuarios(); 
//});