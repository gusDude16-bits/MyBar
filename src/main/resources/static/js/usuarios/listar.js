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

        linha.append(colCodigo, colNome, colTipo, colComandos);
        corpoTabela.append(linha);
    });

}

async function carregarUsuarios() {
    try {
        const resposta =  await fetch("http://localhost:8080/usuarios?nome=" + nome.value);

        if (resposta.ok) {
            const usuarios = await resposta.json();
            desenharTabela(usuarios);
        } else {
            alert("Erro. Status: " + resposta.status)
        }
 
    } catch (erro) {
        console.log(erro);
    }
}

formulario.addEventListener("submit", function (evento) {
    evento.preventDefault();
    carregarUsuarios();
});

// nome.addEventListener("input", function (evento) {
// evento.preventDefault();
// carregarUsuarios(); 
//});