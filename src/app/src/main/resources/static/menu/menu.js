window.onload = function() {
    exigirPerfil();
};

(function () {
    "use strict";

    exigirPerfil("PROFESSOR");

    const nome = localStorage.getItem("nome") || "Professor";
    const nomeExibicao = nome.trim().split(/\s+/)[0] || "Professor";
    const nomeCabecalho = document.querySelector(".nome-professor");
    const saudacao = document.getElementById("saudacao-professor");
    const dataAtual = document.getElementById("data-atual");
    const lista = document.getElementById("lista-reservas");

    nomeCabecalho.textContent = nome;
    saudacao.textContent = nomeExibicao;
    dataAtual.textContent = new Intl.DateTimeFormat("pt-BR", {
        weekday: "long", day: "numeric", month: "long", year: "numeric"
    }).format(new Date());

    carregarReservasDeHoje();

    async function carregarReservasDeHoje() {
        lista.innerHTML = '<p class="mensagem-lista">Carregando suas reservas...</p>';
        try {
            const resposta = await api("/reservas/minhas/hoje");
            if (!resposta.ok) {
                const erro = await resposta.json().catch(() => null);
                throw new Error(erro?.message || "Não foi possível carregar suas reservas.");
            }

            const reservas = await resposta.json();
            const agora = new Date();
            const minutosAgora = agora.getHours() * 60 + agora.getMinutes();
            const proximas = reservas
                .filter(reserva => minutos(reserva.horarioFinal) > minutosAgora)
                .sort((a, b) => minutos(a.horarioInicial) - minutos(b.horarioInicial));

            renderizarReservas(proximas);
        } catch (erro) {
            mostrarMensagem(erro.message || "Ocorreu um erro ao carregar suas reservas.", true);
        }
    }

    function renderizarReservas(reservas) {
        lista.innerHTML = "";
        if (reservas.length === 0) {
            mostrarMensagem("Você não possui próximas reservas para hoje.");
            return;
        }

        reservas.forEach((reserva, indice) => {
            const cartao = document.createElement("article");
            cartao.className = "reserva-card";

            const horario = document.createElement("div");
            horario.className = "reserva-horario";
            const inicio = document.createElement("strong");
            inicio.textContent = formatarHora(reserva.horarioInicial);
            const separador = document.createElement("span");
            separador.textContent = "até";
            const fim = document.createElement("span");
            fim.textContent = formatarHora(reserva.horarioFinal);
            horario.append(inicio, separador, fim);

            const conteudo = document.createElement("div");
            conteudo.className = "reserva-conteudo";
            const titulo = document.createElement("h3");
            titulo.textContent = reserva.descricao || "Reserva sem descrição";
            const sala = document.createElement("p");
            sala.textContent = reserva.salaNome || ("Sala " + reserva.salaId);
            conteudo.append(titulo, sala);

            const posicao = document.createElement("span");
            posicao.className = "reserva-posicao";
            posicao.textContent = String(indice + 1).padStart(2, "0");

            cartao.append(horario, conteudo, posicao);
            lista.appendChild(cartao);
        });
    }

    function mostrarMensagem(texto, erro) {
        lista.innerHTML = "";
        const mensagem = document.createElement("p");
        mensagem.className = erro ? "mensagem-lista mensagem-erro" : "mensagem-lista";
        mensagem.textContent = texto;
        lista.appendChild(mensagem);
    }

    function minutos(horario) {
        const partes = String(horario || "00:00").split(":").map(Number);
        return (partes[0] || 0) * 60 + (partes[1] || 0);
    }

    function formatarHora(horario) {
        return String(horario || "").slice(0, 5);
    }
})();
