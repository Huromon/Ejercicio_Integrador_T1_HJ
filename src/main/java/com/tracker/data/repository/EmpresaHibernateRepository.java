package com.tracker.data.repository;

import com.tracker.data.TransaccionManager;
import com.tracker.data.entity.Empresa;
import com.tracker.exception.ValidacionException;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Implementación Hibernate del repositorio de empresas.
 */
public class EmpresaHibernateRepository implements EmpresaRepository {

    private final TransaccionManager transaccionManager;

    /**
     * Crea el repositorio con el gestor de transacciones que debe utilizar.
     *
     * @param transaccionManager gestor de transacciones de la aplicación.
     */
    public EmpresaHibernateRepository(TransaccionManager transaccionManager) {
        this.transaccionManager = transaccionManager;
    }

    /**
     * Almacena una empresa nueva o actualiza una existente.
     *
     * @param empresa empresa a guardar.
     * @return la empresa guardada con su identificador asignado.
     */
    @Override
    public Empresa guardar(Empresa empresa) {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> {
            if (empresa.getId() == null) {
                entityManager.persist(empresa);
                return empresa;
            }
            return entityManager.merge(empresa);
        });
    }

    /**
     * Elimina una empresa por su identificador.
     *
     * @param id identificador de la empresa a eliminar.
     */
    @Override
    public void eliminar(Integer id) {
        transaccionManager.ejecutarEnTransaccion(entityManager -> {
            Empresa empresa = entityManager.find(Empresa.class, id);
            if (empresa != null) {
                entityManager.remove(empresa);
            }
            return null;
        });
    }

    /**
     * Busca una empresa por su identificador.
     *
     * @param id identificador de la empresa.
     * @return un {@link Optional} con la empresa si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Empresa> buscarPorId(Integer id) {
        return transaccionManager.ejecutarEnTransaccion(
                entityManager -> buscarPorId(id, entityManager));
    }

    /**
     * Busca una empresa por su identificador dentro de una transacción existente.
     *
     * @param id            identificador de la empresa.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return un {@link Optional} con la empresa si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Empresa> buscarPorId(Integer id, EntityManager entityManager) {
        return Optional.ofNullable(entityManager.find(Empresa.class, id));
    }

    /**
     * Devuelve todas las empresas registradas.
     *
     * @return lista de empresas ordenadas por identificador.
     */
    @Override
    public List<Empresa> buscarTodos() {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> entityManager.createQuery(
                        "select e from Empresa e order by e.id", Empresa.class)
                .getResultList());
    }

    /**
     * Busca una empresa por su nombre exacto.
     *
     * @param nombre nombre de la empresa.
     * @return un {@link Optional} con la empresa si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Empresa> buscarPorNombre(String nombre) {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> entityManager.createQuery(
                        "select e from Empresa e where e.nombre = :nombre", Empresa.class)
                .setParameter("nombre", nombre)
                .getResultStream()
                .findFirst());
    }

    /**
     * Modifica todos los datos de una empresa existente.
     *
     * @param empresa empresa con los datos actualizados y su identificador.
     * @return la empresa actualizada.
     */
    @Override
    public Empresa actualizar(Empresa empresa) {
        if (empresa.getId() == null) {
            throw new ValidacionException("No se puede actualizar una empresa sin ID.");
        }
        return transaccionManager.ejecutarEnTransaccion(entityManager -> entityManager.merge(empresa));
    }
}
