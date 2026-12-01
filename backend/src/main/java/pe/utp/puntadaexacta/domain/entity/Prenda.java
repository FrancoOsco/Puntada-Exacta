package pe.utp.puntadaexacta.domain.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
@Getter @Setter @NoArgsConstructor @Entity @Table(name="prenda")
public class Prenda {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_prenda")
    private Long id;
    @Column(name="nombre_prenda",length=60, nullable=false)
    private String nombrePrenda;
}
