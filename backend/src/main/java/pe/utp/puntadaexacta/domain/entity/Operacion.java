package pe.utp.puntadaexacta.domain.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
@Getter @Setter @NoArgsConstructor @Entity @Table(name="operacion")
public class Operacion {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_operacion")
    private Long id;
    @Column(name="nombre_operacion",length=60, nullable=false)
    private String nombreOperacion;
}
