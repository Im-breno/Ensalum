const form = document.getElementById("form-login");
const erro = document.getElementById("erro-login");
const botao = form.querySelector(".btn-entrar");

// Se já existe uma sessão válida no navegador, encaminha para a página do perfil.
// O logout remove o token antes de voltar para esta tela, impedindo o redirecionamento automático.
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
        window.location.href = paginaInicial(funcao); // ADMIN -> admin.html, PROFESSOR -> menu
    } catch (e) {
        erro.textContent = e instanceof TypeError
            ? "Não foi possível conectar ao servidor."
            : e.message;
        erro.hidden = false;
        botao.disabled = false;
    }
});
