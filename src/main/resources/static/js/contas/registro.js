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
    const btnSubmit = document.querySelector("button[type='submit']");
    if (btnSubmit) btnSubmit.hidden = true;
} else {
    const agora = new Date();
    Idata.value = agora.toLocaleDateString("en-CA");
    Ihora.value = agora.toTimeString().slice(0, 5);
}

async function carregarDados() {
    try {
        const resposta = await fetch("http://localhost:8080/contas/" + id);
        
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
            Isenha.value = "";
        } else {
            alert("Erro. Status: " + resposta.status);
        }

    } catch (erro) {
        console.log(erro);
    }
}

async function cadastrar_conta() {
    const resposta = await fetch("http://localhost:8080/contas", {
        method: "POST",
        headers: {
            "Accept": "application/json",
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            cliente_cpf : {
                cpf : Icpf.value,
                nome : Inome.value,
                celular : Icelular.value,
                sexo: Isexo.value
            },
            data_abertura : Idata.value + "T" + Ihora.value,
            garcomAbertura : {
                codigo: Number(Icodigo.value),
                senha: Isenha.value
            },
            numero: Number(Inumero.value)
        })

    });

    return resposta;
}

async function alterar_conta() {
    const resposta = await fetch("http://localhost:8080/contas", {
        method: "PUT",
        headers: {
            "Accept": "application/json",
            "Content-type": "application/json"
        },
        body: JSON.stringify({
            id: Number(id),
            cliente_cpf : {
                cpf: Icpf.value,
                nome : Inome.value,
                celular : Icelular.value,
                sexo: Isexo.value
            },
            data_abertura : Idata.value + "T" + Ihora.value,
            garcomAbertura : {
                codigo: Number(Icodigo.value),
                senha: Isenha.value
            },
            numero: Number(Inumero.value)
        })
    });

    return resposta;
}

formulario.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    if (modo == "alterar") {
        try {
            const resposta_conta = await alterar_conta();

            if (resposta_conta.ok) {
                alert("Conta alterada com sucesso!");
                limpar();
            } else {
                const erro = await resposta_conta.json().catch(function () {
                    return null;
                }); 
                alert(erro?.mensagem || "Erro. Status: " + resposta_conta.status);
            }

        } catch (erro) {
            console.log(erro);
        }
    
    } else {
        try {
            if (!cpfValido(Icpf.value)) {
                alert("CPF inválido!");
                Icpf.focus();
                return;
            }

            const resposta_conta = await cadastrar_conta();
    
            if (resposta_conta.ok) {
                alert("Conta cadastrada com sucesso!");
                limpar();
            } else {
                const erro = await resposta_conta.json().catch(function () {
                    return null;
                }); 
                alert(erro?.mensagem || "Erro. Status: " + resposta_conta.status);
            }
    
        } catch (erro) {
            console.log(erro);
        }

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