package InfoSci.personalLearning.version0.dao;

import java.time.LocalTime;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

import InfoSci.personalLearning.version0.entity.Room;

/** DAO for rooms. EntityManager instances are method-local and never shared. */
public class RoomDao {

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

    private LocalTime calculateEndTime(LocalTime startTime, int studyTime) {
        return startTime == null ? null : startTime.plusMinutes(studyTime);
    }

    @SuppressWarnings("unchecked")
    public List<Room> getRoomList() {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            return manager.createQuery("SELECT r FROM Room r ORDER BY r.startTime")
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }

    @SuppressWarnings("unchecked")
    public List<Room> getSyncRoomList() {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT r FROM Room r WHERE r.roomType = :roomType ORDER BY r.startTime");
            query.setParameter("roomType", "SYNC");
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }

    public Room getRoom(Long roomId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            return manager.find(Room.class, roomId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }

    @SuppressWarnings("unchecked")
    public Room getAsyncRoom() {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT r FROM Room r WHERE r.roomType = :roomType ORDER BY r.roomId");
            query.setParameter("roomType", "ASYNC");
            query.setMaxResults(1);
            List<Room> rooms = query.getResultList();
            return rooms.isEmpty() ? null : rooms.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }

    public boolean insertRoom(Room room, int studyTime) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            room.setEndTime(calculateEndTime(room.getStartTime(), studyTime));
            manager.persist(room);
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

    public boolean updateRoom(Room room, int studyTime) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            Room target = manager.find(Room.class, room.getRoomId());
            if (target == null) {
                manager.getTransaction().rollback();
                return false;
            }
            target.setRoomName(room.getRoomName());
            target.setRoomType(room.getRoomType());
            target.setStartTime(room.getStartTime());
            target.setEndTime(calculateEndTime(room.getStartTime(), studyTime));
            target.setCapacity(room.getCapacity());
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

    public boolean deleteRoom(Long roomId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            Room target = manager.find(Room.class, roomId);
            if (target == null) {
                manager.getTransaction().rollback();
                return false;
            }
            manager.remove(target);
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

    /** User can join a SYNC room only during the five minutes before its start. */
    public boolean canJoinRoom(Room room) {
        if (room == null || !"SYNC".equals(room.getRoomType())
                || room.getStartTime() == null || room.getEndTime() == null) {
            return false;
        }
        LocalTime now = LocalTime.now();
        LocalTime joinStart = room.getStartTime().minusMinutes(5);
        LocalTime joinEnd = room.getStartTime();
        if (joinStart.isBefore(joinEnd)) {
            return !now.isBefore(joinStart) && now.isBefore(joinEnd);
        }
        return !now.isBefore(joinStart) || now.isBefore(joinEnd);
    }
}
