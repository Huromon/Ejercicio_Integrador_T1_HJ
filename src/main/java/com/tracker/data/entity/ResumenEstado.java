package com.tracker.data.entity;

/**
 * Conteo de ofertas para un estado de candidatura.
 *
 * @param estado     estado de la candidatura.
 * @param total      número de ofertas en ese estado.
 * @param porcentaje porcentaje que representa sobre el total de ofertas.
 */
public record ResumenEstado(Estado estado, long total, double porcentaje) {}
