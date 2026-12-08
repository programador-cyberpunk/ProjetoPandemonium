package Telas;

import Magicka.Configuracao;
import Magicka.ConfiguracaoService;
import Magicka.Favorito;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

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
                System.err.println("[Bridge] Falha ao registrar javaBridge: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
    }

    private Path obterPastaAudioAtual() {
        Configuracao cfg = configuracaoService.obter();
        String pastaConfig = (cfg != null && cfg.getPastaAudio() != null && !cfg.getPastaAudio().isBlank())
                ? cfg.getPastaAudio().trim()
                : "E:\\aulas\\ProjetoPandemonium-master\\audios_locais";
        return Path.of(pastaConfig);
    }

    private boolean ehArquivoAudio(Path p) {
        if (!Files.isRegularFile(p)) return false;
        String nome = p.getFileName().toString().toLowerCase(Locale.ROOT);
        return nome.endsWith(".mp3") || nome.endsWith(".wav") || nome.endsWith(".ogg") || nome.endsWith(".flac") || nome.endsWith(".m4a");
    }

    private String arquivoParaJson(Path arquivo) throws IOException {
        String nomeArquivo = arquivo.getFileName().toString();
        String caminhoAbsoluto = arquivo.toAbsolutePath().toString();
        String uri = arquivo.toUri().toString();
        long tamanhoBytes = Files.size(arquivo);

        return String.format(
                Locale.US,
                "{\"titulo\":\"%s\",\"arquivo\":\"%s\",\"uri\":\"%s\",\"tamanhoBytes\":%d}",
                escaparJson(nomeArquivo),
                escaparJson(caminhoAbsoluto),
                escaparJson(uri),
                tamanhoBytes
        );
    }

    public String listarAudiosJson() {
        Path pasta = obterPastaAudioAtual();
        List<String> itens = new ArrayList<>();
        try {
            if (!Files.exists(pasta)) {
                Files.createDirectories(pasta);
            }
            try (Stream<Path> stream = Files.list(pasta)) {
                List<Path> arquivos = stream
                        .filter(this::ehArquivoAudio)
                        .sorted(Comparator.comparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)))
                        .toList();

                for (Path p : arquivos) {
                    itens.add(arquivoParaJson(p));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "[" + String.join(",", itens) + "]";
    }

    public String importarAudio(String caminhoOrigem) {
        if (caminhoOrigem == null || caminhoOrigem.isBlank()) {
            return "{\"ok\":false,\"erro\":\"Informe o caminho do arquivo de audio\"}";
        }
        try {
            Path origem = Path.of(caminhoOrigem.trim().replace("\"", ""));
            if (!Files.exists(origem) || !Files.isRegularFile(origem)) {
                return "{\"ok\":false,\"erro\":\"Arquivo nao encontrado em: " + escaparJson(origem.toString()) + "\"}";
            }
            if (!ehArquivoAudio(origem)) {
                return "{\"ok\":false,\"erro\":\"Formato nao suportado (use .mp3, .wav, .ogg, .flac ou .m4a)\"}";
            }

            Path pastaDestino = obterPastaAudioAtual();
            Files.createDirectories(pastaDestino);

            Path destino = pastaDestino.resolve(origem.getFileName());
            Files.copy(origem, destino, StandardCopyOption.REPLACE_EXISTING);

            String itemJson = arquivoParaJson(destino);
            String json = "{\"ok\":true,\"item\":" + itemJson + ",\"lista\":" + listarAudiosJson() + "}";
            emitirEvento("AUDIO_IMPORTADO", json);
            return json;
        } catch (Exception ex) {
            ex.printStackTrace();
            String erroJson = "{\"ok\":false,\"erro\":\"" + escaparJson(ex.getMessage()) + "\"}";
            emitirEvento("ERRO_AUDIO", erroJson);
            return erroJson;
        }
    }

    public String deletarAudio(String caminhoArquivo) {
        if (caminhoArquivo == null || caminhoArquivo.isBlank()) {
            return "{\"ok\":false,\"erro\":\"Caminho vazio\"}";
        }
        try {
            Path alvo = Path.of(caminhoArquivo.trim().replace("\"", ""));
            boolean apagou = Files.deleteIfExists(alvo);
            String json = "{\"ok\":" + apagou + ",\"arquivo\":\"" + escaparJson(alvo.toString()) + "\",\"lista\":" + listarAudiosJson() + "}";
            emitirEvento("AUDIO_DELETADO", json);
            return json;
        } catch (Exception ex) {
            ex.printStackTrace();
            String erroJson = "{\"ok\":false,\"erro\":\"" + escaparJson(ex.getMessage()) + "\"}";
            return erroJson;
        }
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
                "{\"tema\":\"%s\",\"autoPlay\":%s,\"volumeNormal\":%.2f,\"pastaAudio\":\"%s\"}",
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
        System.out.println("[Bridge] adicionarFavorito -> usuarioId=" + usuarioId + ", faixaId=" + faixaId);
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
        String tipoEscapado = escaparJson(tipo);
        String jsonEscapado = escaparJson(jsonLimpo);
        Platform.runLater(() -> webEngine.executeScript(
                "if (window.onJavaFxEvent) { " +
                        "  let dado = '" + jsonEscapado + "'; " +
                        "  try { dado = JSON.parse(dado); } catch (e) {} " +
                        "  window.onJavaFxEvent('" + tipoEscapado + "', dado); " +
                        "}"
        ));
    }

    private String escaparJson(String texto) {
        if (texto == null) return "";
        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("'", "\\'")
                .replace("\r", "")
                .replace("\n", "\\n");
    }
}
