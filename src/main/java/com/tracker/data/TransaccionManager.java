package com.tracker.data;

import com.tracker.data.config.HibernateUtil;
import com.tracker.exception.AccesoDatosException;
import com.tracker.exception.TrackerException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Gestor de transacciones JPA.
 * <p>
 * Ejecuta una función dentro de una transacción sobre un {@link EntityManager},
 * confirmando los cambios o revirtiéndolos automáticamente ante cualquier error.
 * </p>
 */
public class TransaccionManager {

    private static final Logger LOGGER = Logger.getLogger(TransaccionManager.class.getName());

    /**
     * Ejecuta una función dentro de una transacción con commit y rollback automático.
     *
     * @param funcion operación a realizar dentro del gestor de entidades en transacción.
     * @param <T>     tipo del valor devuelto.
     * @return el resultado de la función.
     */
    public <T> T ejecutarEnTransaccion(FuncionTransaccion<T> funcion) {
        EntityManager entityManager = HibernateUtil.createEntityManager();
        EntityTransaction transaccion = entityManager.getTransaction();
        try {
            transaccion.begin();
            T resultado = funcion.ejecutar(entityManager);
            transaccion.commit();
            return resultado;
        } catch (RuntimeException e) {
            revertir(transaccion);
            if (e instanceof TrackerException trackerException) {
                throw trackerException;
            }
            throw new AccesoDatosException("Error al ejecutar la transacción", e);
        } finally {
            entityManager.close();
        }
    }

    /**
     * Revierte la transacción si sigue activa y registra un posible fallo al hacerlo.
     *
     * @param transaccion transacción que se quiere revertir.
     */
    private void revertir(EntityTransaction transaccion) {
        if (transaccion != null && transaccion.isActive()) {
            try {
                transaccion.rollback();
                LOGGER.info("Rollback ejecutado correctamente tras un fallo en la transacción.");
            } catch (RuntimeException e) {
                LOGGER.log(Level.SEVERE, "Error al realizar el rollback de la transacción", e);
            }
        }
    }
}
