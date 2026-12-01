package pe.utp.puntadaexacta.domain.repository;
import pe.utp.puntadaexacta.domain.entity.Tarifa;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TarifaRepository extends JpaRepository<Tarifa,Long> {
    boolean existsByPrenda_IdAndOperacion_Id(Long prendaId, Long operacionId);
}
