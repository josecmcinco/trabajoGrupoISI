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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import org.hibernate.Hibernate;

/**
 * Domain entity representing an Aeronave (transport spacecraft between NaveNodriza nodes).
 * Compiled from OO-Method Object, Dynamic, and Functional Models.
 */
@Entity
@Table(name = "aeronave")
public class Aeronave {

    public static final String MSG_PRECONDICION_CREACION =
            "Datos de aeronave inválidos: el nombre es obligatorio, la capacidad máxima debe ser mayor que 0 y deben indicarse naves nodriza origen y destino existentes.";
    public static final String MSG_PRECONDICION_ASIGNAR_PASAJERO =
            "No se puede asignar el pasajero: la aeronave ha alcanzado su capacidad máxima, el pasajero no existe o ya se encuentra a bordo de una aeronave.";
    public static final String MSG_PRECONDICION_BAJAR_PASAJERO =
            "El pasajero indicado no existe o no se encuentra actualmente a bordo de esta aeronave.";
    public static final String MSG_UNICIDAD_ID =
            "Ya existe una aeronave con ese identificador.";
    public static final String MSG_CAPACIDAD_MAXIMA =
            "La capacidad máxima debe ser positiva y no pueden subir más pasajeros que el máximo de marcianos permitido para la aeronave.";
    public static final String MSG_RUTA_VALIDA =
            "Toda aeronave debe tener asignada una nave nodriza origen y una nave nodriza destino.";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aeronave", nullable = false, updatable = false)
    private Long idAeronave;

    @Column(name = "nombre", nullable = false, updatable = false, length = 150)
    private String nombre;

    @Column(name = "max_marcianos", nullable = false, updatable = false)
    private Integer maxMarcianos;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_nave_origen", nullable = false, updatable = false)
    private NaveNodriza naveOrigen;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_nave_destino", nullable = false, updatable = false)
    private NaveNodriza naveDestino;

    @OneToMany(mappedBy = "aeronaveActual", fetch = FetchType.LAZY)
    private Set<Pasajero> pasajerosActuales = new LinkedHashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoAeronave estado;

    protected Aeronave() {
        // Required by JPA
    }

    private Aeronave(
            String nombre,
            Integer maxMarcianos,
            NaveNodriza naveOrigen,
            NaveNodriza naveDestino) {
        this.nombre = nombre.trim();
        this.maxMarcianos = maxMarcianos;
        this.naveOrigen = naveOrigen;
        this.naveDestino = naveDestino;
        // Functional evaluation for newAeronave: pasajerosActuales = empty set
        this.pasajerosActuales = new LinkedHashSet<>();
        // DTE: initial state on newAeronave is EnServicio
        this.estado = EstadoAeronave.EN_SERVICIO;
        validarInvariantes();
    }

    /**
     * OO-Method creation event: newAeronave(nombre, maxMarcianos, naveOrigen, naveDestino) with auto-generated OID.
     */
    public static Aeronave newAeronave(
            String nombre,
            Integer maxMarcianos,
            NaveNodriza naveOrigen,
            NaveNodriza naveDestino) {
        if (nombre == null
                || nombre.isBlank()
                || maxMarcianos == null
                || maxMarcianos <= 0
                || naveOrigen == null
                || naveDestino == null) {
            throw new PreconditionViolationException(MSG_PRECONDICION_CREACION);
        }
        return new Aeronave(nombre, maxMarcianos, naveOrigen, naveDestino);
    }

    /**
     * OO-Method shared event: asignarPasajero(pasajero) (shared with Pasajero.subirAeronave).
     */
    public void asignarPasajero(Pasajero pasajero) {
        verificarEstadoEnServicio("asignarPasajero");
        if (pasajero == null
                || pasajero.getAeronaveActual() != null
                || getNumPasajerosActual() >= this.maxMarcianos) {
            throw new PreconditionViolationException(MSG_PRECONDICION_ASIGNAR_PASAJERO);
        }
        pasajero.aplicarEmbarque(this);
        this.pasajerosActuales.add(pasajero);
        validarInvariantes();
        pasajero.validarInvariantes();
    }

    /**
     * OO-Method shared event: bajarPasajero(pasajero) (shared with Pasajero.bajarAeronave).
     */
    public void bajarPasajero(Pasajero pasajero) {
        verificarEstadoEnServicio("bajarPasajero");
        if (pasajero == null || !this.pasajerosActuales.contains(pasajero)) {
            throw new PreconditionViolationException(MSG_PRECONDICION_BAJAR_PASAJERO);
        }
        pasajero.aplicarDesembarque(this);
        this.pasajerosActuales.remove(pasajero);
        validarInvariantes();
        pasajero.validarInvariantes();
    }

    void verificarEstadoEnServicio(String evento) {
        if (this.estado != EstadoAeronave.EN_SERVICIO) {
            throw new InvalidStateTransitionException(
                    "Transición no permitida para Aeronave en estado " + this.estado + " al ejecutar " + evento + ".");
        }
    }

    void registrarPasajeroDesdeEventoCompartido(Pasajero pasajero) {
        this.pasajerosActuales.add(pasajero);
    }

    void retirarPasajeroDesdeEventoCompartido(Pasajero pasajero) {
        this.pasajerosActuales.remove(pasajero);
    }

    /**
     * Validates static and dynamic integrity rules defined in the Object Model.
     */
    public void validarInvariantes() {
        if (this.naveOrigen == null || this.naveDestino == null) {
            throw new IntegrityRuleViolationException(MSG_RUTA_VALIDA);
        }
        if (this.maxMarcianos == null || this.maxMarcianos <= 0 || getNumPasajerosActual() > this.maxMarcianos) {
            throw new IntegrityRuleViolationException(MSG_CAPACIDAD_MAXIMA);
        }
    }

    /**
     * Derived attribute: numPasajerosActual = CANTIDAD(self.pasajerosActuales).
     */
    @Transient
    public int getNumPasajerosActual() {
        return this.pasajerosActuales.size();
    }

    public Long getIdAeronave() {
        return idAeronave;
    }

    public String getNombre() {
        return nombre;
    }

    public Integer getMaxMarcianos() {
        return maxMarcianos;
    }

    public NaveNodriza getNaveOrigen() {
        return naveOrigen;
    }

    public NaveNodriza getNaveDestino() {
        return naveDestino;
    }

    public Set<Pasajero> getPasajerosActuales() {
        return Collections.unmodifiableSet(pasajerosActuales);
    }

    public EstadoAeronave getEstado() {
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
        Aeronave aeronave = (Aeronave) o;
        return idAeronave != null && Objects.equals(idAeronave, aeronave.idAeronave);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
