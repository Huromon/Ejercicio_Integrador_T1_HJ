package com.tracker.data.entity;

/**
 * Número de ofertas registradas para una empresa.
 *
 * @param empresa nombre de la empresa.
 * @param total   número de ofertas de la empresa.
 */
public record OfertasPorEmpresa(String empresa, long total) {}
