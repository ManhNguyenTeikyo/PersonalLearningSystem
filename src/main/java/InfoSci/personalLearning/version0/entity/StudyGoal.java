package InfoSci.personalLearning.version0.entity;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "goal")
public class StudyGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goal_id")
    private int goalId;

    @Column(name = "goal_name", nullable = false, length = 255)
    private String goalName;

    @Column(name = "study_minutes", nullable = false)
    private int studyMinutes;

    // Optional completion deadline; separate from the amount of focused study time.
    @Column(name = "target_date")
    private LocalDate targetDate;

    // ユーザーとの多対一の関連付け
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public StudyGoal() {
    }

    public StudyGoal(String goalName, int studyMinutes, User user) {
        this(goalName, studyMinutes, null, user);
    }

    public StudyGoal(String goalName, int studyMinutes, LocalDate targetDate, User user) {
        this.goalName = goalName;
        this.studyMinutes = studyMinutes;
        this.targetDate = targetDate;
        this.user = user;
    }

    public int getGoalId() {
        return goalId;
    }

    public void setGoalId(int goalId) {
        this.goalId = goalId;
    }

    public String getGoalName() {
        return goalName;
    }

    public void setGoalName(String goalName) {
        this.goalName = goalName;
    }

    public int getStudyMinutes() {
        return studyMinutes;
    }

    public void setStudyMinutes(int studyMinutes) {
        this.studyMinutes = studyMinutes;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    /** Human-readable planned effort while preserving study-minute progress math. */
    @Transient
    public String getStudyDurationLabel() {
        if (studyMinutes < 60) {
            return studyMinutes + "分";
        }
        int hours = studyMinutes / 60;
        int minutes = studyMinutes % 60;
        return minutes == 0 ? hours + "時間" : hours + "時間" + minutes + "分";
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}

