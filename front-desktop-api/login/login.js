const formLogin = document.getElementById("formLogin");
const emailLogin = document.getElementById("emailLogin");
const senhaLogin = document.getElementById("senhaLogin");
const btnLogout = document.getElementById("btnLogout");
const statusLogin = document.getElementById("statusLogin");
const sessaoAtual = document.getElementById("sessaoAtual");

const CHAVE_SESSAO = "pandemonium_sessao";

function getSessao() {
    try {
        return JSON.parse(localStorage.getItem(CHAVE_SESSAO) || "null");
    } catch (_) {
        return null;
    }
}

function setSessao(dados) {
    if (dados) {
        localStorage.setItem(CHAVE_SESSAO, JSON.stringify(dados));
    } else {
        localStorage.removeItem(CHAVE_SESSAO);
    }
    atualizarTelaSessao();
}

function atualizarTelaSessao() {
    const sessao = getSessao();
    if (sessao && (sessao.email || sessao.usuario || sessao.token)) {
        const nomeOuEmail = sessao.nome || sessao.email || sessao.usuario || "Usuário autenticado";
        statusLogin.textContent = "Autenticado";
        statusLogin.className = "status ok";
        sessaoAtual.textContent = `Sessão ativa: ${nomeOuEmail}${sessao.id ? ` (ID #${sessao.id})` : ""}`;
    } else {
        statusLogin.textContent = "Desconectado";
        statusLogin.className = "status";
        sessaoAtual.textContent = "Nenhuma sessão ativa.";
    }
}

formLogin.addEventListener("submit", async (e) => {
    e.preventDefault();
    statusLogin.textContent = "Autenticando...";
    statusLogin.className = "status";

    const credenciais = {
        email: emailLogin.value.trim(),
        senha: senhaLogin.value
    };

    try {
        const resp = await fetch(`${getApiBase()}/auth/login`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(credenciais)
        });

        if (!resp.ok) throw new Error(`HTTP ${resp.status}`);

        const data = await resp.json();
        const sessao = {
            id: data.id ?? data.usuarioId ?? null,
            nome: data.nome ?? null,
            email: data.email ?? credenciais.email,
            token: data.token ?? data.accessToken ?? null
        };

        setSessao(sessao);
        senhaLogin.value = "";
        notificarJavaFX("LOGIN_SUCESSO", { id: sessao.id, email: sessao.email });
    } catch (err) {
        statusLogin.textContent = `Falha (${err.message})`;
        statusLogin.className = "status erro";
        sessaoAtual.textContent = `Erro ao autenticar: ${err.message}`;
    }
});

btnLogout.addEventListener("click", () => {
    const anterior = getSessao();
    setSessao(null);
    notificarJavaFX("LOGOUT", { email: anterior?.email || null });
});

atualizarTelaSessao();