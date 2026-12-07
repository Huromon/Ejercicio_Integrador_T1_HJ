package com.tracker.data.config;

import com.tracker.exception.ConfiguracionException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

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
    private static final String ARCHIVO_SCHEMA = "schema.sql";
    private static final String ARCHIVO_DATOS = "data.sql";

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
            throw new ConfiguracionException("Falta la variable de entorno " + VARIABLE_USUARIO + ".");
        }
        if (password == null) {
            throw new ConfiguracionException("Falta la variable de entorno " + VARIABLE_PASSWORD + ".");
        }

        try {
            cargarDatosSiVacia(usuario, password);
            Configuration configuration = new Configuration().configure(ARCHIVO_CONFIGURACION);
            configuration.setProperty("hibernate.connection.username", usuario);
            configuration.setProperty("hibernate.connection.password", password);
            return configuration.buildSessionFactory();
        } catch (ConfiguracionException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new ConfiguracionException("No se pudo inicializar Hibernate.", e);
        }
    }

    /**
     * Carga los scripts iniciales si la base de datos está vacía.
     *
     * @param usuario  usuario de la base de datos.
     * @param password contraseña de la base de datos.
     */
    private static void cargarDatosSiVacia(String usuario, String password) {
        Configuration configuration = new Configuration().configure(ARCHIVO_CONFIGURACION);
        configuration.setProperty("hibernate.connection.username", usuario);
        configuration.setProperty("hibernate.connection.password", password);
        configuration.setProperty("hibernate.hbm2ddl.auto", "none");

        SessionFactory factoryTemporal;
        try {
            factoryTemporal = configuration.buildSessionFactory();
        } catch (RuntimeException e) {
            String url = configuration.getProperty("hibernate.connection.url");
            Configuration configServidor = new Configuration().configure(ARCHIVO_CONFIGURACION);
            configServidor.setProperty("hibernate.connection.username", usuario);
            configServidor.setProperty("hibernate.connection.password", password);
            configServidor.setProperty("hibernate.hbm2ddl.auto", "none");
            configServidor.setProperty("hibernate.connection.url", url.substring(0, url.lastIndexOf('/') + 1));
            factoryTemporal = configServidor.buildSessionFactory();
        }
        EntityManager entityManager = factoryTemporal.createEntityManager();
        EntityTransaction transaccion = entityManager.getTransaction();
        try {
            Long tablas = ((Number) entityManager.createNativeQuery(
                            "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'EMPRESA'")
                    .getSingleResult()).longValue();

            boolean vacia = tablas == 0L;
            if (!vacia) {
                Long empresas = ((Number) entityManager.createNativeQuery("SELECT COUNT(*) FROM EMPRESA")
                        .getSingleResult()).longValue();
                vacia = empresas == 0L;
            }

            if (vacia) {
                transaccion.begin();
                ejecutarScript(entityManager, ARCHIVO_SCHEMA);
                ejecutarScript(entityManager, ARCHIVO_DATOS);
                transaccion.commit();
            }
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            throw e;
        } finally {
            entityManager.close();
            factoryTemporal.close();
        }
    }

    /**
     * Ejecuta un script SQL del classpath sentencia a sentencia.
     *
     * @param entityManager gestor de entidades temporal.
     * @param nombreScript  nombre del recurso SQL a ejecutar.
     */
    private static void ejecutarScript(EntityManager entityManager, String nombreScript) {
        String sql = leerScript(nombreScript);
        String[] sentencias = sql.split(";");
        for (String sentencia : sentencias) {
            String limpia = limpiarSentencia(sentencia);
            if (!limpia.isEmpty()) {
                entityManager.createNativeQuery(limpia).executeUpdate();
            }
        }
    }

    /**
     * Lee un script SQL del classpath.
     *
     * @param nombreScript nombre del recurso SQL.
     * @return el contenido del script.
     */
    private static String leerScript(String nombreScript) {
        try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(nombreScript)) {
            if (input == null) {
                throw new ConfiguracionException("No se encontró el script SQL " + nombreScript + ".");
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ConfiguracionException("No se pudo leer el script SQL " + nombreScript + ".", e);
        }
    }

    /**
     * Limpia una sentencia SQL eliminando comentarios y espacios.
     *
     * @param sentencia sentencia SQL sin separar.
     * @return la sentencia limpia, o vacía si no contiene SQL ejecutable.
     */
    private static String limpiarSentencia(String sentencia) {
        StringBuilder resultado = new StringBuilder();
        String[] lineas = sentencia.split("\\R");
        for (String linea : lineas) {
            String recortada = linea.trim();
            if (!recortada.isEmpty() && !recortada.startsWith("--") && !recortada.startsWith("#")) {
                resultado.append(recortada).append(' ');
            }
        }
        return resultado.toString().trim();
    }
}
