exigirPerfil("ADMIN");
const formulario = document.getElementById("form-professor");
const mensagem = document.getElementById("mensagem-formulario");
const botaoCadastrar = document.getElementById("cadastrar-professor");
const containerDias = document.getElementById("dias-semanais");

const DIAS_SEMANA = [
    { valor: "SEGUNDA", nome: "Segunda-feira" },
    { valor: "TERCA", nome: "Terça-feira" },
    { valor: "QUARTA", nome: "Quarta-feira" },
    { valor: "QUINTA", nome: "Quinta-feira" },
    { valor: "SEXTA", nome: "Sexta-feira" }
];
const HORA_MINIMA = 8;
const HORA_MAXIMA = 18;

let salas = [];
let contadorIds = 0;
const dias = [];

function formatarHora(hora) {
    return String(hora).padStart(2, "0") + ":00";
}

function criarSelect(id, opcoes, textoPadrao) {
    const select = document.createElement("select");
    select.id = id;
    select.className = "fake-input";
    const padrao = document.createElement("option");
    padrao.value = "";
    padrao.textContent = textoPadrao;
    select.appendChild(padrao);
    opcoes.forEach(({ valor, texto }) => {
        const opcao = document.createElement("option");
        opcao.value = valor;
        opcao.textContent = texto;
        select.appendChild(opcao);
    });
    return select;
}

function criarCampo(rotulo, controle) {
    const campo = document.createElement("div");
    campo.className = "reservation-field";
    const label = document.createElement("label");
    label.htmlFor = controle.id;
    label.textContent = rotulo;
    campo.append(label, controle);
    return campo;
}

function atualizarContagem(dia) {
    const total = dia.lista.children.length;
    dia.contagem.textContent = total === 0
        ? "(sem reservas)"
        : `(${total} ${total === 1 ? "reserva" : "reservas"})`;
}

function adicionarLinha(dia) {
    const n = ++contadorIds;
    const linha = document.createElement("div");
    linha.className = "reservation-grid";
    linha.style.marginBottom = "9px";

    const horasInicio = [];
    for (let h = HORA_MINIMA; h < HORA_MAXIMA; h++) horasInicio.push({ valor: formatarHora(h), texto: formatarHora(h) });
    const horasFim = [];
    for (let h = HORA_MINIMA + 1; h <= HORA_MAXIMA; h++) horasFim.push({ valor: formatarHora(h), texto: formatarHora(h) });

    const inicio = criarSelect(`rs-inicio-${n}`, horasInicio, "Início");
    inicio.dataset.campo = "horarioInicial";
    const fim = criarSelect(`rs-fim-${n}`, horasFim, "Fim");
    fim.dataset.campo = "horarioFinal";
    const sala = criarSelect(`rs-sala-${n}`,
        salas.map(s => ({ valor: String(s.id), texto: s.nome })),
        salas.length ? "Selecione a sala" : "Nenhuma sala cadastrada");
    sala.dataset.campo = "salaId";

    const descricao = document.createElement("input");
    descricao.type = "text";
    descricao.id = `rs-descricao-${n}`;
    descricao.className = "fake-input";
    descricao.maxLength = 255;
    descricao.placeholder = "Ex.: Cálculo I - Turma A";
    descricao.dataset.campo = "descricao";

    const excluir = document.createElement("button");
    excluir.type = "button";
    excluir.className = "delete-button";
    excluir.textContent = "×";
    excluir.title = "Remover esta reserva";
    excluir.setAttribute("aria-label", `Remover reserva semanal de ${dia.nome}`);
    excluir.addEventListener("click", () => {
        linha.remove();
        atualizarContagem(dia);
    });

    linha.append(
        criarCampo("Início", inicio),
        criarCampo("Fim", fim),
        criarCampo("Sala", sala),
        criarCampo("Descrição", descricao),
        excluir
    );
    dia.lista.appendChild(linha);
    atualizarContagem(dia);
    dia.detalhes.open = true;
}

function montarDias() {
    containerDias.replaceChildren();
    dias.length = 0;
    DIAS_SEMANA.forEach(({ valor, nome }) => {
        const detalhes = document.createElement("details");
        detalhes.className = "reservation-day";

        const resumo = document.createElement("summary");
        const nomeEl = document.createElement("span");
        nomeEl.className = "day-name";
        nomeEl.textContent = nome;
        const contagem = document.createElement("span");
        contagem.className = "day-count";
        resumo.append(nomeEl, contagem);

        const conteudo = document.createElement("div");
        conteudo.className = "reservation-content";
        const lista = document.createElement("div");
        const adicionar = document.createElement("button");
        adicionar.type = "button";
        adicionar.className = "button add-reservation";
        adicionar.textContent = "+ Adicionar reserva";

        conteudo.append(lista, adicionar);
        detalhes.append(resumo, conteudo);
        containerDias.appendChild(detalhes);

        const dia = { valor, nome, detalhes, lista, contagem };
        adicionar.addEventListener("click", () => adicionarLinha(dia));
        atualizarContagem(dia);
        dias.push(dia);
    });
}

function limparReservasSemanais() {
    dias.forEach(dia => {
        dia.lista.replaceChildren();
        atualizarContagem(dia);
        dia.detalhes.open = false;
    });
}

function coletarReservasSemanais() {
    const reservas = [];
    for (const dia of dias) {
        const doDia = [];
        for (const linha of dia.lista.children) {
            const valor = campo => linha.querySelector(`[data-campo="${campo}"]`).value.trim();
            const item = {
                dia: dia.valor,
                salaId: Number(valor("salaId")),
                horarioInicial: valor("horarioInicial"),
                horarioFinal: valor("horarioFinal"),
                descricao: valor("descricao")
            };
            if (!item.salaId || !item.horarioInicial || !item.horarioFinal || !item.descricao) {
                dia.detalhes.open = true;
                return { erro: `Preencha todos os campos das reservas de ${dia.nome}.` };
            }
            if (item.horarioFinal <= item.horarioInicial) {
                dia.detalhes.open = true;
                return { erro: `${dia.nome}: o horário final deve ser posterior ao inicial.` };
            }
            if (doDia.some(outra => item.horarioInicial < outra.horarioFinal && item.horarioFinal > outra.horarioInicial)) {
                dia.detalhes.open = true;
                return { erro: `${dia.nome}: há reservas com horários sobrepostos.` };
            }
            doDia.push(item);
        }
        doDia.forEach(item => reservas.push({
            ...item,
            horarioInicial: item.horarioInicial + ":00",
            horarioFinal: item.horarioFinal + ":00"
        }));
    }
    return { reservas };
}

async function carregarSalas() {
    try {
        const resposta = await api("/salas/opcoes");
        if (!resposta.ok) throw new Error("Não foi possível carregar as salas.");
        salas = await resposta.json();
        montarDias();
    } catch (erro) {
        containerDias.replaceChildren();
        const aviso = document.createElement("p");
        aviso.className = "field-note";
        aviso.style.color = "#b42318";
        aviso.textContent = (erro.message || "Erro ao carregar as salas.") +
            " Recarregue a página para cadastrar reservas semanais.";
        containerDias.appendChild(aviso);
    }
}
carregarSalas();

formulario.addEventListener("reset", () => {
    limparReservasSemanais();
    mensagem.textContent = "";
});

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    mensagem.textContent = "";
    const dados = {
        nome: formulario.elements.nome.value.trim(),
        email: formulario.elements.email.value.trim(),
        senha: formulario.elements.senha.value
    };
    if (!dados.nome || !dados.email || dados.senha.length < 8) {
        mensagem.textContent = "Preencha os campos corretamente. A senha deve ter pelo menos 8 caracteres.";
        mensagem.style.color = "#b42318";
        return;
    }

    const semanais = coletarReservasSemanais();
    if (semanais.erro) {
        mensagem.textContent = semanais.erro;
        mensagem.style.color = "#b42318";
        return;
    }
    dados.reservasSemanais = semanais.reservas;

    botaoCadastrar.disabled = true;
    botaoCadastrar.textContent = "Cadastrando...";
    try {
        const resposta = await api("/professor/criar", {
            method: "POST",
            body: JSON.stringify(dados)
        });
        const resultado = await resposta.json().catch(() => ({}));
        if (!resposta.ok) throw new Error(resultado.message || resultado.mensagem || "Não foi possível cadastrar o professor.");
        formulario.reset();
        mensagem.textContent = "Professor cadastrado com sucesso!";
        mensagem.style.color = "#16803c";
    } catch (erro) {
        mensagem.textContent = erro.message || "Erro de conexão com o servidor.";
        mensagem.style.color = "#b42318";
    } finally {
        botaoCadastrar.disabled = false;
        botaoCadastrar.textContent = "Cadastrar professor →";
    }
});
