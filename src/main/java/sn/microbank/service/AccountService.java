package sn.microbank.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sn.microbank.dao.AccountDAO;
import sn.microbank.dao.ClientDAO;
import sn.microbank.dao.JPAUtil;
import sn.microbank.dao.OperationDAO;
import sn.microbank.dao.PageResult;
import sn.microbank.model.*;
import sn.microbank.service.exception.BusinessException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AccountService {

    public PageResult<Account> search(String search, int page, int size) {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new AccountDAO(em).search(search, page, size);
        }
    }

    public Account findById(Long id) {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new AccountDAO(em).findById(id);
        }
    }

    public Account findByNumeroCompte(String numeroCompte) {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new AccountDAO(em).findByNumeroCompte(numeroCompte);
        }
    }

    public List<Account> findByClient(Long clientId) {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new AccountDAO(em).findByClient(clientId);
        }
    }

    /**
     * Ouverture d'un compte pour un client, avec un depot initial optionnel.
     * Creation du compte + enregistrement de l'operation de depot dans la meme transaction.
     */
    public Account openAccount(Long clientId, AccountType type, BigDecimal depotInitial, User agent)
            throws BusinessException {
        if (depotInitial == null) {
            depotInitial = BigDecimal.ZERO;
        }
        if (depotInitial.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Le depot initial ne peut pas etre negatif.");
        }

        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            ClientDAO clientDAO = new ClientDAO(em);
            Client client = clientDAO.findById(clientId);
            if (client == null) {
                throw new BusinessException("Client introuvable.");
            }

            Account account = new Account();
            account.setNumeroCompte("TMP" + System.nanoTime()); // provisoire, remplace juste apres par le numero definitif
            account.setType(type);
            account.setSolde(depotInitial);
            account.setStatut(AccountStatus.ACTIF);
            account.setClient(client);

            AccountDAO accountDAO = new AccountDAO(em);
            accountDAO.create(account);
            em.flush(); // force l'INSERT (strategie IDENTITY) afin d'obtenir l'id genere

            account.setNumeroCompte(String.format("%06d", 100000 + account.getId()));

            if (depotInitial.compareTo(BigDecimal.ZERO) > 0) {
                Operation operation = new Operation();
                operation.setReference("OP" + System.currentTimeMillis());
                operation.setType(OperationType.DEPOT);
                operation.setMontant(depotInitial);
                operation.setDateOperation(LocalDateTime.now());
                operation.setDescription("Depot initial a l'ouverture du compte");
                operation.setSoldeApres(depotInitial);
                operation.setCompte(account);
                operation.setUser(agent);
                new OperationDAO(em).create(operation);
            }

            tx.commit();
            return account;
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

    public void updateStatus(Long accountId, AccountStatus status) throws BusinessException {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            AccountDAO dao = new AccountDAO(em);
            Account account = dao.findById(accountId);
            if (account == null) {
                throw new BusinessException("Compte introuvable.");
            }
            account.setStatut(status);
            dao.update(account);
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

    public long countAll() {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new AccountDAO(em).count();
        }
    }

    public BigDecimal sumSoldes() {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new AccountDAO(em).sumSoldes();
        }
    }
}
