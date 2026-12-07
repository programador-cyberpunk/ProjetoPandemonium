package Telas;

import Magicka.ConfiguracaoService;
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

    public TelaFrontWeb(String titulo, String caminhoRecursoHtml) {
        super(titulo);
        setSize(1024, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        add(jfxPanel, BorderLayout.CENTER);

        ConfiguracaoService configService = new ConfiguracaoService();

        Platform.runLater(() -> {
            WebView webView = new WebView();
            webEngine = webView.getEngine();
            bridge = new FrontDesktopBridge(webEngine, configService);

            webEngine.setOnAlert(event ->
                    System.out.println("[JS ALERT]: " + event.getData())
            );

            webEngine.setOnError(event ->
                    System.err.println("[JS ERROR]: " + event.getMessage())
            );

            webEngine.getLoadWorker().exceptionProperty().addListener((obs, oldEx, newEx) -> {
                if (newEx != null) {
                    System.err.println("[WEBENGINE EXCEPTION]:");
                    newEx.printStackTrace();
                }
            });

            webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    bridge.registrarNoWindow();
                }
            });

            jfxPanel.setScene(new Scene(webView));
            carregarHtml(caminhoRecursoHtml);
        });
    }

    public void carregarHtml(String caminhoOuRecurso) {
        Platform.runLater(() -> {
            if (webEngine == null || caminhoOuRecurso == null || caminhoOuRecurso.isBlank()) {
                return;
            }

            Path pathLocal = Path.of(caminhoOuRecurso);
            if (Files.exists(pathLocal)) {
                webEngine.load(pathLocal.toUri().toString());
                return;
            }

            String recursoNormalizado = caminhoOuRecurso.startsWith("/")
                    ? caminhoOuRecurso
                    : "/" + caminhoOuRecurso;
            URL resourceUrl = getClass().getResource(recursoNormalizado);
            if (resourceUrl != null) {
                webEngine.load(resourceUrl.toExternalForm());
            } else {
                webEngine.load(caminhoOuRecurso);
            }
        });
    }
}