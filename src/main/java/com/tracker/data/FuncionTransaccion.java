package com.tracker.data;

import jakarta.persistence.EntityManager;

/**
 * Interfaz funcional para operaciones ejecutadas dentro de una transacción JPA.
 *
 * @param <T> tipo de resultado devuelto por la operación.
 */
@FunctionalInterface
public interface FuncionTransaccion<T> {

    /**
     * Ejecuta la operación dentro del gestor de entidades transaccional.
     *
     * @param entityManager gestor de entidades con la transacción abierta.
     * @return el resultado de la operación.
     */
    T ejecutar(EntityManager entityManager);
}
