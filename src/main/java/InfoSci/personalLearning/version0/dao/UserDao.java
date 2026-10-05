package InfoSci.personalLearning.version0.dao;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceUnit;
import javax.persistence.Query;
import InfoSci.personalLearning.version0.entity.User;

public class UserDao {

    @PersistenceUnit
    EntityManagerFactory emf;

    @PersistenceContext(unitName = "Project")
    EntityManager manager;

    /**
     * Create EntityManager
     */
    private void createManager() {

        emf = Persistence.createEntityManagerFactory("Project");
        manager = emf.createEntityManager();

    }

    /**
     * Close EntityManager
     */
    private void closeManager() {
        if (manager != null && manager.isOpen()) {
            try {
                manager.close();
                emf.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            manager = null;
            emf = null;
        }

    }

    /**
     * Get one user by user ID
     */
    public User getUser(String userId) {

        try {

            createManager();

            Query query = manager.createQuery(
                    "FROM User WHERE userId = :userId"
            );

            query.setParameter("userId", userId);

            User user = (User) query.getSingleResult();

            closeManager();

            return user;

        } catch (Exception e) {

            e.printStackTrace();

            closeManager();

        }

        return null;

    }

    /**
     * Insert User
     */
    public boolean insertUser(User user) {

        try {

            createManager();

            manager.getTransaction().begin();

            manager.persist(user);

            manager.getTransaction().commit();

            closeManager();

            return true;

        } catch (Exception e) {

            e.printStackTrace();

            closeManager();

        }

        return false;

    }

    /**
     * Check whether user exists
     */
    public boolean existsUser(String userId) {

        try {

            createManager();

            Query query = manager.createQuery(
                    "SELECT COUNT(u) FROM User u WHERE u.userId = :userId"
            );

            query.setParameter("userId", userId);

            Long count = (Long) query.getSingleResult();

            closeManager();

            return count > 0;

        } catch (Exception e) {

            e.printStackTrace();

            closeManager();

        }

        return false;

    }

}