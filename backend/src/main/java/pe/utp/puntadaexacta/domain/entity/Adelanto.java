package pe.utp.puntadaexacta.domain.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.math.BigDecimal;
@Getter @Setter @NoArgsConstructor @Entity @Table(name="adelanto")
public class Adelanto {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_adelanto") private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_trabajador") private Trabajador trabajador;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="id_pago") private PagoSemanal pago;
    @Column(name="fecha_adelanto",nullable=false) private LocalDate fechaAdelanto;
    @Column(nullable=false,precision=8,scale=2) private BigDecimal monto;
    @Column(length=100) private String motivo;
}
