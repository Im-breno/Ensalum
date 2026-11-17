const API = "http://localhost:8081/";

async function login(email, senha) {
    const resp = awaitfetch(API + "/login/auth", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringfy({email, senha})
    });
    if(!resp.ok) throw new Error("Credenciais inválidas");
    const { token } = await resp.json();
    localStorage.setItem("token", token);
}

async function api(caminho, opcoes = {}) {
    const token = localStorage.getItem("token");
    const resp = await fetch(API + caminho, {
        ...opcoes,
        headers: {
            "Content-Type": "application/json",
            ...opcoes.headers,
            ...(token && {"Authorization": "Bearer " + token})
        }
    });
    if(resp.status === 401 || resp.status === 403) {
        localStorage.removeItem("token");
        window.location.href = "/login.html";
    }
    return resp;
}