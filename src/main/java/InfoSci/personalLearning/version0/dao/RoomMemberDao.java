package InfoSci.personalLearning.version0.dao;

import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.RoomMember;
import InfoSci.personalLearning.version0.entity.User;

public class RoomMemberDao {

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
     * Check whether the user is currently inside the room
     */
    public boolean isAlreadyJoined(Long roomId, String userId) {

        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT COUNT(rm) " +
                    "FROM RoomMember rm " +
                    "WHERE rm.room.roomId = :roomId " +
                    "AND rm.user.userId = :userId " +
                    "AND rm.leftAt IS NULL"
            );
            query.setParameter("roomId", roomId);
            query.setParameter("userId", userId);
            Long count = (Long) query.getSingleResult();
            return count > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeManager();
        }
    }

    
    /**
     * Count current members
     */
    public long countCurrentMembers(Long roomId) {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT COUNT(rm) " +
                    "FROM RoomMember rm " +
                    "WHERE rm.room.roomId = :roomId " +
                    "AND rm.leftAt IS NULL"
            );
            query.setParameter("roomId", roomId);
            return (Long) query.getSingleResult();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        } finally {
            closeManager();
        }
    }

    /**
     * Join a room
     */
    public boolean joinRoom(User user, Room room) {
        try {
            createManager();

            // =========================
            // Check duplicate membership
            // =========================
            Query query = manager.createQuery(
                    "SELECT COUNT(rm) " +
                    "FROM RoomMember rm " +
                    "WHERE rm.room.roomId = :roomId " +
                    "AND rm.user.userId = :userId " +
                    "AND rm.leftAt IS NULL"
            );
            query.setParameter("roomId",room.getRoomId());
            query.setParameter("userId",user.getUserId());
            Long count = (Long) query.getSingleResult();

            if (count > 0) {
                return false;
            }


            // =========================
            // Insert membership
            // =========================
            manager.getTransaction().begin();
            RoomMember member = new RoomMember();
            member.setUser(user);
            member.setRoom(room);
            member.setJoinedAt(LocalDateTime.now());
            member.setLeftAt(null);
            member.setStatus("STUDYING");
            manager.persist(member);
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
     * Get current members of a room
     */
    @SuppressWarnings("unchecked")
    public List<RoomMember> getCurrentMembers(Long roomId) {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT rm FROM RoomMember rm " +
                    "WHERE rm.room.roomId = :roomId " +
                    "AND rm.leftAt IS NULL " +
                    "ORDER BY rm.joinedAt"
            );
            query.setParameter("roomId", roomId);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }
    
    
    /**
     * Change study status
     *
     * STUDYING / BREAK
     */
    @SuppressWarnings("unchecked")
    public boolean updateStatus(
            Long roomId,
            String userId,
            String status) {
        try {
            createManager();
            manager.getTransaction().begin();
            Query query = manager.createQuery(
                    "SELECT rm FROM RoomMember rm " +
                    "WHERE rm.room.roomId = :roomId " +
                    "AND rm.user.userId = :userId " +
                    "AND rm.leftAt IS NULL"
            );
            query.setParameter("roomId", roomId);
            query.setParameter("userId", userId);
            List<RoomMember> members = query.getResultList();
            if (members.isEmpty()) {
                manager.getTransaction().rollback();
                return false;
            }
            RoomMember member = members.get(0);
            member.setStatus(status);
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
    
    @SuppressWarnings("unchecked")
    public String getCurrentStatus(Long roomId, String userId) {
        try {
            createManager();
            Query query = manager.createQuery(
                    "SELECT rm.status " +
                    "FROM RoomMember rm " +
                    "WHERE rm.room.roomId = :roomId " +
                    "AND rm.user.userId = :userId " +
                    "AND rm.leftAt IS NULL"
            );
            query.setParameter("roomId", roomId);
            query.setParameter("userId", userId);
            List<String> statuses = query.getResultList();
            if (statuses.isEmpty()) {
                return null;
            }
            return statuses.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeManager();
        }
    }

    
    /**
     * Leave a room
     */
    @SuppressWarnings("unchecked")
    public boolean leaveRoom(
            Long roomId,
            String userId) {
        try {
            createManager();
            manager.getTransaction().begin();
            Query query = manager.createQuery(
                    "SELECT rm FROM RoomMember rm " +
                    "WHERE rm.room.roomId = :roomId " +
                    "AND rm.user.userId = :userId " +
                    "AND rm.leftAt IS NULL"
            );
            query.setParameter("roomId", roomId);
            query.setParameter("userId", userId);
            List<RoomMember> members = query.getResultList();
            if (members.isEmpty()) {
                manager.getTransaction().rollback();
                return false;
            }
            RoomMember member = members.get(0);
            member.setLeftAt(LocalDateTime.now());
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
}