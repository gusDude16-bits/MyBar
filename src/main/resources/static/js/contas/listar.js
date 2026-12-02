const Inumero = document.querySelector("#numero");
const Icpf = document.querySelector("#cpf");
const Inome = document.querySelector("#nome");
const Iaberta = document.querySelector("#eh_aberta");

const corpoTabela = document.querySelector("tbody");
const formulario = document.querySelector("form");

const nomesAberta = {
    ABERTA : "Sim",
    FECHADA : "Não"
}

function desenharTabela(contas) {
    corpoTabela.replaceChildren();

    contas.forEach(function (conta) {
        const linha = document.createElement("tr");

        const colCPF = document.createElement("td");
        colCPF.textContent = conta.cliente_cpf.cpf;

        const colNome = document.createElement("td");
        colNome.textContent = conta.cliente_cpf.nome;

        const colCelular = document.createElement("td");
        colCelular.textContent = conta.cliente_cpf.celular;
        
        const colNumero = document.createElement("td");
        colNumero.textContent = conta.numero;

        const colStatus = document.createElement("td");
        colStatus.textContent = nomesAberta[conta.status];

        const colComandos = document.createElement("td");
        colComandos.innerHTML = `
            <a href="form.html?modo=alterar&id=${conta.id}">Alterar Conta</a>
            <a href="form.html?modo=visualizar&id=${conta.id}">Visualizar Conta</a>
        `;


        linha.append(colCPF, colNome, colCelular, colNumero, colStatus, colComandos);
        corpoTabela.append(linha);
    });

}

async function carregarContas() {
    const params = new URLSearchParams();
    
    if (Inumero.value) params.append("numero", Inumero.value );
    if (Icpf.value) params.append("cpf", Icpf.value);
    if (Inome.value) params.append("nome", Inome.value);
    if (Iaberta.value) params.append("status", Iaberta.value);

    try {
        const resposta = await fetch("http://localhost:8080/contas?" + params.toString());
        
        if (resposta.ok) {
            const contas = await resposta.json();
            desenharTabela(contas);
        
        } else {
            alert("Erro. Status: " + resposta.status);
        
        }
    } catch (erro) {
        console.log(erro);
    }
}

formulario.addEventListener("submit", function (evento) {
    evento.preventDefault();
    carregarContas();
});

carregarContas();