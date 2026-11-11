package InfoSci.personalLearning.version0.dao;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.StudySession;
import InfoSci.personalLearning.version0.entity.User;

/** DAO for study sessions. EntityManager instances are method-local and never shared. */
public class StudySessionDao {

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

    /**
     * Legacy standalone session creation. Do not call this for room entry or
     * status transitions; those flows must use RoomMemberDao's atomic methods.
     *
     * @deprecated Use RoomMemberDao.joinRoomAndStartSession() for room entry and
     *             RoomMemberDao.changeStatusWithSession() for status transitions.
     */
    @Deprecated
    public StudySession createSession(String userId, Long roomId, int goalId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            User user = manager.find(User.class, userId);
            Room room = manager.find(Room.class, roomId);
            StudyGoal goal = manager.find(StudyGoal.class, goalId);
            if (user == null || room == null || goal == null
                    || goal.getUser() == null
                    || !userId.equals(goal.getUser().getUserId())) {
                manager.getTransaction().rollback();
                return null;
            }
            StudySession studySession = new StudySession();
            studySession.setUser(user);
            studySession.setRoom(room);
            studySession.setGoal(goal);
            studySession.setStartTime(LocalDateTime.now());
            studySession.setEndTime(null);
            studySession.setStudyMinutes(0);
            manager.persist(studySession);
            manager.getTransaction().commit();
            return studySession;
        } catch (Exception e) {
            e.printStackTrace();
            rollback(manager);
            return null;
        } finally {
            close(emf, manager);
        }
    }

    @SuppressWarnings("unchecked")
    public StudySession getActiveSession(String userId, Long roomId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT s FROM StudySession s "
                    + "WHERE s.user.userId = :userId AND s.room.roomId = :roomId "
                    + "AND s.endTime IS NULL ORDER BY s.startTime DESC");
            query.setParameter("userId", userId);
            query.setParameter("roomId", roomId);
            List<StudySession> sessions = query.getResultList();
            return sessions.isEmpty() ? null : sessions.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }

    /** End one session and persist its elapsed whole minutes. */
    public boolean endSession(Long sessionId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            StudySession session = manager.find(StudySession.class, sessionId);
            if (session == null || session.getEndTime() != null) {
                manager.getTransaction().rollback();
                return false;
            }
            LocalDateTime endTime = LocalDateTime.now();
            session.setEndTime(endTime);
            long seconds = Duration.between(session.getStartTime(), endTime).getSeconds();
            session.setStudyMinutes((int) Math.max(0L, seconds / 60L));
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
    public List<StudySession> getSessionsByUser(String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT s FROM StudySession s WHERE s.user.userId = :userId ORDER BY s.startTime DESC");
            query.setParameter("userId", userId);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }

    @SuppressWarnings("unchecked")
    public List<StudySession> getSessionsByGoal(int goalId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT s FROM StudySession s WHERE s.goal.goalId = :goalId ORDER BY s.startTime DESC");
            query.setParameter("goalId", goalId);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }

    public int getTotalStudyMinutes(String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT COALESCE(SUM(s.studyMinutes), 0) FROM StudySession s WHERE s.user.userId = :userId");
            query.setParameter("userId", userId);
            return ((Number) query.getSingleResult()).intValue();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        } finally {
            close(emf, manager);
        }
    }

    @SuppressWarnings("unchecked")
    public Integer getLatestGoalId(String userId, Long roomId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT s.goal.goalId FROM StudySession s "
                    + "WHERE s.user.userId = :userId AND s.room.roomId = :roomId "
                    + "AND s.goal IS NOT NULL ORDER BY s.startTime DESC");
            query.setParameter("userId", userId);
            query.setParameter("roomId", roomId);
            query.setMaxResults(1);
            List<Integer> result = query.getResultList();
            return result.isEmpty() ? null : result.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }
}
