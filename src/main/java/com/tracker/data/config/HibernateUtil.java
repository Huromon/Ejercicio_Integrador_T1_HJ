package com.tracker.data.config;

import com.tracker.exception.ConfiguracionException;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Punto único de acceso a Hibernate.
 * <p>
 * Construye el {@link SessionFactory} una sola vez a partir de
 * {@code hibernate.cfg.xml} e inyecta las credenciales leídas del entorno.
 * Desde la v3.0 es la base de la persistencia de la aplicación.
 * </p>
 */
public final class HibernateUtil {

    private static final String ARCHIVO_CONFIGURACION = "hibernate.cfg.xml";
    private static final String VARIABLE_USUARIO = "DB_USER";
    private static final String VARIABLE_PASSWORD = "DB_PASSWORD";

    private static SessionFactory sessionFactory;

    /**
     * Constructor privado para impedir la creación de instancias de la utilidad.
     */
    private HibernateUtil() {
    }

    /**
     * Devuelve el {@link SessionFactory}, creándolo en la primera llamada.
     *
     * @return el {@link SessionFactory} configurado.
     * @throws ConfiguracionException si no se puede construir la sesión.
     */
    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            sessionFactory = construirSessionFactory();
        }
        return sessionFactory;
    }

    /**
     * Abre un {@link EntityManager} listo para usarse.
     *
     * @return un {@link EntityManager} nuevo.
     * @throws ConfiguracionException si Hibernate no está inicializado.
     */
    public static EntityManager createEntityManager() {
        return getSessionFactory().createEntityManager();
    }

    /**
     * Cierra el {@link SessionFactory} y libera sus recursos.
     */
    public static synchronized void close() {
        if (sessionFactory != null) {
            if (sessionFactory.isOpen()) {
                sessionFactory.close();
            }
            sessionFactory = null;
        }
    }

    /**
     * Construye el {@link SessionFactory} con la configuración del proyecto.
     *
     * @return el {@link SessionFactory} construido.
     * @throws ConfiguracionException si faltan credenciales o la configuración no es válida.
     */
    private static SessionFactory construirSessionFactory() {
        String usuario = System.getenv(VARIABLE_USUARIO);
        String password = System.getenv(VARIABLE_PASSWORD);

        if (usuario == null || usuario.isBlank()) {
            throw new ConfiguracionException(
                    "Falta la variable de entorno " + VARIABLE_USUARIO + ".");
        }
        if (password == null) {
            throw new ConfiguracionException(
                    "Falta la variable de entorno " + VARIABLE_PASSWORD + ".");
        }

        try {
            Configuration configuration = new Configuration().configure(ARCHIVO_CONFIGURACION);
            configuration.setProperty("hibernate.connection.username", usuario);
            configuration.setProperty("hibernate.connection.password", password);
            return configuration.buildSessionFactory();
        } catch (RuntimeException e) {
            throw new ConfiguracionException("No se pudo inicializar Hibernate.", e);
        }
    }
}
