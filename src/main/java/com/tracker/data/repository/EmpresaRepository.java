package com.tracker.data.repository;

import com.tracker.data.entity.Empresa;
import jakarta.persistence.EntityManager;

import java.util.Optional;

/**
 * Repositorio de empresas en la base de datos.
 */
public interface EmpresaRepository extends Repositorio<Empresa> {

    /**
     * Busca una empresa por su nombre exacto.
     *
     * @param nombre nombre de la empresa.
     * @return un {@link Optional} con la empresa si existe, o vacío en caso contrario.
     */
    Optional<Empresa> buscarPorNombre(String nombre);

    /**
     * Busca una empresa por su identificador dentro de una transacción existente.
     *
     * @param id            identificador de la empresa.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return un {@link Optional} con la empresa si existe, o vacío en caso contrario.
     */
    Optional<Empresa> buscarPorId(Integer id, EntityManager entityManager);

    /**
     * Actualiza los datos de una empresa existente.
     *
     * @param empresa empresa con los datos actualizados y su identificador.
     * @return la empresa actualizada.
     */
    Empresa actualizar(Empresa empresa);
}
