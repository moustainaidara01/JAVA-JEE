package sn.microbank.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Fabrique unique d'EntityManagerFactory pour toute l'application.
 * L'EntityManagerFactory est couteux a creer : on le construit une seule fois
 * au chargement de la classe et on le ferme au shutdown du serveur (voir AppContextListener).
 */
public final class JPAUtil {

    private static final String PERSISTENCE_UNIT = "microbankPU";
    private static final EntityManagerFactory EMF =
            Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);

    private JPAUtil() {
    }

    public static EntityManager createEntityManager() {
        return EMF.createEntityManager();
    }

    public static void close() {
        if (EMF.isOpen()) {
            EMF.close();
        }
    }
}
