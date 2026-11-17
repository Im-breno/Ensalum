exigirPerfil("ADMIN");

const dias = [
  ["SEGUNDA", "Segunda-feira", "SEG"], ["TERCA", "Terça-feira", "TER"],
  ["QUARTA", "Quarta-feira", "QUA"], ["QUINTA", "Quinta-feira", "QUI"],
  ["SEXTA", "Sexta-feira", "SEX"], ["SABADO", "Sábado", "SÁB"], ["DOMINGO", "Domingo", "DOM"]
];
const containerDias = document.getElementById("dias-semana");
const formulario = document.getElementById("form-professor");
const mensagem = document.getElementById("mensagem-formulario");
const botao = document.getElementById("cadastrar-professor");
let salas = [];

function criarDia([codigo, nome]) {
  const details = document.createElement("details");
  details.className = "reservation-day";
  details.dataset.dia = codigo;
  const summary = document.createElement("summary");
  summary.innerHTML = `<span class="day-name">${nome}</span><span class="day-count">0 reservas</span><span class="day-summary">Sem reservas</span><span class="add-summary">+ Adicionar reserva</span>`;
  const conteudo = document.createElement("div");
  conteudo.className = "reservation-content";
  const lista = document.createElement("div");
  lista.className = "reservations-list";
  const adicionar = document.createElement("button");
  adicionar.type = "button"; adicionar.className = "add-reservation"; adicionar.textContent = "+ Adicionar reserva";
  adicionar.addEventListener("click", () => { adicionarReserva(details, lista); details.open = true; atualizarPreview(); });
  conteudo.append(lista, adicionar); details.append(summary, conteudo); return details;
}

function adicionarReserva(diaEl, lista, valores = {}) {
  const linha = document.createElement("div"); linha.className = "reservation-grid reservation-row";
  const salaOptions = salas.map(s => `<option value="${s.id}" ${String(s.id) === String(valores.salaId || "") ? "selected" : ""}>${escapeHtml(s.nome)}</option>`).join("");
  linha.innerHTML = `
    <div class="reservation-field"><label>Início *</label><input type="time" class="weekly-start" required value="${valores.horarioInicial || "08:00"}"></div>
    <div class="reservation-field"><label>Término *</label><input type="time" class="weekly-end" required value="${valores.horarioFinal || "10:00"}"></div>
    <div class="reservation-field"><label>Sala *</label><select class="weekly-room" required><option value="">Selecione uma sala</option>${salaOptions}</select></div>
    <button type="button" class="delete-button" aria-label="Remover reserva" title="Remover reserva">×</button>`;
  linha.querySelector(".delete-button").addEventListener("click", () => { linha.remove(); atualizarDia(diaEl); atualizarPreview(); });
  linha.querySelectorAll("input, select").forEach(el => el.addEventListener("input", () => { atualizarDia(diaEl); atualizarPreview(); }));
  lista.appendChild(linha); atualizarDia(diaEl);
}
function escapeHtml(v) { return String(v).replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c])); }
function atualizarDia(diaEl) {
  const linhas = [...diaEl.querySelectorAll(".reservation-row")];
  diaEl.querySelector(".day-count").textContent = `${linhas.length} ${linhas.length === 1 ? "reserva" : "reservas"}`;
  diaEl.querySelector(".day-summary").textContent = linhas.length ? linhas.map(l => `${l.querySelector('.weekly-start').value || '--:--'}-${l.querySelector('.weekly-end').value || '--:--'} · ${l.querySelector('.weekly-room').selectedOptions[0]?.textContent || 'Sala não selecionada'}`).join(" | ") : "Sem reservas";
  document.getElementById("total-reservas").textContent = `${document.querySelectorAll('.reservation-row').length} reservas / semana`;
}
function coletarReservas() {
  return [...containerDias.querySelectorAll(".reservation-day")].flatMap(d => [...d.querySelectorAll(".reservation-row")].map(l => ({
    dia: d.dataset.dia, salaId: Number(l.querySelector(".weekly-room").value),
    horarioInicial: l.querySelector(".weekly-start").value, horarioFinal: l.querySelector(".weekly-end").value,
    descricao: "Reserva semanal"
  })));
}
function atualizarPreview() {
  const nome = formulario.elements.nome.value.trim() || "Nome do professor";
  const email = formulario.elements.email.value.trim() || "email@instituicao.edu.br";
  document.getElementById("preview-nome").textContent = nome;
  document.getElementById("preview-email").textContent = email;
  const reservas = coletarReservas(); const horas = reservas.reduce((sum, r) => {
    if (!r.horarioInicial || !r.horarioFinal) return sum;
    const [ih, im] = r.horarioInicial.split(":").map(Number), [fh, fm] = r.horarioFinal.split(":").map(Number);
    return sum + Math.max(0, (fh * 60 + fm - ih * 60 - im) / 60);
  }, 0);
  const diasComReserva = [...new Set(reservas.map(r => r.dia))];
  document.getElementById("preview-stats").textContent = `${reservas.length} reservas · ${diasComReserva.length} dias · ${horas.toLocaleString("pt-BR")}h por semana`;
  const agenda = document.getElementById("preview-agenda"); agenda.replaceChildren();
  dias.filter(d => diasComReserva.includes(d[0])).forEach(d => {
    const dia = document.createElement("strong"); dia.className = "preview-day"; dia.textContent = d[2]; agenda.appendChild(dia);
    const itens = document.createElement("div");
    itens.textContent = reservas.filter(r => r.dia === d[0]).map(r => `${r.horarioInicial || "--:--"}-${r.horarioFinal || "--:--"} · ${salas.find(s => s.id === r.salaId)?.nome || "Sala"}`).join("; ");
    agenda.appendChild(itens);
  });
  if (!reservas.length) agenda.textContent = "Nenhuma reserva semanal definida.";
}

containerDias.replaceChildren(...dias.map(criarDia));
formulario.querySelectorAll("input").forEach(el => el.addEventListener("input", atualizarPreview));
document.getElementById("limpar-form").addEventListener("click", () => setTimeout(() => { containerDias.querySelectorAll(".reservation-row").forEach(l => l.remove()); containerDias.querySelectorAll(".reservation-day").forEach(atualizarDia); mensagem.textContent = ""; atualizarPreview(); }, 0));

(async function inicializar() {
  try { const resp = await api("/salas/opcoes"); if (!resp.ok) throw new Error("Não foi possível carregar as salas."); salas = await resp.json(); }
  catch (e) { mensagem.textContent = e.message; mensagem.style.color = "#b42318"; }
})();

formulario.addEventListener("submit", async evento => {
  evento.preventDefault(); mensagem.textContent = "";
  const reservasSemanais = coletarReservas();
  for (const r of reservasSemanais) {
    if (!r.salaId || !r.horarioInicial || !r.horarioFinal) { mensagem.textContent = "Preencha início, término e sala em todas as reservas semanais."; mensagem.style.color = "#b42318"; return; }
    if (r.horarioFinal <= r.horarioInicial) { mensagem.textContent = "O horário de término deve ser posterior ao início."; mensagem.style.color = "#b42318"; return; }
  }
  const dados = { nome: formulario.elements.nome.value.trim(), email: formulario.elements.email.value.trim(), senha: formulario.elements.senha.value, reservasSemanais };
  if (!dados.nome || !dados.email || dados.senha.length < 8) { mensagem.textContent = "Preencha os dados corretamente. A senha deve ter pelo menos 8 caracteres."; mensagem.style.color = "#b42318"; return; }
  botao.disabled = true; botao.textContent = "Cadastrando...";
  try {
    const resp = await api("/professor/criar", { method: "POST", body: JSON.stringify(dados) });
    const resultado = await resp.json().catch(() => ({}));
    if (!resp.ok) throw new Error(resultado.message || resultado.mensagem || "Não foi possível cadastrar o professor.");
    mensagem.textContent = "Professor e reservas semanais cadastrados com sucesso!"; mensagem.style.color = "#16803c";
    formulario.reset(); containerDias.querySelectorAll(".reservation-row").forEach(l => l.remove()); containerDias.querySelectorAll(".reservation-day").forEach(atualizarDia); atualizarPreview();
  } catch (e) { mensagem.textContent = e.message || "Erro de conexão com o servidor."; mensagem.style.color = "#b42318"; }
  finally { botao.disabled = false; botao.textContent = "Cadastrar professor →"; }
});
