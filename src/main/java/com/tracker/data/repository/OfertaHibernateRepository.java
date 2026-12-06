package com.tracker.data.repository;

import com.tracker.data.TransaccionManager;
import com.tracker.data.entity.Estado;
import com.tracker.data.entity.FiltroOferta;
import com.tracker.data.entity.Oferta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

/**
 * Implementación Hibernate del repositorio de ofertas.
 */
public class OfertaHibernateRepository implements OfertaRepository {

    private final TransaccionManager transaccionManager;

    /**
     * Crea el repositorio con el gestor de transacciones que debe utilizar.
     *
     * @param transaccionManager gestor de transacciones de la aplicación.
     */
    public OfertaHibernateRepository(TransaccionManager transaccionManager) {
        this.transaccionManager = transaccionManager;
    }

    /**
     * Almacena una oferta nueva o actualiza una existente.
     *
     * @param oferta oferta a guardar.
     * @return la oferta guardada con su identificador asignado.
     */
    @Override
    public Oferta guardar(Oferta oferta) {
        return transaccionManager.ejecutarEnTransaccion(
                entityManager -> guardar(oferta, entityManager));
    }

    /**
     * Almacena una oferta nueva o actualiza una existente dentro de una transacción existente.
     *
     * @param oferta        oferta a guardar.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return la oferta guardada con su identificador asignado.
     */
    @Override
    public Oferta guardar(Oferta oferta, EntityManager entityManager) {
        if (oferta.getId() == null) {
            entityManager.persist(oferta);
            return oferta;
        }
        return entityManager.merge(oferta);
    }

    /**
     * Elimina una oferta por su identificador.
     *
     * @param id identificador de la oferta a eliminar.
     */
    @Override
    public void eliminar(Integer id) {
        transaccionManager.ejecutarEnTransaccion(entityManager -> {
            Oferta oferta = entityManager.find(Oferta.class, id);
            if (oferta != null) {
                entityManager.remove(oferta);
            }
            return null;
        });
    }

    /**
     * Busca una oferta por su identificador e inicializa su empresa.
     *
     * @param id identificador de la oferta.
     * @return un {@link Optional} con la oferta si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Oferta> buscarPorId(Integer id) {
        return transaccionManager.ejecutarEnTransaccion(
                entityManager -> buscarPorId(id, entityManager));
    }

    /**
     * Busca una oferta por su identificador e inicializa su empresa dentro de una transacción existente.
     *
     * @param id            identificador de la oferta.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     * @return un {@link Optional} con la oferta si existe, o vacío en caso contrario.
     */
    @Override
    public Optional<Oferta> buscarPorId(Integer id, EntityManager entityManager) {
        return entityManager.createQuery(
                        "select o from Oferta o join fetch o.empresa where o.id = :id", Oferta.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    /**
     * Devuelve todas las ofertas con su empresa inicializada.
     *
     * @return lista de ofertas ordenadas por identificador.
     */
    @Override
    public List<Oferta> buscarTodos() {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> entityManager.createQuery(
                        "select o from Oferta o join fetch o.empresa order by o.id", Oferta.class)
                .getResultList());
    }

    /**
     * Busca ofertas aplicando los criterios no nulos del filtro mediante HQL.
     *
     * @param filtro criterios de filtrado.
     * @return lista de ofertas que cumplen los criterios.
     */
    @Override
    public List<Oferta> filtrar(FiltroOferta filtro) {
        return transaccionManager.ejecutarEnTransaccion(entityManager -> {
            StringBuilder hql = new StringBuilder(
                    "select o from Oferta o join fetch o.empresa e where 1 = 1");
            boolean filtraEmpresa = filtro.empresa() != null && !filtro.empresa().isBlank();
            boolean filtraTexto = filtro.texto() != null && !filtro.texto().isBlank();

            if (filtraEmpresa) {
                hql.append(" and lower(e.nombre) like :empresa");
            }
            if (filtro.estado() != null) {
                hql.append(" and o.estado = :estado");
            }
            if (filtro.salarioMin() != null) {
                hql.append(" and o.salario >= :salarioMin");
            }
            if (filtro.salarioMax() != null) {
                hql.append(" and o.salario <= :salarioMax");
            }
            if (filtro.fechaDesde() != null) {
                hql.append(" and o.fechaPostulacion >= :fechaDesde");
            }
            if (filtro.fechaHasta() != null) {
                hql.append(" and o.fechaPostulacion <= :fechaHasta");
            }
            if (filtraTexto) {
                hql.append(" and (lower(o.titulo) like :texto or lower(o.descripcion) like :texto)");
            }
            hql.append(" order by o.id");

            TypedQuery<Oferta> query = entityManager.createQuery(hql.toString(), Oferta.class);
            if (filtraEmpresa) {
                query.setParameter("empresa", "%" + filtro.empresa().toLowerCase() + "%");
            }
            if (filtro.estado() != null) {
                query.setParameter("estado", filtro.estado());
            }
            if (filtro.salarioMin() != null) {
                query.setParameter("salarioMin", filtro.salarioMin());
            }
            if (filtro.salarioMax() != null) {
                query.setParameter("salarioMax", filtro.salarioMax());
            }
            if (filtro.fechaDesde() != null) {
                query.setParameter("fechaDesde", filtro.fechaDesde());
            }
            if (filtro.fechaHasta() != null) {
                query.setParameter("fechaHasta", filtro.fechaHasta());
            }
            if (filtraTexto) {
                query.setParameter("texto", "%" + filtro.texto().toLowerCase() + "%");
            }
            return query.getResultList();
        });
    }

    /**
     * Elimina una oferta junto con sus entrevistas y notas mediante cascada.
     *
     * @param id identificador de la oferta a eliminar.
     */
    @Override
    public void eliminarConDependencias(Integer id) {
        transaccionManager.ejecutarEnTransaccion(entityManager -> {
            Oferta oferta = entityManager.find(Oferta.class, id);
            if (oferta != null) {
                entityManager.remove(oferta);
            }
            return null;
        });
    }

    /**
     * Cambia el estado de una candidatura.
     *
     * @param id     identificador de la oferta.
     * @param estado nuevo estado de la candidatura.
     */
    @Override
    public void cambiarEstado(Integer id, Estado estado) {
        transaccionManager.ejecutarEnTransaccion(entityManager -> {
            cambiarEstado(id, estado, entityManager);
            return null;
        });
    }

    /**
     * Cambia el estado de una candidatura dentro de una transacción existente.
     *
     * @param id            identificador de la oferta.
     * @param estado        nuevo estado de la candidatura.
     * @param entityManager gestor de entidades abierto por el gestor de transacciones.
     */
    @Override
    public void cambiarEstado(Integer id, Estado estado, EntityManager entityManager) {
        Oferta oferta = entityManager.find(Oferta.class, id);
        if (oferta != null) {
            oferta.setEstado(estado);
        }
    }
}
