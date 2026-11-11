package InfoSci.personalLearning.version0.dao;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.LockModeType;
import javax.persistence.Persistence;
import javax.persistence.Query;

import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.RoomMember;
import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.StudySession;
import InfoSci.personalLearning.version0.entity.User;

/**
 * Room membership DAO.
 * Every method uses a request-local EntityManager; EntityManager is not thread-safe.
 */
public class RoomMemberDao {

    /** Small detached snapshot used by the live roster endpoint. */
    public static class RoomRosterSnapshot {
        private final boolean roomFound;
        private final boolean active;
        private final boolean ended;
        private final int capacity;
        private final String roomType;
        private final String currentStatus;
        private final List<RoomRosterMember> members;

        public RoomRosterSnapshot(boolean roomFound, boolean active, boolean ended,
                int capacity, String roomType, String currentStatus,
                List<RoomRosterMember> members) {
            this.roomFound = roomFound;
            this.active = active;
            this.ended = ended;
            this.capacity = capacity;
            this.roomType = roomType;
            this.currentStatus = currentStatus;
            this.members = members;
        }

        public boolean isRoomFound() { return roomFound; }
        public boolean isActive() { return active; }
        public boolean isEnded() { return ended; }
        public int getCapacity() { return capacity; }
        public String getRoomType() { return roomType; }
        public String getCurrentStatus() { return currentStatus; }
        public List<RoomRosterMember> getMembers() { return members; }
    }

    public static class RoomRosterMember {
        private final String userId;
        private final String status;

        public RoomRosterMember(String userId, String status) {
            this.userId = userId;
            this.status = status;
        }

        public String getUserId() { return userId; }
        public String getStatus() { return status; }
    }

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

    /** Current membership in the specified room. */
    public boolean isAlreadyJoined(Long roomId, String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT COUNT(rm) FROM RoomMember rm "
                    + "WHERE rm.room.roomId = :roomId "
                    + "AND rm.user.userId = :userId AND rm.leftAt IS NULL");
            query.setParameter("roomId", roomId);
            query.setParameter("userId", userId);
            return ((Number) query.getSingleResult()).longValue() > 0L;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            close(emf, manager);
        }
    }

    /** Whether the user currently belongs to any room (SYNC or ASYNC). */
    public boolean isJoinedAnyRoom(String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT COUNT(rm) FROM RoomMember rm "
                    + "WHERE rm.user.userId = :userId AND rm.leftAt IS NULL");
            query.setParameter("userId", userId);
            return ((Number) query.getSingleResult()).longValue() > 0L;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            close(emf, manager);
        }
    }

    /** Count non-expired memberships in a room. */
    public long countCurrentMembers(Long roomId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT COUNT(rm) FROM RoomMember rm "
                    + "WHERE rm.room.roomId = :roomId AND rm.leftAt IS NULL");
            query.setParameter("roomId", roomId);
            return ((Number) query.getSingleResult()).longValue();
        } catch (Exception e) {
            e.printStackTrace();
            return 0L;
        } finally {
            close(emf, manager);
        }
    }

    /**
     * Membership-only legacy operation. Do not use for normal room entry because
     * it does not create the initial StudySession. Use joinRoomAndStartSession().
     * Locking the user and room rows still protects its membership-only operation.
     *
     * @deprecated Normal SYNC/ASYNC entry must use joinRoomAndStartSession().
     */
    @Deprecated
    public boolean joinRoom(User user, Room room) {
        if (user == null || user.getUserId() == null || room == null || room.getRoomId() == null) {
            return false;
        }
        // Run cleanup in separate transactions before taking the user/room locks.
        expireStaleMembers(60);
        repairDuplicateMemberships();

        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();

            // Locking reads happen before ordinary JPQL reads so concurrent joins
            // cannot reuse an older REPEATABLE_READ snapshot.
            User managedUser = manager.find(User.class, user.getUserId(), LockModeType.PESSIMISTIC_WRITE);
            Room managedRoom = manager.find(Room.class, room.getRoomId(), LockModeType.PESSIMISTIC_WRITE);
            if (managedUser == null || managedRoom == null || managedRoom.getCapacity() <= 0) {
                manager.getTransaction().rollback();
                return false;
            }

            LocalDateTime now = LocalDateTime.now();
            if ("SYNC".equals(managedRoom.getRoomType())
                    && !isWithinSyncJoinWindow(managedRoom, now.toLocalTime())) {
                manager.getTransaction().rollback();
                return false;
            }
            LocalDateTime scheduledEnd = scheduledEndTime(managedRoom, now);
            if (scheduledEnd != null && !now.isBefore(scheduledEnd)) {
                manager.getTransaction().rollback();
                return false;
            }

            Query userCountQuery = manager.createQuery(
                    "SELECT COUNT(rm) FROM RoomMember rm "
                    + "WHERE rm.user.userId = :userId AND rm.leftAt IS NULL");
            userCountQuery.setParameter("userId", managedUser.getUserId());
            long activeRooms = ((Number) userCountQuery.getSingleResult()).longValue();
            if (activeRooms > 0L) {
                manager.getTransaction().rollback();
                return false;
            }

            Query roomCountQuery = manager.createQuery(
                    "SELECT COUNT(rm) FROM RoomMember rm "
                    + "WHERE rm.room.roomId = :roomId AND rm.leftAt IS NULL");
            roomCountQuery.setParameter("roomId", managedRoom.getRoomId());
            long roomMembers = ((Number) roomCountQuery.getSingleResult()).longValue();
            if (roomMembers >= managedRoom.getCapacity()) {
                manager.getTransaction().rollback();
                return false;
            }

            RoomMember member = new RoomMember();
            member.setUser(managedUser);
            member.setRoom(managedRoom);
            member.setJoinedAt(now);
            member.setLastSeenAt(now);
            member.setLeftAt(null);
            member.setStatus("STUDYING");
            manager.persist(member);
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

    /**
     * Atomically creates the room membership and the first study session.
     * The membership, goal ownership check, capacity check and session insert
     * share one EntityManager and one database transaction.
     */
    public boolean joinRoomAndStartSession(User user, Room room, int goalId) {
        if (user == null || user.getUserId() == null || room == null
                || room.getRoomId() == null || goalId <= 0) {
            return false;
        }

        // Remove expired memberships before taking the locks used by this transaction.
        expireStaleMembers(60);
        repairDuplicateMemberships();

        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();

            // Keep the same lock order (User -> Room) as the membership-only join path.
            User managedUser = manager.find(User.class, user.getUserId(),
                    LockModeType.PESSIMISTIC_WRITE);
            Room managedRoom = manager.find(Room.class, room.getRoomId(),
                    LockModeType.PESSIMISTIC_WRITE);
            StudyGoal managedGoal = manager.find(StudyGoal.class, goalId,
                    LockModeType.PESSIMISTIC_READ);

            if (managedUser == null || managedRoom == null || managedGoal == null
                    || managedRoom.getCapacity() <= 0
                    || managedGoal.getUser() == null
                    || !managedUser.getUserId().equals(managedGoal.getUser().getUserId())) {
                manager.getTransaction().rollback();
                return false;
            }

            LocalDateTime now = LocalDateTime.now();
            if ("SYNC".equals(managedRoom.getRoomType())
                    && !isWithinSyncJoinWindow(managedRoom, now.toLocalTime())) {
                manager.getTransaction().rollback();
                return false;
            }
            LocalDateTime scheduledEnd = scheduledEndTime(managedRoom, now);
            if (scheduledEnd != null && !now.isBefore(scheduledEnd)) {
                manager.getTransaction().rollback();
                return false;
            }

            Query userCountQuery = manager.createQuery(
                    "SELECT COUNT(rm) FROM RoomMember rm "
                    + "WHERE rm.user.userId = :userId AND rm.leftAt IS NULL");
            userCountQuery.setParameter("userId", managedUser.getUserId());
            long activeRooms = ((Number) userCountQuery.getSingleResult()).longValue();
            if (activeRooms > 0L) {
                manager.getTransaction().rollback();
                return false;
            }

            Query roomCountQuery = manager.createQuery(
                    "SELECT COUNT(rm) FROM RoomMember rm "
                    + "WHERE rm.room.roomId = :roomId AND rm.leftAt IS NULL");
            roomCountQuery.setParameter("roomId", managedRoom.getRoomId());
            long roomMembers = ((Number) roomCountQuery.getSingleResult()).longValue();
            if (roomMembers >= managedRoom.getCapacity()) {
                manager.getTransaction().rollback();
                return false;
            }

            RoomMember member = new RoomMember();
            member.setUser(managedUser);
            member.setRoom(managedRoom);
            member.setJoinedAt(now);
            member.setLastSeenAt(now);
            member.setLeftAt(null);
            member.setStatus("STUDYING");
            manager.persist(member);

            StudySession studySession = new StudySession();
            studySession.setUser(managedUser);
            studySession.setRoom(managedRoom);
            studySession.setGoal(managedGoal);
            studySession.setStartTime(now);
            studySession.setEndTime(null);
            studySession.setStudyMinutes(0);
            manager.persist(studySession);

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

    /**
     * Atomically changes a member's STUDYING/BREAK state and closes or creates
     * the corresponding StudySession in the same database transaction.
     */
    @SuppressWarnings("unchecked")
    public boolean changeStatusWithSession(Long roomId, String userId, String newStatus) {
        if (roomId == null || userId == null
                || (!"STUDYING".equals(newStatus) && !"BREAK".equals(newStatus))) {
            return false;
        }

        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();

            // Serialize state changes and use the same lock order as room entry.
            User managedUser = manager.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
            Room managedRoom = manager.find(Room.class, roomId, LockModeType.PESSIMISTIC_WRITE);
            if (managedUser == null || managedRoom == null) {
                manager.getTransaction().rollback();
                return false;
            }

            Query memberQuery = manager.createQuery(
                    "SELECT rm FROM RoomMember rm "
                    + "WHERE rm.room.roomId = :roomId AND rm.user.userId = :userId "
                    + "AND rm.leftAt IS NULL");
            memberQuery.setParameter("roomId", roomId);
            memberQuery.setParameter("userId", userId);
            memberQuery.setLockMode(LockModeType.PESSIMISTIC_WRITE);
            List<RoomMember> members = memberQuery.getResultList();
            if (members.isEmpty()) {
                manager.getTransaction().rollback();
                return false;
            }

            RoomMember member = members.get(0);
            String currentStatus = member.getStatus();
            if (newStatus.equals(currentStatus)) {
                member.setLastSeenAt(LocalDateTime.now());
                manager.getTransaction().commit();
                return true;
            }
            if (!"STUDYING".equals(currentStatus) && !"BREAK".equals(currentStatus)) {
                manager.getTransaction().rollback();
                return false;
            }

            LocalDateTime now = LocalDateTime.now();
            LocalDateTime scheduledEnd = scheduledEndTime(member);
            if (scheduledEnd != null && !now.isBefore(scheduledEnd)) {
                member.setLeftAt(scheduledEnd);
                closeOpenSessions(manager, userId, roomId, scheduledEnd);
                manager.getTransaction().commit();
                return false;
            }

            Query activeQuery = manager.createQuery(
                    "SELECT s FROM StudySession s WHERE s.user.userId = :userId "
                    + "AND s.room.roomId = :roomId AND s.endTime IS NULL "
                    + "ORDER BY s.startTime DESC");
            activeQuery.setParameter("userId", userId);
            activeQuery.setParameter("roomId", roomId);
            activeQuery.setLockMode(LockModeType.PESSIMISTIC_WRITE);
            List<StudySession> activeSessions = activeQuery.getResultList();

            if ("STUDYING".equals(currentStatus) && "BREAK".equals(newStatus)) {
                // A STUDYING member must have an active session; otherwise keep
                // the previous state rather than committing a split/inconsistent state.
                if (activeSessions.isEmpty()) {
                    manager.getTransaction().rollback();
                    return false;
                }
                for (StudySession activeSession : activeSessions) {
                    finishSession(activeSession, now);
                }
                member.setStatus("BREAK");
                member.setLastSeenAt(now);
                manager.getTransaction().commit();
                return true;
            }

            if ("BREAK".equals(currentStatus) && "STUDYING".equals(newStatus)) {
                // BREAK members must not retain an active session.
                if (!activeSessions.isEmpty()) {
                    manager.getTransaction().rollback();
                    return false;
                }

                Query latestGoalQuery = manager.createQuery(
                        "SELECT s.goal FROM StudySession s "
                        + "WHERE s.user.userId = :userId AND s.room.roomId = :roomId "
                        + "AND s.goal IS NOT NULL ORDER BY s.startTime DESC");
                latestGoalQuery.setParameter("userId", userId);
                latestGoalQuery.setParameter("roomId", roomId);
                latestGoalQuery.setMaxResults(1);
                List<StudyGoal> goals = latestGoalQuery.getResultList();
                if (goals.isEmpty()) {
                    manager.getTransaction().rollback();
                    return false;
                }

                StudyGoal goal = manager.find(StudyGoal.class,
                        goals.get(0).getGoalId(), LockModeType.PESSIMISTIC_READ);
                if (goal == null || goal.getUser() == null
                        || !userId.equals(goal.getUser().getUserId())) {
                    manager.getTransaction().rollback();
                    return false;
                }

                StudySession newSession = new StudySession();
                newSession.setUser(managedUser);
                newSession.setRoom(managedRoom);
                newSession.setGoal(goal);
                newSession.setStartTime(now);
                newSession.setEndTime(null);
                newSession.setStudyMinutes(0);
                manager.persist(newSession);

                member.setStatus("STUDYING");
                member.setLastSeenAt(now);
                manager.getTransaction().commit();
                return true;
            }

            manager.getTransaction().rollback();
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            rollback(manager);
            return false;
        } finally {
            close(emf, manager);
        }
    }

    private void finishSession(StudySession session, LocalDateTime endTime) {
        LocalDateTime safeEnd = endTime;
        if (session.getStartTime() != null && safeEnd.isBefore(session.getStartTime())) {
            safeEnd = session.getStartTime();
        }
        session.setEndTime(safeEnd);
        long seconds = session.getStartTime() == null ? 0L
                : Duration.between(session.getStartTime(), safeEnd).getSeconds();
        session.setStudyMinutes((int) Math.max(0L, seconds / 60L));
    }

    /**
     * Update heartbeat only for a live membership. Returns false for expired,
     * non-member, or ended SYNC room.
     */
    public boolean heartbeat(Long roomId, String userId) {
        if (roomId == null || userId == null) {
            return false;
        }
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            LocalDateTime now = LocalDateTime.now();
            Query query = manager.createQuery(
                    "SELECT rm FROM RoomMember rm WHERE rm.room.roomId = :roomId "
                    + "AND rm.user.userId = :userId AND rm.leftAt IS NULL");
            query.setParameter("roomId", roomId);
            query.setParameter("userId", userId);
            query.setLockMode(LockModeType.PESSIMISTIC_WRITE);
            @SuppressWarnings("unchecked")
            List<RoomMember> members = query.getResultList();
            if (members.isEmpty()) {
                manager.getTransaction().commit();
                return false;
            }

            RoomMember member = members.get(0);
            LocalDateTime cutoff = now.minusSeconds(60);
            LocalDateTime scheduledEnd = scheduledEndTime(member);
            boolean timedOut = member.getLastSeenAt() == null
                    || !member.getLastSeenAt().isAfter(cutoff);
            boolean roomEnded = scheduledEnd != null && !now.isBefore(scheduledEnd);
            if (timedOut || roomEnded) {
                LocalDateTime leaveTime = roomEnded ? scheduledEnd
                        : member.getLastSeenAt() == null ? now : member.getLastSeenAt().plusSeconds(60);
                member.setLeftAt(leaveTime);
                if (!hasActiveMembership(manager, userId, roomId)) {
                    closeOpenSessions(manager, userId, roomId, leaveTime);
                }
                manager.getTransaction().commit();
                return false;
            }

            member.setLastSeenAt(now);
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

    /** Mark timed-out members and members of ended SYNC rooms as left. */
    public int expireStaleMembers(int timeoutSeconds) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            int expired = expireInTransaction(manager, LocalDateTime.now(), timeoutSeconds);
            manager.getTransaction().commit();
            return expired;
        } catch (Exception e) {
            e.printStackTrace();
            rollback(manager);
            return 0;
        } finally {
            close(emf, manager);
        }
    }

    @SuppressWarnings("unchecked")
    private int expireInTransaction(EntityManager manager, LocalDateTime now, int timeoutSeconds) {
        LocalDateTime cutoff = now.minusSeconds(timeoutSeconds);
        Query query = manager.createQuery(
                "SELECT rm FROM RoomMember rm WHERE rm.leftAt IS NULL "
                + "ORDER BY rm.room.roomId, rm.joinedAt");
        query.setLockMode(LockModeType.PESSIMISTIC_WRITE);
        List<RoomMember> activeMembers = query.getResultList();
        int expiredCount = 0;
        for (RoomMember member : activeMembers) {
            LocalDateTime scheduledEnd = scheduledEndTime(member);
            boolean timedOut = member.getLastSeenAt() == null
                    || !member.getLastSeenAt().isAfter(cutoff);
            boolean roomEnded = scheduledEnd != null && !now.isBefore(scheduledEnd);
            if (!timedOut && !roomEnded) {
                continue;
            }

            LocalDateTime leaveTime;
            if (roomEnded) {
                leaveTime = scheduledEnd;
            } else if (member.getLastSeenAt() != null) {
                leaveTime = member.getLastSeenAt().plusSeconds(timeoutSeconds);
            } else {
                leaveTime = now;
            }
            if (member.getJoinedAt() != null && leaveTime.isBefore(member.getJoinedAt())) {
                leaveTime = member.getJoinedAt();
            }
            member.setLeftAt(leaveTime);
            Room room = member.getRoom();
            if (room != null && !hasActiveMembership(manager,
                    member.getUser().getUserId(), room.getRoomId())) {
                closeOpenSessions(manager, member.getUser().getUserId(), room.getRoomId(), leaveTime);
            }
            expiredCount++;
        }
        return expiredCount;
    }

    /** SYNC rooms can be joined only during the five minutes before start. */
    private boolean isWithinSyncJoinWindow(Room room, LocalTime now) {
        if (room == null || room.getStartTime() == null || now == null) {
            return false;
        }
        LocalTime joinStart = room.getStartTime().minusMinutes(5);
        LocalTime joinEnd = room.getStartTime();
        if (joinStart.isBefore(joinEnd)) {
            return !now.isBefore(joinStart) && now.isBefore(joinEnd);
        }
        return !now.isBefore(joinStart) || now.isBefore(joinEnd);
    }

    /** Determine the scheduled end instant from room times and this membership's join date. */
    private LocalDateTime scheduledEndTime(RoomMember member) {
        if (member == null || member.getRoom() == null || member.getJoinedAt() == null) {
            return null;
        }
        return scheduledEndTime(member.getRoom(), member.getJoinedAt());
    }

    private LocalDateTime scheduledEndTime(Room room, LocalDateTime joinedAt) {
        if (room == null || !"SYNC".equals(room.getRoomType())
                || room.getStartTime() == null || room.getEndTime() == null || joinedAt == null) {
            return null;
        }

        LocalTime startTime = room.getStartTime();
        LocalTime endTime = room.getEndTime();
        LocalDate joinedDate = joinedAt.toLocalDate();
        LocalTime joinedTime = joinedAt.toLocalTime();

        LocalDate endDate = joinedDate;
        if (!endTime.isAfter(startTime)) {
            // The room itself crosses midnight. A join at/after endTime belongs
            // to the session that started on the previous date.
            if (!joinedTime.isBefore(endTime)) {
                endDate = joinedDate.plusDays(1);
            }
        } else {
            // A start near 00:00 has a five-minute pre-start window on the
            // previous calendar date (e.g. 23:55 for a 00:00 start).
            LocalTime joinStart = startTime.minusMinutes(5);
            if (joinStart.isAfter(startTime) && !joinedTime.isBefore(joinStart)) {
                endDate = joinedDate.plusDays(1);
            }
        }
        return endDate.atTime(endTime);
    }

    /** Repair duplicate active memberships left by versions before the one-room rule. */
    @SuppressWarnings("unchecked")
    public int repairDuplicateMemberships() {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            Query query = manager.createQuery(
                    "SELECT rm FROM RoomMember rm WHERE rm.leftAt IS NULL "
                    + "ORDER BY rm.user.userId, rm.joinedAt DESC, rm.roomMemberId DESC");
            List<RoomMember> activeMembers = query.getResultList();
            Map<String, Long> keptRoomByUser = new HashMap<String, Long>();
            LocalDateTime now = LocalDateTime.now();
            int closed = 0;
            for (RoomMember member : activeMembers) {
                String userId = member.getUser().getUserId();
                Long roomId = member.getRoom().getRoomId();
                if (!keptRoomByUser.containsKey(userId)) {
                    keptRoomByUser.put(userId, roomId);
                    continue;
                }
                member.setLeftAt(now);
                Long keptRoomId = keptRoomByUser.get(userId);
                // Duplicate rows in the same room must not terminate that room's session.
                if (keptRoomId == null || !keptRoomId.equals(roomId)) {
                    closeOpenSessions(manager, userId, roomId, now);
                }
                closed++;
            }
            manager.getTransaction().commit();
            return closed;
        } catch (Exception e) {
            e.printStackTrace();
            rollback(manager);
            return 0;
        } finally {
            close(emf, manager);
        }
    }

    private boolean hasActiveMembership(EntityManager manager, String userId, Long roomId) {
        Query query = manager.createQuery(
                "SELECT COUNT(rm) FROM RoomMember rm WHERE rm.user.userId = :userId "
                + "AND rm.room.roomId = :roomId AND rm.leftAt IS NULL");
        query.setParameter("userId", userId);
        query.setParameter("roomId", roomId);
        return ((Number) query.getSingleResult()).longValue() > 0L;
    }

    @SuppressWarnings("unchecked")
    private void closeOpenSessions(EntityManager manager, String userId, Long roomId,
            LocalDateTime endTime) {
        if (userId == null) {
            return;
        }
        String jpql = "SELECT s FROM StudySession s WHERE s.user.userId = :userId "
                + "AND s.endTime IS NULL";
        if (roomId != null) {
            jpql += " AND s.room.roomId = :roomId";
        }
        Query query = manager.createQuery(jpql);
        query.setParameter("userId", userId);
        if (roomId != null) {
            query.setParameter("roomId", roomId);
        }
        List<StudySession> sessions = query.getResultList();
        for (StudySession studySession : sessions) {
            LocalDateTime safeEnd = endTime;
            if (studySession.getStartTime() != null && safeEnd.isBefore(studySession.getStartTime())) {
                safeEnd = studySession.getStartTime();
            }
            studySession.setEndTime(safeEnd);
            long seconds = studySession.getStartTime() == null ? 0L
                    : Duration.between(studySession.getStartTime(), safeEnd).getSeconds();
            studySession.setStudyMinutes((int) Math.max(0L, seconds / 60L));
        }
    }

    /**
     * Read the room, the caller's membership, and the visible roster in one transaction.
     * Expiry is applied first so a timed-out caller cannot read other members.
     */
    @SuppressWarnings("unchecked")
    public RoomRosterSnapshot getRoomRosterSnapshot(Long roomId, String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            LocalDateTime now = LocalDateTime.now();
            expireInTransaction(manager, now, 60);

            Room room = manager.find(Room.class, roomId);
            if (room == null) {
                manager.getTransaction().commit();
                return new RoomRosterSnapshot(false, false, false, 0, null, null,
                        Collections.<RoomRosterMember>emptyList());
            }

            // expireInTransaction() evaluates the caller's scheduled end using
            // joinedAt, which correctly handles overnight rooms and the pre-start
            // join window. Do not infer "ended" from LocalTime alone here.
            Query membersQuery = manager.createQuery(
                    "SELECT rm FROM RoomMember rm WHERE rm.room.roomId = :roomId "
                    + "AND rm.leftAt IS NULL ORDER BY rm.joinedAt");
            membersQuery.setParameter("roomId", roomId);
            List<RoomMember> currentMembers = membersQuery.getResultList();
            String currentStatus = null;
            List<RoomRosterMember> roster = new java.util.ArrayList<RoomRosterMember>();
            for (RoomMember member : currentMembers) {
                String memberUserId = member.getUser().getUserId();
                if (userId.equals(memberUserId)) {
                    currentStatus = member.getStatus();
                }
                roster.add(new RoomRosterMember(memberUserId, member.getStatus()));
            }

            boolean active = currentStatus != null;
            manager.getTransaction().commit();
            if (!active) {
                return new RoomRosterSnapshot(true, false, false, room.getCapacity(),
                        room.getRoomType(), null, Collections.<RoomRosterMember>emptyList());
            }
            return new RoomRosterSnapshot(true, true, false, room.getCapacity(),
                    room.getRoomType(), currentStatus, roster);
        } catch (Exception e) {
            e.printStackTrace();
            rollback(manager);
            return null;
        } finally {
            close(emf, manager);
        }
    }

    /** Get current members; expiry is applied by the scheduler or snapshot endpoint. */
    @SuppressWarnings("unchecked")
    public List<RoomMember> getCurrentMembers(Long roomId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT rm FROM RoomMember rm WHERE rm.room.roomId = :roomId "
                    + "AND rm.leftAt IS NULL ORDER BY rm.joinedAt");
            query.setParameter("roomId", roomId);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            close(emf, manager);
        }
    }

    /** Change status only for the authenticated user's active membership. */
    public boolean updateStatus(Long roomId, String userId, String status) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            Query query = manager.createQuery(
                    "SELECT rm FROM RoomMember rm WHERE rm.room.roomId = :roomId "
                    + "AND rm.user.userId = :userId AND rm.leftAt IS NULL");
            query.setParameter("roomId", roomId);
            query.setParameter("userId", userId);
            query.setLockMode(LockModeType.PESSIMISTIC_WRITE);
            @SuppressWarnings("unchecked")
            List<RoomMember> members = query.getResultList();
            if (members.isEmpty()) {
                manager.getTransaction().rollback();
                return false;
            }
            RoomMember member = members.get(0);
            member.setStatus(status);
            member.setLastSeenAt(LocalDateTime.now());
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

    public String getCurrentStatus(Long roomId, String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            Query query = manager.createQuery(
                    "SELECT rm.status FROM RoomMember rm WHERE rm.room.roomId = :roomId "
                    + "AND rm.user.userId = :userId AND rm.leftAt IS NULL");
            query.setParameter("roomId", roomId);
            query.setParameter("userId", userId);
            List<?> statuses = query.getResultList();
            return statuses.isEmpty() ? null : (String) statuses.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            close(emf, manager);
        }
    }

    /** Leave the specified room and close any running study session (BREAK is safe). */
    public boolean leaveRoom(Long roomId, String userId) {
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            // Preserve the exact scheduled end/timeout instant even when a leave
            // request races the periodic maintenance job.
            expireInTransaction(manager, LocalDateTime.now(), 60);
            Query query = manager.createQuery(
                    "SELECT rm FROM RoomMember rm WHERE rm.room.roomId = :roomId "
                    + "AND rm.user.userId = :userId AND rm.leftAt IS NULL");
            query.setParameter("roomId", roomId);
            query.setParameter("userId", userId);
            @SuppressWarnings("unchecked")
            List<RoomMember> members = query.getResultList();
            if (members.isEmpty()) {
                manager.getTransaction().rollback();
                return false;
            }
            LocalDateTime now = LocalDateTime.now();
            for (RoomMember member : members) {
                member.setLeftAt(now);
            }
            closeOpenSessions(manager, userId, roomId, now);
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

    /** Logout cleanup: leave all active rooms and close all unfinished sessions. */
    public void leaveAllRoomsForUser(String userId) {
        if (userId == null) {
            return;
        }
        EntityManagerFactory emf = null;
        EntityManager manager = null;
        try {
            emf = openFactory();
            manager = emf.createEntityManager();
            manager.getTransaction().begin();
            LocalDateTime now = LocalDateTime.now();
            expireInTransaction(manager, now, 60);
            Query query = manager.createQuery(
                    "SELECT rm FROM RoomMember rm WHERE rm.user.userId = :userId "
                    + "AND rm.leftAt IS NULL");
            query.setParameter("userId", userId);
            @SuppressWarnings("unchecked")
            List<RoomMember> members = query.getResultList();
            for (RoomMember member : members) {
                member.setLeftAt(now);
            }
            closeOpenSessions(manager, userId, null, now);
            manager.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
            rollback(manager);
        } finally {
            close(emf, manager);
        }
    }
}
