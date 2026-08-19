package sn.microbank.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sn.microbank.dao.JPAUtil;
import sn.microbank.dao.UserDAO;
import sn.microbank.model.User;
import sn.microbank.model.UserStatus;
import sn.microbank.service.exception.BusinessException;
import sn.microbank.util.PasswordUtil;

import java.util.List;

public class UserService {

    /** Authentifie un utilisateur. Retourne null si login/mot de passe invalide ou compte inactif. */
    public User authenticate(String login, String rawPassword) {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            UserDAO userDAO = new UserDAO(em);
            User user = userDAO.findByLogin(login);
            if (user == null || user.getStatut() != UserStatus.ACTIF) {
                return null;
            }
            if (!PasswordUtil.matches(rawPassword, user.getMotDePasse())) {
                return null;
            }
            return user;
        }
    }

    public List<User> findAll() {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new UserDAO(em).findAll();
        }
    }

    public User findById(Long id) {
        try (EntityManager em = JPAUtil.createEntityManager()) {
            return new UserDAO(em).findById(id);
        }
    }

    public void create(User user, String rawPassword) throws BusinessException {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            UserDAO userDAO = new UserDAO(em);
            if (userDAO.existsByLogin(user.getLogin())) {
                throw new BusinessException("Ce login est deja utilise.");
            }
            user.setMotDePasse(PasswordUtil.hash(rawPassword));
            user.setStatut(UserStatus.ACTIF);
            userDAO.create(user);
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

    public void update(User user, String newRawPassword) throws BusinessException {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            UserDAO userDAO = new UserDAO(em);
            User existing = userDAO.findById(user.getId());
            if (existing == null) {
                throw new BusinessException("Utilisateur introuvable.");
            }
            existing.setNom(user.getNom());
            existing.setPrenom(user.getPrenom());
            existing.setRole(user.getRole());
            if (newRawPassword != null && !newRawPassword.isBlank()) {
                existing.setMotDePasse(PasswordUtil.hash(newRawPassword));
            }
            userDAO.update(existing);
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

    /** Active ou desactive un utilisateur (reserve a l'administrateur). */
    public void toggleStatus(Long id) throws BusinessException {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            UserDAO userDAO = new UserDAO(em);
            User user = userDAO.findById(id);
            if (user == null) {
                throw new BusinessException("Utilisateur introuvable.");
            }
            user.setStatut(user.getStatut() == UserStatus.ACTIF ? UserStatus.INACTIF : UserStatus.ACTIF);
            userDAO.update(user);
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
}
