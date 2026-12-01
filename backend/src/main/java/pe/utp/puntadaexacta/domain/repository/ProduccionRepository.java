package pe.utp.puntadaexacta.domain.repository;
import pe.utp.puntadaexacta.domain.entity.Produccion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface ProduccionRepository extends JpaRepository<Produccion,Long> {
    List<Produccion> findByTrabajador_IdAndPagoIsNullAndFechaProduccionBetweenOrderByFechaProduccionAscIdAsc(
        Long trabajadorId, LocalDate desde, LocalDate hasta);
    List<Produccion> findByTrabajador_IdAndPago_IdOrderByFechaProduccionAscIdAsc(Long trabajadorId,Long pagoId);
    List<Produccion> findByTrabajador_IdAndFechaProduccionBetweenOrderByFechaProduccionDescIdDesc(
        Long trabajadorId, LocalDate desde,LocalDate hasta);
    List<Produccion> findTop10ByOrderByIdDesc();
    List<Produccion> findByPagoIsNullAndFechaProduccionBetween(LocalDate desde,LocalDate hasta);
}
