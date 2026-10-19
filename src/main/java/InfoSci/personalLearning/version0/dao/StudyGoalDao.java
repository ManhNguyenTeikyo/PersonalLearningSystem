package InfoSci.personalLearning.version0.dao;

import java.util.Collections;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.User;

public class StudyGoalDao {

    private EntityManagerFactory emf;
    private EntityManager manager;

    private void createManager() {
        emf = Persistence.createEntityManagerFactory("Project");
        manager = emf.createEntityManager();
    }

    private void closeManager() {
        try {
            if (manager != null && manager.isOpen()) {
                manager.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (emf != null && emf.isOpen()) {
                    emf.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            manager = null;
            emf = null;
        }
    }

    private void rollbackIfActive() {
        try {
            if (manager != null && manager.getTransaction() != null
                    && manager.getTransaction().isActive()) {
                manager.getTransaction().rollback();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Save a goal; attach the existing user to this EntityManager first. */
    public boolean save(StudyGoal goal) {
        try {
            createManager();
            manager.getTransaction().begin();

            if (goal == null || goal.getUser() == null) {
                manager.getTransaction().rollback();
                return false;
            }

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
            rollbackIfActive();
            return false;
        } finally {
            closeManager();
        }
    }

    /** Return all goals for the requested user. */
    @SuppressWarnings("unchecked")
    public List<StudyGoal> findByUser(User user) {
        if (user == null || user.getUserId() == null) {
            return Collections.emptyList();
        }
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT g FROM StudyGoal g "
                    + "WHERE g.user.userId = :userId ORDER BY g.goalId");
            query.setParameter("userId", user.getUserId());
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            closeManager();
        }
    }

    /** Find a goal by primary key. */
    public StudyGoal findById(int goalId) {
        try {
            createManager();
            return manager.find(StudyGoal.class, goalId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }

    /** Confirm that a goal belongs to the specified user. */
    public boolean belongsToUser(int goalId, String userId) {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT COUNT(g) FROM StudyGoal g "
                    + "WHERE g.goalId = :goalId AND g.user.userId = :userId");
            query.setParameter("goalId", goalId);
            query.setParameter("userId", userId);
            return ((Number) query.getSingleResult()).longValue() > 0L;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeManager();
        }
    }

    /**
     * Delete only a goal owned by this user and only when no study-session
     * records refer to it. Keeping historical goal references protects history.
     */
    public boolean deleteGoal(int goalId, String userId) {
        try {
            createManager();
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
            rollbackIfActive();
            return false;
        } finally {
            closeManager();
        }
    }
}
