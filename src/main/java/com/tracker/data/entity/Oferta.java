package com.tracker.data.entity;

import jakarta.persistence.CascadeType;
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
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Oferta de empleo a la que se ha presentado una candidatura.
 */
@Entity
@Table(name = "OFERTA")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Oferta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empresa", nullable = false)
    @ToString.Exclude
    private Empresa empresa;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado;

    @Column(name = "fechaPostulacion", nullable = false)
    private LocalDate fechaPostulacion;

    @Column(length = 500)
    private String enlace;

    @Column(precision = 10, scale = 2)
    private BigDecimal salario;

    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<Entrevista> entrevistas = new ArrayList<>();

    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<Nota> notas = new ArrayList<>();


    /**
     * Crea una oferta con sus datos básicos.
     *
     * @param id               identificador de la oferta.
     * @param empresa          empresa asociada.
     * @param titulo           título de la oferta.
     * @param descripcion      descripción de la oferta.
     * @param estado           estado actual de la candidatura.
     * @param fechaPostulacion fecha de la postulación.
     * @param enlace           enlace a la oferta publicada.
     * @param salario          salario ofrecido.
     */
    public Oferta(Integer id, Empresa empresa, String titulo, String descripcion, Estado estado,
                  LocalDate fechaPostulacion, String enlace, BigDecimal salario) {
        this.id = id;
        this.empresa = empresa;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaPostulacion = fechaPostulacion;
        this.enlace = enlace;
        this.salario = salario;
    }
}
