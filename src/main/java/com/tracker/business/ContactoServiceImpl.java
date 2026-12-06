package com.tracker.business;

import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.data.TransaccionManager;
import com.tracker.data.entity.Contacto;
import com.tracker.data.entity.Empresa;
import com.tracker.data.repository.ContactoRepository;
import com.tracker.data.repository.EmpresaRepository;
import com.tracker.exception.NoEncontradoException;
import com.tracker.exception.ValidacionException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Implementación de los servicios de negocio de contactos.
 */
public class ContactoServiceImpl implements ContactoService {

    private final ContactoRepository contactoRepository;
    private final EmpresaRepository empresaRepository;
    private final TransaccionManager transaccionManager;

    /**
     * Crea el servicio con los repositorios y el gestor de transacciones que debe utilizar.
     *
     * @param contactoRepository repositorio de contactos.
     * @param empresaRepository  repositorio de empresas.
     * @param transaccionManager gestor de transacciones.
     */
    public ContactoServiceImpl(ContactoRepository contactoRepository,
                               EmpresaRepository empresaRepository,
                               TransaccionManager transaccionManager) {
        this.contactoRepository = contactoRepository;
        this.empresaRepository = empresaRepository;
        this.transaccionManager = transaccionManager;
        AppContext.getInstance().put(ContextKeys.CONTACTO_SERVICE, this);
    }

    /**
     * Valida la empresa y el nombre, y crea el contacto.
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
    @Override
    public Contacto crear(Integer idEmpresa, String nombre, String email, String telefono,
                          String puesto, LocalDate fechaContacto, String notas) {
        if (idEmpresa == null) {
            throw new ValidacionException("El contacto debe estar asociado a una empresa existente.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre del contacto es obligatorio.");
        }
        return transaccionManager.ejecutarEnTransaccion(entityManager -> {
            Empresa empresa = empresaRepository.buscarPorId(idEmpresa, entityManager)
                    .orElseThrow(() -> new ValidacionException("La empresa del contacto no existe."));
            Contacto nuevo = new Contacto(null, nombre.trim(), email, telefono, empresa,
                    puesto, fechaContacto, notas);
            return contactoRepository.guardar(nuevo, entityManager);
        });
    }

    /**
     * Valida los datos y actualiza un contacto existente.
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
    @Override
    public Contacto actualizar(Integer id, Integer idEmpresa, String nombre, String email, String telefono,
                               String puesto, LocalDate fechaContacto, String notas) {
        if (id == null) {
            throw new ValidacionException("El ID del contacto no puede ser nulo.");
        }
        if (idEmpresa == null) {
            throw new ValidacionException("El contacto debe estar asociado a una empresa existente.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre del contacto es obligatorio.");
        }
        return transaccionManager.ejecutarEnTransaccion(entityManager -> {
            Contacto existente = contactoRepository.buscarPorId(id, entityManager)
                    .orElseThrow(() -> new NoEncontradoException("No se encuentra el contacto con ID: " + id));
            Empresa empresa = empresaRepository.buscarPorId(idEmpresa, entityManager)
                    .orElseThrow(() -> new ValidacionException("La empresa del contacto no existe."));
            existente.setNombre(nombre.trim());
            existente.setEmail(email);
            existente.setTelefono(telefono);
            existente.setEmpresaActual(empresa);
            existente.setPuesto(puesto);
            existente.setFechaContacto(fechaContacto);
            existente.setNotas(notas);
            return contactoRepository.guardar(existente, entityManager);
        });
    }

    /**
     * Devuelve todos los contactos registrados.
     *
     * @return lista de contactos.
     */
    @Override
    public List<Contacto> listarTodos() {
        return contactoRepository.buscarTodos();
    }

    /**
     * Devuelve los contactos de una empresa.
     *
     * @param idEmpresa identificador de la empresa.
     * @return lista de contactos de la empresa.
     */
    @Override
    public List<Contacto> listarPorEmpresa(Integer idEmpresa) {
        if (idEmpresa == null) {
            throw new ValidacionException("El ID de la empresa no puede ser nulo.");
        }
        return contactoRepository.buscarPorEmpresa(idEmpresa);
    }

    /**
     * Busca un contacto por su identificador.
     *
     * @param id identificador del contacto.
     * @return un {@link Optional} con el contacto si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Contacto> buscarPorId(Integer id) {
        if (id == null) {
            throw new ValidacionException("El ID del contacto no puede ser nulo.");
        }
        return contactoRepository.buscarPorId(id);
    }

    /**
     * Comprueba que el contacto existe y lo elimina.
     *
     * @param id identificador del contacto a eliminar.
     */
    @Override
    public void eliminar(Integer id) {
        if (id == null || contactoRepository.buscarPorId(id).isEmpty()) {
            throw new NoEncontradoException("No se encuentra el contacto con ID: " + id);
        }
        contactoRepository.eliminar(id);
    }
}
