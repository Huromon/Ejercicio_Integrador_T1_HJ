package com.tracker.data.repository;

import com.tracker.data.TransaccionManager;
import com.tracker.data.entity.Entrevista;
import com.tracker.data.entity.EntrevistaDetalle;
import com.tracker.exception.ValidacionException;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Implementación Hibernate del repositorio de entrevistas.
 */
public class EntrevistaHibernateRepository implements EntrevistaRepository {

    private final TransaccionManager transaccionManager;

    /**
     * Crea el repositorio con el gestor de transacciones que debe utilizar.
     *
     * @param transaccionManager gestor de transacciones de la aplicación.
     */
    public EntrevistaHibernateRepository(TransaccionManager transaccionManager) {
        this.transaccionManager = transaccionManager;
    }

    /**
     * Almacena una entrevista nueva o actualiza una existente.
     *
     * @param entrevista entrevista a guardar.
     * @return la entrevista guardada con su identificador asignado.
     */
    @Override
    public Entrevista guardar(Entrevista entrevista) {
        return transaccionManager.ejecutarEnTransaccion(
                entityManager -> guardar(entrevista, entityManager));
    }

    /**
     * Almacena una entrevista nueva o actualiza una existente dentro de una transacción existente.
     *
     * @param entrevista    entrevista a guardar.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return la entrevista guardada con su identificador asignado.
     */
    @Override
    public Entrevista guardar(Entrevista entrevista, EntityManager entityManager) {
        if (entrevista.getId() == null) {
            entityManager.persist(entrevista);
            return entrevista;
        }
        return entityManager.merge(entrevista);
    }

    /**
     * Elimina una entrevista por su identificador.
     *
     * @param id identificador de la entrevista a eliminar.
     */
    @Override
    public void eliminar(Integer id) {
        transaccionManager.ejecutarEnTransaccion(entityManager -> {
            Entrevista entrevista = entityManager.find(Entrevista.class, id);
            if (entrevista != null) {
                entityManager.remove(entrevista);
            }
            return null;
        });
    }

    /**
     * Busca una entrevista por su identificador e inicializa su oferta.
     *
     * @param id identificador de la entrevista.
     * @return un {@link Optional} con la entrevista si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Entrevista> buscarPorId(Integer id) {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> entityManager.createQuery(
                        "select en from Entrevista en join fetch en.oferta where en.id = :id", Entrevista.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst());
    }

    /**
     * Devuelve todas las entrevistas con su oferta inicializada.
     *
     * @return lista de entrevistas ordenadas por identificador.
     */
    @Override
    public List<Entrevista> buscarTodos() {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> entityManager.createQuery(
                        "select en from Entrevista en join fetch en.oferta order by en.id", Entrevista.class)
                .getResultList());
    }

    /**
     * Busca las entrevistas de una oferta con los datos de la oferta y la empresa.
     *
     * @param idOferta identificador de la oferta.
     * @return lista de detalles de entrevistas.
     */
    @Override
    public List<EntrevistaDetalle> buscarPorOferta(Integer idOferta) {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> entityManager.createQuery(
                        "select new com.tracker.data.entity.EntrevistaDetalle(" +
                                "en.id, o.id, o.titulo, e.nombre, en.fecha, en.tipo, en.notas, en.resultado) " +
                                "from Entrevista en join en.oferta o join o.empresa e " +
                                "where o.id = :idOferta order by en.fecha", EntrevistaDetalle.class)
                .setParameter("idOferta", idOferta)
                .getResultList());
    }

    /**
     * Actualiza los datos de una entrevista existente.
     *
     * @param entrevista entrevista con los datos actualizados y su identificador.
     * @return la entrevista actualizada.
     */
    @Override
    public Entrevista actualizar(Entrevista entrevista) {
        if (entrevista.getId() == null) {
            throw new ValidacionException("No se puede actualizar una entrevista sin ID.");
        }
        return transaccionManager.ejecutarEnTransaccion(
                entityManager -> entityManager.merge(entrevista));
    }

    /**
     * Borra todas las entrevistas asociadas a una oferta.
     *
     * @param idOferta identificador de la oferta.
     */
    @Override
    public void eliminarPorOferta(Integer idOferta) {
        transaccionManager.ejecutarEnTransaccion(entityManager -> {
            entityManager.createQuery("delete from Entrevista en where en.oferta.id = :idOferta")
                    .setParameter("idOferta", idOferta)
                    .executeUpdate();
            return null;
        });
    }
}
