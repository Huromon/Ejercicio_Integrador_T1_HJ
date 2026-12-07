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
 * Entrevista asociada a una oferta.
 */
@Entity
@Table(name = "ENTREVISTA")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Entrevista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_oferta", nullable = false)
    @ToString.Exclude
    private Oferta oferta;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(length = 50)
    private String tipo;

    @Column(columnDefinition = "TEXT")
    private String notas;

    @Column(length = 50)
    private String resultado;

    /**
     * Crea una entrevista con sus datos básicos.
     *
     * @param id        identificador de la entrevista.
     * @param oferta    oferta asociada.
     * @param fecha     fecha en que se celebra la entrevista.
     * @param tipo      tipo de entrevista.
     * @param notas     notas sobre la entrevista.
     * @param resultado resultado de la entrevista.
     */
    public Entrevista(Integer id, Oferta oferta, LocalDate fecha, String tipo, String notas, String resultado) {
        this.id = id;
        this.oferta = oferta;
        this.fecha = fecha;
        this.tipo = tipo;
        this.notas = notas;
        this.resultado = resultado;
    }
}
