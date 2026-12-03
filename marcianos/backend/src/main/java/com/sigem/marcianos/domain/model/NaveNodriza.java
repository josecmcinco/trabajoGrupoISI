package com.sigem.marcianos.domain.model;

import com.sigem.marcianos.domain.exception.PreconditionViolationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import org.hibernate.Hibernate;

/**
 * Domain entity representing a NaveNodriza (mothership / floating city).
 * Compiled from OO-Method Object, Dynamic, and Functional Models.
 */
@Entity
@Table(name = "nave_nodriza")
public class NaveNodriza {

    public static final String MSG_PRECONDICION_CREACION =
            "El nombre de la nave nodriza es obligatorio.";
    public static final String MSG_UNICIDAD_ID =
            "Ya existe una nave nodriza con ese identificador.";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nave_nodriza", nullable = false, updatable = false)
    private Long idNaveNodriza;

    @Column(name = "nombre", nullable = false, updatable = false, length = 150)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoNaveNodriza estado;

    protected NaveNodriza() {
        // Required by JPA
    }

    private NaveNodriza(String nombre) {
        this.nombre = nombre.trim();
        // DTE: initial state on newNaveNodriza is Activa
        this.estado = EstadoNaveNodriza.ACTIVA;
    }

    /**
     * OO-Method creation event: newNaveNodriza(nombre) with auto-generated OID.
     */
    public static NaveNodriza newNaveNodriza(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new PreconditionViolationException(MSG_PRECONDICION_CREACION);
        }
        return new NaveNodriza(nombre);
    }

    public Long getIdNaveNodriza() {
        return idNaveNodriza;
    }

    public String getNombre() {
        return nombre;
    }

    public EstadoNaveNodriza getEstado() {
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
        NaveNodriza that = (NaveNodriza) o;
        return idNaveNodriza != null && Objects.equals(idNaveNodriza, that.idNaveNodriza);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
