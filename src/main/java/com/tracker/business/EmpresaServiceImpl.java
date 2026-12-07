package com.tracker.business;

import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.data.entity.Empresa;
import com.tracker.data.repository.EmpresaRepository;
import com.tracker.exception.NoEncontradoException;
import com.tracker.exception.ValidacionException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Implementación de los servicios de negocio de empresas.
 */
public class EmpresaServiceImpl implements EmpresaService {

    private final EmpresaRepository empresaRepository;

    /**
     * Crea el servicio con el repositorio de empresas que debe utilizar.
     *
     * @param empresaRepository repositorio de empresas.
     */

    public EmpresaServiceImpl(EmpresaRepository empresaRepository) {

        this.empresaRepository = empresaRepository;
        AppContext.getInstance().put(ContextKeys.EMPRESA_SERVICE, this);
    }

    @Override
    public Optional<Empresa> buscarPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre de la empresa no puede ser nulo o vacío.");
        }
        return empresaRepository.buscarPorNombre(nombre.trim());
    }
    /**
     * Valida los datos y crea una nueva empresa con la fecha de registro actual.
     *
     * @param nombre nombre de la empresa, obligatorio y único.
     * @param sector sector al que pertenece la empresa.
     * @param web    sitio web de la empresa.
     * @return la empresa creada con su identificador asignado.
     */
    @Override
    public Empresa crear(String nombre, String sector, String web, LocalDate registro) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre de la empresa es obligatorio.");
        }
        if (empresaRepository.buscarPorNombre(nombre.trim()).isPresent()) {
            throw new ValidacionException("Ya existe una empresa con ese nombre.");
        }
        validarWeb(web);
        if (registro == null) {
            registro = LocalDate.now();
        }
        String webNormalizada = web == null || web.isBlank() ? null : web.trim();
        Empresa nueva = new Empresa(null, nombre.trim(), sector, webNormalizada, registro);
        return empresaRepository.guardar(nueva);
    }

    /**
     * Valida los datos y actualiza una empresa existente, conservando su fecha de registro.
     *
     * @param id     identificador de la empresa a modificar.
     * @param nombre nuevo nombre de la empresa, obligatorio y único.
     * @param sector nuevo sector de la empresa.
     * @param web    nuevo sitio web de la empresa.
     * @return la empresa con los datos actualizados.
     */
    @Override
    public Empresa actualizar(Integer id, String nombre, String sector, String web) {
        Empresa existente = buscarPorId(id).orElseThrow(() ->
                new NoEncontradoException("No se encuentra la empresa con ID: " + id));
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre de la empresa es obligatorio.");
        }
        Empresa duplicada = empresaRepository.buscarPorNombre(nombre.trim()).orElse(null);
        if (duplicada != null && !duplicada.getId().equals(id)) {
            throw new ValidacionException("Ya existe una empresa con ese nombre.");
        }
        validarWeb(web);
        String webNormalizada = web == null || web.isBlank() ? null : web.trim();
        return empresaRepository.actualizar(new Empresa(
                existente.getId(), nombre.trim(), sector, webNormalizada, existente.getFechaRegistro()));
    }

    /**
     * Valida que la web tenga un formato correcto cuando se informa.
     *
     * @param web web a validar.
     */
    private void validarWeb(String web) {
        if (web == null || web.isBlank()) {
            return;
        }
        String webNormalizada = web.trim().toLowerCase();
        boolean tieneProtocolo = webNormalizada.startsWith("http://") || webNormalizada.startsWith("https://");
        String dominio = tieneProtocolo ? webNormalizada.substring(webNormalizada.indexOf("://") + 3) : webNormalizada;
        if (dominio.isBlank() || dominio.contains(" ") || !dominio.contains(".")) {
            throw new ValidacionException("La web de la empresa no es válida.");
        }
        String[] partes = dominio.split("\\.");
        String tld = partes[partes.length - 1];
        if (tld.length() < 2) {
            throw new ValidacionException("La web de la empresa no es válida.");
        }
    }

    /**
     * Devuelve todas las empresas registradas.
     *
     * @return lista de empresas.
     */
    @Override
    public List<Empresa> listarTodas() {
        return empresaRepository.buscarTodos();
    }

    /**
     * Busca una empresa por su identificador.
     *
     * @param id identificador de la empresa.
     * @return un {@link Optional} con la empresa si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Empresa> buscarPorId(Integer id) {
        if (id == null) {
            throw new ValidacionException("El ID de la empresa no puede ser nulo.");
        }
        return empresaRepository.buscarPorId(id);
    }

    /**
     * Comprueba que la empresa existe y la elimina.
     *
     * @param id identificador de la empresa a eliminar.
     */
    @Override
    public void eliminar(Integer id) {
        if (id == null || empresaRepository.buscarPorId(id).isEmpty()) {
            throw new NoEncontradoException("No se encuentra la empresa con ID: " + id);
        }
        empresaRepository.eliminar(id);
    }
}
