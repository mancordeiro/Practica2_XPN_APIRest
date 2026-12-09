package es.udc.xpn.sgt.repository;

import es.udc.xpn.sgt.model.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransaccionRepository extends JpaRepository<Transaccion, String> {
}
