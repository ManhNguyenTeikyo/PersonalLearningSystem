package InfoSci.personalLearning.version0.controller;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import InfoSci.personalLearning.version0.dao.RoomMemberDao;

/** Periodically releases disconnected users and closes ended SYNC rooms. */
@Component
public class RoomMaintenanceScheduler {
    private final RoomMemberDao roomMemberDao = new RoomMemberDao();

    /** Heartbeats arrive every 15 seconds; a 5-second sweep enforces the 60-second lease. */
    @Scheduled(fixedDelay = 5000L, initialDelay = 5000L)
    public void releaseExpiredMembers() {
        roomMemberDao.expireStaleMembers(60);
    }

    /** Legacy duplicate rows are repaired occasionally; new joins are serialized. */
    @Scheduled(fixedDelay = 60000L, initialDelay = 7000L)
    public void repairLegacyDuplicateMemberships() {
        roomMemberDao.repairDuplicateMemberships();
    }
}
