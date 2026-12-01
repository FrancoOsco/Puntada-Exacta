package pe.utp.puntadaexacta.domain.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
@Getter @Setter @NoArgsConstructor @Entity @Table(name="trabajador")
public class Trabajador {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_trabajador") private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_taller") private Taller taller;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_cargo") private Cargo cargo;
    @Column(nullable=false,length=60) private String nombres;
    @Column(nullable=false,length=60) private String apellidos;
    @Column(nullable=false,unique=true,length=8) private String dni;
    @Column(length=15) private String telefono;
    @Column(name="fecha_ingreso",nullable=false) private LocalDate fechaIngreso;
    @Column(nullable=false) private boolean activo=true;
    public String nombreCompleto() { return nombres + " " + apellidos; }
}
