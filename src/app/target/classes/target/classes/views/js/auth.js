// Autenticação do front-end (JWT guardado no localStorage).
// Pressupõe que cada página fica em views/<pasta>/<pagina>.html (um nível de profundidade).

const API = "http://localhost:8081";

const PAGINA_LOGIN = "../login/login.html";
const PAGINA_POR_FUNCAO = {
    ADMIN: "../admin/admin.html",
    PROFESSOR: "../menu/index.html",
};

async function login(email, senha) {
    const resp = await fetch(API + "/login", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({email, senha}),
    });

    if (!resp.ok) {
        const erro = await resp.json().catch(() => null);
        throw new Error(erro?.message || "Não foi possível entrar. Tente novamente.");
    }

    const {token, nome, funcao} = await resp.json();
    localStorage.setItem("token", token);
    localStorage.setItem("nome", nome);
    localStorage.setItem("funcao", funcao);
    return funcao;
}

function paginaInicial(funcao) {
    return PAGINA_POR_FUNCAO[funcao] || PAGINA_POR_FUNCAO.PROFESSOR;
}

function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("nome");
    localStorage.removeItem("funcao");
    window.location.href = PAGINA_LOGIN;
}

function usuarioLogado() {
    const token = localStorage.getItem("token");
    if (!token) return null;
    return {token, nome: localStorage.getItem("nome"), funcao: localStorage.getItem("funcao")};
}

// Use no topo de páginas restritas: exigirPerfil("ADMIN") ou exigirPerfil() para qualquer usuário logado.
// É só conveniência de navegação — quem garante a segurança de verdade é o back-end.
function exigirPerfil(funcao) {
    const usuario = usuarioLogado();
    if (!usuario || (funcao && usuario.funcao !== funcao)) {
        window.location.href = PAGINA_LOGIN;
    }
}

// fetch já com o token. 401 = token ausente/expirado -> volta pro login. 403 = logado, mas sem permissão.
async function api(caminho, opcoes = {}) {
    const token = localStorage.getItem("token");
    const resp = await fetch(API + caminho, {
        ...opcoes,
        headers: {
            "Content-Type": "application/json",
            ...opcoes.headers,
            ...(token && {"Authorization": "Bearer " + token}),
        },
    });

    if (resp.status === 401) {
        logout();
    }
    return resp;
}
