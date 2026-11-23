exigirPerfil("ADMIN");

async function mensagemErro(resposta, mensagemPadrao) {
    const erro = await resposta.json().catch(() => null);
    return erro?.message || mensagemPadrao;
}

async function excluirSala(id, nome, botao) {
    if (!confirm(`Tem certeza de que deseja excluir a sala "${nome}"?`)) return;
    botao.disabled = true;
    try {
        const resposta = await api(`/salas/${id}`, { method: "DELETE" });
        if (!resposta.ok) throw new Error(await mensagemErro(resposta, "Não foi possível excluir a sala."));
        await carregarSalas();
    } catch (erro) {
        alert(erro.message);
        botao.disabled = false;
    }
}

async function excluirRecurso(id, nome, botao) {
    if (!confirm(`Tem certeza de que deseja excluir o recurso "${nome}"? Ele também será removido de todas as salas em que está associado.`)) return;
    botao.disabled = true;
    try {
        const resposta = await api(`/recursos/${id}`, { method: "DELETE" });
        if (!resposta.ok) throw new Error(await mensagemErro(resposta, "Não foi possível excluir o recurso."));
        await Promise.all([carregarRecursos(), carregarSalas()]);
    } catch (erro) {
        alert(erro.message);
        botao.disabled = false;
    }
}

async function carregarSalas() {
    const corpo = document.getElementById("lista-salas");
    try {
        const resposta = await api("/salas");
        if (!resposta.ok) throw new Error("Não foi possível carregar as salas.");

        const salas = await resposta.json();
        document.getElementById("contador-salas").textContent = salas.length;
        corpo.replaceChildren();

        if (!salas.length) {
            const linha = document.createElement("tr");
            const celula = document.createElement("td");
            celula.colSpan = 4;
            celula.textContent = "Nenhuma sala cadastrada.";
            linha.appendChild(celula);
            corpo.appendChild(linha);
            return;
        }

        salas.forEach(sala => {
            const linha = document.createElement("tr");
            const identificacao = document.createElement("td");
            identificacao.textContent = sala.nome ?? "—";

            const capacidade = document.createElement("td");
            capacidade.textContent = sala.capacidadeMaxima != null
                ? `${sala.capacidadeMaxima} pessoas`
                : "—";

            const recursos = document.createElement("td");
            const nomesRecursos = Array.isArray(sala.recursos)
                ? sala.recursos.map(recurso => typeof recurso === "string" ? recurso : recurso.nome).filter(Boolean)
                : [];
            recursos.textContent = nomesRecursos.length ? nomesRecursos.join(", ") : "Nenhum recurso";

            const acao = document.createElement("td");
            acao.className = "celula-acao";
            const botaoEditar = document.createElement("a");
            botaoEditar.className = "botao-editar";
            botaoEditar.textContent = "Editar";
            botaoEditar.href = `../editar_sala/editar_sala.html?id=${encodeURIComponent(sala.id)}`;

            const botaoExcluir = document.createElement("button");
            botaoExcluir.type = "button";
            botaoExcluir.className = "botao-excluir";
            botaoExcluir.textContent = "Excluir";
            botaoExcluir.addEventListener("click", () => excluirSala(sala.id, sala.nome, botaoExcluir));
            acao.append(botaoEditar, botaoExcluir);

            linha.append(identificacao, capacidade, recursos, acao);
            corpo.appendChild(linha);
        });
    } catch (erro) {
        document.getElementById("contador-salas").textContent = "—";
        corpo.replaceChildren();
        const linha = document.createElement("tr");
        const celula = document.createElement("td");
        celula.colSpan = 4;
        celula.textContent = erro.message;
        linha.appendChild(celula);
        corpo.appendChild(linha);
    }
}
carregarSalas();

async function alternarStatusProfessor(professor, botao) {
    const vaiDesativar = professor.ativo;
    const confirmacao = vaiDesativar
        ? `Deseja desativar ${professor.nome}? Todas as reservas pontuais e recorrentes desse professor serão apagadas.`
        : `Deseja reativar ${professor.nome}?`;
    if (!confirm(confirmacao)) return;

    botao.disabled = true;
    try {
        const resposta = await api(`/professor/${professor.id}/status`, { method: "PATCH" });
        if (!resposta.ok) throw new Error(await mensagemErro(resposta, "Não foi possível alterar o status do professor."));
        await Promise.all([carregarProfessores(), carregarReservas(), carregarReservasSemanais()]);
    } catch (erro) {
        alert(erro.message);
        botao.disabled = false;
    }
}

async function carregarProfessores() {
    const corpo = document.getElementById("lista-professores");
    try {
        const resposta = await api("/professor");
        if (!resposta.ok) throw new Error("Não foi possível carregar os professores.");
        const professores = await resposta.json();
        document.getElementById("contador-professores").textContent = professores.length;
        corpo.replaceChildren();
        if (professores.length === 0) {
            const linha = document.createElement("tr");
            const celula = document.createElement("td");
            celula.colSpan = 4;
            celula.textContent = "Nenhum professor cadastrado.";
            linha.appendChild(celula);
            corpo.appendChild(linha);
            return;
        }
        professores.forEach((professor) => {
            const linha = document.createElement("tr");
            [professor.nome, professor.email].forEach((valor) => {
                const celula = document.createElement("td");
                celula.textContent = valor;
                linha.appendChild(celula);
            });
            const status = document.createElement("td");
            const etiqueta = document.createElement("span");
            etiqueta.className = professor.ativo ? "status" : "status desativado";
            etiqueta.textContent = professor.ativo ? "Ativo" : "Desativado";
            status.appendChild(etiqueta);
            linha.appendChild(status);
            const acao = document.createElement("td");
            acao.className = "celula-acao";
            const botaoStatus = document.createElement("button");
            botaoStatus.type = "button";
            botaoStatus.className = professor.ativo ? "botao-desativar" : "botao-ativar";
            botaoStatus.textContent = professor.ativo ? "Desativar" : "Ativar";
            botaoStatus.addEventListener("click", () => alternarStatusProfessor(professor, botaoStatus));
            acao.appendChild(botaoStatus);
            linha.appendChild(acao);
            corpo.appendChild(linha);
        });
    } catch (erro) {
        document.getElementById("contador-professores").textContent = "—";
        corpo.replaceChildren();
        const linha = document.createElement("tr");
        const celula = document.createElement("td");
        celula.colSpan = 4;
        celula.textContent = erro.message;
        linha.appendChild(celula);
        corpo.appendChild(linha);
    }
}
carregarProfessores();

async function carregarRecursos() {
    const corpo = document.getElementById("lista-recursos");
    try {
        const resposta = await api("/recursos");
        if (!resposta.ok) throw new Error("Não foi possível carregar os recursos.");
        const recursos = await resposta.json();
        corpo.replaceChildren();
        if (!recursos.length) {
            const linha = document.createElement("tr"); const celula = document.createElement("td");
            celula.colSpan = 4; celula.textContent = "Nenhum recurso cadastrado."; linha.appendChild(celula); corpo.appendChild(linha); return;
        }
        recursos.forEach(recurso => {
            const linha = document.createElement("tr");
            const id = document.createElement("td"); const etiqueta = document.createElement("span");
            etiqueta.className = "id-recurso"; etiqueta.textContent = String(recurso.id).padStart(3, "0"); id.appendChild(etiqueta);
            const nome = document.createElement("td"); nome.textContent = recurso.nome;
            const quantidade = document.createElement("td"); quantidade.textContent = String(recurso.quantidadeSalas ?? 0).padStart(2, "0");
            const acao = document.createElement("td"); acao.className = "celula-acao";
            const botaoExcluir = document.createElement("button");
            botaoExcluir.type = "button";
            botaoExcluir.className = "botao-excluir";
            botaoExcluir.textContent = "Excluir";
            botaoExcluir.addEventListener("click", () => excluirRecurso(recurso.id, recurso.nome, botaoExcluir));
            acao.appendChild(botaoExcluir);
            linha.append(id, nome, quantidade, acao); corpo.appendChild(linha);
        });
    } catch (erro) {
        corpo.replaceChildren(); const linha = document.createElement("tr"); const celula = document.createElement("td");
        celula.colSpan = 4; celula.textContent = erro.message; linha.appendChild(celula); corpo.appendChild(linha);
    }
}
carregarRecursos();

function formatarData(data) {
    if (!data) return "—";
    const [ano, mes, dia] = data.split("-");
    return `${dia}/${mes}/${ano}`;
}

function formatarHorario(horario) {
    return horario ? horario.substring(0, 5) : "—";
}

function preencherTabelaReservas(corpo, reservas, limite = null) {
    corpo.replaceChildren();
    const exibidas = limite === null ? reservas : reservas.slice(0, limite);

    if (!exibidas.length) {
        const linha = document.createElement("tr");
        const celula = document.createElement("td");
        celula.colSpan = 4;
        celula.textContent = "Nenhuma reserva cadastrada.";
        linha.appendChild(celula);
        corpo.appendChild(linha);
        return;
    }

    exibidas.forEach(reserva => {
        const linha = document.createElement("tr");
        const sala = document.createElement("td");
        sala.textContent = reserva.salaNome || "Sala não identificada";

        const professor = document.createElement("td");
        professor.textContent = reserva.professorNome || "Professor não identificado";

        const data = document.createElement("td");
        data.textContent = formatarData(reserva.data);

        const horario = document.createElement("td");
        horario.textContent = `${formatarHorario(reserva.horarioInicial)}–${formatarHorario(reserva.horarioFinal)}`;

        linha.append(sala, professor, data, horario);
        corpo.appendChild(linha);
    });
}

async function carregarReservas() {
    const tabelaTodas = document.getElementById("lista-reservas");
    const tabelaRecentes = document.getElementById("lista-reservas-recentes");

    try {
        const resposta = await api("/reservas");
        if (!resposta.ok) throw new Error("Não foi possível carregar as reservas.");

        const reservas = await resposta.json();
        document.getElementById("contador-reservas").textContent = reservas.length;
        preencherTabelaReservas(tabelaTodas, reservas);
        preencherTabelaReservas(tabelaRecentes, reservas, 4);
    } catch (erro) {
        document.getElementById("contador-reservas").textContent = "—";
        [tabelaTodas, tabelaRecentes].forEach(corpo => {
            corpo.replaceChildren();
            const linha = document.createElement("tr");
            const celula = document.createElement("td");
            celula.colSpan = 4;
            celula.textContent = erro.message;
            linha.appendChild(celula);
            corpo.appendChild(linha);
        });
    }
}

carregarReservas();


const ROTULO_DIA = {
    SEGUNDA: "Segunda-feira",
    TERCA: "Terça-feira",
    QUARTA: "Quarta-feira",
    QUINTA: "Quinta-feira",
    SEXTA: "Sexta-feira"
};

async function carregarReservasSemanais() {
    const corpo = document.getElementById("lista-reservas-semanais");

    function linhaMensagem(texto) {
        corpo.replaceChildren();
        const linha = document.createElement("tr");
        const celula = document.createElement("td");
        celula.colSpan = 5;
        celula.textContent = texto;
        linha.appendChild(celula);
        corpo.appendChild(linha);
    }

    try {
        const resposta = await api("/reservas/semanais");
        if (!resposta.ok) throw new Error("Não foi possível carregar as reservas semanais.");
        const semanais = await resposta.json();
        if (!semanais.length) {
            linhaMensagem("Nenhuma reserva semanal cadastrada.");
            return;
        }
        corpo.replaceChildren();
        semanais.forEach(reserva => {
            const linha = document.createElement("tr");
            const valores = [
                reserva.salaNome || "Sala não identificada",
                reserva.professorNome || "Professor não identificado",
                ROTULO_DIA[reserva.dia] || reserva.dia,
                `${formatarHorario(reserva.horarioInicial)}–${formatarHorario(reserva.horarioFinal)}`,
                reserva.descricao || "—"
            ];
            valores.forEach(valor => {
                const celula = document.createElement("td");
                celula.textContent = valor;
                linha.appendChild(celula);
            });
            corpo.appendChild(linha);
        });
    } catch (erro) {
        linhaMensagem(erro.message);
    }
}

carregarReservasSemanais();
