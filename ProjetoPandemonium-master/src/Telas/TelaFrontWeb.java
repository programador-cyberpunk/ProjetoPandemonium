package Telas;

import Magicka.ConfiguracaoService;
import Magicka.Favorito;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

public class TelaFrontWeb extends JFrame {

    private final JFXPanel jfxPanel = new JFXPanel();
    private WebEngine webEngine;
    private FrontDesktopBridge bridge;

    public TelaFrontWeb(String titulo, String caminhoHtml) {
        super(titulo);
        setSize(1024, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        add(jfxPanel, BorderLayout.CENTER);

        ConfiguracaoService configService = new ConfiguracaoService();
        Favorito favorito = new Favorito();

        Platform.runLater(() -> {
            WebView webView = new WebView();
            webEngine = webView.getEngine();
            bridge = new FrontDesktopBridge(webEngine, configService, favorito);

            webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    bridge.registrarNoWindow();
                }
            });

            jfxPanel.setScene(new Scene(webView));
            carregarHtml(caminhoHtml);
        });
    }

    public void carregarHtml(String caminho) {
        Platform.runLater(() -> {
            if (webEngine == null || caminho == null || caminho.isBlank()) {
                return;
            }
            Path pathLocal = Path.of(caminho);
            if (Files.exists(pathLocal)) {
                webEngine.load(pathLocal.toUri().toString());
                return;
            }
            String recursoNormalizado = caminho.startsWith("/")
                    ? caminho
                    : "/" + caminho;
            URL resourceUrl = getClass().getResource(recursoNormalizado);
            if (resourceUrl != null) {
                webEngine.load(resourceUrl.toExternalForm());
            } else {
                webEngine.load(caminho);
            }
        });
    }
}