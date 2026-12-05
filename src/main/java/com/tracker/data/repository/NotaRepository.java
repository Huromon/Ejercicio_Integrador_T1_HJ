package com.tracker.data.repository;

import com.tracker.data.entity.Nota;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de notas en la base de datos.
 */
public interface NotaRepository extends Repositorio<Nota> {

    /**
     * Devuelve las notas de una oferta con los datos de la oferta inicializados.
     *
     * @param idOferta identificador de la oferta.
     * @return lista de notas ordenadas de la más reciente a la más antigua.
     */
    List<Nota> buscarPorOferta(Integer idOferta);

    /**
     * Busca una nota por su identificador dentro de una transacción existente.
     *
     * @param id            identificador de la nota.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return un {@link Optional} con la nota si existe, o vacío en caso contrario.
     */
    Optional<Nota> buscarPorId(Integer id, EntityManager entityManager);

    /**
     * Almacena una nota usando una transacción existente.
     *
     * @param nota          nota a guardar.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return la nota guardada con su identificador asignado.
     */
    Nota guardar(Nota nota, EntityManager entityManager);
}
