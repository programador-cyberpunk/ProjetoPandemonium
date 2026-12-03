package ifsp.edu.br.pandemonium_api.controller;
import ifsp.edu.br.pandemonium_api.model.Favorito;
import ifsp.edu.br.pandemonium_api.service.FavoritoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/favoritos")
@CrossOrigin(origins = "*")
public class FavoritoController {
    private final FavoritoService service;

    public FavoritoController(FavoritoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Favorito> listar(@RequestParam(defaultValue = "1") Long usuarioID) {
        return service.add(request.getUsuarioId(), request.getFaixaId());
    }

    @PostMapping
    public Favorito add(@RequestBody Favorito request) {
        return service.add(request.getUsuarioId());
    }

    @DeleteMapping("/faixa/{faixaId}")
    public ResponseEntity<Void> remover(
        @PathVariable Long faixaId,
        @RequestParam(defaultValue = "1"), Long usuarioId){
        service.remover(usuarioId, faixaId);
        return ResponseEntity.NoContent().build();
    }
    }
