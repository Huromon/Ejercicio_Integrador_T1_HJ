package com.tracker.data.repository;

import com.tracker.data.TransaccionManager;
import com.tracker.data.entity.Contacto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

/**
 * Implementación Hibernate del repositorio de contactos.
 */
public class ContactoHibernateRepository implements ContactoRepository {

    private final TransaccionManager transaccionManager;

    /**
     * Crea el repositorio con el gestor de transacciones que debe utilizar.
     *
     * @param transaccionManager gestor de transacciones de la aplicación.
     */
    public ContactoHibernateRepository(TransaccionManager transaccionManager) {
        this.transaccionManager = transaccionManager;
    }

    /**
     * Almacena un contacto nuevo o actualiza uno existente.
     *
     * @param contacto contacto a guardar.
     * @return el contacto guardado con su identificador asignado.
     */
    @Override
    public Contacto guardar(Contacto contacto) {
        return transaccionManager.ejecutarEnTransaccion(
                entityManager -> guardar(contacto, entityManager));
    }

    /**
     * Almacena un contacto nuevo o actualiza uno existente dentro de una transacción existente.
     *
     * @param contacto      contacto a guardar.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return el contacto guardado con su identificador asignado.
     */
    @Override
    public Contacto guardar(Contacto contacto, EntityManager entityManager) {
        if (contacto.getId() == null) {
            entityManager.persist(contacto);
            return contacto;
        }
        return entityManager.merge(contacto);
    }

    /**
     * Elimina un contacto por su identificador.
     *
     * @param id identificador del contacto a eliminar.
     */
    @Override
    public void eliminar(Integer id) {
        transaccionManager.ejecutarEnTransaccion(entityManager -> {
            Contacto contacto = entityManager.find(Contacto.class, id);
            if (contacto != null) {
                entityManager.remove(contacto);
            }
            return null;
        });
    }

    /**
     * Busca un contacto por su identificador e inicializa su empresa.
     *
     * @param id identificador del contacto.
     * @return un {@link Optional} con el contacto si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Contacto> buscarPorId(Integer id) {
        return transaccionManager.ejecutarEnTransaccion(
                entityManager -> buscarPorId(id, entityManager));
    }

    /**
     * Busca un contacto por su identificador e inicializa su empresa dentro de una transacción existente.
     *
     * @param id            identificador del contacto.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return un {@link Optional} con el contacto si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Contacto> buscarPorId(Integer id, EntityManager entityManager) {
        return entityManager.createQuery(
                        "select c from Contacto c join fetch c.empresaActual where c.id = :id", Contacto.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    /**
     * Devuelve todos los contactos con los datos de su empresa inicializados.
     *
     * @return lista de contactos ordenados por nombre.
     */
    @Override
    public List<Contacto> buscarTodos() {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> entityManager.createQuery(
                        "select c from Contacto c join fetch c.empresaActual order by c.nombre", Contacto.class)
                .getResultList());
    }

    /**
     * Busca los contactos de una empresa con los datos de la empresa inicializados.
     *
     * @param idEmpresa identificador de la empresa.
     * @return lista de contactos ordenados por nombre.
     */
    @Override
    public List<Contacto> buscarPorEmpresa(Integer idEmpresa) {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> {
            TypedQuery<Contacto> query = entityManager.createQuery(
                    "select c from Contacto c join fetch c.empresaActual " +
                            "where c.empresaActual.id = :idEmpresa order by c.nombre", Contacto.class);
            query.setParameter("idEmpresa", idEmpresa);
            return query.getResultList();
        });
    }
}
