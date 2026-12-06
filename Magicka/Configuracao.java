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

//ah foda-se, achei que servia pra por aqui

public class Configuracao {
    private Long id = 1L;
    private String tema = "dark";
    private boolean autoPlay = false;
    private double volumeNormal = 0.8;
    private String pastaAudio;

    public Long getId(){
        return id;
    }
    public void setId(Long id){this.id = id;}

    public String getTema(){
        return tema;
    }
    public void setTema(String tema){ this.tema = tema;}

    public boolean IsAutoPlay(){
        return autoPlay;
    }
    public void setAutoPlay(boolean autoPlay){this.autoPlay = autoPlay;}

    public double getVolumeNormal(){
        return volumeNormal;
    }
    public void setVolumeNormal(double volumeNormal){this.volumeNormal = volumeNormal;}

    public String getPastaAudio(){
        return pastaAudio;
    }
    public void setPastaAudio(String pastaAudio){this.pastaAudio = pastaAudio;}
}
