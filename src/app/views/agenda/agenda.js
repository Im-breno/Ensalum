(function () {
    "use strict";

    exigirPerfil("PROFESSOR");

    const dayNames = ["Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo"];
    const monthNames = ["janeiro", "fevereiro", "março", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"];

    const INDICE_DIA = {SEGUNDA: 0, TERCA: 1, QUARTA: 2, QUINTA: 3, SEXTA: 4};

    const calendarGrid = document.getElementById("calendar-grid");
    const weekRangeEl = document.getElementById("week-range");
    const weekNumberEl = document.getElementById("week-number");
    const totalBookingsEl = document.getElementById("total-bookings");
    const totalHoursEl = document.getElementById("total-hours");
    const prevWeekButton = document.getElementById("prev-week");
    const nextWeekButton = document.getElementById("next-week");
    const nomeProfessorEl = document.querySelector(".nome-professor");

    const hoje = stripTime(new Date());
    let deslocamentoSemana = 0;
    let reservas = [];
    let reservasSemanais = [];

    if (nomeProfessorEl) {
        nomeProfessorEl.textContent = localStorage.getItem("nome") || "Professor";
    }

    prevWeekButton.addEventListener("click", function () {
        deslocamentoSemana -= 1;
        renderizarSemana();
    });

    nextWeekButton.addEventListener("click", function () {
        deslocamentoSemana += 1;
        renderizarSemana();
    });

    carregarReservas();

    async function carregarReservas() {
        calendarGrid.innerHTML = '<div class="calendar-message">Carregando suas reservas...</div>';
        try {
            const [respostaPontuais, respostaSemanais] = await Promise.all([
                api("/reservas/minhas"),
                api("/reservas/minhas/semanais")
            ]);
            if (!respostaPontuais.ok) {
                const erro = await respostaPontuais.json().catch(() => null);
                throw new Error(erro?.message || "Não foi possível carregar suas reservas.");
            }
            if (!respostaSemanais.ok) {
                const erro = await respostaSemanais.json().catch(() => null);
                throw new Error(erro?.message || "Não foi possível carregar suas reservas semanais.");
            }
            reservas = await respostaPontuais.json();
            reservasSemanais = await respostaSemanais.json();
            renderizarSemana();
        } catch (erro) {
            calendarGrid.innerHTML = "";
            const mensagem = document.createElement("div");
            mensagem.className = "calendar-message calendar-error";
            mensagem.textContent = erro.message || "Ocorreu um erro ao carregar a agenda.";
            calendarGrid.appendChild(mensagem);
        }
    }

    function renderizarSemana() {
        const inicioSemana = getWeekStart(addDays(hoje, deslocamentoSemana * 7));
        const dias = [];
        for (let i = 0; i < 7; i += 1) dias.push(addDays(inicioSemana, i));

        const inicio = dias[0];
        const fim = addDays(dias[6], 1);
        const reservasPontuais = reservas.filter(function (reserva) {
            const data = parseDate(reserva.data);
            return data >= inicio && data < fim;
        });
        const ocorrenciasSemanais = [];
        reservasSemanais.forEach(function (semanal) {
            const indiceDia = INDICE_DIA[semanal.dia];
            if (indiceDia === undefined) return;
            ocorrenciasSemanais.push(Object.assign({}, semanal, {
                data: formatDateKey(dias[indiceDia]),
                semanal: true
            }));
        });
        const reservasSemana = reservasPontuais.concat(ocorrenciasSemanais);

        atualizarToolbar(dias, reservasSemana);
        construirCalendario(dias, reservasSemana);
    }

    function atualizarToolbar(dias, reservasSemana) {
        const inicio = dias[0];
        const fim = dias[6];
        weekRangeEl.textContent = String(inicio.getDate()).padStart(2, "0") + " - " +
            String(fim.getDate()).padStart(2, "0") + " " + monthNames[fim.getMonth()] + ", " + fim.getFullYear();
        weekNumberEl.textContent = "SEMANA " + getIsoWeekNumber(inicio);
        totalBookingsEl.textContent = reservasSemana.length + (reservasSemana.length === 1 ? " reserva" : " reservas");

        const totalHoras = reservasSemana.reduce(function (total, reserva) {
            return total + duracaoEmHoras(reserva);
        }, 0);
        const horasFormatadas = Number.isInteger(totalHoras) ? String(totalHoras) : totalHoras.toLocaleString("pt-BR", {maximumFractionDigits: 2});
        totalHoursEl.textContent = horasFormatadas + (totalHoras === 1 ? " hora" : " horas");
    }

    function construirCalendario(dias, reservasSemana) {
        calendarGrid.innerHTML = "";
        const faixa = obterFaixaDeHorarios(reservasSemana);
        const reservasPorDia = agruparPorDia(reservasSemana);

        const canto = document.createElement("div");
        canto.className = "calendar-corner";
        canto.innerHTML = "<span>HORÁRIO</span><small>Blocos de 1h</small>";
        calendarGrid.appendChild(canto);

        for (let i = 0; i < dias.length; i += 1) {
            const data = dias[i];
            const cabecalho = document.createElement("div");
            cabecalho.className = isSameDate(data, hoje) ? "day-heading today" : "day-heading";
            const nome = document.createElement("span");
            nome.textContent = dayNames[i];
            const dataEl = document.createElement("small");
            dataEl.textContent = formatDayMonth(data);
            cabecalho.append(nome, dataEl);
            if (isSameDate(data, hoje)) {
                const hojeEl = document.createElement("small");
                hojeEl.className = "today-label";
                hojeEl.textContent = "HOJE";
                cabecalho.appendChild(hojeEl);
            }
            calendarGrid.appendChild(cabecalho);
        }

        for (let hora = faixa.inicio; hora < faixa.fim; hora += 1) {
            const horario = String(hora).padStart(2, "0") + ":00";
            const rotulo = document.createElement("div");
            rotulo.className = "time-label";
            const inicioEl = document.createElement("strong");
            inicioEl.textContent = horario;
            const fimEl = document.createElement("small");
            fimEl.textContent = "às " + String(hora + 1).padStart(2, "0") + ":00";
            rotulo.append(inicioEl, fimEl);
            calendarGrid.appendChild(rotulo);

            for (let indiceDia = 0; indiceDia < 7; indiceDia += 1) {
                const dataChave = formatDateKey(dias[indiceDia]);
                const reservasDoHorario = (reservasPorDia[dataChave] || []).filter(function (reserva) {
                    return horarioInicialEmMinutos(reserva) < (hora + 1) * 60 && horarioFinalEmMinutos(reserva) > hora * 60;
                });
                const celula = document.createElement("div");
                celula.className = reservasDoHorario.length ? "calendar-cell has-booking" : "calendar-cell";

                if (reservasDoHorario.length) {
                    reservasDoHorario.forEach(function (reserva) {
                        const comecaNesteBloco = horarioInicialEmMinutos(reserva) >= hora * 60 && horarioInicialEmMinutos(reserva) < (hora + 1) * 60;
                        if (comecaNesteBloco) {
                            const cartao = document.createElement("div");
                            cartao.className = reserva.semanal ? "booking-card weekly" : "booking-card";

                            const cabecalhoCartao = document.createElement("div");
                            cabecalhoCartao.className = "booking-card-header";

                            const titulo = document.createElement("div");
                            titulo.className = "booking-title";
                            const marcador = document.createElement("i");
                            const sala = document.createElement("span");
                            sala.textContent = reserva.salaNome || ("Sala " + reserva.salaId);
                            titulo.append(marcador, sala);

                            if (reserva.semanal) {
                                const etiqueta = document.createElement("small");
                                etiqueta.className = "booking-weekly-tag";
                                etiqueta.textContent = "SEMANAL";
                                etiqueta.title = "Reserva semanal fixa, cadastrada pelo administrador";
                                cabecalhoCartao.append(titulo, etiqueta);
                            } else {
                                const botaoExcluir = document.createElement("button");
                                botaoExcluir.type = "button";
                                botaoExcluir.className = "booking-delete";
                                botaoExcluir.textContent = "×";
                                botaoExcluir.title = "Excluir minha reserva";
                                botaoExcluir.setAttribute("aria-label", "Excluir reserva");
                                botaoExcluir.addEventListener("click", function (evento) {
                                    evento.preventDefault();
                                    evento.stopPropagation();
                                    excluirReserva(reserva, botaoExcluir);
                                });
                                cabecalhoCartao.append(titulo, botaoExcluir);
                            }
                            const horarioReserva = document.createElement("div");
                            horarioReserva.className = "booking-location";
                            horarioReserva.textContent = formatTime(reserva.horarioInicial) + " – " + formatTime(reserva.horarioFinal);
                            cartao.append(cabecalhoCartao, horarioReserva);
                            if (reserva.descricao) {
                                const descricao = document.createElement("div");
                                descricao.className = "booking-description";
                                descricao.textContent = reserva.descricao;
                                cartao.appendChild(descricao);
                            }
                            celula.appendChild(cartao);
                        } else {
                            const continuacao = document.createElement("small");
                            continuacao.className = "booking-continuation";
                            continuacao.textContent = "Reserva em andamento · " + (reserva.salaNome || ("Sala " + reserva.salaId));
                            celula.appendChild(continuacao);
                        }
                    });
                } else {
                    const vazio = document.createElement("span");
                    vazio.className = "empty-label";
                    vazio.textContent = "Sem reserva";
                    const link = document.createElement("a");
                    const parametros = new URLSearchParams({
                        data: dataChave,
                        horarioInicial: horario
                    });
                    link.href = "../reserva/reserva.html?" + parametros.toString();
                    const botao = document.createElement("span");
                    botao.className = "btn-reserve";
                    botao.textContent = "+ Reservar";
                    link.appendChild(botao);
                    celula.append(vazio, link);
                }
                calendarGrid.appendChild(celula);
            }
        }
    }

    async function excluirReserva(reserva, botao) {
        const identificador = reserva.id;
        if (identificador == null) {
            alert("Não foi possível identificar esta reserva.");
            return;
        }

        const confirmar = window.confirm(
            "Deseja realmente excluir sua reserva de " +
            (reserva.salaNome || ("Sala " + reserva.salaId)) +
            " em " + reserva.data + " às " + formatTime(reserva.horarioInicial) + "?"
        );
        if (!confirmar) return;

        botao.disabled = true;
        botao.textContent = "...";

        try {
            const resposta = await api("/reservas/" + encodeURIComponent(identificador), {
                method: "DELETE"
            });

            if (!resposta.ok) {
                const erro = await resposta.json().catch(() => null);
                throw new Error(erro?.message || "Não foi possível excluir a reserva.");
            }

            reservas = reservas.filter(function (item) {
                return String(item.id) !== String(identificador);
            });
            renderizarSemana();
        } catch (erro) {
            alert(erro.message || "Erro ao comunicar com o servidor.");
            botao.disabled = false;
            botao.textContent = "×";
        }
    }

    function obterFaixaDeHorarios(lista) {
        let inicio = 8;
        let fim = 18;
        lista.forEach(function (reserva) {
            inicio = Math.min(inicio, Math.floor(horarioInicialEmMinutos(reserva) / 60));
            fim = Math.max(fim, Math.ceil(horarioFinalEmMinutos(reserva) / 60));
        });
        inicio = Math.max(0, inicio);
        fim = Math.min(24, Math.max(inicio + 1, fim));
        return {inicio, fim};
    }

    function agruparPorDia(lista) {
        return lista.reduce(function (grupos, reserva) {
            const chave = reserva.data;
            if (!grupos[chave]) grupos[chave] = [];
            grupos[chave].push(reserva);
            return grupos;
        }, {});
    }

    function duracaoEmHoras(reserva) {
        return (horarioFinalEmMinutos(reserva) - horarioInicialEmMinutos(reserva)) / 60;
    }

    function horarioInicialEmMinutos(reserva) { return timeToMinutes(reserva.horarioInicial); }
    function horarioFinalEmMinutos(reserva) { return timeToMinutes(reserva.horarioFinal); }

    function timeToMinutes(valor) {
        const partes = String(valor || "00:00").split(":");
        return Number(partes[0]) * 60 + Number(partes[1] || 0);
    }

    function formatTime(valor) {
        return String(valor || "").slice(0, 5);
    }

    function parseDate(valor) {
        const partes = String(valor).split("-").map(Number);
        return new Date(partes[0], partes[1] - 1, partes[2]);
    }

    function formatDateKey(data) {
        return data.getFullYear() + "-" + String(data.getMonth() + 1).padStart(2, "0") + "-" + String(data.getDate()).padStart(2, "0");
    }

    function getWeekStart(data) {
        const dia = data.getDay();
        return addDays(data, dia === 0 ? -6 : 1 - dia);
    }

    function addDays(data, quantidade) {
        const resultado = new Date(data);
        resultado.setDate(resultado.getDate() + quantidade);
        return stripTime(resultado);
    }

    function stripTime(data) { return new Date(data.getFullYear(), data.getMonth(), data.getDate()); }

    function formatDayMonth(data) {
        return String(data.getDate()).padStart(2, "0") + "/" + String(data.getMonth() + 1).padStart(2, "0");
    }

    function getIsoWeekNumber(data) {
        const alvo = new Date(Date.UTC(data.getFullYear(), data.getMonth(), data.getDate()));
        const numeroDia = alvo.getUTCDay() || 7;
        alvo.setUTCDate(alvo.getUTCDate() + 4 - numeroDia);
        const inicioAno = new Date(Date.UTC(alvo.getUTCFullYear(), 0, 1));
        return Math.ceil((((alvo - inicioAno) / 86400000) + 1) / 7);
    }

    function isSameDate(a, b) {
        return a.getFullYear() === b.getFullYear() && a.getMonth() === b.getMonth() && a.getDate() === b.getDate();
    }
})();
