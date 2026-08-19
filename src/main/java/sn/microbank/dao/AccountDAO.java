package sn.microbank.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import sn.microbank.model.Account;

import java.math.BigDecimal;
import java.util.List;

public class AccountDAO {

    private final EntityManager em;

    public AccountDAO(EntityManager em) {
        this.em = em;
    }

    /** Recupere le compte avec son client charge (JOIN FETCH) pour un affichage sans erreur LazyInitialization. */
    public Account findById(Long id) {
        TypedQuery<Account> query = em.createQuery(
                "SELECT a FROM Account a JOIN FETCH a.client WHERE a.id = :id", Account.class);
        query.setParameter("id", id);
        try {
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public Account findByNumeroCompte(String numeroCompte) {
        try {
            return em.createQuery("SELECT a FROM Account a WHERE a.numeroCompte = :num", Account.class)
                    .setParameter("num", numeroCompte)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public void create(Account account) {
        em.persist(account);
    }

    public void update(Account account) {
        em.merge(account);
    }

    public PageResult<Account> search(String search, int page, int size) {
        String jpql = "SELECT a FROM Account a JOIN FETCH a.client c WHERE (:search IS NULL OR :search = '' " +
                "OR LOWER(a.numeroCompte) LIKE :like OR LOWER(c.nom) LIKE :like OR LOWER(c.prenom) LIKE :like) " +
                "ORDER BY a.id DESC";
        String countJpql = "SELECT COUNT(a) FROM Account a JOIN a.client c WHERE (:search IS NULL OR :search = '' " +
                "OR LOWER(a.numeroCompte) LIKE :like OR LOWER(c.nom) LIKE :like OR LOWER(c.prenom) LIKE :like)";

        String like = "%" + (search == null ? "" : search.toLowerCase()) + "%";

        TypedQuery<Account> query = em.createQuery(jpql, Account.class);
        query.setParameter("search", search);
        query.setParameter("like", like);
        query.setFirstResult(page * size);
        query.setMaxResults(size);

        TypedQuery<Long> countQuery = em.createQuery(countJpql, Long.class);
        countQuery.setParameter("search", search);
        countQuery.setParameter("like", like);

        return new PageResult<>(query.getResultList(), countQuery.getSingleResult(), page, size);
    }

    public List<Account> findByClient(Long clientId) {
        return em.createQuery("SELECT a FROM Account a WHERE a.client.id = :cid ORDER BY a.id",
                        Account.class)
                .setParameter("cid", clientId)
                .getResultList();
    }

    public long count() {
        return em.createQuery("SELECT COUNT(a) FROM Account a", Long.class).getSingleResult();
    }

    public BigDecimal sumSoldes() {
        BigDecimal total = em.createQuery("SELECT COALESCE(SUM(a.solde), 0) FROM Account a", BigDecimal.class)
                .getSingleResult();
        return total == null ? BigDecimal.ZERO : total;
    }
}
