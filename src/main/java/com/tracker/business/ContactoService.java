package com.tracker.business;

import com.tracker.data.entity.Contacto;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servicios de negocio para la gestión de contactos.
 */
public interface ContactoService {

    /**
     * Crea un contacto asociado a una empresa existente.
     *
     * @param idEmpresa     identificador de la empresa del contacto.
     * @param nombre        nombre completo del contacto, obligatorio.
     * @param email         correo electrónico del contacto.
     * @param telefono      teléfono del contacto.
     * @param puesto        puesto que ocupa en la empresa.
     * @param fechaContacto fecha del último contacto.
     * @param notas         notas personales sobre el contacto.
     * @return el contacto creado con su identificador asignado.
     */
    Contacto crear(Integer idEmpresa, String nombre, String email, String telefono,
                   String puesto, LocalDate fechaContacto, String notas);

    /**
     * Modifica los datos de un contacto existente.
     *
     * @param id            identificador del contacto a modificar.
     * @param idEmpresa     identificador de la empresa del contacto.
     * @param nombre        nuevo nombre completo del contacto, obligatorio.
     * @param email         nuevo correo electrónico del contacto.
     * @param telefono      nuevo teléfono del contacto.
     * @param puesto        nuevo puesto que ocupa en la empresa.
     * @param fechaContacto nueva fecha del último contacto.
     * @param notas         nuevas notas personales sobre el contacto.
     * @return el contacto con los datos actualizados.
     */
    Contacto actualizar(Integer id, Integer idEmpresa, String nombre, String email, String telefono,
                        String puesto, LocalDate fechaContacto, String notas);

    /**
     * Devuelve todos los contactos registrados.
     *
     * @return lista de contactos.
     */
    List<Contacto> listarTodos();

    /**
     * Devuelve los contactos de una empresa.
     *
     * @param idEmpresa identificador de la empresa.
     * @return lista de contactos de la empresa.
     */
    List<Contacto> listarPorEmpresa(Integer idEmpresa);

    /**
     * Busca un contacto por su identificador.
     *
     * @param id identificador del contacto.
     * @return un {@link Optional} con el contacto si existe, o vacío en caso contrario.
     */
    Optional<Contacto> buscarPorId(Integer id);

    /**
     * Elimina un contacto por su identificador.
     *
     * @param id identificador del contacto a eliminar.
     */
    void eliminar(Integer id);
}
