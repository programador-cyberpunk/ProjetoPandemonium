package Login;
import Telas.TelaFrontWeb;
import Usuario.UsuariosDAO;
import Usuario.Usuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import Telas.TelaPrincipal;

public class TelaLogin extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JButton btnEntrar;
    private UsuariosDAO usuarioDAO;

    public TelaLogin() {

        super("Login - Pandemonium");

        usuarioDAO = new UsuariosDAO();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 200);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Componentes da tela
        JLabel lblUsuario = new JLabel("Usuário:");
        txtUsuario = new JTextField(15);

        JLabel lblSenha = new JLabel("Senha:");
        txtSenha = new JPasswordField(15);

        btnEntrar = new JButton("Entrar");

        gbc.gridx = 0;
        gbc.gridy = 0;
        add(lblUsuario, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        add(txtUsuario, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        add(lblSenha, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        add(txtSenha, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(btnEntrar, gbc);

        btnEntrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String usuario = txtUsuario.getText();
                String senha = new String(txtSenha.getPassword());

                if (usuario.isEmpty() || usuario.equalsIgnoreCase("teste")) {
                    TelaFrontWeb telaWeb = new TelaFrontWeb(
                            "PANDEMONIUM - Front Desktop",
                            "E:\\aulas\\ProjetoPandemonium-master\\front-desktop-api\\index.html"
                    );
                    telaWeb.setVisible(true);
                    dispose();
                    return;
                }

                UsuariosDAO dao = new UsuariosDAO();
                Usuario u = dao.apiLogin(usuario, senha);
                if (u != null) {
                    new TelaPrincipal().setVisible(true);// AGORA FUNICONOU ESSA PORRA
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(null, "Usuario ou senha sao invalidos");
                }
            }
        });
    }

    public void actionPerformed(ActionEvent e) {
        String username = txtUsuario.getText();
        String senha = new String(txtSenha.getPassword());

        UsuariosDAO dao = new UsuariosDAO();
        Usuario u = dao.apiLogin(username, senha);
        if (u != null) {
            JOptionPane.showMessageDialog(this, "Login realizado caralho!");
            new TelaPrincipal().setVisible(true); // Abre a principal
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Usuário ou senha inválidos, tente outra vez");
        }
        //mudei o metodo pra um estatico
    }
}