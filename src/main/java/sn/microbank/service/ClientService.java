package sn.microbank.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sn.microbank.dao.ClientDAO;
import sn.microbank.dao.JPAUtil;
import sn.microbank.dao.PageResult;
import sn.microbank.model.Client;
import sn.microbank.service.exception.BusinessException;

public class ClientService {

    public PageResult<Client> search(String search, int page, int size) {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new ClientDAO(em).search(search, page, size);
        }
    }

    public Client findById(Long id) {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new ClientDAO(em).findById(id);
        }
    }

    public long countAll() {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new ClientDAO(em).count();
        }
    }

    public void create(Client client) throws BusinessException {
        validate(client);
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            new ClientDAO(em).create(client);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void update(Client client) throws BusinessException {
        validate(client);
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            ClientDAO dao = new ClientDAO(em);
            Client existing = dao.findById(client.getId());
            if (existing == null) {
                throw new BusinessException("Client introuvable.");
            }
            existing.setNom(client.getNom());
            existing.setPrenom(client.getPrenom());
            existing.setDateNaissance(client.getDateNaissance());
            existing.setTelephone(client.getTelephone());
            existing.setEmail(client.getEmail());
            existing.setAdresse(client.getAdresse());
            existing.setNumeroPiece(client.getNumeroPiece());
            existing.setStatut(client.getStatut());
            dao.update(existing);
            tx.commit();
        } catch (BusinessException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) throws BusinessException {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            ClientDAO dao = new ClientDAO(em);
            Client client = dao.findById(id);
            if (client == null) {
                throw new BusinessException("Client introuvable.");
            }
            if (!client.getComptes().isEmpty()) {
                throw new BusinessException("Impossible de supprimer un client possedant des comptes.");
            }
            dao.delete(id);
            tx.commit();
        } catch (BusinessException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    private void validate(Client client) throws BusinessException {
        if (client.getNom() == null || client.getNom().isBlank()) {
            throw new BusinessException("Le nom est obligatoire.");
        }
        if (client.getPrenom() == null || client.getPrenom().isBlank()) {
            throw new BusinessException("Le prenom est obligatoire.");
        }
        if (client.getTelephone() == null || client.getTelephone().isBlank()) {
            throw new BusinessException("Le telephone est obligatoire.");
        }
        if (client.getEmail() != null && !client.getEmail().isBlank()
                && !client.getEmail().matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
            throw new BusinessException("L'adresse email n'est pas valide.");
        }
    }
}
