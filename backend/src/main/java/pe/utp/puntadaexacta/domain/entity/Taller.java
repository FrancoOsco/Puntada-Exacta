package pe.utp.puntadaexacta.domain.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
@Getter @Setter @NoArgsConstructor @Entity @Table(name="taller")
public class Taller {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_taller")
    private Long id;
    @Column(name="razon_social",length=100, nullable=false)
    private String razonSocial;
    @Column(name="ruc",length=11, nullable=false)
    private String ruc;
    @Column(name="direccion",length=150, nullable=false)
    private String direccion;
    @Column(name="telefono",length=15)
    private String telefono;
}
