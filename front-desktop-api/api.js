
    const saida = document.getElementById("saida");

    function escreverSaida(texto) {
    saida.textContent = texto;
}

    function preencherFormulario(jsonStr) {
    try {
    const cfg = typeof jsonStr === "string" ? JSON.parse(jsonStr) : jsonStr;
    if (cfg.tema !== undefined) document.getElementById("tema").value = cfg.tema;
    if (cfg.pastaAudio !== undefined) document.getElementById("pastaAudio").value = cfg.pastaAudio;
    if (cfg.volumeNormal !== undefined) document.getElementById("volumeNormal").value = cfg.volumeNormal;
    if (cfg.autoPlay !== undefined) document.getElementById("autoPlay").checked = Boolean(cfg.autoPlay);
} catch (err) {
    escreverSaida("Erro ao ler JSON da configuracao: " + err.message);
}
}

    window.onJavaFxEvent = function (tipo, payloadJson) {
    escreverSaida("[EVENTO JAVA] " + tipo + "\n" + payloadJson);
    if (tipo === "CONFIG_SALVA" || tipo === "BRIDGE_PRONTO") {
    preencherFormulario(payloadJson);
}
};

    document.getElementById("btnCarregarConfig").addEventListener("click", function () {
    if (!window.javaBridge) {
    escreverSaida("Erro: window.javaBridge nao encontrado.");
    return;
}
    const cfgJson = window.javaBridge.obterConfiguracaoJson();
    preencherFormulario(cfgJson);
    escreverSaida("[CONFIGURACAO ATUAL]\n" + cfgJson);
});

    document.getElementById("btnSalvarConfig").addEventListener("click", function () {
    if (!window.javaBridge) {
    escreverSaida("Erro: window.javaBridge nao encontrado.");
    return;
}
    const tema = document.getElementById("tema").value;
    const autoPlay = document.getElementById("autoPlay").checked;
    const volumeNormal = parseFloat(document.getElementById("volumeNormal").value) || 0.0;
    const pastaAudio = document.getElementById("pastaAudio").value;

    const retorno = window.javaBridge.salvarConfiguracao(tema, autoPlay, volumeNormal, pastaAudio);
    escreverSaida("[SALVO]\n" + retorno);
});

    document.getElementById("btnAdicionarFavorito").addEventListener("click", function () {
    if (!window.javaBridge) {
    escreverSaida("Erro: window.javaBridge nao encontrado.");
    return;
}
    const retorno = window.javaBridge.adicionarFavorito(1, 101);
    escreverSaida("[FAVORITO ADICIONADO]\n" + retorno);
});

    document.getElementById("btnRemoverFavorito").addEventListener("click", function () {
    if (!window.javaBridge) {
    escreverSaida("Erro: window.javaBridge nao encontrado.");
    return;
}
    const retorno = window.javaBridge.removerFavorito(1, 101);
    escreverSaida("[FAVORITO REMOVIDO]\n" + retorno);
});

    function formatarSaida(titulo, payload) {
        let conteudo = payload;
        if (typeof payload === "string") {
            try {
                conteudo = JSON.stringify(JSON.parse(payload), null, 2);
            } catch (_) {
                conteudo = payload;
            }
        } else if (typeof payload === "object" && payload !== null) {
            conteudo = JSON.stringify(payload, null, 2);
        }
        escreverSaida(titulo + "\n" + conteudo);
    }

    window.onJavaFxEvent = function (tipo, payload) {
        formatarSaida("[EVENTO JAVA] " + tipo, payload);
        if (tipo === "CONFIG_SALVA" || tipo === "BRIDGE_PRONTO") {
            preencherFormulario(payload);
        }
    };