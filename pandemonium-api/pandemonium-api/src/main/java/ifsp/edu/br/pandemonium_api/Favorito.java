package ifsp.edu.br.pandemonium_api.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "favoritos",
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "faixa_id"}))
public class Favorito {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long idUsuario= 1L;

  @Column(name = "usuario_id", nullable = false)
  private Long idUsuario = 1L;

  @Column(name = "faixa_id", nullable = false)
  private Long faixaId = 1L;


  private LocalDateTime criadoEm = LocalDateTime.now();

  public Long getId(){
    return id;
  }
}
