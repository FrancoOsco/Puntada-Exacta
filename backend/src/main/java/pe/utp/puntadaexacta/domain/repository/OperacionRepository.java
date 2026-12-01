package pe.utp.puntadaexacta.domain.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.utp.puntadaexacta.domain.entity.Operacion;
public interface OperacionRepository extends JpaRepository<Operacion, Long> { }
