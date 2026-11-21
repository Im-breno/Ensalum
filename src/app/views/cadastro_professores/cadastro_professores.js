exigirPerfil("ADMIN");
const formulario = document.getElementById("form-professor");
const mensagem = document.getElementById("mensagem-formulario");
const botaoCadastrar = document.getElementById("cadastrar-professor");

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
    botaoCadastrar.disabled = true;
    botaoCadastrar.textContent = "Cadastrando...";
    try {
        const resposta = await api("/professor/criar", {
            method: "POST",
            body: JSON.stringify(dados)
        });
        const resultado = await resposta.json().catch(() => ({}));
        if (!resposta.ok) throw new Error(resultado.message || resultado.mensagem || "Não foi possível cadastrar o professor.");
        mensagem.textContent = "Professor cadastrado com sucesso!";
        mensagem.style.color = "#16803c";
        formulario.reset();
    } catch (erro) {
        mensagem.textContent = erro.message || "Erro de conexão com o servidor.";
        mensagem.style.color = "#b42318";
    } finally {
        botaoCadastrar.disabled = false;
        botaoCadastrar.textContent = "Cadastrar professor →";
    }
});
