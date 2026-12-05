package com.tracker.business;

import com.tracker.data.TransaccionManager;
import com.tracker.data.repository.ContactoHibernateRepository;
import com.tracker.data.repository.ContactoRepository;
import com.tracker.data.repository.EmpresaHibernateRepository;
import com.tracker.data.repository.EmpresaRepository;
import com.tracker.data.repository.EntrevistaHibernateRepository;
import com.tracker.data.repository.EntrevistaRepository;
import com.tracker.data.repository.NotaHibernateRepository;
import com.tracker.data.repository.NotaRepository;
import com.tracker.data.repository.OfertaHibernateRepository;
import com.tracker.data.repository.OfertaRepository;

/**
 * Punto único de composición de los servicios de la aplicación v3.0.
 * <p>
 * Crea una sola vez los repositorios Hibernate y los servicios de negocio,
 * los conecta entre sí y los expone a la interfaz JavaFX.
 * </p>
 */
public final class TrackerServiceFactory {

    private static EmpresaService empresaService;
    private static OfertaService ofertaService;
    private static EntrevistaService entrevistaService;
    private static ContactoService contactoService;
    private static NotaService notaService;
    private static EstadisticaService estadisticaService;

    /**
     * Constructor privado para impedir la creación de instancias de la factoría.
     */
    private TrackerServiceFactory() {
    }

    /**
     * Construye los servicios una sola vez.
     */
    public static void inicializar() {
        if (empresaService != null) {
            return;
        }

        TransaccionManager transaccionManager = new TransaccionManager();
        EmpresaRepository empresaRepository = new EmpresaHibernateRepository(transaccionManager);
        OfertaRepository ofertaRepository = new OfertaHibernateRepository(transaccionManager);
        EntrevistaRepository entrevistaRepository = new EntrevistaHibernateRepository(transaccionManager);
        ContactoRepository contactoRepository = new ContactoHibernateRepository(transaccionManager);
        NotaRepository notaRepository = new NotaHibernateRepository(transaccionManager);

        empresaService = new EmpresaServiceImpl(empresaRepository);
        ofertaService = new OfertaServiceImpl(ofertaRepository, empresaRepository, transaccionManager);
        entrevistaService = new EntrevistaServiceImpl(entrevistaRepository, ofertaRepository, transaccionManager);
        contactoService = new ContactoServiceImpl(contactoRepository, empresaRepository, transaccionManager);
        notaService = new NotaServiceImpl(notaRepository, ofertaRepository, transaccionManager);
        estadisticaService = new EstadisticaServiceImpl(transaccionManager);
    }

    /**
     * @return el servicio de empresas ya inicializado.
     * @throws IllegalStateException si no se llamó a {@link #inicializar()}.
     */
    public static EmpresaService getEmpresaService() {
        if (empresaService == null) {
            throw new IllegalStateException("Debe llamar a TrackerServiceFactory.inicializar() primero.");
        }
        return empresaService;
    }

    /**
     * @return el servicio de ofertas ya inicializado.
     * @throws IllegalStateException si no se llamó a {@link #inicializar()}.
     */
    public static OfertaService getOfertaService() {
        if (ofertaService == null) {
            throw new IllegalStateException("Debe llamar a TrackerServiceFactory.inicializar() primero.");
        }
        return ofertaService;
    }

    /**
     * @return el servicio de entrevistas ya inicializado.
     * @throws IllegalStateException si no se llamó a {@link #inicializar()}.
     */
    public static EntrevistaService getEntrevistaService() {
        if (entrevistaService == null) {
            throw new IllegalStateException("Debe llamar a TrackerServiceFactory.inicializar() primero.");
        }
        return entrevistaService;
    }

    /**
     * @return el servicio de contactos ya inicializado.
     * @throws IllegalStateException si no se llamó a {@link #inicializar()}.
     */
    public static ContactoService getContactoService() {
        if (contactoService == null) {
            throw new IllegalStateException("Debe llamar a TrackerServiceFactory.inicializar() primero.");
        }
        return contactoService;
    }

    /**
     * @return el servicio de notas ya inicializado.
     * @throws IllegalStateException si no se llamó a {@link #inicializar()}.
     */
    public static NotaService getNotaService() {
        if (notaService == null) {
            throw new IllegalStateException("Debe llamar a TrackerServiceFactory.inicializar() primero.");
        }
        return notaService;
    }

    /**
     * @return el servicio de estadísticas ya inicializado.
     * @throws IllegalStateException si no se llamó a {@link #inicializar()}.
     */
    public static EstadisticaService getEstadisticaService() {
        if (estadisticaService == null) {
            throw new IllegalStateException("Debe llamar a TrackerServiceFactory.inicializar() primero.");
        }
        return estadisticaService;
    }
}
