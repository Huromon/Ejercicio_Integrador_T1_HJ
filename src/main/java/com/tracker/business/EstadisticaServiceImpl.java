package com.tracker.business;

import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.data.TransaccionManager;
import com.tracker.data.entity.Estado;
import com.tracker.data.entity.OfertasPorEmpresa;
import com.tracker.data.entity.OfertasPorMes;
import com.tracker.data.entity.ResumenEstado;
import com.tracker.data.entity.ResumenEstadisticas;
import jakarta.persistence.EntityManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de los servicios de estadísticas mediante consultas HQL.
 */
public class EstadisticaServiceImpl implements EstadisticaService {

    private final TransaccionManager transaccionManager;

    /**
     * Crea el servicio con el gestor de transacciones que debe utilizar.
     *
     * @param transaccionManager gestor de transacciones.
     */
    public EstadisticaServiceImpl(TransaccionManager transaccionManager) {
        this.transaccionManager = transaccionManager;
        AppContext.getInstance().put(ContextKeys.ESTADISTICA_SERVICE, this);
    }

    /**
     * Devuelve el número de ofertas agrupadas por empresa mediante HQL.
     *
     * @return lista de ofertas por empresa, incluidas las empresas sin ofertas.
     */
    @Override
    public List<OfertasPorEmpresa> ofertasPorEmpresa() {
        return transaccionManager.ejecutarEnTransaccion(this::ofertasPorEmpresa);
    }

    /**
     * Devuelve el número de ofertas agrupadas por estado con su porcentaje sobre el total.
     *
     * @return resumen de ofertas por estado.
     */
    @Override
    public List<ResumenEstado> resumenEstados() {
        return transaccionManager.ejecutarEnTransaccion(this::resumenEstados);
    }

    /**
     * Devuelve el número de ofertas agrupadas por mes de postulación mediante HQL.
     *
     * @return lista de ofertas por mes, ordenada cronológicamente.
     */
    @Override
    public List<OfertasPorMes> ofertasPorMes() {
        return transaccionManager.ejecutarEnTransaccion(this::ofertasPorMes);
    }

    /**
     * Devuelve el número total de ofertas registradas.
     *
     * @return total de ofertas.
     */
    @Override
    public long totalOfertas() {
        return transaccionManager.ejecutarEnTransaccion(this::totalOfertas);
    }

    /**
     * Devuelve el número de ofertas aceptadas.
     *
     * @return total de ofertas aceptadas.
     */
    @Override
    public long totalAceptadas() {
        return transaccionManager.ejecutarEnTransaccion(this::totalAceptadas);
    }

    /**
     * Devuelve el porcentaje de ofertas aceptadas sobre el total.
     *
     * @return porcentaje de éxito entre 0 y 100.
     */
    @Override
    public double porcentajeExito() {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> {
            long total = totalOfertas(entityManager);
            if (total == 0) {
                return 0.0;
            }
            return totalAceptadas(entityManager) * 100.0 / total;
        });
    }

    /**
     * Devuelve todas las estadísticas en un único resultado coherente.
     *
     * @return resumen completo de estadísticas.
     */
    @Override
    public ResumenEstadisticas resumenCompleto() {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> {
            long total = totalOfertas(entityManager);
            long aceptadas = totalAceptadas(entityManager);
            double porcentaje = total == 0 ? 0.0 : aceptadas * 100.0 / total;
            return new ResumenEstadisticas(total, aceptadas, porcentaje,
                    ofertasPorEmpresa(entityManager),
                    resumenEstados(entityManager),
                    ofertasPorMes(entityManager));
        });
    }

    /**
     * Cuenta las ofertas por empresa dentro de una transacción existente.
     *
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return lista de ofertas por empresa.
     */
    private List<OfertasPorEmpresa> ofertasPorEmpresa(EntityManager entityManager) {
        return entityManager.createQuery(
                        "select new com.tracker.data.entity.OfertasPorEmpresa(e.nombre, count(o)) " +
                                "from Empresa e left join e.ofertas o " +
                                "group by e.id, e.nombre order by count(o) desc, e.nombre",
                        OfertasPorEmpresa.class)
                .getResultList();
    }

    /**
     * Cuenta las ofertas por estado dentro de una transacción existente.
     *
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return resumen de ofertas por estado, con todos los estados posibles.
     */
    private List<ResumenEstado> resumenEstados(EntityManager entityManager) {
        long total = totalOfertas(entityManager);
        List<ResumenEstado> resultado = new ArrayList<>(Estado.values().length);
        for (Estado estado : Estado.values()) {
            long cantidad = contarPorEstado(entityManager, estado);
            double porcentaje = total == 0 ? 0.0 : cantidad * 100.0 / total;
            resultado.add(new ResumenEstado(estado, cantidad, porcentaje));
        }
        return resultado;
    }

    /**
     * Cuenta las ofertas de un estado dentro de una transacción existente.
     *
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @param estado        estado de la candidatura.
     * @return total de ofertas con ese estado.
     */
    private long contarPorEstado(EntityManager entityManager, Estado estado) {
        return entityManager.createQuery(
                        "select count(o) from Oferta o where o.estado = :estado", Long.class)
                .setParameter("estado", estado)
                .getSingleResult();
    }

    /**
     * Cuenta las ofertas por mes de postulación dentro de una transacción existente.
     *
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return lista de ofertas por mes.
     */
    private List<OfertasPorMes> ofertasPorMes(EntityManager entityManager) {
        return entityManager.createQuery(
                        "select new com.tracker.data.entity.OfertasPorMes(" +
                                "year(o.fechaPostulacion), month(o.fechaPostulacion), count(o)) " +
                                "from Oferta o " +
                                "group by year(o.fechaPostulacion), month(o.fechaPostulacion) " +
                                "order by year(o.fechaPostulacion), month(o.fechaPostulacion)",
                        OfertasPorMes.class)
                .getResultList();
    }

    /**
     * Cuenta el total de ofertas dentro de una transacción existente.
     *
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return total de ofertas.
     */
    private long totalOfertas(EntityManager entityManager) {
        return entityManager.createQuery("select count(o) from Oferta o", Long.class)
                .getSingleResult();
    }

    /**
     * Cuenta las ofertas aceptadas dentro de una transacción existente.
     *
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return total de ofertas aceptadas.
     */
    private long totalAceptadas(EntityManager entityManager) {
        return contarPorEstado(entityManager, Estado.ACEPTADA);
    }
}
