package com.tracker.data.repository;

import com.tracker.data.entity.Estado;
import com.tracker.data.entity.FiltroOferta;
import com.tracker.data.entity.Oferta;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de ofertas en la base de datos.
 */
public interface OfertaRepository extends Repositorio<Oferta> {

    /**
     * Busca ofertas que cumplen una combinación de criterios, con datos de su empresa.
     *
     * @param filtro criterios de filtrado.
     * @return lista de ofertas que cumplen los criterios.
     */
    List<Oferta> filtrar(FiltroOferta filtro);

    /**
     * Elimina una oferta y las entrevistas y notas asociadas.
     *
     * @param id identificador de la oferta a eliminar.
     */
    void eliminarConDependencias(Integer id);

    /**
     * Cambia el estado de una candidatura.
     *
     * @param id     identificador de la oferta.
     * @param estado nuevo estado de la candidatura.
     */
    void cambiarEstado(Integer id, Estado estado);

    /**
     * Almacena una oferta usando una transacción existente.
     *
     * @param oferta        oferta a guardar.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return la oferta guardada con su identificador asignado.
     */
    Oferta guardar(Oferta oferta, EntityManager entityManager);

    /**
     * Busca una oferta por su identificador dentro de una transacción existente.
     *
     * @param id            identificador de la oferta.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return un {@link Optional} con la oferta si existe, o vacío en caso contrario.
     */
    Optional<Oferta> buscarPorId(Integer id, EntityManager entityManager);

    /**
     * Cambia el estado de una candidatura usando una transacción existente.
     *
     * @param id            identificador de la oferta.
     * @param estado        nuevo estado de la candidatura.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     */
    void cambiarEstado(Integer id, Estado estado, EntityManager entityManager);
}
