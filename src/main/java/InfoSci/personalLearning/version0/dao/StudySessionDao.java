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

public class StudySessionDao {
    private EntityManagerFactory emf;
    private EntityManager manager;

    /**
     * EntityManagerを作成
     */
    private void createManager() {
        emf = Persistence.createEntityManagerFactory("Project");
        manager = emf.createEntityManager();
    }

    
    /**
     * EntityManagerを閉じる
     */
    private void closeManager() {
        if (manager != null && manager.isOpen()) {
            try {
                manager.close();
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

    
    /**
     * 学習セッションを開始する
     *
     * @param user 学習するユーザー
     * @param room 学習部屋
     * @param goal 学習目標
     * @return 作成されたStudySession
     */
    public StudySession createSession(
            String userId,
            Long roomId,
            int goalId) {

        System.err.println("========== CREATE SESSION START ==========");
        System.err.println("userId = " + userId);
        System.err.println("roomId = " + roomId);
        System.err.println("goalId = " + goalId);

        try {
            createManager();
            System.err.println("EntityManager created.");
            manager.getTransaction().begin();
            System.err.println("Transaction started.");
            User user = manager.find(User.class, userId);
            Room room = manager.find(Room.class, roomId);
            StudyGoal goal = manager.find(StudyGoal.class, goalId);
            System.err.println("user = " + user);
            System.err.println("room = " + room);
            System.err.println("goal = " + goal);
            if (user == null) {
                System.err.println("ERROR: USER IS NULL");
                manager.getTransaction().rollback();
                return null;
            }
            if (room == null) {
                System.err.println("ERROR: ROOM IS NULL");
                manager.getTransaction().rollback();
                return null;
            }
            if (goal == null) {
                System.err.println("ERROR: GOAL IS NULL");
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
            System.err.println("About to persist StudySession.");
            manager.persist(studySession);
            System.err.println("Persist successful.");
            manager.getTransaction().commit();
            System.err.println(
                    "========== CREATE SESSION SUCCESS =========="
                    + " sessionId = "
                    + studySession.getSessionId());
            return studySession;
        } catch (Exception e) {
            System.err.println("========== CREATE SESSION FAILED ==========");
            e.printStackTrace();
            if (manager != null
                    && manager.getTransaction().isActive()) {
                manager.getTransaction().rollback();
            }
            return null;
        } finally {
            closeManager();
            System.err.println("========== CREATE SESSION END ==========");
        }
    }
    
    
    /**
     * 現在進行中の学習セッションを取得する
     *
     * endTimeがNULLのセッションを検索する
     */
    @SuppressWarnings("unchecked")
    public StudySession getActiveSession(
            String userId,
            Long roomId) {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT s " +
                    "FROM StudySession s " +
                    "WHERE s.user.userId = :userId " +
                    "AND s.room.roomId = :roomId " +
                    "AND s.endTime IS NULL " +
                    "ORDER BY s.startTime DESC"
            );
            query.setParameter("userId", userId);
            query.setParameter("roomId", roomId);
            List<StudySession> sessions =
                    query.getResultList();
            if (sessions.isEmpty()) {
                return null;
            }
            return sessions.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }

    /**
     * 学習セッションを終了する
     *
     * startTimeからendTimeまでの時間を計算し、
     * studyMinutesに保存する。
     */
    public boolean endSession(Long sessionId) {
        try {
            createManager();
            manager.getTransaction().begin();
            StudySession session =
                    manager.find(
                            StudySession.class,
                            sessionId
                    );
            if (session == null) {
                manager.getTransaction().rollback();
                return false;
            }
            // すでに終了している場合
            if (session.getEndTime() != null) {
                manager.getTransaction().rollback();
                return false;
            }
            LocalDateTime endTime =
                    LocalDateTime.now();
            session.setEndTime(endTime);
            /*
             * 学習時間を計算
             *
             * 例:
             * 15:00:00 → 15:37:30
             * = 37分30秒
             *
             * 現在は「分」単位で保存するため
             * 37分として保存する。
             */
            long seconds = Duration.between(
                    session.getStartTime(),
                    endTime
            ).getSeconds();

            int studyMinutes =
                    (int) (seconds / 60);
            session.setStudyMinutes(studyMinutes);
            /*
             * sessionはfind()で取得した
             * managed entityなので、
             * 通常はmerge()不要。
             */
            manager.getTransaction().commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            if (manager != null
                    && manager.getTransaction().isActive()) {
                manager.getTransaction().rollback();
            }
            return false;
        } finally {
            closeManager();
        }
    }

    /**
     * ユーザーの学習履歴を取得する
     */
    @SuppressWarnings("unchecked")
    public List<StudySession> getSessionsByUser(
            String userId) {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT s " +
                    "FROM StudySession s " +
                    "WHERE s.user.userId = :userId " +
                    "ORDER BY s.startTime DESC"
            );
            query.setParameter("userId", userId);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }

    /**
     * 特定の学習目標の学習履歴を取得する
     */
    @SuppressWarnings("unchecked")
    public List<StudySession> getSessionsByGoal(
            int goalId) {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT s " +
                    "FROM StudySession s " +
                    "WHERE s.goal.goalId = :goalId " +
                    "ORDER BY s.startTime DESC"
            );
            query.setParameter("goalId", goalId);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }

    /**
     * ユーザーの総学習時間を取得する
     */
    public int getTotalStudyMinutes(
            String userId) {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT COALESCE(SUM(s.studyMinutes), 0) " +
                    "FROM StudySession s " +
                    "WHERE s.user.userId = :userId"
            );
            query.setParameter("userId", userId);
            Number result =
                    (Number) query.getSingleResult();
            return result.intValue();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        } finally {
            closeManager();
        }
    }
    
    @SuppressWarnings("unchecked")
    public Integer getLatestGoalId(String userId, Long roomId) {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT s.goal.goalId " +
                    "FROM StudySession s " +
                    "WHERE s.user.userId = :userId " +
                    "AND s.room.roomId = :roomId " +
                    "AND s.goal IS NOT NULL " +
                    "ORDER BY s.startTime DESC"
            );
            query.setParameter("userId", userId);
            query.setParameter("roomId", roomId);
            query.setMaxResults(1);
            List<Integer> result = query.getResultList();
            if (result.isEmpty()) {
                return null;
            }
            return result.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }
}

