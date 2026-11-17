(function () {
    "use strict";

    exigirPerfil("PROFESSOR");

    const form = document.getElementById("form-reserva");
    const campoSala = document.getElementById("sala");
    const campoData = document.getElementById("data");
    const campoHorario = document.getElementById("horario-inicial");
    const campoDescricao = document.getElementById("descricao");
    const mensagem = document.getElementById("mensagem-reserva");
    const botaoEnviar = form.querySelector(".submit-button");

    document.getElementById("nome-professor").textContent = localStorage.getItem("nome") || "Professor";
    atualizarLimitesData();

    // Recupera a data e o horário enviados pela célula selecionada na agenda.
    const parametros = new URLSearchParams(window.location.search);
    const dataSelecionada = parametros.get("data");
    const horarioSelecionado = parametros.get("horarioInicial");

    if (dataSelecionada && /^\d{4}-\d{2}-\d{2}$/.test(dataSelecionada)) {
        campoData.value = dataSelecionada;
    }

    if (horarioSelecionado && /^\d{2}:\d{2}$/.test(horarioSelecionado)) {
        const horarioExiste = Array.from(campoHorario.options).some(function (opcao) {
            return opcao.value === horarioSelecionado;
        });
        if (horarioExiste) campoHorario.value = horarioSelecionado;
    }

    carregarSalas();

    form.addEventListener("submit", async function (evento) {
        evento.preventDefault();
        limparMensagem();

        const horarioInicial = campoHorario.value;
        atualizarLimitesData();
        if (campoData.value < campoData.min || campoData.value > campoData.max) {
            mostrarMensagem("A data da reserva deve estar entre hoje e daqui a um ano.", "erro");
            return;
        }
        if (!campoSala.value || !campoData.value || !horarioInicial || !campoDescricao.value.trim()) {
            mostrarMensagem("Preencha todos os campos para continuar.", "erro");
            return;
        }

        // Impede reservas cujo horário de início já passou no dia atual.
        const agora = new Date();
        if (campoData.value === dataLocalISO(agora)) {
            const [hora, minuto] = horarioInicial.split(":").map(Number);
            const horarioReserva = hora * 60 + minuto;
            const horarioAtual = agora.getHours() * 60 + agora.getMinutes();

            if (horarioReserva < horarioAtual) {
                mostrarMensagem("Não é possível reservar um horário que já passou. Selecione um horário futuro.", "erro");
                return;
            }
        }

        botaoEnviar.disabled = true;
        botaoEnviar.textContent = "Enviando...";

        try {
            const resposta = await api("/reservas", {
                method: "POST",
                body: JSON.stringify({
                    salaId: Number(campoSala.value),
                    data: campoData.value,
                    horarioInicial: horarioInicial + ":00",
                    horarioFinal: adicionarUmaHora(horarioInicial) + ":00",
                    descricao: campoDescricao.value.trim()
                })
            });

            if (!resposta.ok) {
                const erro = await resposta.json().catch(() => null);
                throw new Error(erro?.message || "Não foi possível realizar a reserva.");
            }

            mostrarMensagem("Reserva realizada com sucesso! Ela já foi salva no sistema.", "sucesso");
            form.reset();
            atualizarLimitesData();
        } catch (erro) {
            mostrarMensagem(erro.message || "Erro ao comunicar com o servidor.", "erro");
        } finally {
            botaoEnviar.disabled = false;
            botaoEnviar.innerHTML = 'Reservar sala <span>→</span>';
        }
    });

    document.getElementById("cancelar-reserva").addEventListener("click", function () {
        form.reset();
        limparMensagem();
    });

    async function carregarSalas() {
        try {
            const resposta = await api("/salas/opcoes");
            if (!resposta.ok) throw new Error("Não foi possível carregar as salas.");
            const salas = await resposta.json();
            campoSala.innerHTML = '<option value="" selected disabled>Selecione uma sala</option>';
            salas.forEach(function (sala) {
                const opcao = document.createElement("option");
                opcao.value = sala.id;
                opcao.textContent = sala.nome;
                campoSala.appendChild(opcao);
            });
            if (salas.length === 0) {
                campoSala.innerHTML = '<option value="" selected disabled>Nenhuma sala cadastrada</option>';
            }
        } catch (erro) {
            campoSala.innerHTML = '<option value="" selected disabled>Erro ao carregar salas</option>';
            mostrarMensagem(erro.message, "erro");
        }
    }

    function adicionarUmaHora(horario) {
        const partes = horario.split(":").map(Number);
        const data = new Date(2000, 0, 1, partes[0] + 1, partes[1]);
        return String(data.getHours()).padStart(2, "0") + ":" + String(data.getMinutes()).padStart(2, "0");
    }

    function atualizarLimitesData() {
        const hoje = new Date();
        const limite = new Date(hoje.getFullYear() + 1, hoje.getMonth(), hoje.getDate());
        campoData.min = dataLocalISO(hoje);
        campoData.max = dataLocalISO(limite);
    }

    function dataLocalISO(data) {
        return data.getFullYear() + "-" + String(data.getMonth() + 1).padStart(2, "0") + "-" + String(data.getDate()).padStart(2, "0");
    }

    function mostrarMensagem(texto, tipo) {
        mensagem.textContent = texto;
        mensagem.className = "mensagem-reserva " + tipo;
    }

    function limparMensagem() {
        mensagem.textContent = "";
        mensagem.className = "mensagem-reserva";
    }
})();
