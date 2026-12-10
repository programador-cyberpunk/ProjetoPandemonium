package ifsp.edu.br.pandemonium_api.service;

import ifsp.edu.br.pandemonium_api.model.Configuracao;
import ifsp.edu.br.pandemonium_api.repository.ConfiguracaoRepository;
import org.springframework.stereotype.Service;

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
            atual.setTema(entrada.getTema().trim());
        }

        atual.setAutoPlay(entrada.isAutoPlay());

        if (entrada.getVolumeNormal() != null) {
            atual.setVolumeNormal(entrada.getVolumeNormal());
        }

        if (entrada.getPastaAudio() != null && !entrada.getPastaAudio().isBlank()) {
            atual.setPastaAudio(entrada.getPastaAudio().trim());
        }

        return repository.save(atual);
    }
}