package es.udc.xpn.sgt.repository;

import es.udc.xpn.sgt.model.Compensacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CompensacionRepository extends JpaRepository<Compensacion, String> {

    long countByUsuarioUsernameAndFechaConcesionGreaterThanEqual(String username, LocalDateTime desde);

    List<Compensacion> findByUsuarioUsernameOrderByFechaConcesionDesc(String username);
}
