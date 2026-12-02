// Verificando se é pra editar ou criar uma nova conta
const param = new URLSearchParams(window.location.search);
const modo = param.get("modo");
const id = param.get("id");

const Icpf = document.querySelector("#cpf");
const Inome = document.querySelector("#nome");
const Icelular = document.querySelector("#celular");
const Isexo = document.querySelector("#sexo");
const Idata = document.querySelector("#data");
const Ihora = document.querySelector("#hora");
const Inumero = document.querySelector("#numero_conta");
const Icodigo = document.querySelector("#codigo_garcom");
const Isenha = document.querySelector("#senha");

const formulario = document.querySelector("form");

if (modo === "alterar") {
    carregarDados();
    Icpf.readOnly = true;
} else if (modo === "visualizar") {
    carregarDados();
    document.querySelectorAll("input").forEach( function (campo) {
        campo.readOnly = true;
    });
    document.querySelector("select").disabled = true;
    document.querySelector(".acoes button").hidden = true;
    document.querySelector(".acoes label").hidden = true;
} else {
    const agora = new Date();
    Idata.value = agora.toLocaleDateString("en-CA");
    Ihora.value = agora.toTimeString().slice(0, 5);
}

async function carregarDados() {
    try {
        const resposta = await fetch("http://localhost:8080/contas?id=" + id);
        
        if (resposta.ok) {
            const dados = await resposta.json();
            
            Icpf.value = dados["cliente_cpf"]["cpf"];
            Inome.value = dados["cliente_cpf"]["nome"];
            Icelular.value = dados["cliente_cpf"]["celular"];
            Isexo.value = dados["cliente_cpf"]["sexo"];
            Idata.value = dados["data_abertura"].slice(0, 10);
            Ihora.value = dados["data_abertura"].slice(11, 16);
            Inumero.value = dados["numero"];
            Icodigo.value = dados["garcomAbertura"]["codigo"];
            Isenha.value = dados["garcomAbertura"]["senha"];
        } else {
            alert("Erro. Status: " + resposta.status);
        }

    } catch (erro) {
        console.log(erro);
    }
}

async function cadastrar_clientes() {
    const resposta = await fetch("http://localhost:8080/clientes", {
        method: "POST",
        headers: {
            "Accept": "application/json",
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            cpf : Icpf.value,
            nome : Inome.value,
            celular : Icelular.value,
            sexo: Isexo.value
        })
    });

    return resposta;
}

async function cadastrar_conta(cliente, usuario) {
    const resposta = await fetch("http://localhost:8080/contas", {
        method: "POST",
        headers: {
            "Accept": "application/json",
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            cliente_cpf : cliente,
            data_abertura : Idata.value + "T" + Ihora.value,
            garcomAbertura : usuario,
            numero: Inumero.value,
            status: "ABERTA"
        })

    });

    return resposta
}

async function carregarUser() {
    try {
        const resposta_user = await fetch("http://localhost:8080/usuarios/" + Icodigo.value);

        if (resposta_user.ok) {
            return await resposta_user.json();
        } else {
            alert("Erro. Status: " + resposta_user.status);
        } 
    
    } catch (erro) {
        console.log(erro);
    }
}

formulario.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    try {
        const resposta_cliente = await cadastrar_clientes()

        if (resposta_cliente.ok) {
            try {
                const resposta_conta = await cadastrar_conta(await resposta_cliente.json(), await carregarUser());

                if (resposta_conta.ok) {
                    alert("Conta cadastrada com sucesso!");
                    limpar();
                } else {
                    console.log(resposta_conta);
                    alert("Erro. Status: " + resposta_conta.status);
                }

            } catch (erro) {
                console.log(erro);
            }
        }
    
    } catch (erro) {
        console.log(erro);
    }
});

function limpar() {
    Icpf.value = "";
    Inome.value = "";
    Icelular.value = "";
    Isexo.value = "";
    const agora = new Date();
    Idata.value = agora.toLocaleDateString("en-CA");
    Ihora.value = agora.toTimeString().slice(0, 5);
    Inumero.value = "";
    Icodigo.value = "";
    Isenha.value = "";
}