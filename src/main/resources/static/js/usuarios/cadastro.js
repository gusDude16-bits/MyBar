const formulario = document.querySelector("form");
const Icodigo = document.querySelector("#codigo");
const Inome = document.querySelector("#nome");
const Iperfil = document.querySelector("#perfil");
const Iemail = document.querySelector("#email");
const Isenha = document.querySelector("#senha");

// Verificando se é pra editar ou criar um novo usuario
const param = new URLSearchParams(window.location.search);
const modo = param.get("modo");
const codigo = param.get("codigo");

if (modo === "alterar") {
    carregarDados();
    Icodigo.readOnly = true;
} else if (modo === "visualizar") {
    carregarDados();
    document.querySelectorAll("input").forEach( function (campo) {
        campo.readOnly = true;
    });
    document.querySelector("select").disabled = true;
    const btnSubmit = document.querySelector("button[type='submit']");
    if (btnSubmit) btnSubmit.hidden = true;
}

async function cadastrar() {
    const resposta = await fetch("http://localhost:8080/usuarios", {
        method: "POST",
        headers: {
            "Accept": "application/json",
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            codigo: Number(Icodigo.value),
            nome: Inome.value,
            perfil: Iperfil.value,
            email: Iemail.value,
            senha: Isenha.value
        })
    });

    return resposta;
}

async function alterar() {
    const resposta = await fetch("http://localhost:8080/usuarios", {
        method: "PUT",
        headers: {
            "Accept": "application/json",
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            codigo: Number(Icodigo.value),
            nome: Inome.value,
            perfil: Iperfil.value,
            email: Iemail.value,
            senha: Isenha.value
        })
    });

    return resposta;
}

function limpar() {
    Icodigo.value = "";
    Inome.value = "";
    Iperfil.value = "";
    Iemail.value = "";
    Isenha.value = "";
}

formulario.addEventListener("submit", async function (event) {
    event.preventDefault();
    
    if (modo === "alterar") {
        try {
            const resposta = await alterar();

            if (resposta.ok) {
                limpar();
                alert("Usuário alterado com sucesso!");
            } else {
                const erro = await resposta.json().catch(function () {
                    return null;
                });
                alert(erro?.mensagem || "Erro. Código: " + resposta.status);
            }

        } catch (erro) {
            console.log(erro);
        }

    } else {
        try {
            const resposta = await cadastrar();
        
            if (resposta.ok) {
                limpar();
                alert("Usuário cadastrado com sucesso!");
            } else {
                const erro = await resposta.json().catch(function () {
                    return null;
                });
                alert(erro?.mensagem || "Erro. Código: " + resposta.status);
                
            }
    
        } catch (erro) {
            console.log(erro);
        }

    }
    
});

async function carregarDados() {
    try {
        const resposta = await fetch("http://localhost:8080/usuarios/" + codigo);
        
        if (resposta.ok) {
            const dados = await resposta.json();
            
            if (dados === null) {
                alert("Usuário não encontrado.");
                return;
            }

            Icodigo.value = dados["codigo"];
            Inome.value = dados["nome"];
            Iemail.value = dados["email"];
            Iperfil.value = dados["perfil"];

        } else {
            const erro = await resposta.json().catch(function () {
                return null;
            });
            alert(erro?.mensagem || "Erro. Código: " + resposta.status);
        }

    } catch (erro) {
        console.log(erro);
    }
}