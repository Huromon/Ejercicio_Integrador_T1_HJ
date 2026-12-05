package com.tracker.data.repository;

import com.tracker.data.TransaccionManager;
import com.tracker.data.entity.Nota;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Implementación Hibernate del repositorio de notas.
 */
public class NotaHibernateRepository implements NotaRepository {

    private final TransaccionManager transaccionManager;

    /**
     * Crea el repositorio con el gestor de transacciones que debe utilizar.
     *
     * @param transaccionManager gestor de transacciones de la aplicación.
     */
    public NotaHibernateRepository(TransaccionManager transaccionManager) {
        this.transaccionManager = transaccionManager;
    }

    /**
     * Almacena una nota nueva o actualiza una existente.
     *
     * @param nota nota a guardar.
     * @return la nota guardada con su identificador asignado.
     */
    @Override
    public Nota guardar(Nota nota) {
        return transaccionManager.ejecutarEnTransaccion(
                entityManager -> guardar(nota, entityManager));
    }

    /**
     * Almacena una nota nueva o actualiza una existente dentro de una transacción existente.
     *
     * @param nota          nota a guardar.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return la nota guardada con su identificador asignado.
     */
    @Override
    public Nota guardar(Nota nota, EntityManager entityManager) {
        if (nota.getId() == null) {
            entityManager.persist(nota);
            return nota;
        }
        return entityManager.merge(nota);
    }

    /**
     * Elimina una nota por su identificador.
     *
     * @param id identificador de la nota a eliminar.
     */
    @Override
    public void eliminar(Integer id) {
        transaccionManager.ejecutarEnTransaccion(entityManager -> {
            Nota nota = entityManager.find(Nota.class, id);
            if (nota != null) {
                entityManager.remove(nota);
            }
            return null;
        });
    }

    /**
     * Busca una nota por su identificador e inicializa su oferta.
     *
     * @param id identificador de la nota.
     * @return un {@link Optional} con la nota si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Nota> buscarPorId(Integer id) {
        return transaccionManager.ejecutarEnTransaccion(
                entityManager -> buscarPorId(id, entityManager));
    }

    /**
     * Busca una nota por su identificador e inicializa su oferta dentro de una transacción existente.
     *
     * @param id            identificador de la nota.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return un {@link Optional} con la nota si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Nota> buscarPorId(Integer id, EntityManager entityManager) {
        return entityManager.createQuery(
                        "select n from Nota n join fetch n.oferta where n.id = :id", Nota.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    /**
     * Devuelve todas las notas con los datos de su oferta inicializados.
     *
     * @return lista de notas ordenadas de la más reciente a la más antigua.
     */
    @Override
    public List<Nota> buscarTodos() {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> entityManager.createQuery(
                        "select n from Nota n join fetch n.oferta order by n.fecha desc, n.id desc", Nota.class)
                .getResultList());
    }

    /**
     * Busca las notas de una oferta con los datos de la oferta inicializados.
     *
     * @param idOferta identificador de la oferta.
     * @return lista de notas ordenadas de la más reciente a la más antigua.
     */
    @Override
    public List<Nota> buscarPorOferta(Integer idOferta) {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> entityManager.createQuery(
                        "select n from Nota n join fetch n.oferta where n.oferta.id = :idOferta " +
                                "order by n.fecha desc, n.id desc", Nota.class)
                .setParameter("idOferta", idOferta)
                .getResultList());
    }
}
