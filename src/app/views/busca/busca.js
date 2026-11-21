(function () {
    "use strict";

    if (!exigirPerfis("PROFESSOR", "VISITANTE")) return;
    const visitante = localStorage.getItem("funcao") === "VISITANTE";
    if (visitante) {
        const sidebar = document.querySelector(".sidebar");
        sidebar.classList.add("visitante");

        // O visitante só mantém a busca e a opção de sair no rodapé da sidebar.
        sidebar.querySelectorAll('a[href="../menu/index.html"], a[href="../agenda/agenda.html"], a[href="../reserva/reserva.html"], a[href="#"]').forEach(link => link.remove());

        // Garante que o atalho de logout esteja sempre presente no final da sidebar.
        let areaInferior = sidebar.querySelector(".sidebar-bottom");
        if (!areaInferior) {
            areaInferior = document.createElement("div");
            areaInferior.className = "sidebar-bottom";
            sidebar.appendChild(areaInferior);
        }

        let linkSair = areaInferior.querySelector("[data-logout]");
        if (!linkSair) {
            linkSair = document.createElement("a");
            linkSair.className = "link-sidebar";
            linkSair.href = "../login/login.html";
            linkSair.setAttribute("data-logout", "");
            linkSair.setAttribute("aria-label", "Sair da conta");
            linkSair.title = "Sair da conta";
            linkSair.innerHTML = '<span class="sidebar-icon" aria-hidden="true">↗</span><span class="sidebar-label">Sair da conta</span>';
            areaInferior.appendChild(linkSair);
        }

        document.querySelector(".nome-professor").textContent = "Visitante";
        document.querySelector(".foto-professor").textContent = "V";
        document.querySelector(".perfil-professor").setAttribute("aria-label", "Perfil de visitante");
        document.querySelector(".busca-titulo .subtitulo").textContent = "Consulte a disponibilidade das salas utilizando os filtros abaixo.";
    }

    const form = document.querySelector(".filtros-busca");
    const campoData = document.getElementById("busca-data");
    const campoHorario = document.getElementById("busca-inicio");
    const campoCapacidade = document.getElementById("busca-capacidade");
    const opcoesRecursos = document.getElementById("opcoes-recursos");
    const resumo = document.getElementById("resumo-busca");
    const contagem = document.getElementById("contagem-salas");
    const grade = document.getElementById("room-grid");
    const nota = document.getElementById("nota-resultados");
    const detalhesRecursos = document.querySelector(".filtro-recursos");

    campoData.value = dataLocalISO(new Date());
    campoData.min = campoData.value;

    let recursosDisponiveis = [];

    carregarRecursos().then(buscarSalas);

    form.addEventListener("submit", function (evento) {
        evento.preventDefault();
        buscarSalas();
    });

    form.addEventListener("reset", function () {
        window.setTimeout(function () {
            campoData.value = dataLocalISO(new Date());
            campoHorario.value = "08:00";
            campoCapacidade.value = "0";
            document.getElementById("disp-todas").checked = true;
            opcoesRecursos.querySelectorAll('input[type="checkbox"]').forEach(c => c.checked = false);
            buscarSalas();
        }, 0);
    });

    async function carregarRecursos() {
        try {
            const resposta = await api("/recursos");
            if (!resposta.ok) throw new Error("Não foi possível carregar os recursos.");
            recursosDisponiveis = await resposta.json();
            opcoesRecursos.replaceChildren();

            if (!recursosDisponiveis.length) {
                const vazio = document.createElement("span");
                vazio.textContent = "Nenhum recurso cadastrado.";
                opcoesRecursos.appendChild(vazio);
                return;
            }

            recursosDisponiveis.forEach(function (recurso) {
                const label = document.createElement("label");
                const checkbox = document.createElement("input");
                checkbox.type = "checkbox";
                checkbox.name = "recursos";
                checkbox.value = recurso.nome;
                checkbox.addEventListener("change", atualizarResumoRecursos);
                label.append(checkbox, document.createTextNode(" " + recurso.nome));
                opcoesRecursos.appendChild(label);
            });
        } catch (erro) {
            opcoesRecursos.textContent = erro.message || "Erro ao carregar recursos.";
        }
    }

    function atualizarResumoRecursos() {
        const selecionados = Array.from(opcoesRecursos.querySelectorAll("input:checked"))
            .map(input => input.value);
        const summary = detalhesRecursos.querySelector("summary");
        summary.childNodes[0].textContent = selecionados.length
            ? selecionados.join(", ")
            : "Todos os recursos";
    }

    async function buscarSalas() {
        const data = campoData.value;
        const inicio = campoHorario.value;
        if (!data || !inicio) {
            mostrarErro("Informe a data e o horário desejados.");
            return;
        }

        const [hora, minuto] = inicio.split(":").map(Number);
        const fimDate = new Date(2000, 0, 1, hora + 1, minuto);
        const fim = String(fimDate.getHours()).padStart(2, "0") + ":" +
            String(fimDate.getMinutes()).padStart(2, "0");

        const selecionados = Array.from(opcoesRecursos.querySelectorAll("input:checked"))
            .map(input => input.value);
        const params = new URLSearchParams({
            data: data,
            horarioInicial: inicio + ":00",
            horarioFinal: fim + ":00",
            capacidadeMinima: campoCapacidade.value || "0"
        });
        selecionados.forEach(recurso => params.append("recursos", recurso));

        contagem.textContent = "Buscando...";
        resumo.textContent = "";
        nota.textContent = "";
        grade.replaceChildren();

        try {
            const resposta = await api("/salas/busca?" + params.toString());
            if (!resposta.ok) {
                const erro = await resposta.json().catch(() => null);
                throw new Error(erro?.message || "Não foi possível buscar as salas.");
            }
            const salas = await resposta.json();
            const disponibilidade = document.querySelector('input[name="disponibilidade"]:checked').value;
            const filtradas = salas.filter(sala =>
                disponibilidade === "todas" ||
                (disponibilidade === "disponiveis" && sala.disponivel) ||
                (disponibilidade === "indisponiveis" && !sala.disponivel)
            );

            renderizarSalas(filtradas, inicio, fim);
            const disponiveis = salas.filter(sala => sala.disponivel).length;
            contagem.textContent = `${filtradas.length} ${filtradas.length === 1 ? "sala encontrada" : "salas encontradas"} · ${disponiveis} disponíveis · ${salas.length - disponiveis} não disponíveis`;
            resumo.textContent = `${formatarData(data)} · ${inicio}–${fim} · ` +
                (Number(campoCapacidade.value) > 0
                    ? `A partir de ${campoCapacidade.value} pessoas`
                    : "Qualquer capacidade") +
                (selecionados.length ? " · Recursos: " + selecionados.join(", ") : "");
            nota.textContent = filtradas.length
                ? `Exibindo ${filtradas.length} de ${salas.length} salas que atendem aos filtros.`
                : "Nenhuma sala atende aos filtros selecionados.";
        } catch (erro) {
            mostrarErro(erro.message || "Erro ao consultar o servidor.");
        }
    }

    function renderizarSalas(salas, inicio, fim) {
        grade.replaceChildren();
        salas.forEach(function (sala) {
            const card = document.createElement("article");
            card.className = "room-card";

            const topo = document.createElement("div");
            topo.className = "card-topo";
            const status = document.createElement("span");
            status.className = "status";
            status.textContent = sala.disponivel ? "[ Disponível ]" : "[ Não disponível ]";
            topo.appendChild(status);

            const titulo = document.createElement("h3");
            titulo.textContent = sala.nome;

            const capacidade = document.createElement("p");
            capacidade.className = "capacity";
            capacidade.textContent = `Até ${sala.capacidadeMaxima} ${sala.capacidadeMaxima === 1 ? "pessoa" : "pessoas"}`;

            const recursos = document.createElement("p");
            recursos.className = "resources";
            recursos.textContent = sala.recursos && sala.recursos.length
                ? sala.recursos.join(" · ")
                : "Nenhum recurso cadastrado";

            const periodo = document.createElement("p");
            periodo.className = "periodo";
            periodo.textContent = sala.disponivel
                ? `Livre no período · ${inicio}–${fim}`
                : `Indisponível no período · ${inicio}–${fim}`;

            card.append(topo, titulo, capacidade, recursos, periodo);

            if (visitante) {
                const consulta = document.createElement("span");
                consulta.className = "botao-reserva indisponivel";
                consulta.textContent = "Somente consulta";
                card.appendChild(consulta);
            } else if (sala.disponivel) {
                const link = document.createElement("a");
                link.className = "botao-reserva";
                link.href = `../reserva/reserva.html?data=${encodeURIComponent(campoData.value)}&horarioInicial=${encodeURIComponent(inicio)}`;
                link.append(document.createTextNode("Reservar sala "));
                const seta = document.createElement("span");
                seta.setAttribute("aria-hidden", "true");
                seta.textContent = "→";
                link.appendChild(seta);
                card.appendChild(link);
            } else {
                const indisponivel = document.createElement("span");
                indisponivel.className = "botao-reserva indisponivel";
                indisponivel.setAttribute("aria-disabled", "true");
                indisponivel.textContent = "Reserva indisponível";
                card.appendChild(indisponivel);
            }
            grade.appendChild(card);
        });
    }

    function mostrarErro(mensagem) {
        contagem.textContent = "Falha na busca";
        grade.replaceChildren();
        nota.textContent = mensagem;
    }

    function formatarData(valor) {
        const [ano, mes, dia] = valor.split("-").map(Number);
        return new Intl.DateTimeFormat("pt-BR").format(new Date(ano, mes - 1, dia));
    }

    function dataLocalISO(data) {
        return data.getFullYear() + "-" + String(data.getMonth() + 1).padStart(2, "0") +
            "-" + String(data.getDate()).padStart(2, "0");
    }
})();
