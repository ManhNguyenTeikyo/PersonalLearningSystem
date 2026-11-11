package InfoSci.personalLearning.version0.dao;

import java.util.Collections;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.User;

/** DAO for study goals. EntityManager instances are method-local and never shared. */
public class StudyGoalDao {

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

    /** Save a goal after attaching the owner to this EntityManager. */
    public boolean save(StudyGoal goal) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            if (goal == null || goal.getUser() == null || goal.getUser().getUserId() == null) {
                return false;
            }
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            User managedUser = manager.find(User.class, goal.getUser().getUserId());
            if (managedUser == null) {
                manager.getTransaction().rollback();
                return false;
            }
            goal.setUser(managedUser);
            manager.persist(goal);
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

    @SuppressWarnings("unchecked")
    public List<StudyGoal> findByUser(User user) {
        if (user == null || user.getUserId() == null) {
            return Collections.emptyList();
        }
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT g FROM StudyGoal g WHERE g.user.userId = :userId ORDER BY g.goalId");
            query.setParameter("userId", user.getUserId());
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            close(emf, manager);
        }
    }

    public StudyGoal findById(int goalId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            return manager.find(StudyGoal.class, goalId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }

    public boolean belongsToUser(int goalId, String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT COUNT(g) FROM StudyGoal g WHERE g.goalId = :goalId AND g.user.userId = :userId");
            query.setParameter("goalId", goalId);
            query.setParameter("userId", userId);
            return ((Number) query.getSingleResult()).longValue() > 0L;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            close(emf, manager);
        }
    }

    /** Delete only an owned goal that is not referenced by study history. */
    public boolean deleteGoal(int goalId, String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            StudyGoal goal = manager.find(StudyGoal.class, goalId);
            if (goal == null || goal.getUser() == null
                    || !userId.equals(goal.getUser().getUserId())) {
                manager.getTransaction().rollback();
                return false;
            }
            Query historyQuery = manager.createQuery(
                    "SELECT COUNT(s) FROM StudySession s WHERE s.goal.goalId = :goalId");
            historyQuery.setParameter("goalId", goalId);
            long historyCount = ((Number) historyQuery.getSingleResult()).longValue();
            if (historyCount > 0L) {
                manager.getTransaction().rollback();
                return false;
            }
            manager.remove(goal);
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
}
