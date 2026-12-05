package com.tracker.data.entity;

/**
 * Número de ofertas agrupadas por mes de postulación.
 *
 * @param anio  año de la postulación.
 * @param mes   mes de la postulación, de 1 a 12.
 * @param total número de ofertas del mes.
 */
public record OfertasPorMes(int anio, int mes, long total) {}
