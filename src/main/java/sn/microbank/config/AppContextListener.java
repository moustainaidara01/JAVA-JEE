package sn.microbank.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import sn.microbank.dao.JPAUtil;
import sn.microbank.dao.UserDAO;
import sn.microbank.model.Role;
import sn.microbank.model.User;
import sn.microbank.model.UserStatus;
import sn.microbank.util.PasswordUtil;

/**
 * Cree les comptes de test (admin / agent) au premier demarrage si aucun
 * utilisateur n'existe encore, et libere l'EntityManagerFactory a l'arret.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            UserDAO userDAO = new UserDAO(em);
            tx.begin();
            if (!userDAO.existsByLogin("admin")) {
                User admin = new User();
                admin.setNom("GAYE");
                admin.setPrenom("Abdoulaye");
                admin.setLogin("admin");
                admin.setMotDePasse(PasswordUtil.hash("admin123"));
                admin.setRole(Role.ADMIN);
                admin.setStatut(UserStatus.ACTIF);
                userDAO.create(admin);
            }
            if (!userDAO.existsByLogin("agent")) {
                User agent = new User();
                agent.setNom("DIOP");
                agent.setPrenom("Awa");
                agent.setLogin("agent");
                agent.setMotDePasse(PasswordUtil.hash("agent123"));
                agent.setRole(Role.AGENT);
                agent.setStatut(UserStatus.ACTIF);
                userDAO.create(agent);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        JPAUtil.close();
    }
}
