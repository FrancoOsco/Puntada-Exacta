package pe.utp.puntadaexacta.domain.repository;
import pe.utp.puntadaexacta.domain.entity.Adelanto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface AdelantoRepository extends JpaRepository<Adelanto,Long> {
    List<Adelanto> findByTrabajador_IdAndPagoIsNullAndFechaAdelantoLessThanEqualOrderByFechaAdelantoAscIdAsc(
        Long trabajadorId,LocalDate hasta);
    List<Adelanto> findByTrabajador_IdAndPago_IdOrderByFechaAdelantoAscIdAsc(Long trabajadorId,Long pagoId);
    List<Adelanto> findByTrabajador_IdOrderByFechaAdelantoDescIdDesc(Long trabajadorId);
    List<Adelanto> findByPagoIsNull();
}
