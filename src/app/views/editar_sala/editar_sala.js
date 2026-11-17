exigirPerfil("ADMIN");

const parametros = new URLSearchParams(window.location.search);
const salaId = Number(parametros.get("id"));
const formulario = document.getElementById("room-form");
const nomeInput = document.getElementById("room-name");
const capacidadeInput = document.getElementById("room-capacity");
const buscaInput = document.getElementById("resource-search");
const listaRecursos = document.getElementById("resource-list");
const selecionadosEl = document.getElementById("selected-resources");
const contadorEl = document.getElementById("resources-count");
const infoCatalogo = document.getElementById("catalog-info");
const mensagem = document.getElementById("form-message");
const botaoSalvar = document.getElementById("save-button");

let recursos = [];
const recursosSelecionados = new Set();
let salaAtual = null;

function mostrarMensagem(texto, sucesso = false) {
    mensagem.textContent = texto;
    mensagem.style.color = sucesso ? "#16803c" : "#b42318";
}

function atualizarPrevia() {
    const nome = nomeInput.value.trim() || "Sala sem nome";
    const capacidade = Number(capacidadeInput.value);
    const escolhidos = recursos.filter(recurso => recursosSelecionados.has(recurso.id));
    document.getElementById("preview-name").textContent = nome;
    document.getElementById("preview-capacity").textContent = capacidade > 0
        ? `Até ${capacidade} ${capacidade === 1 ? "pessoa" : "pessoas"}` : "Informe a capacidade";
    document.getElementById("preview-resources").textContent = escolhidos.length
        ? escolhidos.map(recurso => recurso.nome).join(" · ") : "Nenhum recurso selecionado";
    contadorEl.textContent = `${escolhidos.length} selecionado${escolhidos.length === 1 ? "" : "s"}`;

    selecionadosEl.replaceChildren();
    if (!escolhidos.length) {
        const vazio = document.createElement("span");
        vazio.className = "empty-resources";
        vazio.textContent = "Nenhum recurso selecionado";
        selecionadosEl.appendChild(vazio);
    } else {
        escolhidos.forEach(recurso => {
            const tag = document.createElement("span");
            tag.className = "tag";
            const texto = document.createElement("span");
            texto.textContent = recurso.nome;
            const remover = document.createElement("button");
            remover.type = "button";
            remover.className = "tag-close";
            remover.textContent = "×";
            remover.setAttribute("aria-label", `Remover ${recurso.nome}`);
            remover.addEventListener("click", () => {
                recursosSelecionados.delete(recurso.id);
                renderizarRecursos();
            });
            tag.append(texto, remover);
            selecionadosEl.appendChild(tag);
        });
    }
}

function renderizarRecursos() {
    const termo = buscaInput.value.trim().toLocaleLowerCase("pt-BR");
    const filtrados = recursos.filter(recurso => recurso.nome.toLocaleLowerCase("pt-BR").includes(termo));
    listaRecursos.replaceChildren();
    if (!filtrados.length) {
        const vazio = document.createElement("li");
        vazio.className = "catalog-info";
        vazio.textContent = recursos.length ? "Nenhum recurso encontrado." : "Nenhum recurso cadastrado.";
        listaRecursos.appendChild(vazio);
    }
    filtrados.forEach(recurso => {
        const selecionado = recursosSelecionados.has(recurso.id);
        const item = document.createElement("li");
        item.className = `catalog-item${selecionado ? " selected" : ""}`;
        item.setAttribute("role", "button");
        item.setAttribute("tabindex", "0");
        const nome = document.createElement("span");
        nome.className = "item-name";
        nome.textContent = recurso.nome;
        const acao = document.createElement("span");
        acao.className = "item-action";
        acao.textContent = selecionado ? "✓ Adicionado" : "+ Adicionar";
        item.append(nome, acao);
        const alternar = () => {
            if (recursosSelecionados.has(recurso.id)) recursosSelecionados.delete(recurso.id);
            else recursosSelecionados.add(recurso.id);
            renderizarRecursos();
        };
        item.addEventListener("click", alternar);
        item.addEventListener("keydown", evento => {
            if (evento.key === "Enter" || evento.key === " ") {
                evento.preventDefault();
                alternar();
            }
        });
        listaRecursos.appendChild(item);
    });
    infoCatalogo.textContent = `Exibindo ${filtrados.length} de ${recursos.length} recursos`;
    atualizarPrevia();
}

async function carregarDados() {
    if (!Number.isInteger(salaId) || salaId <= 0) {
        mostrarMensagem("Identificador da sala inválido. Volte à lista de salas e tente novamente.");
        document.getElementById("preview-name").textContent = "Sala não identificada";
        return;
    }

    botaoSalvar.disabled = true;
    try {
        const [respostaSalas, respostaRecursos] = await Promise.all([api("/salas"), api("/recursos")]);
        if (!respostaSalas.ok) throw new Error("Não foi possível carregar os dados das salas.");
        if (!respostaRecursos.ok) throw new Error("Não foi possível carregar os recursos.");
        const salas = await respostaSalas.json();
        recursos = await respostaRecursos.json();
        salaAtual = salas.find(sala => Number(sala.id) === salaId);
        if (!salaAtual) throw new Error("Sala não encontrada. Ela pode ter sido excluída.");

        nomeInput.value = salaAtual.nome ?? "";
        capacidadeInput.value = salaAtual.capacidadeMaxima ?? "";
        const nomesAtuais = new Set(Array.isArray(salaAtual.recursos)
            ? salaAtual.recursos.map(recurso => typeof recurso === "string" ? recurso : recurso.nome)
            : []);
        recursos.forEach(recurso => {
            if (nomesAtuais.has(recurso.nome)) recursosSelecionados.add(recurso.id);
        });
        renderizarRecursos();
        botaoSalvar.disabled = false;
    } catch (erro) {
        mostrarMensagem(erro.message || "Erro ao carregar a sala.");
        listaRecursos.replaceChildren();
        const item = document.createElement("li");
        item.className = "catalog-info";
        item.textContent = erro.message;
        listaRecursos.appendChild(item);
    }
}

nomeInput.addEventListener("input", atualizarPrevia);
capacidadeInput.addEventListener("input", atualizarPrevia);
buscaInput.addEventListener("input", renderizarRecursos);
document.getElementById("cancel-button").addEventListener("click", () => {
    window.location.href = "../admin/admin.html#salas";
});

formulario.addEventListener("submit", async evento => {
    evento.preventDefault();
    mostrarMensagem("");
    const nome = nomeInput.value.trim();
    const capacidadeMaxima = Number(capacidadeInput.value);
    if (!nome) {
        mostrarMensagem("Informe o nome da sala.");
        nomeInput.focus();
        return;
    }
    if (!Number.isInteger(capacidadeMaxima) || capacidadeMaxima <= 0) {
        mostrarMensagem("A capacidade máxima deve ser um número inteiro maior que zero.");
        capacidadeInput.focus();
        return;
    }

    botaoSalvar.disabled = true;
    botaoSalvar.textContent = "Salvando...";
    try {
        const resposta = await api(`/salas/${salaId}`, {
            method: "PUT",
            body: JSON.stringify({ nome, capacidadeMaxima, recursosId: [...recursosSelecionados] })
        });
        const resultado = await resposta.json().catch(() => ({}));
        if (!resposta.ok) throw new Error(resultado.message || "Não foi possível atualizar a sala.");
        mostrarMensagem("Sala atualizada com sucesso!", true);
        window.setTimeout(() => { window.location.href = "../admin/admin.html#salas"; }, 700);
    } catch (erro) {
        mostrarMensagem(erro.message || "Erro de conexão com o servidor.");
    } finally {
        botaoSalvar.disabled = false;
        botaoSalvar.textContent = "Salvar alterações →";
    }
});

carregarDados();
