package com.tracker.data.entity;

import java.util.List;

/**
 * Resumen completo de las estadísticas de candidaturas.
 *
 * @param totalOfertas      número total de ofertas registradas.
 * @param totalAceptadas    número de ofertas aceptadas.
 * @param porcentajeExito   porcentaje de aceptadas sobre el total.
 * @param ofertasPorEmpresa ofertas agrupadas por empresa.
 * @param resumenEstados    ofertas agrupadas por estado.
 * @param ofertasPorMes     ofertas agrupadas por mes de postulación.
 */
public record ResumenEstadisticas(long totalOfertas, long totalAceptadas, double porcentajeExito,
                                  List<OfertasPorEmpresa> ofertasPorEmpresa,
                                  List<ResumenEstado> resumenEstados,
                                  List<OfertasPorMes> ofertasPorMes) {}
