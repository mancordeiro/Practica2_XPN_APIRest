package es.udc.xpn.sgt.repository;

import es.udc.xpn.sgt.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {
}
