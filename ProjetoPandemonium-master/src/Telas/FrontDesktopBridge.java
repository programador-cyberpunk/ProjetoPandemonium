package Telas;

import Magicka.Configuracao;
import Magicka.ConfiguracaoService;
import Magicka.Favorito;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

public class FrontDesktopBridge {

    private final WebEngine webEngine;
    private final ConfiguracaoService configuracaoService;
    private final Favorito favorito;

    public FrontDesktopBridge(
            WebEngine webEngine,
            ConfiguracaoService configuracaoService,
            Favorito favorito
    ) {
        this.webEngine = webEngine;
        this.configuracaoService = configuracaoService;
        this.favorito = favorito;
    }

    public void registrarNoWindow() {
        Platform.runLater(() -> {
            JSObject window = (JSObject) webEngine.executeScript("window");
            window.setMember("javaBridge", this);
        });
    }

    public String obterConfiguracaoJson() {
        Configuracao cfg = configuracaoService.obter();
        return String.format(
                "{\"tema\":\"%s\",\"autoPlay\":%s,\"volumeNormal\":%.2f,\"pastaAudio\":\"%s\"}",
                escaparJson(cfg.getTema()),
                cfg.isAutoPlay(),
                cfg.getVolumePadrao(),
                escaparJson(cfg.getDiretorioAudio())
        );
    }

    public void salvarConfiguracao(String tema, boolean autoPlay, double volumeNormal, String pastaAudio) {
        Configuracao cfg = new Configuracao();
        cfg.setTema(tema);
        cfg.setAutoPlay(autoPlay);
        cfg.setVolumeNormal(volumeNormal);
        cfg.setpastaAudio(pastaAudio);
        configuracaoService.salvar(cfg);
        emitirEvento("CONFIG_SALVA", obterConfiguracaoJson());
    }

    public void adicionarFavorito(long usuarioId, long faixaId) {
        favorito.adicionar(usuarioId, faixaId);
        emitirEvento("FAVORITO_ADICIONADO", "{\"usuarioId\":" + usuarioId + ",\"faixaId\":" + faixaId + "}");
    }

    public void removerFavorito(long usuarioId, long faixaId) {
        favorito.remover(usuarioId, faixaId);
        emitirEvento("FAVORITO_REMOVIDO", "{\"usuarioId\":" + usuarioId + ",\"faixaId\":" + faixaId + "}");
    }

    public void emitirEvento(String tipo, String payloadJson) {
        String seguro = escaparJson(payloadJson != null ? payloadJson : "{}");
        Platform.runLater(() -> webEngine.executeScript(
                "if (window.onJavaFxEvent) { window.onJavaFxEvent('" + escaparJson(tipo) + "', '" + seguro + "'); }"
        ));
    }

    private String escaparJson(String texto) {
        if (texto == null) return "";
        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("'", "\\'")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
}