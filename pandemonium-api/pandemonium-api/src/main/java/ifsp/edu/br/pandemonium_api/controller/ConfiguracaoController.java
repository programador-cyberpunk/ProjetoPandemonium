package ifsp.edu.br.pandemonium_api.controller;
import ifsp.edu.br.pandemonium_api.service.ConfiguracaoService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.PutMapping;

@RequestController
@RequestMapping("/api/configuracoes")
@CrossOrigin(origins = "*")

public class ConfiguracaoController {
        private final ConfiguracaoService service;

        public ConfiguracaoController(ConfiguracaoService service) {
            this.service = service;
        }
@GetMapping
public Configuracao obter(){
            return service.salvar(config);
}

@PutMapping
    public Configucarao atualizar(@RequestBody Configuracao config){
            return service.salvar(config);
}
}
