package Telas;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

public class TelaPrincipal extends JFrame {
    public TelaPrincipal() {
        super("Menu Principal - Pandemonium");

        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JMenuBar menuBar = new JMenuBar();

        JMenu menuArquivo = new JMenu("Arquivo");
        JMenuItem itemSair = new JMenuItem("Sair");
        menuArquivo.add(itemSair);

        JMenu menuChamados = new JMenu("Chamados");
        JMenuItem itemGerenciarChamados = new JMenuItem("Gerenciar Chamados");
        menuChamados.add(itemGerenciarChamados);

        menuBar.add(menuArquivo);
        menuBar.add(menuChamados);

        setJMenuBar(menuBar);

        itemSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        itemGerenciarChamados.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                TelaGerenciadorChamados telaChamados = new TelaGerenciadorChamados();
                telaChamados.setVisible(true);
            }
        });

        JButton btnUpload = new JButton("Selecionar Áudio");
        btnUpload.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                FileNameExtensionFilter filtro = new FileNameExtensionFilter(
                        "Arquivos de Áudio (*.mp3, *.wav, *.ogg)", "mp3", "wav", "ogg"
                );
                fileChooser.setFileFilter(filtro);
                fileChooser.setAcceptAllFileFilterUsed(false);

                int retorno = fileChooser.showOpenDialog(TelaPrincipal.this);
                if (retorno == JFileChooser.APPROVE_OPTION) {
                    File arquivo = fileChooser.getSelectedFile();
                    if (validarArquivoAudio(arquivo)) {
                        JOptionPane.showMessageDialog(
                                TelaPrincipal.this,
                                "Arquivo selecionado com sucesso: " + arquivo.getName()
                        );
                    } else {
                        JOptionPane.showMessageDialog(
                                TelaPrincipal.this,
                                "Esse arquivo é inválido."
                        );
                    }
                }
            }
        });

        JPanel painelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER));
        painelInferior.add(btnUpload);
        add(painelInferior, BorderLayout.SOUTH);
    }

    private boolean validarArquivoAudio(File arquivo) {
        if (arquivo == null || !arquivo.exists() || !arquivo.isFile()) {
            return false;
        }
        String nome = arquivo.getName().toLowerCase();
        return nome.endsWith(".mp3") || nome.endsWith(".wav") || nome.endsWith(".ogg");
    }
}