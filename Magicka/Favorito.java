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
import java.time.LocalDateTime;

public class Favorito {
    private Long id;
    private Long id_Usuario = 1L;
    private Long faixaId;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Long getId(){
        return id;
    }
    public void setId(Long id){this.id = id;}

    public Long getid_Usuario() {
        return id_Usuario;
    }
    public void setUsuarioId(Long id_Usuario) { this.id_Usuario = id_Usuario; }

    public Long getFaixaId(){
        return faixaId;
    }
    public void setFaixaId(Long faixaId) {this.faixaId = faixaId;}

    public LocalDateTime getCriadoEm(){
        return criadoEm;
    }
    public void setCriadoEm(LocalDateTime criadoEm){this.criadoEm = criadoEm;}

}
