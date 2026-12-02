const formulario = document.querySelector("form");
const Icodigo = document.querySelector("#codigo");
const Inome = document.querySelector("#nome");
const Iperfil = document.querySelector("#perfil");
const Iemail = document.querySelector("#email");
const Isenha = document.querySelector("#senha");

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

function limpar() {
    Icodigo.value = "";
    Inome.value = "";
    Iperfil.value = "";
    Iemail.value = "";
    Isenha.value = "";
}

formulario.addEventListener("submit", async function (event) {
    event.preventDefault();

    try {
        const resposta = await cadastrar();
    
        if (resposta.ok) {
            limpar();
            alert("Usuário cadastrado com sucesso!")
        } else {
            alert("Erro. Código: " + resposta.status);
            
        }

    } catch (erro) {
        console.log(erro);
    }
    
});