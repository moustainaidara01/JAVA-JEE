package sn.microbank.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import sn.microbank.model.Operation;
import sn.microbank.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class OperationDAO {

    private final EntityManager em;

    public OperationDAO(EntityManager em) {
        this.em = em;
    }

    public void create(Operation operation) {
        em.persist(operation);
    }

    public Operation findById(Long id) {
        return em.find(Operation.class, id);
    }

    /**
     * Historique paginee et filtree d'un compte : type, periode, montant min/max.
     * Filtres et pagination sont delegues a JPA (setFirstResult / setMaxResults).
     */
    public PageResult<Operation> findByAccountFiltered(Long accountId, OperationType type,
                                                         LocalDate from, LocalDate to,
                                                         BigDecimal montantMin, BigDecimal montantMax,
                                                         int page, int size) {
        StringBuilder jpql = new StringBuilder(
                "SELECT o FROM Operation o WHERE o.compte.id = :accountId");
        appendFilters(jpql, type, from, to, montantMin, montantMax);
        jpql.append(" ORDER BY o.dateOperation DESC");

        StringBuilder countJpql = new StringBuilder(
                "SELECT COUNT(o) FROM Operation o WHERE o.compte.id = :accountId");
        appendFilters(countJpql, type, from, to, montantMin, montantMax);

        TypedQuery<Operation> query = em.createQuery(jpql.toString(), Operation.class);
        TypedQuery<Long> countQuery = em.createQuery(countJpql.toString(), Long.class);

        bindFilters(query, accountId, type, from, to, montantMin, montantMax);
        bindFilters(countQuery, accountId, type, from, to, montantMin, montantMax);

        query.setFirstResult(page * size);
        query.setMaxResults(size);

        return new PageResult<>(query.getResultList(), countQuery.getSingleResult(), page, size);
    }

    private void appendFilters(StringBuilder jpql, OperationType type, LocalDate from, LocalDate to,
                                BigDecimal montantMin, BigDecimal montantMax) {
        if (type != null) {
            jpql.append(" AND o.type = :type");
        }
        if (from != null) {
            jpql.append(" AND o.dateOperation >= :from");
        }
        if (to != null) {
            jpql.append(" AND o.dateOperation <= :to");
        }
        if (montantMin != null) {
            jpql.append(" AND o.montant >= :montantMin");
        }
        if (montantMax != null) {
            jpql.append(" AND o.montant <= :montantMax");
        }
    }

    private void bindFilters(TypedQuery<?> query, Long accountId, OperationType type, LocalDate from,
                              LocalDate to, BigDecimal montantMin, BigDecimal montantMax) {
        query.setParameter("accountId", accountId);
        if (type != null) {
            query.setParameter("type", type);
        }
        if (from != null) {
            query.setParameter("from", LocalDateTime.of(from, LocalTime.MIN));
        }
        if (to != null) {
            query.setParameter("to", LocalDateTime.of(to, LocalTime.MAX));
        }
        if (montantMin != null) {
            query.setParameter("montantMin", montantMin);
        }
        if (montantMax != null) {
            query.setParameter("montantMax", montantMax);
        }
    }

    /** Utilisee (sans pagination) pour la generation du releve PDF / export CSV. */
    public List<Operation> findByAccountForExport(Long accountId, LocalDate from, LocalDate to) {
        StringBuilder jpql = new StringBuilder("SELECT o FROM Operation o WHERE o.compte.id = :accountId");
        if (from != null) {
            jpql.append(" AND o.dateOperation >= :from");
        }
        if (to != null) {
            jpql.append(" AND o.dateOperation <= :to");
        }
        jpql.append(" ORDER BY o.dateOperation ASC");

        TypedQuery<Operation> query = em.createQuery(jpql.toString(), Operation.class);
        query.setParameter("accountId", accountId);
        if (from != null) {
            query.setParameter("from", LocalDateTime.of(from, LocalTime.MIN));
        }
        if (to != null) {
            query.setParameter("to", LocalDateTime.of(to, LocalTime.MAX));
        }
        return query.getResultList();
    }

    public long countToday() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        return em.createQuery(
                        "SELECT COUNT(o) FROM Operation o WHERE o.dateOperation BETWEEN :start AND :end",
                        Long.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
    }
}
