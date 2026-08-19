package sn.microbank.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sn.microbank.dao.AccountDAO;
import sn.microbank.dao.JPAUtil;
import sn.microbank.dao.OperationDAO;
import sn.microbank.dao.PageResult;
import sn.microbank.model.*;
import sn.microbank.service.exception.BusinessException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class OperationService {

    /** Depot d'argent sur un compte. */
    public void deposit(Long accountId, BigDecimal montant, String description, User agent)
            throws BusinessException {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Le montant doit etre superieur a zero.");
        }

        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            AccountDAO accountDAO = new AccountDAO(em);
            Account account = accountDAO.findById(accountId);
            if (account == null) {
                throw new BusinessException("Compte introuvable.");
            }
            if (!account.isActif()) {
                throw new BusinessException("Le compte n'est pas actif.");
            }

            account.setSolde(account.getSolde().add(montant));
            accountDAO.update(account);

            Operation operation = buildOperation(OperationType.DEPOT, montant, description, account, agent);
            new OperationDAO(em).create(operation);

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

    /** Retrait d'argent d'un compte. */
    public void withdraw(Long accountId, BigDecimal montant, String description, User agent)
            throws BusinessException {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Le montant doit etre superieur a zero.");
        }

        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            AccountDAO accountDAO = new AccountDAO(em);
            Account account = accountDAO.findById(accountId);
            if (account == null) {
                throw new BusinessException("Compte introuvable.");
            }
            if (!account.isActif()) {
                throw new BusinessException("Le compte n'est pas actif.");
            }
            if (account.getSolde().compareTo(montant) < 0) {
                throw new BusinessException("Solde insuffisant.");
            }

            account.setSolde(account.getSolde().subtract(montant));
            accountDAO.update(account);

            Operation operation = buildOperation(OperationType.RETRAIT, montant, description, account, agent);
            new OperationDAO(em).create(operation);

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

    /**
     * Virement d'un compte source vers un compte destination.
     * Debit + credit + enregistrement des deux operations dans UNE SEULE transaction :
     * en cas d'erreur, tout est annule (rollback).
     */
    public void transfer(Long sourceId, Long destinationId, BigDecimal montant, String description, User agent)
            throws BusinessException {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Le montant doit etre superieur a zero.");
        }
        if (sourceId == null || destinationId == null || sourceId.equals(destinationId)) {
            throw new BusinessException("Le compte source et le compte destination doivent etre differents.");
        }

        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            AccountDAO accountDAO = new AccountDAO(em);
            Account source = accountDAO.findById(sourceId);
            Account destination = accountDAO.findById(destinationId);

            if (source == null || destination == null) {
                throw new BusinessException("Compte source ou destination introuvable.");
            }
            if (!source.isActif() || !destination.isActif()) {
                throw new BusinessException("Les deux comptes doivent etre actifs.");
            }
            if (source.getSolde().compareTo(montant) < 0) {
                throw new BusinessException("Solde insuffisant sur le compte source.");
            }

            String reference = "VIR" + System.currentTimeMillis();

            // Debit du compte source
            source.setSolde(source.getSolde().subtract(montant));
            accountDAO.update(source);
            Operation debit = buildOperation(OperationType.VIREMENT_EMIS, montant,
                    description != null ? description : "Virement vers " + destination.getNumeroCompte(),
                    source, agent);
            debit.setReference(reference + "-D");

            // Credit du compte destination
            destination.setSolde(destination.getSolde().add(montant));
            accountDAO.update(destination);
            Operation credit = buildOperation(OperationType.VIREMENT_RECU, montant,
                    description != null ? description : "Virement depuis " + source.getNumeroCompte(),
                    destination, agent);
            credit.setReference(reference + "-C");

            OperationDAO operationDAO = new OperationDAO(em);
            operationDAO.create(debit);
            operationDAO.create(credit);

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

    private Operation buildOperation(OperationType type, BigDecimal montant, String description,
                                      Account account, User agent) {
        Operation operation = new Operation();
        operation.setReference("OP" + System.currentTimeMillis() + "-" + account.getId());
        operation.setType(type);
        operation.setMontant(montant);
        operation.setDateOperation(LocalDateTime.now());
        operation.setDescription(description);
        operation.setSoldeApres(account.getSolde());
        operation.setCompte(account);
        operation.setUser(agent);
        return operation;
    }

    public PageResult<Operation> findByAccountFiltered(Long accountId, OperationType type, LocalDate from,
                                                         LocalDate to, BigDecimal montantMin,
                                                         BigDecimal montantMax, int page, int size) {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new OperationDAO(em)
                    .findByAccountFiltered(accountId, type, from, to, montantMin, montantMax, page, size);
        }
    }

    public List<Operation> findByAccountForExport(Long accountId, LocalDate from, LocalDate to) {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new OperationDAO(em).findByAccountForExport(accountId, from, to);
        }
    }

    public long countToday() {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new OperationDAO(em).countToday();
        }
    }
}
