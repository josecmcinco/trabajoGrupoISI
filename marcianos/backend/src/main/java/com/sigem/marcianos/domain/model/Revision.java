package com.sigem.marcianos.domain.model;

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
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import org.hibernate.Hibernate;

/**
 * Domain entity representing a Revision (daily DGTE inspection of an Aeronave).
 * Captures an immutable historical snapshot of passengers on board at creation time.
 */
@Entity
@Table(
        name = "revision",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_revision_aeronave_fecha",
                    columnNames = {"id_aeronave_revisada", "fecha"})
        })
public class Revision {

    public static final String MSG_PRECONDICION_CREACION =
            "No se puede registrar la revisión: faltan datos obligatorios, la aeronave no existe o ya ha sido revisada en esa fecha.";
    public static final String MSG_UNICIDAD_ID =
            "Ya existe una revisión con ese identificador.";
    public static final String MSG_UNICA_REVISION_DIA =
            "Solo se permite una única revisión por día para cada aeronave.";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_revision", nullable = false, updatable = false)
    private Long idRevision;

    @Column(name = "nombre_revisor", nullable = false, updatable = false, length = 150)
    private String nombreRevisor;

    @Column(name = "fecha", nullable = false, updatable = false)
    private LocalDate fecha;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_aeronave_revisada", nullable = false, updatable = false)
    private Aeronave aeronaveRevisada;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "revision_pasajeros_registrados",
            joinColumns = @JoinColumn(name = "id_revision"),
            inverseJoinColumns = @JoinColumn(name = "id_pasajero"))
    private Set<Pasajero> pasajerosRegistrados = new LinkedHashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoRevision estado;

    protected Revision() {
        // Required by JPA
    }

    private Revision(
            String nombreRevisor,
            Aeronave aeronaveRevisada,
            LocalDate fecha) {
        this.nombreRevisor = nombreRevisor.trim();
        this.aeronaveRevisada = aeronaveRevisada;
        this.fecha = fecha;
        // Functional evaluation: immutable snapshot of aeronaveRevisada.pasajerosActuales at creation
        this.pasajerosRegistrados = new LinkedHashSet<>(aeronaveRevisada.getPasajerosActuales());
        // DTE: initial state on newRevision is Registrada
        this.estado = EstadoRevision.REGISTRADA;
    }

    /**
     * OO-Method creation event: newRevision(nombreRevisor, aeronaveRevisada, fecha) with auto-generated OID.
     */
    public static Revision newRevision(
            String nombreRevisor,
            Aeronave aeronaveRevisada,
            LocalDate fecha,
            boolean existeRevisionEnFecha) {
        if (nombreRevisor == null
                || nombreRevisor.isBlank()
                || aeronaveRevisada == null
                || fecha == null
                || existeRevisionEnFecha) {
            throw new PreconditionViolationException(MSG_PRECONDICION_CREACION);
        }
        return new Revision(nombreRevisor, aeronaveRevisada, fecha);
    }

    public Long getIdRevision() {
        return idRevision;
    }

    public String getNombreRevisor() {
        return nombreRevisor;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Aeronave getAeronaveRevisada() {
        return aeronaveRevisada;
    }

    public Set<Pasajero> getPasajerosRegistrados() {
        return Collections.unmodifiableSet(pasajerosRegistrados);
    }

    public EstadoRevision getEstado() {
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
        Revision revision = (Revision) o;
        return idRevision != null && Objects.equals(idRevision, revision.idRevision);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
