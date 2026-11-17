exigirPerfil("ADMIN");

const nomeInput = document.getElementById("resource-name");
const buscaInput = document.getElementById("room-search");
const listaSalas = document.getElementById("room-list");
const chips = document.getElementById("selected-chips");
const contador = document.getElementById("selected-count");
const resultado = document.getElementById("result-count");
const mensagem = document.getElementById("form-message");
const formulario = document.getElementById("resource-form");
const botaoSalvar = document.getElementById("save-button");
const salasSelecionadas = new Set();
let salas = [];

function atualizarPrevia() {
    const nome = nomeInput.value.trim() || "Novo recurso";
    const selecionadas = salas.filter(s => salasSelecionadas.has(s.id));
    document.getElementById("preview-name").textContent = nome;
    document.getElementById("preview-count").textContent = `Disponível em ${selecionadas.length} ${selecionadas.length === 1 ? "sala" : "salas"}`;
    const ul = document.getElementById("preview-rooms");
    ul.replaceChildren();
    if (!selecionadas.length) {
        const li = document.createElement("li"); li.textContent = "Nenhuma sala selecionada"; ul.appendChild(li);
    } else selecionadas.forEach(s => { const li = document.createElement("li"); li.textContent = s.nome; ul.appendChild(li); });
    contador.textContent = `${selecionadas.length} selecionada${selecionadas.length === 1 ? "" : "s"}`;
    chips.replaceChildren();
    if (!selecionadas.length) {
        const vazio = document.createElement("span"); vazio.className = "select-placeholder"; vazio.textContent = "Nenhuma sala selecionada"; chips.appendChild(vazio);
    } else selecionadas.forEach(s => {
        const chip = document.createElement("span"); chip.className = "chip";
        const texto = document.createElement("span"); texto.textContent = s.nome;
        const remover = document.createElement("button"); remover.type = "button"; remover.textContent = "×"; remover.setAttribute("aria-label", `Remover ${s.nome}`);
        remover.addEventListener("click", () => { salasSelecionadas.delete(s.id); renderizarSalas(); });
        chip.append(texto, remover); chips.appendChild(chip);
    });
}

function renderizarSalas() {
    const termo = buscaInput.value.trim().toLocaleLowerCase("pt-BR");
    const filtradas = salas.filter(s => s.nome.toLocaleLowerCase("pt-BR").includes(termo));
    listaSalas.replaceChildren();
    if (!filtradas.length) {
        const vazio = document.createElement("p"); vazio.className = "room-empty"; vazio.textContent = salas.length ? "Nenhuma sala encontrada." : "Nenhuma sala cadastrada."; listaSalas.appendChild(vazio);
    }
    filtradas.forEach(s => {
        const selecionada = salasSelecionadas.has(s.id);
        const linha = document.createElement("button"); linha.type = "button"; linha.className = "room-row"; linha.dataset.id = s.id;
        const check = document.createElement("span"); check.className = `fake-check${selecionada ? " checked" : ""}`; check.textContent = selecionada ? "✓" : "";
        const nome = document.createElement("span"); nome.className = "room-name"; nome.textContent = s.nome;
        const status = document.createElement("span"); status.className = "room-status"; status.textContent = selecionada ? "Selecionada" : "+ Selecionar";
        linha.append(check, nome, status);
        linha.addEventListener("click", () => { selecionada ? salasSelecionadas.delete(s.id) : salasSelecionadas.add(s.id); renderizarSalas(); });
        listaSalas.appendChild(linha);
    });
    resultado.textContent = `Exibindo ${filtradas.length} de ${salas.length} salas`;
    atualizarPrevia();
}

async function carregarSalas() {
    try {
        const resposta = await api("/salas/opcoes");
        if (!resposta.ok) throw new Error("Não foi possível carregar as salas.");
        salas = await resposta.json();
        renderizarSalas();
    } catch (erro) {
        listaSalas.textContent = erro.message;
        resultado.textContent = "Falha ao carregar";
    }
}

nomeInput.addEventListener("input", atualizarPrevia);
buscaInput.addEventListener("input", renderizarSalas);
document.getElementById("cancel-button").addEventListener("click", () => { window.location.href = "../admin/admin.html#recursos"; });
formulario.addEventListener("submit", async evento => {
    evento.preventDefault();
    const nome = nomeInput.value.trim();
    if (!nome) { mensagem.textContent = "Informe o nome do recurso."; nomeInput.focus(); return; }
    botaoSalvar.disabled = true; botaoSalvar.textContent = "Cadastrando..."; mensagem.textContent = "";
    try {
        const resposta = await api("/recursos", { method: "POST", body: JSON.stringify({ nome, salasId: [...salasSelecionadas] }) });
        if (!resposta.ok) {
            const erro = await resposta.json().catch(() => null);
            throw new Error(erro?.message || (resposta.status === 403 ? "Apenas administradores podem cadastrar recursos." : "Não foi possível cadastrar o recurso."));
        }
        mensagem.textContent = "Recurso cadastrado com sucesso!";
        window.location.href = "../admin/admin.html#recursos";
    } catch (erro) {
        mensagem.textContent = erro.message;
    } finally {
        botaoSalvar.disabled = false; botaoSalvar.innerHTML = 'Cadastrar recurso <b>→</b>';
    }
});

carregarSalas();
