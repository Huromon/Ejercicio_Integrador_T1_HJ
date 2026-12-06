package com.tracker.business;

import com.tracker.data.entity.OfertasPorEmpresa;
import com.tracker.data.entity.OfertasPorMes;
import com.tracker.data.entity.ResumenEstado;
import com.tracker.data.entity.ResumenEstadisticas;

import java.util.List;

/**
 * Servicios de negocio para obtener estadísticas de las candidaturas mediante HQL.
 */
public interface EstadisticaService {

    /**
     * Devuelve el número de ofertas agrupadas por empresa.
     *
     * @return lista de ofertas por empresa, incluidas las empresas sin ofertas.
     */
    List<OfertasPorEmpresa> ofertasPorEmpresa();

    /**
     * Devuelve el número de ofertas agrupadas por estado, con su porcentaje sobre el total.
     *
     * @return resumen de ofertas por estado.
     */
    List<ResumenEstado> resumenEstados();

    /**
     * Devuelve el número de ofertas agrupadas por mes de postulación.
     *
     * @return lista de ofertas por mes, ordenada cronológicamente.
     */
    List<OfertasPorMes> ofertasPorMes();

    /**
     * Devuelve el número total de ofertas registradas.
     *
     * @return total de ofertas.
     */
    long totalOfertas();

    /**
     * Devuelve el número de ofertas aceptadas.
     *
     * @return total de ofertas aceptadas.
     */
    long totalAceptadas();

    /**
     * Devuelve el porcentaje de ofertas aceptadas sobre el total.
     *
     * @return porcentaje de éxito entre 0 y 100.
     */
    double porcentajeExito();

    /**
     * Devuelve todas las estadísticas en un único resultado coherente.
     *
     * @return resumen completo de estadísticas.
     */
    ResumenEstadisticas resumenCompleto();
}
