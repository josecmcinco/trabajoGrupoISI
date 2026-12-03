package com.sigem.marcianos.domain.model;

import com.sigem.marcianos.domain.exception.IntegrityRuleViolationException;
import com.sigem.marcianos.domain.exception.InvalidStateTransitionException;
import com.sigem.marcianos.domain.exception.PreconditionViolationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Objects;
import org.hibernate.Hibernate;

/**
 * Domain entity representing a Pasajero (Martian passenger).
 * Compiled from OO-Method Object, Dynamic, and Functional Models.
 */
@Entity
@Table(name = "pasajero")
public class Pasajero {

    public static final String MSG_PRECONDICION_CREACION =
            "El nombre del pasajero es obligatorio.";
    public static final String MSG_PRECONDICION_SUBIR =
            "El pasajero ya está a bordo de una aeronave o la aeronave destino está llena o no existe.";
    public static final String MSG_PRECONDICION_BAJAR =
            "El pasajero no está subido en la aeronave indicada.";
    public static final String MSG_UNICIDAD_ID =
            "Ya existe un pasajero con ese identificador.";
    public static final String MSG_UBICACION_UNICA =
            "Un pasajero no puede estar a bordo de más de una aeronave al mismo tiempo.";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pasajero", nullable = false, updatable = false)
    private Long idPasajero;

    @Column(name = "nombre", nullable = false, updatable = false, length = 150)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aeronave_actual")
    private Aeronave aeronaveActual;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoPasajero estado;

    protected Pasajero() {
        // Required by JPA
    }

    private Pasajero(String nombre) {
        this.nombre = nombre.trim();
        // Functional evaluation for newPasajero: aeronaveActual = sin asignar
        this.aeronaveActual = null;
        // DTE: initial state on newPasajero is Disponible
        this.estado = EstadoPasajero.DISPONIBLE;
    }

    /**
     * OO-Method creation event: newPasajero(nombre) with auto-generated OID.
     */
    public static Pasajero newPasajero(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new PreconditionViolationException(MSG_PRECONDICION_CREACION);
        }
        return new Pasajero(nombre);
    }

    /**
     * OO-Method shared event: subirAeronave(aeronave) (shared with Aeronave.asignarPasajero).
     */
    public void subirAeronave(Aeronave aeronave) {
        if (aeronave == null
                || this.aeronaveActual != null
                || aeronave.getNumPasajerosActual() >= aeronave.getMaxMarcianos()) {
            throw new PreconditionViolationException(MSG_PRECONDICION_SUBIR);
        }
        aeronave.verificarEstadoEnServicio("asignarPasajero");
        aplicarEmbarque(aeronave);
        aeronave.registrarPasajeroDesdeEventoCompartido(this);
        aeronave.validarInvariantes();
        validarInvariantes();
    }

    /**
     * OO-Method shared event: bajarAeronave(aeronave) (shared with Aeronave.bajarPasajero).
     */
    public void bajarAeronave(Aeronave aeronave) {
        if (aeronave == null || !Objects.equals(this.aeronaveActual, aeronave)) {
            throw new PreconditionViolationException(MSG_PRECONDICION_BAJAR);
        }
        aeronave.verificarEstadoEnServicio("bajarPasajero");
        aplicarDesembarque(aeronave);
        aeronave.retirarPasajeroDesdeEventoCompartido(this);
        aeronave.validarInvariantes();
        validarInvariantes();
    }

    void aplicarEmbarque(Aeronave aeronave) {
        if (this.estado != EstadoPasajero.DISPONIBLE) {
            throw new InvalidStateTransitionException(
                    "Transición no permitida: el pasajero debe estar en estado DISPONIBLE para subir a una aeronave (estado actual: "
                            + this.estado + ").");
        }
        if (this.aeronaveActual == null && aeronave.getNumPasajerosActual() < aeronave.getMaxMarcianos()) {
            this.aeronaveActual = aeronave;
            this.estado = EstadoPasajero.ABORDO;
        }
    }

    void aplicarDesembarque(Aeronave aeronave) {
        if (this.estado != EstadoPasajero.ABORDO) {
            throw new InvalidStateTransitionException(
                    "Transición no permitida: el pasajero debe estar en estado ABORDO para bajar de una aeronave (estado actual: "
                            + this.estado + ").");
        }
        if (Objects.equals(this.aeronaveActual, aeronave)) {
            this.aeronaveActual = null;
            this.estado = EstadoPasajero.DISPONIBLE;
        }
    }

    /**
     * Validates static and dynamic integrity rule: Ubicación única simultánea.
     */
    public void validarInvariantes() {
        if (this.aeronaveActual != null && !this.aeronaveActual.getPasajerosActuales().contains(this)) {
            throw new IntegrityRuleViolationException(MSG_UBICACION_UNICA);
        }
        if (this.aeronaveActual == null && this.estado == EstadoPasajero.ABORDO) {
            throw new IntegrityRuleViolationException(MSG_UBICACION_UNICA);
        }
    }

    public Long getIdPasajero() {
        return idPasajero;
    }

    public String getNombre() {
        return nombre;
    }

    public Aeronave getAeronaveActual() {
        return aeronaveActual;
    }

    public EstadoPasajero getEstado() {
        return estado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) {
            return false;
        }
        Pasajero pasajero = (Pasajero) o;
        return idPasajero != null && Objects.equals(idPasajero, pasajero.idPasajero);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
