package es.udc.xpn.sgt.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Compensacion (reembolso o credito) concedida a un usuario por una transaccion. */
@Entity
@Table(name = "compensacion")
public class Compensacion {

    @Id
    @Column(length = 30)
    private String codigo;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "transaccion_numero", nullable = false)
    private Transaccion transaccion;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "usuario_username", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoCompensacion tipo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    @Column(length = 1000)
    private String justificacion;

    @Column(name = "fecha_concesion", nullable = false)
    private LocalDateTime fechaConcesion;

    public Compensacion() {
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public Transaccion getTransaccion() { return transaccion; }
    public void setTransaccion(Transaccion transaccion) { this.transaccion = transaccion; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public TipoCompensacion getTipo() { return tipo; }
    public void setTipo(TipoCompensacion tipo) { this.tipo = tipo; }

    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal importe) { this.importe = importe; }

    public String getJustificacion() { return justificacion; }
    public void setJustificacion(String justificacion) { this.justificacion = justificacion; }

    public LocalDateTime getFechaConcesion() { return fechaConcesion; }
    public void setFechaConcesion(LocalDateTime fechaConcesion) { this.fechaConcesion = fechaConcesion; }
}
