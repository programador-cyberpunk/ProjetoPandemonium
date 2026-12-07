package Telas;

import Magicka.Configuracao;
import Magicka.ConfiguracaoService;
import Magicka.Favorito;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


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
            try {
                JSObject window = (JSObject) webEngine.executeScript("window");
                window.setMember("javaBridge", this);
                emitirEvento("BRIDGE_PRONTO", obterConfiguracaoJson());
            } catch (Exception ex) {
                System.err.println("[Bridge] Deu bosta ao registrar javaBridge: " + ex.getMessage());
                ex.printStackTrace();
            }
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
                Locale.US,
                escaparJson(tema),
                cfg.IsAutoPlay(),
                cfg.getVolumeNormal(),
                escaparJson(pasta)
        );
    }

    public String salvarConfiguracao(String tema, boolean autoPlay, double volumeNormal, String pastaAudio) {
        System.out.println("[Bridge] salvarConfiguracao -> tema=" + tema + ", autoPlay=" + autoPlay + ", vol=" + volumeNormal + ", pasta=" + pastaAudio);
        Configuracao cfg = configuracaoService.obter();
        if (cfg == null) {
            cfg = new Configuracao();
        }
        cfg.setTema(tema);
        cfg.setAutoPlay(autoPlay);
        cfg.setVolumeNormal(volumeNormal);
        cfg.setPastaAudio(pastaAudio);
        configuracaoService.salvar(cfg);

        String json = obterConfiguracaoJson();
        emitirEvento("CONFIG_SALVA", json);
        return json;
    }

    public String adicionarFavorito(long usuarioId, long faixaId) {
        Favorito fav = new Favorito();
        fav.setUsuarioId(usuarioId);
        fav.setFaixaId(faixaId);
        favoritos.add(fav);

        String payload = "{\"usuarioId\":" + usuarioId + ",\"faixaId\":" + faixaId + ",\"total\":" + favoritos.size() + "}";
        emitirEvento("FAVORITO_ADICIONADO", payload);
        return payload;
    }

    public String removerFavorito(long usuarioId, long faixaId) {
        System.out.println("[Bridge] removerFavorito -> usuarioId=" + usuarioId + ", faixaId=" + faixaId);
        favoritos.removeIf(f ->
                f.getid_Usuario() != null && f.getid_Usuario() == usuarioId &&
                        f.getFaixaId() != null && f.getFaixaId() == faixaId
        );

        String payload = "{\"usuarioId\":" + usuarioId + ",\"faixaId\":" + faixaId + ",\"total\":" + favoritos.size() + "}";
        emitirEvento("FAVORITO_REMOVIDO", payload);
        return payload;
    }

    public void emitirEvento(String tipo, String payloadJson) {
        String jsonLimpo = (payloadJson != null && !payloadJson.isBlank()) ? payloadJson : "{}";
        String tipoEscapado = escaparApenasAspasSimples(tipo);
        String jsonEscapado = escaparApenasAspasSimples(jsonLimpo);
        Platform.runLater(() -> webEngine.executeScript(
                "if (window.onJavaFxEvent) { " +
                        "  let dado = '" + jsonEscapado + "'; " +
                        "  try { dado = JSON.parse(dado); } catch (e) {} " +
                        "  window.onJavaFxEvent('" + tipoEscapado + "', dado); " +
                        "}"
        ));
    }

    private String escaparApenasAspasSimples(String texto) {
        if (texto == null) return "";
        return texto
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\r", "")
                .replace("\n", "\\n");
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