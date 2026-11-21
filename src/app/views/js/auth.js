// Autenticação do front-end (JWT guardado no localStorage).
// Pressupõe que cada página fica em views/<pasta>/<pagina>.html (um nível de profundidade).

const API = "http://localhost:8081";

const PAGINA_LOGIN = "../login/login.html";
const PAGINA_POR_FUNCAO = {
    ADMIN: "../admin/admin.html",
    PROFESSOR: "../menu/index.html",
    VISITANTE: "../busca/busca.html",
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

async function loginVisitante() {
    const resp = await fetch(API + "/login/visitante", { method: "POST" });
    if (!resp.ok) throw new Error("Não foi possível entrar como visitante.");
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
        window.location.replace(usuario ? paginaInicial(usuario.funcao) : PAGINA_LOGIN);
        return false;
    }
    return true;
}

function exigirPerfis(...funcoes) {
    const usuario = usuarioLogado();
    if (!usuario || !funcoes.includes(usuario.funcao)) {
        window.location.replace(usuario ? paginaInicial(usuario.funcao) : PAGINA_LOGIN);
        return false;
    }
    return true;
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


// Atualiza automaticamente o cabeçalho das páginas de professor.
// As páginas administrativas permanecem com a identificação "Administração".
function iniciaisDoNome(nome) {
    const partes = (nome || "").trim().split(/\s+/).filter(Boolean);
    const ignorar = new Set(["de", "da", "do", "das", "dos", "e"]);
    const significativas = partes.filter(parte => !ignorar.has(parte.toLocaleLowerCase("pt-BR")));
    const base = significativas.length ? significativas : partes;
    return base.slice(0, 3).map(parte => Array.from(parte)[0].toLocaleUpperCase("pt-BR")).join("");
}

function atualizarCabecalhoProfessor() {
    const usuario = usuarioLogado();
    if (!usuario || usuario.funcao !== "PROFESSOR" || !usuario.nome) return;

    document.querySelectorAll(".nome-professor").forEach(elemento => {
        elemento.textContent = usuario.nome;
    });
    document.querySelectorAll(".foto-professor").forEach(elemento => {
        elemento.textContent = iniciaisDoNome(usuario.nome);
        elemento.setAttribute("aria-label", `Iniciais de ${usuario.nome}`);
    });
}

if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", atualizarCabecalhoProfessor, { once: true });
} else {
    atualizarCabecalhoProfessor();
}

// Links/botões de sair: basta marcar o elemento com o atributo data-logout (sem JavaScript inline no HTML).
document.addEventListener("click", (evento) => {
    const gatilho = evento.target.closest("[data-logout]");
    if (!gatilho) return;
    evento.preventDefault();
    logout();
});
