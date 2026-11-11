package InfoSci.personalLearning.version0.dao;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

import InfoSci.personalLearning.version0.entity.User;

/** DAO for users. EntityManager instances are method-local and never shared. */
public class UserDao {

    private EntityManagerFactory openFactory() {
        return Persistence.createEntityManagerFactory("Project");
    }

    private void close(EntityManagerFactory emf, EntityManager manager) {
        try {
            if (manager != null && manager.isOpen()) {
                manager.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void rollback(EntityManager manager) {
        try {
            if (manager != null && manager.getTransaction().isActive()) {
                manager.getTransaction().rollback();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Get one user by user ID. */
    public User getUser(String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT u FROM User u WHERE u.userId = :userId");
            query.setParameter("userId", userId);
            java.util.List<?> users = query.getResultList();
            return users.isEmpty() ? null : (User) users.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }

    /** Insert user. */
    public boolean insertUser(User user) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            manager.persist(user);
            manager.getTransaction().commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            rollback(manager);
            return false;
        } finally {
            close(emf, manager);
        }
    }

    /** Check whether a user exists. */
    public boolean existsUser(String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT COUNT(u) FROM User u WHERE u.userId = :userId");
            query.setParameter("userId", userId);
            return ((Number) query.getSingleResult()).longValue() > 0L;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            close(emf, manager);
        }
    }
}
