package ifsp.edu.br.pandemonium_api.model;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name= "configauracoes")
public class Configuracao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long Id;

        private String tema = "dark";
        private boolean autoPlay = flase;
        private Double volumeNormal = 0.8;
        private String pastaAudio;

        public Long getId( Long Id){
            return id;
        }
        public void setId(Long id){this.id = id;}

        public boolean autoPlay(){
            return autoPlay;
        }
        public void setAutoPlay(boolean autoPlay){ this.autoPlay = autoPlay;}

        public String getTema(){
            return tema;
        }
        public void setTema(String Tema){this.tema = tema;}

        public Double getVolumeNormal(){
            return volumeNormal;
        }
        public void setVolumeNormal(Double volumeNormal){this.volumeNormal = volumeNormal;}

        public String getPastaAudio(){
            return pastaAudio;
        }
        public void setPastaAudio(String pastaAudio){this.pastaAudio = pastaAudio;}
}
