package pe.utp.puntadaexacta.domain.repository;
import pe.utp.puntadaexacta.domain.entity.Trabajador;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface TrabajadorRepository extends JpaRepository<Trabajador,Long> {
    Optional<Trabajador> findByDni(String dni);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Trabajador t where t.id = :id")
    Optional<Trabajador> bloquearPorId(Long id);
    long countByActivoTrue();
}
