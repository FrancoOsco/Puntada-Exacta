package pe.utp.puntadaexacta.domain.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Getter @Setter @NoArgsConstructor @Entity @Table(name="pago_semanal")
public class PagoSemanal {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_pago") private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_trabajador") private Trabajador trabajador;
    @Column(name="fecha_inicio",nullable=false) private LocalDate fechaInicio;
    @Column(name="fecha_fin",nullable=false) private LocalDate fechaFin;
    @Column(name="fecha_pago",nullable=false) private LocalDateTime fechaPago;
    @Column(name="ruta_boleta",length=255) private String rutaBoleta;
}
