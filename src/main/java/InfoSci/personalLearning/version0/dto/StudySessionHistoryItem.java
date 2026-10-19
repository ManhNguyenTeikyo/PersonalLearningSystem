package InfoSci.personalLearning.version0.dto;

/** 表示用に整形した学習履歴の1行 */
public class StudySessionHistoryItem {
    private final String startedAt;
    private final String goalName;
    private final String roomName;
    private final String duration;
    private final String status;

    public StudySessionHistoryItem(
            String startedAt,
            String goalName,
            String roomName,
            String duration,
            String status) {
        this.startedAt = startedAt;
        this.goalName = goalName;
        this.roomName = roomName;
        this.duration = duration;
        this.status = status;
    }

    public String getStartedAt() { return startedAt; }
    public String getGoalName() { return goalName; }
    public String getRoomName() { return roomName; }
    public String getDuration() { return duration; }
    public String getStatus() { return status; }
}
