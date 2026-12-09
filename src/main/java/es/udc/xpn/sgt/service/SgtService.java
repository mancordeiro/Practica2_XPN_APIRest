package es.udc.xpn.sgt.service;

import es.udc.xpn.sgt.dto.CompensacionDTO;
import es.udc.xpn.sgt.dto.CompensacionRequest;
import es.udc.xpn.sgt.dto.HistorialCompensacionesDTO;
import es.udc.xpn.sgt.dto.IncidenciaDTO;
import es.udc.xpn.sgt.dto.IncidenciaRequest;
import es.udc.xpn.sgt.dto.TransaccionDTO;
import es.udc.xpn.sgt.exception.RecursoNoEncontradoException;
import es.udc.xpn.sgt.exception.ReglaNegocioException;
import es.udc.xpn.sgt.model.Compensacion;
import es.udc.xpn.sgt.model.Incidencia;
import es.udc.xpn.sgt.model.TipoCompensacion;
import es.udc.xpn.sgt.model.Transaccion;
import es.udc.xpn.sgt.model.Usuario;
import es.udc.xpn.sgt.repository.CompensacionRepository;
import es.udc.xpn.sgt.repository.IncidenciaRepository;
import es.udc.xpn.sgt.repository.JuegoRepository;
import es.udc.xpn.sgt.repository.TransaccionRepository;
import es.udc.xpn.sgt.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.function.Predicate;

@Service
public class SgtService {

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarios;
    private final JuegoRepository juegos;
    private final TransaccionRepository transacciones;
    private final CompensacionRepository compensaciones;
    private final IncidenciaRepository incidencias;

    public SgtService(UsuarioRepository usuarios, JuegoRepository juegos, TransaccionRepository transacciones,
                      CompensacionRepository compensaciones, IncidenciaRepository incidencias) {
        this.usuarios = usuarios;
        this.juegos = juegos;
        this.transacciones = transacciones;
        this.compensaciones = compensaciones;
        this.incidencias = incidencias;
    }

    // ---------- Transacciones ----------

    @Transactional(readOnly = true)
    public TransaccionDTO obtenerTransaccion(String numero) {
        return toTransaccionDTO(buscarTransaccion(numero));
    }

    // ---------- Compensaciones ----------

    @Transactional(readOnly = true)
    public HistorialCompensacionesDTO contarCompensaciones(String username, int meses) {
        if (meses < 1) {
            throw new ReglaNegocioException("El número de meses debe ser al menos 1");
        }
        buscarUsuario(username);
        LocalDateTime desde = LocalDateTime.now().minusMonths(meses);
        long total = compensaciones.countByUsuarioUsernameAndFechaConcesionGreaterThanEqual(username, desde);
        return new HistorialCompensacionesDTO(username, meses, desde, total);
    }

    @Transactional(readOnly = true)
    public List<CompensacionDTO> listarCompensaciones(String username) {
        buscarUsuario(username);
        return compensaciones.findByUsuarioUsernameOrderByFechaConcesionDesc(username)
                .stream().map(this::toCompensacionDTO).toList();
    }

    @Transactional(readOnly = true)
    public CompensacionDTO obtenerCompensacion(String codigo) {
        return compensaciones.findById(codigo).map(this::toCompensacionDTO)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la compensación " + codigo));
    }

    @Transactional
    public CompensacionDTO registrarCompensacion(CompensacionRequest req) {
        Transaccion tx = buscarTransaccion(req.numeroTransaccion());
        Usuario usuario = buscarUsuario(req.usuario());

        if (!tx.getUsuario().getUsername().equals(usuario.getUsername())) {
            throw new ReglaNegocioException("La transacción " + tx.getNumero()
                    + " no pertenece al usuario " + usuario.getUsername());
        }
        if (req.importe().compareTo(tx.getImportePagado()) > 0) {
            throw new ReglaNegocioException("El importe (" + req.importe()
                    + ") supera el importe pagado (" + tx.getImportePagado() + ")");
        }
        if (req.tipo() == TipoCompensacion.REEMBOLSO_TOTAL
                && req.importe().compareTo(tx.getImportePagado()) != 0) {
            throw new ReglaNegocioException("En un reembolso total el importe debe coincidir con el pagado ("
                    + tx.getImportePagado() + ")");
        }

        Compensacion c = new Compensacion();
        c.setCodigo(generarCodigo("COMP", compensaciones::existsById));
        c.setTransaccion(tx);
        c.setUsuario(usuario);
        c.setTipo(req.tipo());
        c.setImporte(req.importe());
        c.setJustificacion(req.justificacion());
        c.setFechaConcesion(LocalDateTime.now());
        return toCompensacionDTO(compensaciones.save(c));
    }

    // ---------- Incidencias ----------

    @Transactional
    public IncidenciaDTO registrarIncidencia(IncidenciaRequest req) {
        Incidencia i = new Incidencia();
        i.setCodigo(generarCodigo("INC", incidencias::existsById));
        i.setTituloJuego(req.tituloJuego().trim());
        i.setJuego(juegos.findFirstByTituloIgnoreCase(req.tituloJuego().trim()).orElse(null));
        String desc = req.descripcion();
        i.setDescripcion(desc == null || desc.isBlank() ? "Sin descripción" : desc.trim());
        i.setNumeroTransaccion(req.numeroTransaccion());
        i.setFechaRegistro(LocalDateTime.now());
        return toIncidenciaDTO(incidencias.save(i));
    }

    @Transactional(readOnly = true)
    public IncidenciaDTO obtenerIncidencia(String codigo) {
        return incidencias.findById(codigo).map(this::toIncidenciaDTO)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la incidencia " + codigo));
    }

    // ---------- Auxiliares ----------

    private Transaccion buscarTransaccion(String numero) {
        return transacciones.findById(numero)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la transacción " + numero));
    }

    private Usuario buscarUsuario(String username) {
        return usuarios.findById(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + username));
    }

    /** Genera codigos del tipo PREFIJO-AAAA-XXXXXX que no existan ya. */
    private String generarCodigo(String prefijo, Predicate<String> existe) {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder(prefijo).append('-').append(Year.now().getValue()).append('-');
            for (int k = 0; k < 6; k++) {
                sb.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
            }
            codigo = sb.toString();
        } while (existe.test(codigo));
        return codigo;
    }

    private TransaccionDTO toTransaccionDTO(Transaccion t) {
        return new TransaccionDTO(t.getNumero(), t.getUsuario().getUsername(), t.getUsuario().getEmail(),
                t.getJuego().getId(), t.getJuego().getTitulo(), t.getJuego().getEstudio(),
                t.getFechaCompra(), t.getImportePagado(), t.getHorasJugadas());
    }

    private CompensacionDTO toCompensacionDTO(Compensacion c) {
        return new CompensacionDTO(c.getCodigo(), c.getTransaccion().getNumero(), c.getUsuario().getUsername(),
                c.getTipo(), c.getImporte(), c.getJustificacion(), c.getFechaConcesion());
    }

    private IncidenciaDTO toIncidenciaDTO(Incidencia i) {
        return new IncidenciaDTO(i.getCodigo(), i.getTituloJuego(),
                i.getJuego() != null ? i.getJuego().getEstudio() : null,
                i.getDescripcion(), i.getNumeroTransaccion(), i.getFechaRegistro());
    }
}
