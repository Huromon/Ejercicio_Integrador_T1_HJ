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
 * Nota asociada a una oferta.
 */
@Entity
@Table(name = "NOTA")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_oferta", nullable = false)
    @ToString.Exclude
    private Oferta oferta;

    @Column(columnDefinition = "TEXT")
    private String contenido;

    @Column(nullable = false)
    private LocalDate fecha;

    /**
     * Crea una nota con sus datos básicos.
     *
     * @param id        identificador de la nota.
     * @param oferta    oferta asociada.
     * @param contenido texto de la nota.
     * @param fecha     fecha de la nota.
     */
    public Nota(Integer id, Oferta oferta, String contenido, LocalDate fecha) {
        this.id = id;
        this.oferta = oferta;
        this.contenido = contenido;
        this.fecha = fecha;
    }
}
