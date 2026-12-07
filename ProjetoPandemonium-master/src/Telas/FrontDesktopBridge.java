package Telas;

import Magicka.Configuracao;
import Magicka.ConfiguracaoService;
import Magicka.Favorito;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

import java.util.ArrayList;
import java.util.List;

public class FrontDesktopBridge {

    private final WebEngine webEngine;
    private final ConfiguracaoService configuracaoService;
    private final List<Favorito> favoritos = new ArrayList<>();

    public FrontDesktopBridge(WebEngine webEngine, ConfiguracaoService configuracaoService) {
        this.webEngine = webEngine;
        this.configuracaoService = configuracaoService;
    }

    public void registrarNoWindow() {
        Platform.runLater(() -> {
            JSObject window = (JSObject) webEngine.executeScript("window");
            window.setMember("javaBridge", this);
        });
    }

    public String obterConfiguracaoJson() {
        Configuracao cfg = configuracaoService.obter();
        if (cfg == null) {
            cfg = new Configuracao();
        }
        String tema = cfg.getTema() != null ? cfg.getTema() : "dark";
        String pasta = cfg.getPastaAudio() != null ? cfg.getPastaAudio() : "";
        return String.format(
                "{\"tema\":\"%s\",\"autoPlay\":%s,\"volumeNormal\":%.2f,\"pastaAudio\":\"%s\"}",
                escaparJson(tema),
                cfg.IsAutoPlay(),
                cfg.getVolumeNormal(),
                escaparJson(pasta)
        );
    }

    public void salvarConfiguracao(String tema, boolean autoPlay, double volumeNormal, String pastaAudio) {
        Configuracao cfg = configuracaoService.obter();
        if (cfg == null) {
            cfg = new Configuracao();
        }
        cfg.setTema(tema);
        cfg.setAutoPlay(autoPlay);
        cfg.setVolumeNormal(volumeNormal);
        cfg.setPastaAudio(pastaAudio);
        configuracaoService.salvar(cfg);
        emitirEvento("CONFIG_SALVA", obterConfiguracaoJson());
    }

    public void adicionarFavorito(long usuarioId, long faixaId) {
        Favorito fav = new Favorito();
        fav.setUsuarioId(usuarioId);
        fav.setFaixaId(faixaId);
        favoritos.add(fav);
        emitirEvento("FAVORITO_ADICIONADO", "{\"usuarioId\":" + usuarioId + ",\"faixaId\":" + faixaId + "}");
    }

    public void removerFavorito(long usuarioId, long faixaId) {
        favoritos.removeIf(f ->
                f.getid_Usuario() != null && f.getid_Usuario() == usuarioId &&
                        f.getFaixaId() != null && f.getFaixaId() == faixaId
        );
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