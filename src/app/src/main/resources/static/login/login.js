const form = document.getElementById("form-login");
const erro = document.getElementById("erro-login");
const botao = form.querySelector(".btn-entrar");

const jaLogado = usuarioLogado();
if (jaLogado) {
    window.location.href = paginaInicial(jaLogado.funcao);
}

form.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    erro.hidden = true;
    botao.disabled = true;

    try {
        const funcao = await login(form.email.value.trim(), form.senha.value);
        window.location.href = paginaInicial(funcao);
    } catch (e) {
        erro.textContent = e instanceof TypeError
            ? "Não foi possível conectar ao servidor."
            : e.message;
        erro.hidden = false;
        botao.disabled = false;
    }
});


const botaoVisitante = document.querySelector(".btn-visitante");
botaoVisitante.addEventListener("click", async (evento) => {
    evento.preventDefault();
    botaoVisitante.style.pointerEvents = "none";
    botaoVisitante.textContent = "Entrando...";
    try {
        const funcao = await loginVisitante();
        window.location.href = paginaInicial(funcao);
    } catch (e) {
        erro.textContent = e.message || "Não foi possível entrar como visitante.";
        erro.hidden = false;
        botaoVisitante.style.pointerEvents = "";
        botaoVisitante.textContent = "Visitante";
    }
});
