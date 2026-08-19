package sn.microbank.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import sn.microbank.model.Client;

import java.util.List;

public class ClientDAO {

    private final EntityManager em;

    public ClientDAO(EntityManager em) {
        this.em = em;
    }

    public Client findById(Long id) {
        return em.find(Client.class, id);
    }

    public void create(Client client) {
        em.persist(client);
    }

    public void update(Client client) {
        em.merge(client);
    }

    public void delete(Long id) {
        Client client = findById(id);
        if (client != null) {
            em.remove(client);
        }
    }

    /**
     * Recherche paginee sur nom / prenom / telephone / numero de piece.
     * La pagination est realisee par JPA (setFirstResult / setMaxResults) et non en memoire.
     */
    public PageResult<Client> search(String search, int page, int size) {
        String jpql = "SELECT c FROM Client c WHERE (:search IS NULL OR :search = '' " +
                "OR LOWER(c.nom) LIKE :like OR LOWER(c.prenom) LIKE :like " +
                "OR c.telephone LIKE :like OR c.numeroPiece LIKE :like) " +
                "ORDER BY c.id DESC";
        String countJpql = "SELECT COUNT(c) FROM Client c WHERE (:search IS NULL OR :search = '' " +
                "OR LOWER(c.nom) LIKE :like OR LOWER(c.prenom) LIKE :like " +
                "OR c.telephone LIKE :like OR c.numeroPiece LIKE :like)";

        String like = "%" + (search == null ? "" : search.toLowerCase()) + "%";

        TypedQuery<Client> query = em.createQuery(jpql, Client.class);
        query.setParameter("search", search);
        query.setParameter("like", like);
        query.setFirstResult(page * size);
        query.setMaxResults(size);

        TypedQuery<Long> countQuery = em.createQuery(countJpql, Long.class);
        countQuery.setParameter("search", search);
        countQuery.setParameter("like", like);

        List<Client> content = query.getResultList();
        long total = countQuery.getSingleResult();

        return new PageResult<>(content, total, page, size);
    }

    public List<Client> findAll() {
        return em.createQuery("SELECT c FROM Client c ORDER BY c.nom", Client.class).getResultList();
    }

    public long count() {
        return em.createQuery("SELECT COUNT(c) FROM Client c", Long.class).getSingleResult();
    }
}
