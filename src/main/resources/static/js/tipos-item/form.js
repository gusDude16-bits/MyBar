const param = new URLSearchParams(window.location.search);
const modo = param.get("modo");
const codigoParam = param.get("codigo");

const Icodigo = document.querySelector("#codigo");
const Idescricao = document.querySelector("#descricao");
const Igorjeta = document.querySelector("#gorjeta");
const Icozinha = document.querySelector("#cozinha");
const formTipo = document.querySelector("#form-tipo");
const tituloTela = document.querySelector("#titulo-tela");
const btnSalvar = document.querySelector("#btn-salvar");

console.log("Modo detectado:", modo); // Ajuda a debugar

// 1. Lógica para os modos de tela
if (modo === "alterar" && codigoParam) {
    tituloTela.textContent = "Alterar Tipo de Item";
    Icodigo.readOnly = true; // Código não pode ser editado
    carregarDados();
    
} else if (modo === "visualizar" && codigoParam) {
    tituloTela.textContent = "Visualizar Tipo de Item";
    
    // Desabilita TODOS os campos de uma vez
    const todosCampos = document.querySelectorAll("input, select, button");
    todosCampos.forEach(function(campo) {
        if (campo.id !== "btn-voltar") {
            campo.disabled = true;
        }
    });

    // Esconde o botão salvar fisicamente
    if (btnSalvar) {
        btnSalvar.style.display = "none";
    }
    
    carregarDados();
}

async function carregarDados() {
    try {
        const resposta = await fetch(`http://localhost:8080/tipos-item/${codigoParam}`);
        if (resposta.ok) {
            const dados = await resposta.json();
            Icodigo.value = dados.codigo;
            Idescricao.value = dados.descricao;
            Igorjeta.value = dados.gorjeta;
            Icozinha.value = dados.cozinha.toString();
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

formTipo.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    // Trava de segurança: Se estiver visualizando, bloqueia o envio
    if (modo === "visualizar") {
        return; 
    }

    // Verifica se o formulário é válido pelo HTML5 antes de enviar (ex: campos vazios)
    if (!formTipo.checkValidity()) {
        formTipo.reportValidity();
        return;
    }

    const tipoItem = {
        codigo: Number(Icodigo.value),
        descricao: Idescricao.value,
        gorjeta: Number(Igorjeta.value),
        cozinha: Icozinha.value === "true",
        ativo: true 
    };

    let url = "http://localhost:8080/tipos-item";
    let metodo = "POST";

    // Se estiver alterando, muda a URL e o método
    if (modo === "alterar" && codigoParam) {
        url = `http://localhost:8080/tipos-item/${codigoParam}`; 
        metodo = "PUT";
    }

    try {
        const resposta = await fetch(url, {
            method: metodo,
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify(tipoItem)
        });

        if (resposta.ok) {
            alert("Tipo de item salvo com sucesso!");
            window.location.href = "index.html";
        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            }); 
            alert(erro?.mensagem || "Erro. Status: " + resposta.status);
        }
    } catch (erro) {
        console.error(erro);
        alert("Erro de conexão com o servidor. O Spring Boot está rodando?");
    }
});