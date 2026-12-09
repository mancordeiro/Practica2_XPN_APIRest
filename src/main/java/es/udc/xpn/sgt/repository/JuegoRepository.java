package es.udc.xpn.sgt.repository;

import es.udc.xpn.sgt.model.Juego;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JuegoRepository extends JpaRepository<Juego, String> {

    Optional<Juego> findFirstByTituloIgnoreCase(String titulo);
}
