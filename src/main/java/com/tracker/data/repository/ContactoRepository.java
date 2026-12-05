package com.tracker.data.repository;

import com.tracker.data.entity.Contacto;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de contactos en la base de datos.
 */
public interface ContactoRepository extends Repositorio<Contacto> {

    /**
     * Devuelve los contactos de una empresa con los datos de la empresa inicializados.
     *
     * @param idEmpresa identificador de la empresa.
     * @return lista de contactos ordenados por nombre.
     */
    List<Contacto> buscarPorEmpresa(Integer idEmpresa);

    /**
     * Busca un contacto por su identificador dentro de una transacción existente.
     *
     * @param id            identificador del contacto.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return un {@link Optional} con el contacto si existe, o vacío en caso contrario.
     */
    Optional<Contacto> buscarPorId(Integer id, EntityManager entityManager);

    /**
     * Almacena un contacto usando una transacción existente.
     *
     * @param contacto      contacto a guardar.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return el contacto guardado con su identificador asignado.
     */
    Contacto guardar(Contacto contacto, EntityManager entityManager);
}
