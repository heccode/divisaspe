package pe.edu.utp.divisas.usuarios;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@DynamicUpdate
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 120)
    private String apellidos;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private TipoDocumento tipoDocumento;

    @Column(length = 20)
    private String numeroDocumento;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(length = 11)
    private String ruc;

    @Column(length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(25) not null default 'ACTIVA'")
    private EstadoCuenta estado = EstadoCuenta.PENDIENTE_VERIFICACION;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(15) not null default 'CLIENTE'")
    private Rol rol = Rol.CLIENTE;

    @Column(nullable = false, columnDefinition = "int not null default 0")
    private int intentosFallidos;

    private LocalDateTime bloqueadoHasta;

    private LocalDateTime correoVerificadoEn;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;

    protected Usuario() {
    }

    public Usuario(String nombre, String email, String ruc, String passwordHash) {
        this.nombre = nombre;
        this.email = email;
        this.ruc = ruc;
        this.passwordHash = passwordHash;
    }

    @PrePersist
    void alCrear() {
        fechaRegistro = LocalDateTime.now();
        fechaActualizacion = fechaRegistro;
    }

    @PreUpdate
    void alActualizar() {
        fechaActualizacion = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public String getEmail() { return email; }
    public String getRuc() { return ruc; }
    public String getPasswordHash() { return passwordHash; }
    public EstadoCuenta getEstado() { return estado; }
    public Rol getRol() { return rol; }
    public int getIntentosFallidos() { return intentosFallidos; }
    public LocalDateTime getBloqueadoHasta() { return bloqueadoHasta; }
    public LocalDateTime getCorreoVerificadoEn() { return correoVerificadoEn; }
    public boolean isCorreoVerificado() { return correoVerificadoEn != null; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }

    public void actualizar(String nombre, String apellidos, TipoDocumento tipoDocumento, String numeroDocumento,
                           String ruc) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.ruc = ruc;
    }

    public void cambiarPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void reiniciarIntentos() {
        this.intentosFallidos = 0;
        this.bloqueadoHasta = null;
    }

    public void cambiarEstado(EstadoCuenta estado) {
        this.estado = estado;
    }

    public void asignarRol(Rol rol) {
        this.rol = rol;
    }

    public void cambiarCorreo(String email) {
        this.email = email;
        this.correoVerificadoEn = null;
        if (estado == EstadoCuenta.ACTIVA) {
            this.estado = EstadoCuenta.PENDIENTE_VERIFICACION;
        }
    }

    public void verificarCorreo() {
        this.correoVerificadoEn = LocalDateTime.now();
        if (estado == EstadoCuenta.PENDIENTE_VERIFICACION) {
            this.estado = EstadoCuenta.ACTIVA;
        }
    }
}
