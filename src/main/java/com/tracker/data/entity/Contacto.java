package com.tracker.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

/**
 * Persona de contacto de una empresa.
 */
@Entity
@Table(name = "CONTACTO")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 120)
    private String email;

    @Column(length = 30)
    private String telefono;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresaActual;

    @Column(length = 80)
    private String puesto;

    @Column(name = "fechaContacto")
    private LocalDate fechaContacto;

    @Column(columnDefinition = "TEXT")
    private String notas;

    /**
     * Crea un contacto con sus datos básicos.
     *
     * @param id            identificador del contacto.
     * @param nombre        nombre del contacto.
     * @param email         correo electrónico del contacto.
     * @param telefono      teléfono del contacto.
     * @param empresaActual empresa a la que pertenece el contacto.
     * @param puesto        puesto que ocupa en la empresa.
     * @param fechaContacto fecha del último contacto.
     * @param notas         notas sobre el contacto.
     */
    public Contacto(Integer id, String nombre, String email, String telefono, Empresa empresaActual,
                    String puesto, LocalDate fechaContacto, String notas) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.empresaActual = empresaActual;
        this.puesto = puesto;
        this.fechaContacto = fechaContacto;
        this.notas = notas;
    }
}
