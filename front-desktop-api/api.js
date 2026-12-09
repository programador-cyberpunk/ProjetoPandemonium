const saidaEl = document.getElementById("saida");
const playerEl = /** @type {HTMLAudioElement | null} */ (document.getElementById("playerAudio"));
const tocandoEl = document.getElementById("tocandoAgora");
const listaEl = document.getElementById("listaAudios");
const caminhoInputEl = /** @type {HTMLInputElement | null} */ (document.getElementById("caminhoAudioInput"));
const btnImportarEl = document.getElementById("btnImportarAudio");
const btnListarEl = document.getElementById("btnListarAudios");

/** @type {Array<{ titulo?: string, arquivo?: string, uri?: string }>} */
let faixas = [];

function escaparHtml(texto) {
    return String(texto ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}

function parseJsonSeguro(valor, fallback = null) {
    if (typeof valor !== "string") return valor ?? fallback;
    const limpo = valor.trim();
    if (!limpo) return fallback;
    try {
        return JSON.parse(limpo);
    } catch (_) {
        return fallback;
    }
}

function logSaida(titulo, dados) {
    if (!saidaEl) return;
    const texto = typeof dados === "string" ? dados : JSON.stringify(dados, null, 2);
    saidaEl.textContent = `${titulo}\n${texto}`;
}

function tocarAudio(faixa) {
    if (!faixa || !faixa.uri || !playerEl) {
        logSaida("ERRO", "Faixa sem URI válida");
        return;
    }
    playerEl.src = faixa.uri;
    if (tocandoEl) {
        tocandoEl.textContent = "Tocando: " + (faixa.titulo || faixa.arquivo || "Áudio");
    }
    playerEl.play().catch((err) => logSaida("ERRO PLAY", err.message));
}

function desenharLista(itens) {
    faixas = Array.isArray(itens) ? itens : [];
    if (!listaEl) return;

    if (faixas.length === 0) {
        listaEl.innerHTML = "<p>Nenhum áudio encontrado.</p>";
        return;
    }

    listaEl.innerHTML = faixas
        .map((item, i) => {
            const nome = escaparHtml(item.titulo || item.arquivo || "Sem nome");
            const tituloAttr = escaparHtml(item.arquivo || "");
            return `
      <div>
        <span title="${tituloAttr}">${nome}</span>
        <button type="button" onclick="window.tocarIndice(${i})">Tocar</button>
      </div>
    `;
        })
        .join("");
}

window.tocarIndice = function (i) {
    tocarAudio(faixas[i]);
};

window.onJavaFxEvent = function (tipo, payload) {
    const dado = parseJsonSeguro(payload, payload);
    logSaida("EVENTO: " + tipo, dado);
    if (tipo === "BRIDGE_PRONTO") {
        atualizarLista();
    }
};

function atualizarLista() {
    const bridge = /** @type {any} */ (window).javaBridge;
    if (!bridge || typeof bridge.listarAudiosJson !== "function") {
        logSaida("ERRO", "javaBridge.listarAudiosJson indisponível");
        return;
    }
    try {
        const raw = bridge.listarAudiosJson();
        const parsed = parseJsonSeguro(raw, []);
        desenharLista(parsed);
    } catch (err) {
        logSaida("ERRO LISTAR", err instanceof Error ? err.message : String(err));
    }
}

if (btnListarEl) {
    btnListarEl.addEventListener("click", atualizarLista);
}

if (btnImportarEl) {
    btnImportarEl.addEventListener("click", () => {
        const bridge = /** @type {any} */ (window).javaBridge;
        if (!bridge || typeof bridge.importarAudio !== "function") {
            logSaida("ERRO", "javaBridge.importarAudio indisponível");
            return;
        }
        const caminho = caminhoInputEl ? String(caminhoInputEl.value).trim() : "";
        try {
            const raw = bridge.importarAudio(caminho);
            const parsed = parseJsonSeguro(raw, { ok: false, raw });
            logSaida("IMPORTAR", parsed);

            if (parsed && Array.isArray(parsed.lista)) {
                desenharLista(parsed.lista);
            }
            if (parsed && parsed.ok && parsed.item) {
                tocarAudio(parsed.item);
            }
        } catch (err) {
            logSaida("ERRO IMPORTAR", err instanceof Error ? err.message : String(err));
        }
    });
}