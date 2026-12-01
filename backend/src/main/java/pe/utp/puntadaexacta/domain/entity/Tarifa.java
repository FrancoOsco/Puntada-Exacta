package pe.utp.puntadaexacta.domain.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
@Getter @Setter @NoArgsConstructor @Entity @Table(name="tarifa")
public class Tarifa {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_tarifa") private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_prenda") private Prenda prenda;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_operacion") private Operacion operacion;
    @Column(name="precio_unitario",nullable=false,precision=6,scale=2) private BigDecimal precioUnitario;
    @Column(nullable=false) private boolean activo=true;
    public String descripcion() { return prenda.getNombrePrenda() + " / " + operacion.getNombreOperacion(); }
}
