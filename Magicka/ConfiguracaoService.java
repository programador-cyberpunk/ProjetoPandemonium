package Magicka;
import Usuario.Usuario;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.InputStream;
import javax.sound.sampled.*;
import javax.swing.JFrame;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class ConfiguracaoService {
    private Configuracao atual = new Configuracao();
    public Configuracao obter(){
        return atual;
    }
    public void salvar(Configuracao nova){
        if(nova == null) return;
        this.atual = nova;
    }
}
