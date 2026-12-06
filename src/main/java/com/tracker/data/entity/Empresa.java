package com.tracker.data.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Empresa a la que pertenece una candidatura.
 */
@Entity
@Table(name = "EMPRESA")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 80)
    private String sector;

    @Column(length = 255)
    private String web;

    @Column(name = "fechaRegistro", nullable = false)
    private LocalDate fechaRegistro;

    @OneToMany(mappedBy = "empresa", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<Oferta> ofertas = new ArrayList<>();

    @OneToMany(mappedBy = "empresaActual", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<Contacto> contactos = new ArrayList<>();

    /**
     * Crea una empresa con sus datos básicos.
     *
     * @param id            identificador de la empresa.
     * @param nombre        nombre de la empresa.
     * @param sector        sector al que pertenece.
     * @param web           sitio web de la empresa.
     * @param fechaRegistro fecha de alta de la empresa.
     */
    public Empresa(Integer id, String nombre, String sector, String web, LocalDate fechaRegistro) {
        this.id = id;
        this.nombre = nombre;
        this.sector = sector;
        this.web = web;
        this.fechaRegistro = fechaRegistro;
    }
}
