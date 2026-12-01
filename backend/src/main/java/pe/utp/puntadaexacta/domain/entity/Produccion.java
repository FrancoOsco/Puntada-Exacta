package pe.utp.puntadaexacta.domain.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.math.BigDecimal;
@Getter @Setter @NoArgsConstructor @Entity @Table(name="produccion")
public class Produccion {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_produccion") private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_trabajador") private Trabajador trabajador;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_tarifa") private Tarifa tarifa;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="id_pago") private PagoSemanal pago;
    @Column(name="fecha_produccion",nullable=false) private LocalDate fechaProduccion;
    @Column(nullable=false) private int cantidad;
    @Column(name="precio_aplicado",nullable=false,precision=6,scale=2) private BigDecimal precioAplicado;
    public BigDecimal calcularImporte() { return precioAplicado.multiply(BigDecimal.valueOf(cantidad)).setScale(2); }
}
