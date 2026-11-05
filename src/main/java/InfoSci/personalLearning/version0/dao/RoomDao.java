package InfoSci.personalLearning.version0.dao;

import java.time.LocalTime;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

import InfoSci.personalLearning.version0.entity.Room;

public class RoomDao {

    private EntityManagerFactory emf;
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
     * Calculate end time
     *
     * Example:
     * 08:00 + 60 minutes = 09:00
     * 08:30 + 90 minutes = 10:00
     */
    private LocalTime calculateEndTime(LocalTime startTime, int studyTime) {
        if (startTime == null) {
            return null;
        }
        return startTime.plusMinutes(studyTime);
    }

    
    /**
     * Get all rooms
     */
    @SuppressWarnings("unchecked")
    public List<Room> getRoomList() {
        try {
            createManager();
            Query query = manager.createQuery("SELECT r FROM Room r ORDER BY r.startTime");
            List<Room> list = query.getResultList();
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }

    
    /**
     * Get synchronized rooms
     */
    @SuppressWarnings("unchecked")
    public List<Room> getSyncRoomList() {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT r FROM Room r " +
                    "WHERE r.roomType = :roomType " +
                    "ORDER BY r.startTime"
            );
            query.setParameter("roomType", "SYNC");
            List<Room> list = query.getResultList();
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }

    
    /**
     * Get one room
     */
    public Room getRoom(Long roomId) {
        try {
            createManager();
            Room room = manager.find(Room.class, roomId);
            return room;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }
    
    @SuppressWarnings("unchecked")
    public Room getAsyncRoom() {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT r FROM Room r " +
                    "WHERE r.roomType = :roomType " +
                    "ORDER BY r.roomId"
            );
            query.setParameter("roomType", "ASYNC");
            query.setMaxResults(1);
            List<Room> rooms = query.getResultList();
            if (rooms.isEmpty()) {
                return null;
            }
            return rooms.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }

    
    /**
     * Insert Room
     */
    public boolean insertRoom(Room room, int studyTime) {
        try {
            createManager();
            manager.getTransaction().begin();
            // Calculate end time
            room.setEndTime(
                    calculateEndTime(
                            room.getStartTime(),
                            studyTime
                    )
            );
            manager.persist(room);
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
     * Update Room
     */
    public boolean updateRoom(Room room, int studyTime) {
        try {
            createManager();
            manager.getTransaction().begin();
            Room target = manager.find(Room.class,room.getRoomId());
            
            if (target == null) {
                manager.getTransaction().rollback();
                return false;
            }
            target.setRoomName(room.getRoomName());
            target.setRoomType(room.getRoomType());
            target.setStartTime(room.getStartTime());
            target.setEndTime(
                    calculateEndTime(
                            room.getStartTime(),
                            studyTime
                    )
            );
            target.setCapacity(room.getCapacity());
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
     * Delete Room
     */
    public boolean deleteRoom(Long roomId) {
        try {
            createManager();
            manager.getTransaction().begin();
            Room target = manager.find(Room.class,roomId);
            if (target == null) {
                manager.getTransaction().rollback();
                return false;
            }
            manager.remove(target);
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
     * Check whether a synchronized room can currently be joined.
     *
     * User can join:
     * 5 minutes before start time
     */
    public boolean canJoinRoom(Room room) {
        if (room == null) {
            return false;
        }
        if (!"SYNC".equals(room.getRoomType())) {
            return false;
        }
        if (room.getStartTime() == null
                || room.getEndTime() == null) {
            return false;
        }
        LocalTime now = LocalTime.now();
        LocalTime joinStart = room.getStartTime().minusMinutes(5);
        LocalTime joinEnd = room.getStartTime().plusMinutes(180);
//        return !now.isBefore(joinStart)
//                && now.isBefore(joinEnd);
        // Normal join window
        if (joinStart.isBefore(joinEnd)) {
            return !now.isBefore(joinStart)
                    && now.isBefore(joinEnd);
        }

        // Join window crosses midnight
        return !now.isBefore(joinStart)
                || now.isBefore(joinEnd);
    }
}