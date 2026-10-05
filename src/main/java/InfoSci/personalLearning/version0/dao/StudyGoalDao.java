package InfoSci.personalLearning.version0.dao;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceUnit;
import javax.persistence.Query;

import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.User;

public class StudyGoalDao {

    @PersistenceUnit
    private EntityManagerFactory emf;

    @PersistenceContext(unitName = "Project")
    private EntityManager manager;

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

    // 学習目標を追加
    public void save(StudyGoal goal) {
        try {
            createManager();
            manager.getTransaction().begin();
            manager.persist(goal);
            manager.getTransaction().commit();
            closeManager();
            return;
        } catch (Exception e) {
            e.printStackTrace();
            closeManager();
        }
        return;
    }

    // 特定ユーザーの学習目標を一覧取得
    @SuppressWarnings("unchecked")
    public List<StudyGoal> findByUser(User user) {
        try {
            createManager();
            Query query = manager.createQuery ("SELECT g FROM StudyGoal g WHERE g.user = :user ORDER BY g.goalId",StudyGoal.class);       
            List<StudyGoal> list = query.getResultList();
            closeManager();
            return list;
        }catch(Exception e) {
            e.printStackTrace();
            closeManager();
        }
        return null;
    }

    // 学習目標を削除（ユーザー本人の目標に限定）
    public boolean deleteGoal(int goalId, String userId) {
        try {
            createManager();
            manager.getTransaction().begin();
            User user = manager.find(User.class, userId);
            if (user != null) {
                manager.remove(user);
            }
            manager.getTransaction().commit();
            closeManager();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            closeManager();
        }
        return false;
        
    }
}
