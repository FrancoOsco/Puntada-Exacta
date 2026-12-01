package pe.utp.puntadaexacta.domain.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
@Getter @Setter @NoArgsConstructor @Entity @Table(name="cargo")
public class Cargo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_cargo")
    private Long id;
    @Column(name="nombre_cargo",length=40, nullable=false)
    private String nombreCargo;
}
