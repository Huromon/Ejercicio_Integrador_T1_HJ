package com.tracker.business;

import com.tracker.data.entity.Nota;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servicios de negocio para la gestión de notas.
 */
public interface NotaService {

    /**
     * Crea una nota asociada a una oferta existente.
     *
     * @param idOferta  identificador de la oferta de la nota.
     * @param contenido texto de la nota, obligatorio.
     * @param fecha     fecha de la nota; si es nula se usa la fecha actual.
     * @return la nota creada con su identificador asignado.
     */
    Nota crear(Integer idOferta, String contenido, LocalDate fecha);

    /**
     * Modifica el contenido y la fecha de una nota existente.
     *
     * @param id        identificador de la nota a modificar.
     * @param contenido nuevo texto de la nota, obligatorio.
     * @param fecha     nueva fecha de la nota; si es nula se conserva la actual.
     * @return la nota con los datos actualizados.
     */
    Nota actualizar(Integer id, String contenido, LocalDate fecha);

    /**
     * Devuelve todas las notas registradas.
     *
     * @return lista de notas.
     */
    List<Nota> listarTodas();

    /**
     * Devuelve las notas de una oferta.
     *
     * @param idOferta identificador de la oferta.
     * @return lista de notas de la oferta.
     */
    List<Nota> listarPorOferta(Integer idOferta);

    /**
     * Busca una nota por su identificador.
     *
     * @param id identificador de la nota.
     * @return un {@link Optional} con la nota si existe, o vacío en caso contrario.
     */
    Optional<Nota> buscarPorId(Integer id);

    /**
     * Elimina una nota por su identificador.
     *
     * @param id identificador de la nota a eliminar.
     */
    void eliminar(Integer id);
}
