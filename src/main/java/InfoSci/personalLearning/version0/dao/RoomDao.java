package InfoSci.personalLearning.version0.dao;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceUnit;
import javax.persistence.Query;

import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.StudyGoal;

public class RoomDao {

    @PersistenceUnit
    private EntityManagerFactory emf;

    @PersistenceContext(unitName = "Project")
    private EntityManager manager;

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
     * Calculate End Time Example: 08:00 + 60 = 09:00 08:30 + 90 = 10:00
     */
    private String calculateEndTime(String startTime, int studyTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        LocalTime start = LocalTime.parse(startTime, formatter);
        LocalTime end = start.plusMinutes(studyTime);
        return end.format(formatter);
    }

    /**
     * Get all rooms
     */
    @SuppressWarnings("unchecked")
    public List<Room> getRoomList() {
        try {
            createManager();
            Query query = manager.createQuery("FROM Room ORDER BY startTime");
            List<Room> list = query.getResultList();
            closeManager();
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            closeManager();
        }
        return null;
    }

    /**
     * Get one room
     */
    public Room getRoom(Long id) {
        try {
            createManager();
            Room room = manager.find(Room.class, id);
            closeManager();
            return room;
        } catch (Exception e) {
            e.printStackTrace();
            closeManager();
        }
        return null;
    }

    /**
     * Insert Room
     */
    public boolean insertRoom(Room room, int studyTime) {
        try {
            createManager();
            manager.getTransaction().begin();
            room.setCurrentUsers(0);
            if (room.getStatus() == null || room.getStatus().isEmpty()) {
                room.setStatus("募集中");
            }
            room.setEndTime(calculateEndTime(room.getStartTime(), studyTime));
            manager.persist(room);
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
     * Update Room
     */
    public boolean updateRoom(Room room, int studyTime) {
        try {
            createManager();
            manager.getTransaction().begin();
            Room target = manager.find(Room.class, room.getId());
            if (target != null) {
                target.setRoomName(room.getRoomName());
                target.setStartTime(room.getStartTime());
                target.setEndTime(calculateEndTime(room.getStartTime(), studyTime));
                target.setCapacity(room.getCapacity());
                target.setStatus(room.getStatus());
                target.setCurrentUsers(room.getCurrentUsers());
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

    /**
     * Delete Room
     */
    public boolean deleteGoal(int goalId, String userId) {
        try {
            createManager();
            manager.getTransaction().begin();

            StudyGoal goal = manager.find(StudyGoal.class, goalId);

            if (goal != null
                    && goal.getUser() != null
                    && goal.getUser().getUserId().equals(userId)) {
                manager.remove(goal);
            } else {
                manager.getTransaction().rollback();
                closeManager();
                return false;
            }

            manager.getTransaction().commit();
            closeManager();
            return true;

        } catch (Exception e) {
            e.printStackTrace();

            if (manager != null && manager.getTransaction().isActive()) {
                manager.getTransaction().rollback();
            }

            closeManager();
        }

        return false;
    }
}