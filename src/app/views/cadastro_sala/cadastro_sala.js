exigirPerfil("ADMIN");

const formulario = document.getElementById("room-form");
const nomeInput = document.getElementById("room-name");
const capacidadeInput = document.getElementById("room-capacity");
const buscaInput = document.getElementById("resource-search");
const listaRecursos = document.getElementById("resource-list");
const recursosSelecionadosEl = document.getElementById("selected-resources");
const contadorRecursos = document.getElementById("resources-count");
const infoCatalogo = document.getElementById("catalog-info");
const mensagem = document.getElementById("form-message");
const botaoSalvar = document.getElementById("save-button");

let recursos = [];
const recursosSelecionados = new Set();

function atualizarPrevia() {
    const nome = nomeInput.value.trim() || "Nova sala";
    const capacidade = Number(capacidadeInput.value);
    const selecionados = recursos.filter(recurso => recursosSelecionados.has(recurso.id));

    document.getElementById("preview-name").textContent = nome;
    document.getElementById("preview-capacity").textContent = capacidade > 0
        ? `Até ${capacidade} ${capacidade === 1 ? "pessoa" : "pessoas"}`
        : "Informe a capacidade";
    document.getElementById("preview-resources").textContent = selecionados.length
        ? selecionados.map(recurso => recurso.nome).join(" · ")
        : "Nenhum recurso selecionado";

    contadorRecursos.textContent = `${selecionados.length} selecionado${selecionados.length === 1 ? "" : "s"}`;
    recursosSelecionadosEl.replaceChildren();
    if (!selecionados.length) {
        const vazio = document.createElement("span");
        vazio.className = "empty-resources";
        vazio.textContent = "Nenhum recurso selecionado";
        recursosSelecionadosEl.appendChild(vazio);
    } else {
        selecionados.forEach(recurso => {
            const tag = document.createElement("span");
            tag.className = "tag";
            const nomeTag = document.createElement("span");
            nomeTag.textContent = recurso.nome;
            const remover = document.createElement("button");
            remover.type = "button";
            remover.className = "tag-close";
            remover.textContent = "×";
            remover.setAttribute("aria-label", `Remover ${recurso.nome}`);
            remover.addEventListener("click", () => {
                recursosSelecionados.delete(recurso.id);
                renderizarRecursos();
            });
            tag.append(nomeTag, remover);
            recursosSelecionadosEl.appendChild(tag);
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

async function carregarRecursos() {
    try {
        const resposta = await api("/recursos");
        if (!resposta.ok) throw new Error("Não foi possível carregar os recursos disponíveis.");
        recursos = await resposta.json();
        renderizarRecursos();
    } catch (erro) {
        listaRecursos.replaceChildren();
        const item = document.createElement("li");
        item.className = "catalog-info";
        item.textContent = erro.message || "Erro ao carregar recursos.";
        listaRecursos.appendChild(item);
        infoCatalogo.textContent = "Falha ao carregar";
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
    mensagem.textContent = "";
    mensagem.style.color = "#b42318";

    const nome = nomeInput.value.trim();
    const capacidadeMaxima = Number(capacidadeInput.value);
    if (!nome) {
        mensagem.textContent = "Informe o nome da sala.";
        nomeInput.focus();
        return;
    }
    if (!Number.isInteger(capacidadeMaxima) || capacidadeMaxima <= 0) {
        mensagem.textContent = "A capacidade máxima deve ser um número inteiro maior que zero.";
        capacidadeInput.focus();
        return;
    }

    botaoSalvar.disabled = true;
    botaoSalvar.textContent = "Cadastrando...";
    try {
        const resposta = await api("/salas/criar", {
            method: "POST",
            body: JSON.stringify({
                nome,
                capacidadeMaxima,
                recursosId: [...recursosSelecionados]
            })
        });
        const resultado = await resposta.json().catch(() => ({}));
        if (!resposta.ok) {
            throw new Error(resultado.message || (resposta.status === 403
                ? "Apenas administradores podem cadastrar salas."
                : "Não foi possível cadastrar a sala."));
        }
        mensagem.style.color = "#16803c";
        mensagem.textContent = "Sala cadastrada com sucesso!";
        formulario.reset();
        recursosSelecionados.clear();
        renderizarRecursos();
        window.setTimeout(() => { window.location.href = "../admin/admin.html#salas"; }, 700);
    } catch (erro) {
        mensagem.textContent = erro.message || "Erro de conexão com o servidor.";
    } finally {
        botaoSalvar.disabled = false;
        botaoSalvar.textContent = "Cadastrar sala →";
    }
});

carregarRecursos();
