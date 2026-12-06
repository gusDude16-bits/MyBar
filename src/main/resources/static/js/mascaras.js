function formatar_cpf(valor) {
    return valor
        .replace(/\D/g, "")
        .slice(0, 11)
        .replace(/(\d{3})(\d)/, "$1.$2")
        .replace(/(\d{3})(\d)/, "$1.$2")
        .replace(/(\d{3})(\d{1,2})/, "$1-$2");
}

function formatar_celular(valor) {
    let numeros = valor.replace(/\D/g, "").slice(0, 11);

    if (numeros.length <= 2) {
        return numeros;
    }

    if (numeros.length <= 7) {
        return numeros.replace(/(\d{2})(\d+)/, "$1 $2");
    }

    return numeros.replace(/(\d{2})(\d{4, 5})(\d{4})/, "$1 $2-$3");
}

document.addEventListener("DOMContentLoaded", function () {
    const campoCPF = document.querySelector("#cpf");
    const campoTel = document.querySelector("#celular");

    if (campoCPF) {
        campoCPF.maxLength = 14;
        campoCPF.addEventListener("input", function (e) {
            e.target.value = formatar_cpf(e.target.value);
        })
    }

    if (campoTel) {
        campoTel.maxLength = 13;
        campoTel.addEventListener("input", function (e) {
            e.target.value = formatar_celular(e.target.value);
        });
    }
});

function cpfValido(cpf) {
    const numeros = cpf.replace(/\D/g, "");
    if (numeros.length !== 11 || /^(\d)\1{10}$/.test(numeros)) return false;

    for (const tamanho of [9, 10]) {
        let soma = 0;

        for (let i = 0; i < tamanho; i++) {
            soma += Number(numeros[i]) * (tamanho + 1 - i);
        }

        const digito = ((soma * 10) % 11) % 10;
        if (digito !== Number(numeros[tamanho])) return false;
    }

    return true;
}