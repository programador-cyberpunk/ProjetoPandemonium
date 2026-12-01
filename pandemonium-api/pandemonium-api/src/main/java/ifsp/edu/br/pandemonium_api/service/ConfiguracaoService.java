package ifsp.edu.br.pandemonium_api.service;
import com.pandemonium.api.model.Configuracao;
import com.pandemonum.api.repository.ConfiguracaoRepository;
import ifsp.edu.br.pandemonium_api.model.Configuracao;
import ifsp.edu.br.pandemonium_api.repository.ConfiguracaoRepository;
import org.springframework.stereotype.Service;

import java.io.ObjectInputFilter;

@Service
public class ConfiguracaoService {
    private final ConfiguracaoRepository repository;

    public ConfiguracaoService(ConfiguracaoRepository repository) {
        this.repository = repository;
    }

    public Configuracao buscar() {
        return repository.findById(1L).orElseGet(() -> repository.save(new Configuracao()));
    }

    public Configuracao salvar(Configuracao entrada) {
        Configuracao atual = buscar();
        if (entrada.getTema() != null && !entrada.getTema().isBlank()) {
            atual.setTema(entrada.getTema().trim());//que porra é trim???
        }
    }

    atual.setAutoPlay(entrada.isAutoPlay());
        if(entrada.getVolumeNormal() !=null){
            atual.setVolumePadrao(entrada.getVolumeNormal());
    }
        if(entrada.getPastaAudio( != null){
            atual.setPastaAudio(entrada.getPastaAudio().trim());
    }
        return repository.save(atual);
    )
}