package pe.utp.puntadaexacta.domain.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.utp.puntadaexacta.domain.entity.Cargo;
public interface CargoRepository extends JpaRepository<Cargo, Long> { }
