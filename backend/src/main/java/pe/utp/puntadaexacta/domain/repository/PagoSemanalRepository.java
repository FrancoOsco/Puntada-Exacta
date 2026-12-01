package pe.utp.puntadaexacta.domain.repository;
import pe.utp.puntadaexacta.domain.entity.PagoSemanal;
import org.springframework.data.jpa.repository.*;
import java.time.LocalDate;
import java.util.List;
public interface PagoSemanalRepository extends JpaRepository<PagoSemanal,Long> {
    @Query("select (count(p) > 0) from PagoSemanal p where p.trabajador.id = :id " +
           "and p.fechaInicio <= :hasta and p.fechaFin >= :desde")
    boolean existeCruce(Long id,LocalDate desde,LocalDate hasta);
    @Query("select max(p.fechaFin) from PagoSemanal p where p.trabajador.id = :id")
    LocalDate ultimoCierre(Long id);
    List<PagoSemanal> findByTrabajador_IdOrderByFechaInicioDesc(Long trabajadorId);
}
