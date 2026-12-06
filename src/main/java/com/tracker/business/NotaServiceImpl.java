package com.tracker.business;

import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.data.TransaccionManager;
import com.tracker.data.entity.Nota;
import com.tracker.data.entity.Oferta;
import com.tracker.data.repository.NotaRepository;
import com.tracker.data.repository.OfertaRepository;
import com.tracker.exception.NoEncontradoException;
import com.tracker.exception.ValidacionException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Implementación de los servicios de negocio de notas.
 */
public class NotaServiceImpl implements NotaService {

    private final NotaRepository notaRepository;
    private final OfertaRepository ofertaRepository;
    private final TransaccionManager transaccionManager;

    /**
     * Crea el servicio con los repositorios y el gestor de transacciones que debe utilizar.
     *
     * @param notaRepository     repositorio de notas.
     * @param ofertaRepository   repositorio de ofertas.
     * @param transaccionManager gestor de transacciones.
     */
    public NotaServiceImpl(NotaRepository notaRepository,
                           OfertaRepository ofertaRepository,
                           TransaccionManager transaccionManager) {
        this.notaRepository = notaRepository;
        this.ofertaRepository = ofertaRepository;
        this.transaccionManager = transaccionManager;
        AppContext.getInstance().put(ContextKeys.NOTA_SERVICE, this);
    }

    /**
     * Valida la oferta y el contenido, y crea la nota.
     *
     * @param idOferta  identificador de la oferta de la nota.
     * @param contenido texto de la nota, obligatorio.
     * @param fecha     fecha de la nota; si es nula se usa la fecha actual.
     * @return la nota creada con su identificador asignado.
     */
    @Override
    public Nota crear(Integer idOferta, String contenido, LocalDate fecha) {
        if (idOferta == null) {
            throw new ValidacionException("La nota debe estar asociada a una oferta existente.");
        }
        if (contenido == null || contenido.isBlank()) {
            throw new ValidacionException("El contenido de la nota es obligatorio.");
        }
        return transaccionManager.ejecutarEnTransaccion(entityManager -> {
            Oferta oferta = ofertaRepository.buscarPorId(idOferta, entityManager)
                    .orElseThrow(() -> new ValidacionException("La oferta de la nota no existe."));
            LocalDate fechaFinal = fecha != null ? fecha : LocalDate.now();
            Nota nueva = new Nota(null, oferta, contenido.trim(), fechaFinal);
            return notaRepository.guardar(nueva, entityManager);
        });
    }

    /**
     * Valida los datos y actualiza una nota existente, conservando su oferta.
     *
     * @param id        identificador de la nota a modificar.
     * @param contenido nuevo texto de la nota, obligatorio.
     * @param fecha     nueva fecha de la nota; si es nula se conserva la actual.
     * @return la nota con los datos actualizados.
     */
    @Override
    public Nota actualizar(Integer id, String contenido, LocalDate fecha) {
        if (id == null) {
            throw new ValidacionException("El ID de la nota no puede ser nulo.");
        }
        if (contenido == null || contenido.isBlank()) {
            throw new ValidacionException("El contenido de la nota es obligatorio.");
        }
        return transaccionManager.ejecutarEnTransaccion(entityManager -> {
            Nota existente = notaRepository.buscarPorId(id, entityManager)
                    .orElseThrow(() -> new NoEncontradoException("No se encuentra la nota con ID: " + id));
            existente.setContenido(contenido.trim());
            if (fecha != null) {
                existente.setFecha(fecha);
            }
            return notaRepository.guardar(existente, entityManager);
        });
    }

    /**
     * Devuelve todas las notas registradas.
     *
     * @return lista de notas.
     */
    @Override
    public List<Nota> listarTodas() {
        return notaRepository.buscarTodos();
    }

    /**
     * Devuelve las notas de una oferta.
     *
     * @param idOferta identificador de la oferta.
     * @return lista de notas de la oferta.
     */
    @Override
    public List<Nota> listarPorOferta(Integer idOferta) {
        if (idOferta == null) {
            throw new ValidacionException("El ID de la oferta no puede ser nulo.");
        }
        return notaRepository.buscarPorOferta(idOferta);
    }

    /**
     * Busca una nota por su identificador.
     *
     * @param id identificador de la nota.
     * @return un {@link Optional} con la nota si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Nota> buscarPorId(Integer id) {
        if (id == null) {
            throw new ValidacionException("El ID de la nota no puede ser nulo.");
        }
        return notaRepository.buscarPorId(id);
    }

    /**
     * Comprueba que la nota existe y la elimina.
     *
     * @param id identificador de la nota a eliminar.
     */
    @Override
    public void eliminar(Integer id) {
        if (id == null || notaRepository.buscarPorId(id).isEmpty()) {
            throw new NoEncontradoException("No se encuentra la nota con ID: " + id);
        }
        notaRepository.eliminar(id);
    }
}
