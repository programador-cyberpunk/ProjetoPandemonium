const buscaUsuarioId = document.getElementById("buscaUsuarioId");
const btnBuscarUsuario = document.getElementById("btnBuscarUsuario");
const formUsuario = document.getElementById("formUsuario");
const btnNovoUsuario = document.getElementById("btnNovoUsuario");
const statusUsuario = document.getElementById("statusUsuario");

const nomeUsuario = document.getElementById("nomeUsuario");
const emailUsuario = document.getElementById("emailUsuario");
const bioUsuario = document.getElementById("bioUsuario");

let usuarioAtualId = null;

function setStatusUsuario(texto, tipo = "") {
    statusUsuario.textContent = texto;
    statusUsuario.className = `status ${tipo}`;
}

function getIdSelecionado() {
    const val = parseInt(buscaUsuarioId.value, 10);
    return Number.isNaN(val) || val < 1 ? 1 : val;
}

async function carregarUsuario() {
    const id = getIdSelecionado();
    setStatusUsuario("Carregando...");

    try {
        const resp = await fetch(`${getApiBase()}/usuarios/${id}`);
        if (!resp.ok) throw new Error(`HTTP ${resp.status}`);

        const u = await resp.json();
        usuarioAtualId = u.id ?? id;
        nomeUsuario.value = u.nome || "";
        emailUsuario.value = u.email || "";
        bioUsuario.value = u.bio || u.descricao || "";

        setStatusUsuario("API Online", "ok");
    } catch (err) {
        usuarioAtualId = null;
        setStatusUsuario(`Erro (${err.message})`, "erro");
    }
}

formUsuario.addEventListener("submit", async (e) => {
    e.preventDefault();
    setStatusUsuario("Salvando...");

    const payload = {
        nome: nomeUsuario.value.trim(),
        email: emailUsuario.value.trim(),
        bio: bioUsuario.value.trim()
    };

    const ehEdicao = usuarioAtualId !== null;
    const url = ehEdicao
        ? `${getApiBase()}/usuarios/${usuarioAtualId}`
        : `${getApiBase()}/usuarios`;
    const method = ehEdicao ? "PUT" : "POST";

    try {
        const resp = await fetch(url, {
            method,
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!resp.ok) throw new Error(`HTTP ${resp.status}`);

        const salvo = await resp.json();
        if (salvo && salvo.id) {
            usuarioAtualId = salvo.id;
            buscaUsuarioId.value = salvo.id;
        }

        setStatusUsuario("Salvo!", "ok");
        notificarJavaFX("USUARIO_SALVO", salvo || payload);
    } catch (err) {
        setStatusUsuario(`Falha (${err.message})`, "erro");
    }
});

btnNovoUsuario.addEventListener("click", () => {
    usuarioAtualId = null;
    nomeUsuario.value = "";
    emailUsuario.value = "";
    bioUsuario.value = "";
    nomeUsuario.focus();
    setStatusUsuario("Novo cadastro");
});

btnBuscarUsuario.addEventListener("click", carregarUsuario);
carregarUsuario();