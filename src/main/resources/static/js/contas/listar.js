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

    if (contas.length === 0) {
        corpoTabela.innerHTML = 
            `<tr><td colspan="6" style="text-align: center;">Nenhuma conta encontrada.</td></tr>`;
        return;
    }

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

        const podeAlterar = conta.status === "ABERTA"
            ? `<a href="form.html?modo=alterar&id=${conta.id}" title="Editar Conta">
                <img src="../../img/edit.png" width="32">
            </a>
            <a href="#" onclick="excluirConta(event, ${conta.id})" title="Excluir Conta"">
                <img src="../../img/remove.png" width="30">
            </a>
            <a href="itens.html?id=${conta.id}" title="Lançar Item">
                <img src="../../img/lancar.png" width="32">
            </a>
            <a href="fechamento.html?id=${conta.id}" title="Fechar Conta">
                <img src="../../img/close.png" width="32">
            </a>`
            : "";

        colComandos.innerHTML = `
            <div class="d-flex flex-wrap gap-6 theme-warning">
            <a href="form.html?modo=visualizar&id=${conta.id}" title="Visualizar Conta">
                <img src="../../img/view.png" width="32">
            </a>
            ${podeAlterar}
            </div>
        `;

        linha.append(colCPF, colNome, colCelular, colNumero, colStatus, colComandos);
        corpoTabela.append(linha);
    });

}

async function excluirConta(event, id) {
    event.preventDefault();
    if (!confirm("Deseja realmente excluir esta conta?")) return;

    try {
        const resposta = await fetch("http://localhost:8080/contas/" + id, {
            method: "DELETE"
        });

        if (resposta.ok) {
            alert("Conta excluída com sucesso!");
            carregarContas();
        } else {
            const erro = await resposta.json().catch(() => null);
            alert(erro?.mensagem || erro?.message || "Erro ao excluir conta. Status: " + resposta.status);
        }
    } catch (erro) {
        console.log(erro);
    }
}

async function carregarContas() {
    const params = new URLSearchParams();
    
    if (Inumero.value) params.append("numero", Inumero.value );
    if (Icpf.value.trim()) params.append("cpf", Icpf.value);
    if (Inome.value.trim()) params.append("nome", Inome.value);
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