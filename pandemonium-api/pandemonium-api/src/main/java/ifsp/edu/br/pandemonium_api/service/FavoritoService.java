package ifsp.edu.br.pandemonium_api.service;
import ifsp.edu.br.pandemonium_api.repository.FavoritoRepository;
import ifsp.edu.br.pandemonium_api.model.Favorito;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public class FavoritoService {

    private final FavoritoRepository repository;
    public FavoritoService(FavoritoRepository repository){
        this.repository = repository;
    }

    public List<Favorito> listar(Long usuarioId){
        return repository.findByUsuarioId(usuarioId != null ? usuarioId: 1L);
    }

    public Favorito add(Long usuarioId, Long faixaId){
        Long uid = usuarioId != null ? usuarioId: 1L;
        return repository.findByUsuarioIdAndFaixaId(uid, faixaId)
                .orElseGet(() ->{
                    Favorito fav = new Favorito();
                    fav.setUsuarioId(usuarioId);
                    fav.setFaixaId(faixaId);
                    return repository.save(fav);
                });
    }

    @Transacional
    public void remover(Long usuarioId, Long faixaId){
        Long uid = usuarioId != null ? usuarioId : 1L;
        repository.deleteByUsuarioIdAndFaixaId(uid, faixaId);
    }
}
